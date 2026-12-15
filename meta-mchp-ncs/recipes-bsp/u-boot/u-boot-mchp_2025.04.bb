# MCHP SAMA7D65 U-Boot

require u-boot-common.inc
require u-boot-mchp-deploy-config.inc

HOMEPAGE = "http://www.denx.de/wiki/U-Boot/WebHome"
DESCRIPTION = "U-Boot for Microchip SAMA7D65 Curiosity board"
SECTION = "bootloaders"
DEPENDS += "flex-native bison-native python3-setuptools-native"

inherit pkgconfig

do_configure[cleandirs] = "${B}"

require recipes-bsp/u-boot/u-boot.inc

LICENSE = "GPL-2.0-or-later"
LIC_FILES_CHKSUM = "file://Licenses/README;md5=2ca5f2c35c8cc335f0a19756634782f1"

DEPENDS += "coreutils-native"

SRC_URI = "git://github.com/linux4microchip/u-boot-mchp.git;protocol=https;nobranch=1 \
    file://envs/sama7d65.txt \
    "
SRCREV = "c693f38f2bb3f2ee5d3592d116870a65da081a05"

PV = "v2025.04"
B = "${WORKDIR}/build"

COMPATIBLE_MACHINE = "(sama7d65)"

UBOOT_LOCALVERSION += ".u-boot-mchp: ${SRCREV}"

# Compile and deploy U-Boot environment binary
ENV_FILENAME = "uboot.env"
ENV_FILEPATH = "${UNPACKDIR}/envs"

do_compile:append() {
    if [ -e "${ENV_FILEPATH}/${MACHINE}.txt" ]; then
        bbnote "Compile U-Boot environment for ${MACHINE}"
        ${B}/tools/mkenvimage ${MKENVIMAGE_EXTRA_ARGS} -s ${UBOOT_ENV_SIZE} ${ENV_FILEPATH}/${MACHINE}.txt -o ${ENV_FILENAME}
    fi
}

do_deploy:append() {
    if [ -e ${B}/${ENV_FILENAME} ]; then
        install -Dm 0644 ${B}/${ENV_FILENAME} ${DEPLOYDIR}
    fi
}

# vim: set ts=4 sw=4 sts=4 tw=120 cc=120 et ft=bitbake :
