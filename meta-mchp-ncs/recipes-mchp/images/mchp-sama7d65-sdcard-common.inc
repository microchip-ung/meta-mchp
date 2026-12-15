# SD card image for SAMA7D65 Curiosity board
# MBR layout matching Buildroot genimage.cfg exactly:
#   Partition 1: FAT16 (16MB, boot.bin, u-boot.bin, FIT image, uboot.env)
#   Partition 2: EXT4 (rootfs)
#
# Critical: The SAMA7D65 ROM bootloader requires:
#   - FAT16 (not FAT32) on boot partition
#   - Clean MBR with no x86 boot code (zeroed first 446 bytes)

inherit deploy

IMAGE_FSTYPES:append = " ext4"

EXTRA_IMAGEDEPENDS:append = " at91bootstrap u-boot-mchp"

# Use the -bare FIT image (no rootfs) in the GPT image FAT partition as the ext4 partition contains the rootfs
FIT_GPT_SUFFIX ??= ""

do_deploy() {
    FATIMGFILE=${WORKDIR}/${IMAGE_LINK_NAME}.fat16.img
    EXT4FILE=${DEPLOY_DIR_IMAGE}/${IMAGE_LINK_NAME}.ext4
    IMGFILE=${WORKDIR}/${IMAGE_LINK_NAME}.gpt

    BOOTSTRAP=${DEPLOY_DIR_IMAGE}/boot-plaintextimg.bin
    UBOOT=${DEPLOY_DIR_IMAGE}/u-boot.bin
    UBOOTENV=${DEPLOY_DIR_IMAGE}/uboot.env
    FITIMAGE=${DEPLOY_DIR_IMAGE}/fitImage-${FITIMAGE_INITRAMFS_IMAGE}${FIT_GPT_SUFFIX}-sama7d65.bin

    if ! test -e ${EXT4FILE}; then
        bberror "Could not find ${EXT4FILE}"
        return 1
    fi

    # Create 16MB FAT16 boot partition (matching Buildroot genimage.cfg)
    bbnote "Create FAT16 boot partition (16MB)"
    dd if=/dev/zero of=${FATIMGFILE} conv=sparse bs=1M count=16
    mkfs.fat -F16 -n "BOOT" ${FATIMGFILE} > /dev/null

    if test -e ${BOOTSTRAP}; then
        mcopy -i ${FATIMGFILE} ${BOOTSTRAP} ::boot.bin
    else
        bbwarn "AT91Bootstrap not found: ${BOOTSTRAP}"
    fi

    if test -e ${UBOOT}; then
        mcopy -i ${FATIMGFILE} ${UBOOT} ::u-boot.bin
    else
        bbwarn "U-Boot not found: ${UBOOT}"
    fi

    if test -e ${FITIMAGE}; then
        mcopy -i ${FATIMGFILE} ${FITIMAGE} ::sama7d65_curiosity.itb
    else
        bbwarn "FIT image not found: ${FITIMAGE}"
    fi

    if test -e ${UBOOTENV}; then
        mcopy -i ${FATIMGFILE} ${UBOOTENV} ::uboot.env
    else
        bbwarn "U-Boot env not found: ${UBOOTENV}"
    fi

    # Create SD card image with clean MBR (no x86 boot code)
    # Match Buildroot genimage layout: boot at sector 2048, 32768 sectors (16MB)
    EXT4SIZE=$(stat -L -c %s ${EXT4FILE})
    EXT4_SECTORS=$(expr ${EXT4SIZE} / 512)
    # 2048 (1MB gap) + 32768 (16MB boot) + rootfs sectors
    TOTAL_SECTORS=$(expr 2048 + 32768 + ${EXT4_SECTORS})

    bbnote "Create MBR SD card image (${TOTAL_SECTORS} sectors)"
    dd if=/dev/zero of=${IMGFILE} conv=sparse bs=512 count=${TOTAL_SECTORS}

    # Write MBR partition table manually to avoid parted adding x86 boot code
    # Partition 1: FAT16, bootable, start=2048, size=32768
    # Partition 2: Linux, start=34816, size=rest
    python3 << PYEOF
import struct, os

imgfile = "${IMGFILE}"
ext4_sectors = ${EXT4_SECTORS}

# MBR: 446 bytes boot code (zeroed) + 4x 16-byte partition entries + 0x55AA signature
mbr = bytearray(512)

# Partition 1: FAT16, bootable, CHS ignored (use LBA), start=2048, size=32768
p1_offset = 446
mbr[p1_offset + 0] = 0x80  # bootable
mbr[p1_offset + 1:p1_offset + 4] = b'\x00\x00\x00'  # CHS start (ignored with LBA)
mbr[p1_offset + 4] = 0x0C  # type: FAT32 LBA (0x0C same as genimage)
mbr[p1_offset + 5:p1_offset + 8] = b'\x00\x00\x00'  # CHS end (ignored)
struct.pack_into('<I', mbr, p1_offset + 8, 2048)      # LBA start
struct.pack_into('<I', mbr, p1_offset + 12, 32768)    # size in sectors

# Partition 2: Linux, start=34816, size=ext4_sectors
p2_offset = 446 + 16
mbr[p2_offset + 0] = 0x00  # not bootable
mbr[p2_offset + 1:p2_offset + 4] = b'\x00\x00\x00'
mbr[p2_offset + 4] = 0x83  # type: Linux
mbr[p2_offset + 5:p2_offset + 8] = b'\x00\x00\x00'
struct.pack_into('<I', mbr, p2_offset + 8, 34816)     # LBA start
struct.pack_into('<I', mbr, p2_offset + 12, ext4_sectors)

# MBR signature
mbr[510] = 0x55
mbr[511] = 0xAA

with open(imgfile, 'r+b') as f:
    f.write(mbr)

print(f"MBR written: p1=FAT16 @2048 size=32768, p2=Linux @34816 size={ext4_sectors}")
PYEOF

    bbnote "Write FAT16 boot partition at sector 2048"
    dd if=${FATIMGFILE} of=${IMGFILE} seek=2048 bs=512 conv=notrunc

    bbnote "Write EXT4 rootfs partition at sector 34816"
    dd if=${EXT4FILE} of=${IMGFILE} seek=34816 bs=512 conv=notrunc

    bbnote "Deploying SD card image: ${DEPLOYDIR}/${IMAGE_LINK_NAME}.gpt"
    install -Dm 0644 ${IMGFILE} ${DEPLOYDIR}
}

do_deploy[depends] += "${@' '.join('%s-native:do_populate_sysroot' % r for r in ('dosfstools', 'mtools', 'e2fsprogs', 'coreutils'))}"
do_deploy[depends] += " at91bootstrap:do_deploy u-boot-mchp:do_deploy"

addtask deploy before do_build after do_image_complete

# vim: set ts=4 sw=4 sts=4 tw=120 cc=120 et ft=bitbake :
