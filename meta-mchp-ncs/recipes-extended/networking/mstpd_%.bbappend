FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

do_install:append() {
    if [ "${base_sbindir}" != "${sbindir}" ]; then
        install -d ${D}${base_sbindir}
        ln -sf ${@os.path.relpath(d.getVar('sbindir') + '/bridge-stp', d.getVar('base_sbindir'))} ${D}${base_sbindir}/bridge-stp
    fi
}

FILES:${PN}-mstpd += "${base_sbindir}/bridge-stp"
