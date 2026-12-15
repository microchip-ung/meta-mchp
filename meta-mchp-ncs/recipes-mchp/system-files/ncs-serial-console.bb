DESCRIPTION = "NCS serial console: set TERM=dumb on serial-getty@ttyS0 so systemd skips its pre-login terminal auto-detection (cursor-position DSR / XTGETTCAP probing), which otherwise corrupts the serial login, and skip the resize probe of /etc/profile after login"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${THISDIR}/licenses/LICENSE.MIT;md5=030cb33d2af49ccebca74d0588b84a21"

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI = "\
    file://serial-getty@ttyS0.service.d/override.conf \
    file://etc/profile.d/00-ncs-no-serial-resize.sh \
    "

S = "${UNPACKDIR}"

DROPIN_DIR = "${sysconfdir}/systemd/system/serial-getty@ttyS0.service.d"

FILES:${PN} = "${DROPIN_DIR}/override.conf ${sysconfdir}/profile.d/00-ncs-no-serial-resize.sh"

do_install() {
    install -d ${D}${DROPIN_DIR}
    install -m 644 ${THISDIR}/files/serial-getty@ttyS0.service.d/override.conf ${D}${DROPIN_DIR}/override.conf
    install -d ${D}${sysconfdir}/profile.d
    install -m 755 ${THISDIR}/files/etc/profile.d/00-ncs-no-serial-resize.sh ${D}${sysconfdir}/profile.d/
}

# vim: set ts=4 sw=4 sts=4 tw=120 cc=120 et ft=bitbake :
