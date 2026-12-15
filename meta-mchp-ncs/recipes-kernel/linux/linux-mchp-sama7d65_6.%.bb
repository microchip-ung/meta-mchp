DESCRIPTION = "Linux kernel for Microchip SAMA7D65 (NCS)"
SUMMARY = "Linux kernel for Microchip SAMA7D65 with LAN9645x support"
SECTION = "kernel"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

LINUX_VERSION = "6.18.51"

GITPN = "linux"
BRANCH = "bsp-6.18-2026_l4m"
SRC_URI = "git://github.com/microchip-ung/${GITPN}.git;protocol=https;branch=${BRANCH}"
SRCREV = "0b3891e7f7776a5d6a1f638cb4bd1abef7bc7525"

RDEPENDS:${KERNEL_PACKAGE_NAME}-base = ""

COMPATIBLE_MACHINE = "(sama7d65)"

KCONFIG_MODE = "alldefconfig"

inherit kernel-yocto kernel

# Disable kernel config check as symbol_why.py is old and outdated
do_kernel_configcheck[noexec] = "1"

PV = "${LINUX_VERSION}"

KERNEL_EXTRA_ARGS:append = " KCFLAGS=-falign-functions=64"

SRC_URI:append = " file://sama7d65-cortex-a7.cfg"

B = "${WORKDIR}/build"

# Deploy the kernel .config as <machine>.linux.config
do_deploy:append() {
    install -m 0644 ${B}/.config ${DEPLOYDIR}/${MACHINE}.linux.config
}

# Check that the shallow tarball contains the expected SRCREV commit
inherit shallow-tarball-check

# vim: set ts=4 sw=4 sts=4 tw=120 cc=120 et ft=bitbake :
