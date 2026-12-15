#
# otp
# Read and write access to OTP memory
#
SUMMARY = "otp"
SECTION = "network"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://COPYING;md5=f0f0b889a75a3dd55d97cfa88dc3c5cf"

COMPATIBLE_MACHINE = "(lan969x|lan966x)"

BRANCH = "main"
SRC_URI = "git://github.com/microchip-ung/otp-tool.git;protocol=https;branch=${BRANCH}"
SRCREV = "0a5026a7627fcd7731db3e9693aa8cb3ec08d7ba"

B = "${WORKDIR}/build"

inherit cmake

# Specify any options you want to pass to cmake using EXTRA_OECMAKE:
EXTRA_OECMAKE = ""

# Check that the shallow tarball contains the expected SRCREV commit
inherit shallow-tarball-check

