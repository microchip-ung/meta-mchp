# MCHP NCS EVB U-Boot

require u-boot-common.inc
require u-boot-mchp-deploy-config.inc

HOMEPAGE = "http://www.denx.de/wiki/U-Boot/WebHome"
DESCRIPTION = "U-Boot, a boot loader for Embedded boards based on PowerPC, \
ARM, MIPS and several other processors, which can be installed in a boot \
ROM and used to initialize and test the hardware or to download and run \
application code."
SECTION = "bootloaders"
DEPENDS += "flex-native bison-native python3-setuptools-native"
DEPENDS += "u-boot-tools-native"

inherit pkgconfig

require recipes-bsp/u-boot/u-boot.inc

LICENSE = "GPL-2.0-or-later"
LIC_FILES_CHKSUM = "file://Licenses/README;beginline=1;endline=22;md5=b20e22cd4fb2b4c9b05c36b30d58eb89"

DEPENDS += "coreutils-native"

GITPN = "u-boot"
SRC_URI = " \
    git://github.com/microchip-ung/${GITPN}.git;protocol=https;nobranch=1 \
    file://rpi4cm.txt \
    file://0001-rpi_arm64_defconfig-add-support-for-FIT-images.patch \
    file://config.txt \
    file://fixup4.dat \
    file://start4.elf \
    file://bcm2711-rpi-cm4.dtb \
"
SRCREV = "b46dd116ce03e235f2a7d4843c6278e1da44b5e1"

PV  = "v2021.04"
B = "${WORKDIR}/build"

# Additional Version Info
UBOOT_LOCALVERSION += ".u-boot-mchp: ${SRCREV}"

FILESEXTRAPATHS:prepend = "${THISDIR}/files:"

ENVBIN = "${WORKDIR}/uboot.env"

do_compile:append() {
    mkenvimage -s 16384 -o ${ENVBIN} ${UNPACKDIR}/rpi4cm.txt
    bbnote "Created ${ENVBIN}"
}

do_deploy:append() {
    install -m 0644 ${ENVBIN} ${DEPLOYDIR}
    install -m 0644 ${UNPACKDIR}/config.txt ${DEPLOYDIR}
    install -m 0644 ${UNPACKDIR}/fixup4.dat ${DEPLOYDIR}
    install -m 0644 ${UNPACKDIR}/start4.elf ${DEPLOYDIR}
    install -m 0644 ${UNPACKDIR}/bcm2711-rpi-cm4.dtb ${DEPLOYDIR}
    bbnote "Deploying Bootfiles"
}

# Check that the shallow tarball contains the expected SRCREV commit
inherit shallow-tarball-check
