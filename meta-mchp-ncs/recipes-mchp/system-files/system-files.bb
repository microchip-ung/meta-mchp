DESCRIPTION = "System files installed to an NCS root file system"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${THISDIR}/licenses/LICENSE.MIT;md5=030cb33d2af49ccebca74d0588b84a21"

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://root/.profile \
    file://etc/profile.d/00-ncs-no-serial-resize.sh \
    file://etc/init.d/S40network \
    file://etc/init.d/S40network.bridge \
    file://etc/network/interfaces \
"

# Loose file:// sources unpack into UNPACKDIR; do_install uses ${THISDIR}.
S = "${UNPACKDIR}"

PACKAGECONFIG ??= ""
PACKAGECONFIG[bridge] = ",,"
PACKAGECONFIG[dhcpc] = ",,"

FILES:${PN} += "\
    /home/root \
    /home/root/.profile \
    /etc/profile.d/00-ncs-no-serial-resize.sh \
    /etc/init.d/S40network \
    /etc/network/interfaces \
    /usr/share/vim/vim91/defaults.vim \
"

do_install() {
    bbnote "Installing root user config:" ${THISDIR}
    install -d ${D}/home/root
    install -m 755 ${THISDIR}/files/root/.profile ${D}/home/root
    install -d ${D}/etc/profile.d
    install -m 755 ${THISDIR}/files/etc/profile.d/00-ncs-no-serial-resize.sh ${D}/etc/profile.d/
    if ${@bb.utils.contains_any('PACKAGECONFIG', 'bridge dhcpc', 'true', 'false', d)}; then
        install -d ${D}/etc/init.d
        if ${@bb.utils.contains('PACKAGECONFIG', 'bridge', 'true', 'false', d)}; then
            install -m 755 ${THISDIR}/files/etc/init.d/S40network.bridge ${D}/etc/init.d/S40network
        else
            install -m 755 ${THISDIR}/files/etc/init.d/S40network ${D}/etc/init.d/S40network
        fi
        install -d ${D}/etc/rcS.d
        ln -rs ${D}/etc/init.d/S40network ${D}/etc/rcS.d/S40network
    fi
    install -d ${D}/etc/network
    install -m 755 ${THISDIR}/files/etc/network/interfaces ${D}/etc/network/interfaces
    mkdir -p ${D}/usr/share/vim/vim91
    touch ${D}/usr/share/vim/vim91/defaults.vim
}
