# Base class for FIT image assembly recipes
# Each image gets its own FIT recipe that inherits this class
#
# This class creates FIT images by collecting pre-built artifacts:
# - Kernel Image from kernel recipe's deploy
# - DTBs from kernel recipe's deploy
# - Root filesystem from image recipe's deploy

inherit kernel-arch uboot-config deploy

# Dependencies differ based on recipe type
# - Standalone FIT recipes need kernel dependency
# - Image recipes already have kernel, just need native tools
DEPENDS:append = "${@' virtual/kernel u-boot-tools-native dtc-native' if not bb.data.inherits_class('image', d) else ''}"

# Variables from machine config
KERNEL_DEVICETREE ?= ""
KERNEL_DEVICETREE_BUNDLE ?= ""
KERNEL_DEVICETREE_CONFIGS ?= ""
FIT_DESC ?= "Kernel fitImage for ${DISTRO_NAME}/${MACHINE}"
FIT_HASH_ALG ?= "sha256"
# Kernel compression in the FIT; arm (zImage) self-decompresses so it stays uncompressed.
FIT_KERNEL_COMP_ALG ?= "gzip"
FIT_KERNEL_COMP_ALG:arm ?= "none"
# UBOOT_LOADADDRESS and UBOOT_ENTRYPOINT must be set by machine config
# UBOOT_ADDR_CONV should be set to "/bits/ 64" for 64-bit addresses
# UBOOT_RD_LOADADDRESS for ramdisk load address
UBOOT_LOADADDRESS ??= ""
UBOOT_ENTRYPOINT ??= ""
UBOOT_ADDR_CONV ??= ""
UBOOT_RD_LOADADDRESS ??= ""
UBOOT_RD_ENTRYPOINT ??= ""

# Image to embed (set by specific FIT recipe)
FITIMAGE_INITRAMFS_IMAGE ??= ""

# Which rootfs to embed; override to reuse another image's rootfs under a differently-named FIT
FIT_ROOTFS_IMAGE ??= "${FITIMAGE_INITRAMFS_IMAGE}"

# Whether to embed the rootfs as ramdisk in the FIT image (default: yes)
# Set to "0" for machines that boot from an EXT4 rootfs partition
FIT_EMBED_ROOTFS ??= "1"

# DT overlay directory in deploy dir (empty = no overlays)
# Overlays are added as separate FDT entries with individual configurations
FIT_OVERLAY_DIR ??= ""
# Config names for overlays (order must match sorted *.dtbo files in FIT_OVERLAY_DIR)
# Same pattern as KERNEL_DEVICETREE_CONFIGS for DTBs
FIT_OVERLAY_CONFIGS ??= ""

# Optional ordered whitelist of overlay basenames; empty means every overlay in FIT_OVERLAY_DIR
FIT_OVERLAY_NAMES ??= ""

# Set FIT_EMBED_ROOTFS=1 to also build a second bare FIT as fitImage-${FITIMAGE_INITRAMFS_IMAGE}-bare
FIT_ALSO_BUILD_BARE ??= "0"

# Kernel image type (Image for ARM64, zImage for ARM, etc.)
KERNEL_IMAGETYPE ?= "Image"

python __anonymous() {
    # Determine kernel image type based on architecture
    uarch = d.getVar("UBOOT_ARCH")
    if uarch == "arm64":
        kernel_type = "Image"
    elif uarch == "riscv":
        kernel_type = "Image"
    elif uarch == "mips":
        kernel_type = "vmlinux.bin"
    elif uarch == "x86":
        kernel_type = "bzImage"
    elif uarch == "microblaze":
        kernel_type = "linux.bin"
    else:
        kernel_type = "zImage"

    d.setVar('KERNEL_IMAGETYPE_DEPLOY', kernel_type)
}

do_compile[vardepsexclude] += "dtbcount confcount"

