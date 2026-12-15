#
# vcap: Tool that can view and modify the VCAP instances in a switch
#
SUMMARY = "vcap"
SECTION = "network"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=09cde6ad27f1c60bfc777dab4c562e8a"

BRANCH = "main"
SRC_URI = "git://github.com/microchip-ung/vcap-tool.git;protocol=https;branch=${BRANCH}"

SRCREV = "e33e2656fe31337e85cb332466aedbeb12830082"

B = "${WORKDIR}/build"

DEPENDS = "libnl"

inherit cmake

# Check that the shallow tarball contains the expected SRCREV commit
inherit shallow-tarball-check

