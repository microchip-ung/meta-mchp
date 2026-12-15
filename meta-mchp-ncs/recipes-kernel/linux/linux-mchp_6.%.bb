DESCRIPTION = "Linux kernel for Microchip NCS SoCs"
SUMMARY = "Linux kernel for Microchip NCS SoCs"
SECTION = "kernel"

# Include common source information
require linux-mchp.inc

RDEPENDS:${KERNEL_PACKAGE_NAME}-base = ""

COMPATIBLE_MACHINE = "(lan969x|lan966x|sparx5|rpi4cm|vsc7514)"

KCONFIG_MODE = "alldefconfig"

inherit kernel-yocto kernel

# Disable kernel config check as symbol_why.py is old and outdated
do_kernel_configcheck[noexec] = "1"

PV = "${LINUX_VERSION}"

KERNEL_EXTRA_ARGS:append:lan966x = " KCFLAGS=-falign-functions=64"

SRC_URI:append:lan966x = " file://lan966x-cortex-a7.cfg"

# Ensure the source and the build folders are different
B = "${WORKDIR}/build"

# Deploy the kernel .config as <machine>.linux.config
do_deploy:append() {
    install -m 0644 ${B}/.config ${DEPLOYDIR}/${MACHINE}.linux.config
}