do_compile() {
    if [ -z "${FITIMAGE_INITRAMFS_IMAGE}" ]; then
        bbfatal "FITIMAGE_INITRAMFS_IMAGE not set"
    fi

    # Find kernel image
    KERNEL_IMAGE=""

    # Use deployed kernel binary (linux.bin for ARM, Image for ARM64, etc.)
    for img in \
        "${DEPLOY_DIR_IMAGE}/fitImage-linux.bin-${MACHINE}" \
        "${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE_DEPLOY}-${MACHINE}.bin" \
        "${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE_DEPLOY}"; do
        if [ -f "$img" ]; then
            KERNEL_IMAGE="$img"
            break
        fi
    done

    if [ -z "$KERNEL_IMAGE" ] || [ ! -f "$KERNEL_IMAGE" ]; then
        bbfatal "Kernel image not found. Tried: ${DEPLOY_DIR_IMAGE}/fitImage-Image-${MACHINE}, ${DEPLOY_DIR_IMAGE}/fitImage-linux.bin-${MACHINE}"
    fi

    # Find rootfs image in deploy directory (optional based on FIT_EMBED_ROOTFS)
    ROOTFS_IMAGE=""
    if [ "${FIT_EMBED_ROOTFS}" = "1" ]; then
        for fstype in squashfs rootfs.squashfs cpio.gz cpio.lz4 cpio.xz; do
            if [ -f "${DEPLOY_DIR_IMAGE}/${FIT_ROOTFS_IMAGE}-${MACHINE}.$fstype" ]; then
                ROOTFS_IMAGE="${DEPLOY_DIR_IMAGE}/${FIT_ROOTFS_IMAGE}-${MACHINE}.$fstype"
                break
            fi
        done

        if [ -z "$ROOTFS_IMAGE" ]; then
            bbfatal "Root filesystem image not found for ${FIT_ROOTFS_IMAGE}"
        fi
        bbnote "Using rootfs: $ROOTFS_IMAGE"
    else
        bbnote "FIT_EMBED_ROOTFS=0: no ramdisk in FIT image"
    fi

    bbnote "Using kernel: $KERNEL_IMAGE"

    # Export variables for Python to use
    # Gzip the kernel when requested so the embedded data matches compression = "gzip".
    if [ "${FIT_KERNEL_COMP_ALG}" = "gzip" ]; then
        gzip -9 -n -c "$KERNEL_IMAGE" > ${B}/$(basename "$KERNEL_IMAGE").gz
        KERNEL_IMAGE=${B}/$(basename "$KERNEL_IMAGE").gz
    fi

    export FITIMAGE_KERNEL_IMAGE="$KERNEL_IMAGE"
    export FITIMAGE_ROOTFS_IMAGE="$ROOTFS_IMAGE"
    export FITIMAGE_ALSO_BUILD_BARE="${FIT_ALSO_BUILD_BARE}"

    # Use a python script to generate the .its file(s) to avoid shell arithmetic issues
    python3 << 'PYEOF'
import sys
import os
import glob

# Configuration
fit_desc = "${FIT_DESC}"
uboot_arch = "${UBOOT_ARCH}"
kernel_comp = "${FIT_KERNEL_COMP_ALG}"
load_addr = "${UBOOT_LOADADDRESS}"
entry_addr = "${UBOOT_ENTRYPOINT}"
addr_conv = "${UBOOT_ADDR_CONV}"
rd_load_addr = "${UBOOT_RD_LOADADDRESS}"
rd_entry_addr = "${UBOOT_RD_ENTRYPOINT}"
dtb_load_addr = "${UBOOT_DTB_LOADADDRESS}"
hash_alg = "${FIT_HASH_ALG}"
kernel_image = os.environ['FITIMAGE_KERNEL_IMAGE']
rootfs_image = os.environ.get('FITIMAGE_ROOTFS_IMAGE', '')
fit_embed_rootfs = "${FIT_EMBED_ROOTFS}" == "1"
also_build_bare = os.environ.get('FITIMAGE_ALSO_BUILD_BARE', '0') == "1"
overlay_dir = "${FIT_OVERLAY_DIR}"
overlay_names = "${FIT_OVERLAY_NAMES}".split()
kernel_devicetree = "${KERNEL_DEVICETREE}".split()
devicetree_configs = "${KERNEL_DEVICETREE_CONFIGS}".split()
deploy_dir = "${DEPLOY_DIR_IMAGE}"
machine = "${MACHINE}"

def write_its(output_file, embed_rootfs):
  with open(output_file, 'w') as f:
    f.write('/dts-v1/;\n\n')
    f.write('/ {\n')
    f.write(f'    description = "{fit_desc}";\n')
    f.write('    #address-cells = <1>;\n\n')
    f.write('    images {\n')

    # Kernel
    f.write('        kernel-1 {\n')
    f.write('            description = "Linux kernel";\n')
    f.write(f'            data = /incbin/("{kernel_image}");\n')
    f.write('            type = "kernel";\n')
    f.write(f'            arch = "{uboot_arch}";\n')
    f.write('            os = "linux";\n')
    f.write(f'            compression = "{kernel_comp}";\n')
    if addr_conv:
        f.write(f'            load = {addr_conv} <{load_addr}>;\n')
        f.write(f'            entry = {addr_conv} <{entry_addr}>;\n')
    else:
        f.write(f'            load = <{load_addr}>;\n')
        f.write(f'            entry = <{entry_addr}>;\n')
    f.write('            hash-1 {\n')
    f.write(f'                algo = "{hash_alg}";\n')
    f.write('            };\n')
    f.write('        };\n\n')

    # Ramdisk (optional)
    if embed_rootfs and rootfs_image:
        f.write('        ramdisk-1 {\n')
        f.write('            description = "Root filesystem";\n')
        f.write(f'            data = /incbin/("{rootfs_image}");\n')
        f.write('            type = "ramdisk";\n')
        f.write(f'            arch = "{uboot_arch}";\n')
        f.write('            os = "linux";\n')
        f.write('            compression = "none";\n')
        if rd_load_addr:
            if addr_conv:
                f.write(f'            load = {addr_conv} <{rd_load_addr}>;\n')
            else:
                f.write(f'            load = <{rd_load_addr}>;\n')
        if rd_entry_addr:
            if addr_conv:
                f.write(f'            entry = {addr_conv} <{rd_entry_addr}>;\n')
            else:
                f.write(f'            entry = <{rd_entry_addr}>;\n')
        f.write('            hash-1 {\n')
        f.write(f'                algo = "{hash_alg}";\n')
        f.write('            };\n')
        f.write('        };\n\n')

    # DTBs
    for idx, dtb in enumerate(kernel_devicetree, 1):
        dtb_base = os.path.basename(dtb)
        dtb_path = os.path.join(deploy_dir, dtb_base)

        if not os.path.exists(dtb_path):
            dtb_name = dtb_base.replace('.dtb', f'-{machine}.dtb')
            dtb_path = os.path.join(deploy_dir, dtb_name)

        if os.path.exists(dtb_path):
            f.write(f'        fdt-{idx} {{\n')
            f.write('            description = "Flattened Device Tree blob";\n')
            f.write(f'            data = /incbin/("{dtb_path}");\n')
            f.write('            type = "flat_dt";\n')
            f.write(f'            arch = "{uboot_arch}";\n')
            f.write('            compression = "none";\n')
            if dtb_load_addr and not dtb_load_addr.startswith('${'):
                f.write(f'            load = <{dtb_load_addr}>;\n')
            f.write('            hash-1 {\n')
            f.write(f'                algo = "{hash_alg}";\n')
            f.write('            };\n')
            f.write('        };\n\n')
        else:
            print(f'WARNING: DTB not found: {dtb_path}', file=sys.stderr)

    # DT Overlays (optional)
    overlays = []
    if overlay_dir:
        overlay_path = os.path.join(deploy_dir, overlay_dir)
        if os.path.isdir(overlay_path):
            if overlay_names:
                for ov_name in overlay_names:
                    ov_path = os.path.join(overlay_path, ov_name + '.dtbo')
                    if os.path.exists(ov_path):
                        overlays.append(ov_path)
                    else:
                        print(f'WARNING: overlay not found: {ov_path}', file=sys.stderr)
            else:
                overlays = sorted(glob.glob(os.path.join(overlay_path, '*.dtbo')))

    overlay_base_addr = 0x61100000
    for ov_idx, ov_path in enumerate(overlays):
        ov_name = os.path.basename(ov_path).replace('.dtbo', '')
        ov_load = f'0x{overlay_base_addr + ov_idx * 0x100000:08x}'
        f.write(f'        fdt_{ov_name} {{\n')
        f.write(f'            description = "Device Tree overlay {ov_name}";\n')
        f.write(f'            data = /incbin/("{ov_path}");\n')
        f.write('            type = "flat_dt";\n')
        f.write(f'            arch = "{uboot_arch}";\n')
        f.write('            compression = "none";\n')
        f.write(f'            load = <{ov_load}>;\n')
        f.write('            hash-1 {\n')
        f.write(f'                algo = "{hash_alg}";\n')
        f.write('            };\n')
        f.write('        };\n\n')

    f.write('    };\n\n')
    f.write('    configurations {\n')

    ramdisk_ref = '            ramdisk = "ramdisk-1";\n' if embed_rootfs and rootfs_image else ''

    # Configurations - use EXACT names from KERNEL_DEVICETREE_CONFIGS
    if devicetree_configs:
        f.write(f'        default = "{devicetree_configs[0]}";\n')
        for idx, conf_name in enumerate(devicetree_configs, 1):
            f.write(f'        {conf_name} {{\n')
            f.write(f'            description = "Boot configuration {conf_name}";\n')
            f.write('            kernel = "kernel-1";\n')
            f.write(ramdisk_ref)
            f.write(f'            fdt = "fdt-{idx}";\n')
            f.write('            hash-1 {\n')
            f.write(f'                algo = "{hash_alg}";\n')
            f.write('            };\n')
            f.write('        };\n')
    else:
        f.write('        default = "conf-1";\n')
        f.write('        conf-1 {\n')
        f.write('            description = "Boot configuration";\n')
        f.write('            kernel = "kernel-1";\n')
        f.write(ramdisk_ref)
        f.write('            fdt = "fdt-1";\n')
        f.write('            hash-1 {\n')
        f.write(f'                algo = "{hash_alg}";\n')
        f.write('            };\n')
        f.write('        };\n')

    # Overlay configurations - use names from FIT_OVERLAY_CONFIGS if provided
    overlay_configs = "${FIT_OVERLAY_CONFIGS}".split()
    for ov_idx, ov_path in enumerate(overlays):
        ov_name = os.path.basename(ov_path).replace('.dtbo', '')
        if ov_idx < len(overlay_configs):
            conf_name = overlay_configs[ov_idx]
        else:
            conf_name = ov_name
        f.write(f'        {conf_name} {{\n')
        f.write(f'            description = "FDT overlay {ov_name}";\n')
        f.write(f'            fdt = "fdt_{ov_name}";\n')
        f.write('        };\n')

    f.write('    };\n')
    f.write('};\n')

write_its("${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}.its", fit_embed_rootfs)
print('Generated ${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}.its')

if fit_embed_rootfs and also_build_bare:
    write_its("${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}-bare.its", False)
    print('Generated ${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}-bare.its')
PYEOF

    # Generate FIT image(s); the bare .its only exists when FIT_ALSO_BUILD_BARE built a second variant
    bbnote "Generating FIT image from ${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}.its"

    # Ensure dtc is in PATH for mkimage
    export PATH="${STAGING_BINDIR_NATIVE}:$PATH"

    ${STAGING_BINDIR_NATIVE}/mkimage -f ${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}.its ${B}/fitImage-${FITIMAGE_INITRAMFS_IMAGE}

    if [ -e ${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}-bare.its ]; then
        bbnote "Generating bare FIT image from ${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}-bare.its"
        ${STAGING_BINDIR_NATIVE}/mkimage -f ${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}-bare.its ${B}/fitImage-${FITIMAGE_INITRAMFS_IMAGE}-bare
    fi
}

