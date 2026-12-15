SUMMARY = "Initial bootstrap for AT91 ARM MPUs"
DESCRIPTION = "at91bootstrap is the second-level bootloader for Microchip \
AT91 SoCs. It initializes hardware and loads U-Boot from boot media."
HOMEPAGE = "https://www.linux4sam.org/bin/view/Linux4SAM/AT91Bootstrap"
SECTION = "bootloaders"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSES/MIT.txt;md5=12c44f58fe16bd407f016e45950c2f3d"

inherit deploy

DEPENDS += "bc-native python3-native sam-ba-native"

SRC_URI = "git://github.com/linux4sam/at91bootstrap.git;protocol=https;branch=at91bootstrap-4.x"
SRCREV = "9a11f33dadc27441ce2539f3497c69412623a0ec"

PV = "4.0.11+git${SRCPV}"

COMPATIBLE_MACHINE = "(sama7d65)"

AT91BOOTSTRAP_CONFIG = "sama7d65_curiosity-bsrsd1_uboot"
AT91BOOTSTRAP_TARGET = "${AT91BOOTSTRAP_CONFIG}_defconfig"
AT91BOOTSTRAP_BIN_PATH = "${S}/build/binaries"

EXTRA_OEMAKE = "CROSS_COMPILE=${TARGET_PREFIX}"

do_configure() {
    oe_runmake ${AT91BOOTSTRAP_TARGET}
    # Enable Thumb2 mode: the Yocto toolchain defaults to ARM mode but
    # at91bootstrap must be built in Thumb2 for the SAMA7D65 ROM bootloader.
    echo "CONFIG_THUMB=y" >> ${S}/.config
    yes '' | oe_runmake oldconfig
}

do_compile() {
    unset CFLAGS CPPFLAGS LDFLAGS
    # GCC 15 defaults to C23 where 'bool' is a keyword; compile CPPFLAGS as gnu17 for the typedef bool in types.h.
    sed -i 's/^CPPFLAGS=$(EXTRA_CC_ARGS)/CPPFLAGS=-std=gnu17 $(EXTRA_CC_ARGS)/' ${S}/Makefile
    oe_runmake
}

do_deploy() {
    install -d ${DEPLOYDIR}
    install ${AT91BOOTSTRAP_BIN_PATH}/boot-plaintextimg.bin ${DEPLOYDIR}/boot-plaintextimg.bin
}
addtask deploy before do_build after do_compile

PACKAGE_ARCH = "${MACHINE_ARCH}"
TOOLCHAIN = "gcc"

# vim: set ts=4 sw=4 sts=4 tw=120 cc=120 et ft=bitbake :
