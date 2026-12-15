inherit pkgconfig

do_configure[cleandirs] = "${B}"

# Stamp SOURCE_DATE_EPOCH from the checked-out source commit instead of
# hardcoding it per recipe. The committer date of the pinned SRCREV is the
# right reproducible-build timestamp and stays correct when the SRCREV changes.
do_compile:prepend() {
    if [ -d "${S}/.git" ]; then
        export SOURCE_DATE_EPOCH="$(git -C ${S} log -1 --pretty=%ct)"
    fi
    # SWIG 4.3+ renamed SWIG_Python_AppendOutput; use the version-safe macro in pylibfdt.
    sed -i 's/SWIG_Python_AppendOutput/SWIG_AppendOutput/g' ${S}/scripts/dtc/pylibfdt/libfdt.i* 2>/dev/null || true
}