do_deploy() {
    install -d ${DEPLOYDIR}

    if [ -e ${B}/fitImage-${FITIMAGE_INITRAMFS_IMAGE} ]; then
        install -m 0644 ${B}/fitImage-${FITIMAGE_INITRAMFS_IMAGE} ${DEPLOYDIR}/fitImage-${FITIMAGE_INITRAMFS_IMAGE}-${MACHINE}.bin
        ln -sf fitImage-${FITIMAGE_INITRAMFS_IMAGE}-${MACHINE}.bin ${DEPLOYDIR}/fitImage-${FITIMAGE_INITRAMFS_IMAGE}
    else
        bbfatal "FIT image was not created"
    fi

    if [ -e ${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}.its ]; then
        install -m 0644 ${B}/fit-image-${FITIMAGE_INITRAMFS_IMAGE}.its ${DEPLOYDIR}/fitImage-its-${FITIMAGE_INITRAMFS_IMAGE}-${MACHINE}.its
        ln -sf fitImage-its-${FITIMAGE_INITRAMFS_IMAGE}-${MACHINE}.its ${DEPLOYDIR}/fitImage-its-${FITIMAGE_INITRAMFS_IMAGE}
    fi

    if [ -e ${B}/fitImage-${FITIMAGE_INITRAMFS_IMAGE}-bare ]; then
        install -m 0644 ${B}/fitImage-${FITIMAGE_INITRAMFS_IMAGE}-bare ${DEPLOYDIR}/fitImage-${FITIMAGE_INITRAMFS_IMAGE}-bare-${MACHINE}.bin
        ln -sf fitImage-${FITIMAGE_INITRAMFS_IMAGE}-bare-${MACHINE}.bin ${DEPLOYDIR}/fitImage-${FITIMAGE_INITRAMFS_IMAGE}-bare
    fi
}

# Task ordering depends on whether this is inherited by an image recipe or standalone
python __anonymous() {
    # Check if this is an image recipe
    if bb.data.inherits_class('image', d):
        # For image recipes, enable do_compile and run after rootfs is complete
        d.delVarFlag('do_compile', 'noexec')
        bb.build.addtask('do_compile', 'do_build', 'do_image_complete', d)
        bb.build.addtask('do_deploy', 'do_build', 'do_compile', d)

        # Add task-specific dependencies for native tools
        d.appendVarFlag('do_compile', 'depends', ' u-boot-tools-native:do_populate_sysroot dtc-native:do_populate_sysroot')
    else:
        # For standalone FIT recipes, use normal task ordering
        bb.build.addtask('do_compile', 'do_build', 'do_configure', d)
        bb.build.addtask('do_deploy', 'do_build', 'do_compile', d)
}
