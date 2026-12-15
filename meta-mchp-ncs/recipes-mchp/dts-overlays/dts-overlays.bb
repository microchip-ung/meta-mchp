#
# DTS Overlays
#
SUMMARY = "dts-overlays"
SECTION = "network"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://COPYING;md5=413b52beb4d6a2c7471ceb11166cdbcc"

COMPATIBLE_MACHINE = "(lan969x|lan966x|sama7d65)"
# The overlay set differs per machine, so build and deploy per machine, not per tune
PACKAGE_ARCH = "${MACHINE_ARCH}"

BRANCH = "main"
SRC_URI = "git://github.com/microchip-ung/dts-overlays.git;protocol=https;branch=${BRANCH}"
SRCREV = "ab463f8231266589d4038d0e3795efd9a0002d8e"

B = "${WORKDIR}/build"

DEPENDS = "dtc-native"

inherit cmake deploy

OECMAKE_TARGET_COMPILE = "overlays"

do_deploy () {
    bbnote "Deploying DTBOs"
    cd ${B}
    for DTB_FILE in `ls *.dtbo`; do
        bbnote "install  ${DTB_FILE}"
        install -Dm 0644 ${DTB_FILE} ${DEPLOYDIR}/overlays/${DTB_FILE}
    done
}

addtask deploy before do_install after do_compile

# Check that the shallow tarball contains the expected SRCREV commit
inherit shallow-tarball-check

