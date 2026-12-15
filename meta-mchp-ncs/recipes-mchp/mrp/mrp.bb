#
# MRP: Media Redundancy Protocol
#
SUMMARY = "mrp"
SECTION = "network"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://LICENSE;md5=b234ee4d69f5fce4486a80fdaf4a4263"

SRC_URI = "git://github.com/microchip-ung/mrp.git;protocol=https;branch=master.ring_mac"
SRCREV = "aae3a6d1fe6e15e5313e4acb31b64d83a0952fb7"

B = "${WORKDIR}/build"

DEPENDS = "libmnl libnl libev cfm"

inherit cmake

# Specify any options you want to pass to cmake using EXTRA_OECMAKE:
EXTRA_OECMAKE = ""

