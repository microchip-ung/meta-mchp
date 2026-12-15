SUMMARY = "MCHP Minimal Standalone Image"
DESCRIPTION = "A minimal image for Ethernet Switches using BusyBox"
LICENSE = "MIT"
PR = "r1"

inherit image fitimage-assembly

# Set the image name for FIT generation
FITIMAGE_INITRAMFS_IMAGE = "mchp-standalone-mini-image"

IMAGE_INSTALL = "\
    base-files \
    base-passwd \
    shadow \
    busybox \
    netbase \
    ${VIRTUAL-RUNTIME_init_manager} \
    ${VIRTUAL-RUNTIME_dev_manager} \
    devmem2 \
    dtc \
    dtc-misc \
    e2fsprogs \
    e2fsprogs-mke2fs \
    e2fsprogs-tune2fs \
    e2tools \
    ebtables \
    ethtool \
    evtest \
    iputils \
    libev \
    libnl \
    linuxptp \
    lrzsz \
    memtester \
    mtd-utils \
    mtd-utils-ubifs \
    openlldp \
    phytool \
    procps \
    setserial \
    sysstat \
    system-files \
    tcpdump \
    util-linux \
"

MACHINE_FEATURES += "serial"

IMAGE_INSTALL += "\
    linux-ptp \
    multicast-tools \
    xz-embedded \
    "
