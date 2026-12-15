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

inherit pkgconfig

do_configure[cleandirs] = "${B}"

require recipes-bsp/u-boot/u-boot.inc

LICENSE = "GPL-2.0-or-later"
LIC_FILES_CHKSUM = "file://Licenses/README;beginline=1;endline=22;md5=b20e22cd4fb2b4c9b05c36b30d58eb89"

DEPENDS += "coreutils-native"

GITPN = "u-boot"
BRANCH = "mscc/v2019.10"
SRC_URI = "git://github.com/microchip-ung/${GITPN}.git;protocol=https;branch=${BRANCH}"
SRCREV = "7671508699c821d3ac99574da70f8794c8833bfa"

PV  = "v2019.10"
B = "${WORKDIR}/build"

# Additional Version Info
UBOOT_LOCALVERSION += ".u-boot-mchp: ${SRCREV}"

# Check that the shallow tarball contains the expected SRCREV commit
inherit shallow-tarball-check
