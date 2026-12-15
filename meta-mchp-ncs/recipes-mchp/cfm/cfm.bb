#
# CFM: Connectivity Fault Management
#
SUMMARY = "cfm"
SECTION = "network"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://LICENSE;md5=b234ee4d69f5fce4486a80fdaf4a4263"

SRC_URI = "git://github.com/microchip-ung/cfm.git;protocol=https;branch=master"
SRCREV = "7a50f4adcccf2d2e910816ea6d78446fea8fe7d8"

B = "${WORKDIR}/build"

DEPENDS = "libnl libmnl libev"

inherit cmake

# Specify any options you want to pass to cmake using EXTRA_OECMAKE:
EXTRA_OECMAKE = ""

