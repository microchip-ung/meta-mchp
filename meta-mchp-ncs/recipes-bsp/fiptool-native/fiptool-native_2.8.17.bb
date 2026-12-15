#
# Trusted Firmware for ARM fip and certificate tools for managing the content of a FIP for secureboot
#

DESCRIPTION = "fitool-native"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://licenses/LICENSE.MIT;md5=57d76440fc5c9183c79d1747d18d2410"

# Track the same release as the FIP so the installed BL33 key matches it.
require recipes-mchp/tfa/mchp-atf.inc

SRC_URI = "git://github.com/microchip-ung/arm-trusted-firmware.git;protocol=https;branch=main"
SRCREV = "${MCHP_ATF_SRCREV}"

DEPENDS += " openssl-native"

inherit native

EXTRA_OEMAKE = "V=1 HOSTCC='${BUILD_CC}' OPENSSL_DIR=${STAGING_DIR_NATIVE}/${prefix_native}"


do_compile() {
    bbnote "make fiptool and certtool"
    oe_runmake fiptool certtool
}

do_install () {
    bbnote "Installing fiptool, cert_create and the BL33 key"
    install -D -p -m 0755 tools/fiptool/fiptool ${D}${bindir}/fiptool
    install -D -p -m 0755 tools/cert_create/cert_create ${D}${bindir}/cert_create
    install -D -p -m 0600 keys/bl33_ecdsa.pem ${D}${datadir}/keys/bl33_ecdsa.pem
}
