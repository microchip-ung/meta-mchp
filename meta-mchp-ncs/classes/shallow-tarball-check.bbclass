# Post-compile step to verify the recipe's shallow tarball contains the expected SRCREV commit

python do_check_shallow_tarball() {
    import os
    import re
    import tarfile
    import tempfile
    import subprocess
    import shutil

    dl_dir = d.getVar('DL_DIR')
    gitpn = d.getVar('GITPN')
    pn = gitpn if gitpn else d.getVar('PN')  # Use GITPN if present else use PN
    srcrev = d.getVar('SRCREV')
    # Match files starting with 'gitshallow', containing the recipe name, and ending with '.tar.gz'
    pattern = re.compile(r"^gitshallow.*%s.*\.tar\.gz$" % re.escape(pn))
    tarball_found = False
    srcrev_found = False

    for fname in os.listdir(dl_dir):
        if pattern.match(fname):
            tarball_found = True
            tarball_path = os.path.join(dl_dir, fname)
            tempdir = tempfile.mkdtemp(prefix="shallow_check_")
            try:
                with tarfile.open(tarball_path, "r:gz") as tar:
                    tar.extractall(path=tempdir)
                try:
                    output = subprocess.check_output(
                        ["git", "rev-list", "--all"],
                        cwd=tempdir,
                        stderr=subprocess.STDOUT
                    )
                    gitsha = output.decode().strip()
                    if gitsha == srcrev:
                        bb.note("OK: Tarball '%s' contains SRCREV: %s" % (fname, srcrev))
                        srcrev_found = True
                        break  # Stop after finding a valid tarball
                except subprocess.CalledProcessError as e:
                    bb.warn("ERROR: Failed to run git in extracted tarball '%s': %s" % (fname, e.output.decode()))
            finally:
                shutil.rmtree(tempdir)
    if not tarball_found:
        bb.warn("No tarballs matching pattern for recipe '%s' found in '%s'." % (pn, dl_dir))
    elif not srcrev_found:
        bb.fatal("ERROR: No tarball contains the expected SRCREV: %s for recipe '%s' in '%s'." % (srcrev, pn, dl_dir))
}

addtask check_shallow_tarball after do_compile before do_package
