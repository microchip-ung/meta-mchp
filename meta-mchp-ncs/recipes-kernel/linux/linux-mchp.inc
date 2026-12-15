# Common source information for linux-mchp kernel and its tools
LINUX_VERSION = "6.18.51"

GITPN = "linux"
BRANCH = "bsp-6.18-2026"
SRC_URI = "git://github.com/microchip-ung/${GITPN}.git;protocol=https;branch=${BRANCH}"
SRCREV = "3365db15f899fad0c9c15e9241c11574dd61dae8"

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

# Check that the shallow tarball contains the expected SRCREV commit
inherit shallow-tarball-check

# vim: set ts=4 sw=4 sts=4 tw=120 cc=120 et ft=bitbake :
