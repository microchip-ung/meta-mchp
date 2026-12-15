#
# multicast-tools
# This is a cleaned up version of mtools from the University of Virginia's Multimedia Networks Group, with added IPv6
# and optional SSM support.
#
SUMMARY = "multicast-tools"
SECTION = "network"
LICENSE = "MIT"
LICENSE = "CC0-1.0"
LIC_FILES_CHKSUM = "file://LICENSE.md;md5=f6d97d7e4958aa600437947bb71634b3"

SRC_URI = "git://github.com/troglobit/mtools.git;protocol=https;branch=master"
SRCREV = "262053773a43eb38cb708b9f0877ece0fe5b55d2"


CFLAGS:append = " -DVERSION=${PV}"

do_compile () {
    make -e all
}

do_install () {
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/msend
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/mreceive
}

# Declaration of installed files
FILES:${PN} += "\
    /usr/local/sbin/msend \
    /usr/local/sbin/mreceive \
"

