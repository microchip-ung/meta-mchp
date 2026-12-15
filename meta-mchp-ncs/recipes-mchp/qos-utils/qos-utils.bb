#
# Qos Utilities
#
SUMMARY = "qos-utils"
SECTION = "network"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=4b75487c6afc41d3fbd47f346f5ff518"

BRANCH = "main"
SRC_URI = "git://github.com/microchip-ung/${BPN}.git;protocol=https;branch=${BRANCH}"
SRCREV = "be0de70151557e291e884736a66354be509db18f"

B = "${WORKDIR}/build"

DEPENDS = "libnl"

inherit cmake

# Specify any options you want to pass to cmake using EXTRA_OECMAKE:
EXTRA_OECMAKE = ""

# Check that the shallow tarball contains the expected SRCREV commit
inherit shallow-tarball-check

