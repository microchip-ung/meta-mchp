# Common GPT image configuration and deployment logic
# This file is included by both mchp-standalone-gpt-image.bb and mchp-standalone-dev-gpt-image.bb

inherit deploy

# We need an ext4 image to build the GPT disk
IMAGE_FSTYPES:append = " ext4"

# Leave out orphan_file so an older host resize2fs can grow the rootfs safely and metadata_csum to allow U-Boot to use
# its ext4write command
EXTRA_IMAGECMD:ext4 = "-i 4096 -O ^orphan_file,^metadata_csum"

# Install the bare FIT image in the root of the rootfs but not for the rpi4cm root file system which use a separate
# partition for this
IMAGE_INSTALL:append = " fit-installer"
IMAGE_INSTALL:remove:rpi4cm = "fit-installer"

# Deployed binaries that we need for the GPT image
EXTRA_IMAGEDEPENDS:append:lan966x = " tfa"
EXTRA_IMAGEDEPENDS:append:lan969x = " tfa"

# rpi4cm has no fit-installer; pull the bare FIT in so Image.itb lands in the FAT partition.
EXTRA_IMAGEDEPENDS:append:rpi4cm = " mchp-fitimage"
do_deploy[depends] += "mchp-fitimage:do_deploy"

# GPT images boot a writable rootfs: keep ssh host keys persistent in /etc/ssh
# instead of the read-only squashfs redirect to /var/run/ssh.
ssh_persistent_host_keys() {
    echo 'SYSCONFDIR=/etc/ssh' > ${IMAGE_ROOTFS}${sysconfdir}/default/ssh
    echo 'SSHD_OPTS=' >> ${IMAGE_ROOTFS}${sysconfdir}/default/ssh
}
ROOTFS_POSTPROCESS_COMMAND += "ssh_persistent_host_keys"

do_deploy () {
    # Use the latest generated ext4 image: this is IMAGE_LINK_NAME
    EXT4FILE=${DEPLOY_DIR_IMAGE}/${IMAGE_LINK_NAME}.ext4
    FIPFILE=${DEPLOY_DIR_IMAGE}/fip.bin
    IMGFILE=${WORKDIR}/${IMAGE_LINK_NAME}.gpt
    #
    # Build a GPT Disk image with parted
    #
    dd if=/dev/zero of=${IMGFILE} conv=sparse bs=1M count=3720
    parted -s ${IMGFILE} mktable gpt
    if test -e ${EXT4FILE}; then
        if test -e ${FIPFILE}; then
            bbnote "Deploying a GPT Disk Image with FIP and U-Boot partitions: ${DEPLOYDIR}/${IMAGE_LINK_NAME}.gpt"
            parted -s ${IMGFILE} --align minimal mkpart fip 2048s 264191s
            dd status=none if=${FIPFILE} of=${IMGFILE} seek=2048 bs=512 conv=notrunc
            parted -s ${IMGFILE} --align minimal mkpart fip.bak 264192s 526335s
            parted -s ${IMGFILE} --align minimal mkpart Env 526336s 530431s
            parted -s ${IMGFILE} --align minimal mkpart Env.bak 530432s 534527s
            parted -s ${IMGFILE} --align minimal mkpart Boot0 ext4 534528s 2631679s
            dd status=none if=${EXT4FILE} of=${IMGFILE} seek=534528 bs=512 conv=notrunc
            parted -s ${IMGFILE} --align minimal mkpart Boot1 ext4 2631680s 4728831s
            parted -s ${IMGFILE} --align minimal mkpart Data 4728832s 7614463s
        elif test "${MACHINE}" = "sparx5"; then
            bbnote "Deploying a GPT Disk Image: ${DEPLOY_DIR_IMAGE}/${IMAGE_LINK_NAME}.gpt"
            parted -s ${IMGFILE} --align minimal mkpart Boot0 ext4 34s 2097185s
            dd status=none if=${EXT4FILE} of=${IMGFILE} seek=34 bs=512 conv=notrunc
            parted -s ${IMGFILE} --align minimal mkpart Boot1 ext4 2097186s 4194337s
            parted -s ${IMGFILE} --align minimal mkpart Data 4194338s 7340065s
        else
            bberror "Could not find ${FIPFILE}. You need to rebuild the tfa recipe."
        fi
        # Truncate to just past the ext4 data in Boot0 (removes backup GPT and empty partitions)
        EXT4SIZE=`stat -L -c %s ${EXT4FILE}`
        if test -e ${FIPFILE}; then
            BOOT0_OFFSET=`expr 534528 \* 512`
        else
            BOOT0_OFFSET=`expr 34 \* 512`
        fi
        TRUNCSIZE=`expr ${BOOT0_OFFSET} + ${EXT4SIZE}`
        bbnote "Truncating GPT image to ${TRUNCSIZE} bytes (Boot0 offset ${BOOT0_OFFSET} + ext4 ${EXT4SIZE})"
        truncate -s ${TRUNCSIZE} ${IMGFILE}
        install -Dm 0644 ${IMGFILE} ${DEPLOYDIR}
    else
        bberror "Could not find ${EXT4FILE}"
    fi
}

