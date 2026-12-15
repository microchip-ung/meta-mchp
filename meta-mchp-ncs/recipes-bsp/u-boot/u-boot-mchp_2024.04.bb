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
BRANCH = "bsp-v2024.04"
SRC_URI = "git://github.com/microchip-ung/${GITPN}.git;protocol=https;branch=${BRANCH}"
SRCREV = "9bbca69fc216e420ddb3a1fc45ad28377144bed8"

PV  = "v2024.04"
B = "${WORKDIR}/build"

# Additional Version Info
UBOOT_LOCALVERSION += ".u-boot-mchp: ${SRCREV}"

# SOURCE_DATE_EPOCH is derived from the checked-out commit in u-boot-common.inc.

# Check that the shallow tarball contains the expected SRCREV commit
inherit shallow-tarball-check
