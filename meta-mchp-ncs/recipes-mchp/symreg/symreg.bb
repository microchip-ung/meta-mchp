#
# symreg: Tool that can view and modify switch registers using UIO
#
SUMMARY = "symreg"
SECTION = "network"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=09cde6ad27f1c60bfc777dab4c562e8a"

BRANCH = "main"
SRC_URI = "git://github.com/microchip-ung/symreg-tool.git;protocol=https;branch=${BRANCH}"

SRCREV = "cb96993eeb34558926a8f5851a945ad4cd674690"

B = "${WORKDIR}/build"

EXTRA_OECMAKE:sparx5 = "-DBUILD_SPARX5=ON"
EXTRA_OECMAKE:lan966x = "-DBUILD_LAN966X=ON -DBUILD_LAN9645X=ON"
EXTRA_OECMAKE:lan969x = "-DBUILD_LAN969X=ON"
EXTRA_OECMAKE:rpi4cm = "-DBUILD_LAN966X=ON -DBUILD_LAN969X=ON"
EXTRA_OECMAKE:sama7d65 = "-DBUILD_LAN9645X=ON"

inherit cmake

# Check that the shallow tarball contains the expected SRCREV commit
inherit shallow-tarball-check

