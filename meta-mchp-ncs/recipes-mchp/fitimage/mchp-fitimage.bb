SUMMARY = "Bare kernel FIT image (Image.itb) for GPT images and fit-installer"
DESCRIPTION = "Assembles a kernel + DTBs FIT (no embedded rootfs) deployed as Image.itb"
LICENSE = "CLOSED"

inherit fitimage-assembly

COMPATIBLE_MACHINE = "(sparx5|lan969x|lan966x|rpi4cm)"

# Bare FIT: kernel + DTBs only; the rootfs lives on a separate partition.
FIT_EMBED_ROOTFS = "0"
FITIMAGE_INITRAMFS_IMAGE = "mchp-fitimage"

# This recipe only assembles a FIT from deployed artifacts; it installs nothing.
do_install[noexec] = "1"
EXCLUDE_FROM_WORLD = "1"

# The standalone branch of fitimage-assembly does not add these; the FIT compile needs them.
do_compile[depends] += "linux-mchp:do_deploy u-boot-tools-native:do_populate_sysroot dtc-native:do_populate_sysroot"

# Deploy the bare FIT as Image.itb for fit-installer and the GPT FAT partition.
do_deploy:append() {
    install -m 0644 ${B}/fitImage-${FITIMAGE_INITRAMFS_IMAGE} ${DEPLOYDIR}/Image.itb
}
