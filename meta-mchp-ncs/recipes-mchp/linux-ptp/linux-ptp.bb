#
# Linux PTP (PTP4L)
#
SUMMARY = "linux-ptp"
SECTION = "network"

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=b234ee4d69f5fce4486a80fdaf4a4263"

SRC_URI = "git://github.com/microchip-ung/ptp4l.git;protocol=https;branch=mchp"

SRCREV = "afb35a6f8c233bd57a5f837ddb817084a1776e84"


PTP_VER = "4.2-g${@d.getVar('SRCREV')[:7]}"

do_compile () {
	oe_runmake CC="${CC}" EXTRA_CFLAGS="${CFLAGS} -DHAVE_ONESTEP_SYNC -DHAVE_ONESTEP_P2P -DHAVE_VCLOCKS -DVER=${PTP_VER}" all
}

do_install () {
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/timemaster
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/pmc
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/ts2phc
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/ptp4l
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/tz2alt
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/phc2sys
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/phc_ctl
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/nsm
    install -D -m 0755 --target-directory=${D}/usr/local/sbin ${S}/hwstamp_ctl
}

# Declaration of installed files
FILES:${PN} += "\
    /usr/local/sbin/timemaster \
    /usr/local/sbin/pmc \
    /usr/local/sbin/ts2phc \
    /usr/local/sbin/ptp4l \
    /usr/local/sbin/tz2alt \
    /usr/local/sbin/phc2sys \
    /usr/local/sbin/phc_ctl \
    /usr/local/sbin/nsm \
    /usr/local/sbin/hwstamp_ctl \
"