do_deploy:rpi4cm() {
    # Build a FAT2 Disk image for the boot partition
    # Then build a GPT Disk Image with two partitions, adding the FAT32 and EXT4 images to these two
    # Use the latest generated ext4 image: this is IMAGE_LINK_NAME

    FATIMGFILE=${WORKDIR}/${IMAGE_LINK_NAME}.fat32.img
    EXT4IMGFILE=${DEPLOY_DIR_IMAGE}/${IMAGE_LINK_NAME}.ext4
    GPTIMGFILE=${WORKDIR}/${IMAGE_LINK_NAME}.gpt

    if test -e ${EXT4IMGFILE}; then
        bbnote "Create FAT32 Image"
        dd if=/dev/zero of=${FATIMGFILE} conv=sparse bs=256M count=1
        mkfs.fat -F32 -n "BOOT" ${FATIMGFILE} > /dev/null
        mcopy -i ${FATIMGFILE} ${DEPLOY_DIR_IMAGE}/config.txt          ::
        mcopy -i ${FATIMGFILE} ${DEPLOY_DIR_IMAGE}/fixup4.dat          ::
        mcopy -i ${FATIMGFILE} ${DEPLOY_DIR_IMAGE}/start4.elf          ::
        mcopy -i ${FATIMGFILE} ${DEPLOY_DIR_IMAGE}/uboot.env           ::
        mcopy -i ${FATIMGFILE} ${DEPLOY_DIR_IMAGE}/u-boot.bin          ::
        mcopy -i ${FATIMGFILE} ${DEPLOY_DIR_IMAGE}/bcm2711-rpi-cm4.dtb ::
        mcopy -i ${FATIMGFILE} ${DEPLOY_DIR_IMAGE}/Image.itb           ::fit.itb

        bbnote "Create Final 1GB GPT Disk Image"
        dd if=/dev/zero of=${GPTIMGFILE} bs=256M count=4
        parted -s ${GPTIMGFILE} mktable msdos
        parted -s ${GPTIMGFILE} mkpart primary fat32 8192s 532479s
        bbnote "Add FAT32 Image to Final Disk Image"
        dd if=${FATIMGFILE} of=${GPTIMGFILE} seek=8192 bs=512 conv=notrunc
        parted -s ${GPTIMGFILE} mkpart primary ext4 532480s 100%
        bbnote "Add EXT4 Image to Final Disk Image"
        dd if=${EXT4IMGFILE} of=${GPTIMGFILE} seek=532480 bs=512 conv=notrunc

        bbnote "Deploying a GPT Disk Image: ${DEPLOY_DIR_IMAGE}/${IMAGE_LINK_NAME}.gpt"
        install -Dm 0644 ${GPTIMGFILE} ${DEPLOYDIR}
    else
        bberror "Could not find ${EXT4IMGFILE}"
    fi

    # The final image can be inspected with:
    #   losetup -fP --show rpi4cm.img
    # and then mounting the two partitions /dev/loopXp1 and /dev/loopXp2
    # Finally use
    #   losetup -D
    # to remove the device again
    # To write the file onto a device use the dd command like this:
    #   sudo dd if=rpi4cm.img of=/dev/sdX bs=8M status=progress oflag=direct
    #
}

do_deploy[depends] += "${@' '.join('%s-native:do_populate_sysroot' % r for r in ('parted', 'gptfdisk', 'dosfstools', 'mtools', 'e2fsprogs', 'coreutils'))}"

addtask deploy before do_build after do_image_complete

# vim: set ts=4 sw=4 sts=4 tw=120 cc=120 et ft=bitbake :
