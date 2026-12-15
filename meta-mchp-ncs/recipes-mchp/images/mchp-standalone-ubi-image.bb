SUMMARY = "MCHP Standalone UBI Image"
DESCRIPTION = "A UBI image for Ethernet Switches"
LICENSE = "MIT"
PR = "r1"

inherit image

# Require the base mchp-standalone-image
require mchp-standalone-image.bb
do_image[depends] += "mchp-standalone-image:do_image"

# Skip license deploy for variant image - uses same licenses as base
do_populate_lic_deploy[noexec] = "1"

# Skip FIT deploy - the base mchp-standalone-image already deploys these files
do_deploy[noexec] = "1"

# Only the sparx5 EVBs support SPI-NAND and UBI
COMPATIBLE_MACHINE = "(sparx5)"

# We need an ubi image
IMAGE_FSTYPES:append = " ubifs"
MKUBIFS_ARGS = "-m 2048 -e 124KiB -c 512"

# Install the bare FIT image in the root of the rootfs
IMAGE_INSTALL += "\
    fit-installer \
"

# UBI boots a writable rootfs: keep ssh host keys persistent in /etc/ssh
# instead of the read-only squashfs redirect to /var/run/ssh.
ssh_persistent_host_keys() {
    echo 'SYSCONFDIR=/etc/ssh' > ${IMAGE_ROOTFS}${sysconfdir}/default/ssh
    echo 'SSHD_OPTS=' >> ${IMAGE_ROOTFS}${sysconfdir}/default/ssh
}
ROOTFS_POSTPROCESS_COMMAND += "ssh_persistent_host_keys"
