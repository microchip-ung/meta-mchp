SUMMARY = "MCHP SAMA7D65 Standalone Image"
DESCRIPTION = "Full-featured image for SAMA7D65 Curiosity with LAN9645x networking stack"
LICENSE = "MIT"

inherit image fitimage-assembly

FITIMAGE_INITRAMFS_IMAGE = "mchp-sama7d65-image"

COMPATIBLE_MACHINE = "(sama7d65)"

# Leave out orphan_file so an older host resize2fs can grow the rootfs safely and metadata_csum to allow U-Boot to use
# its ext4write command
EXTRA_IMAGECMD:ext4 = "-i 4096 -O ^orphan_file,^metadata_csum"

# Base system uses init/dev-manager via VIRTUAL-RUNTIME_* so a dev image can select busybox instead
IMAGE_INSTALL += "\
    base-files \
    base-passwd \
    kernel-modules \
    ncs-serial-console \
    netbase \
    shadow \
    ${VIRTUAL-RUNTIME_init_manager} \
    ${VIRTUAL-RUNTIME_dev_manager} \
    "

# MSCC/NCS networking stack
IMAGE_INSTALL += "\
    linux-ptp \
    mrp \
    mstpd-mstpd \
    multicast-tools \
    napi-cfg \
    qos-utils \
    symreg \
    vcap \
    xz-embedded \
    "

# Networking
IMAGE_INSTALL += "\
    bridge-utils \
    can-utils \
    ebtables \
    ethtool \
    ifupdown \
    iperf3 \
    iproute2 \
    iproute2-bridge \
    iproute2-devlink \
    iproute2-tc \
    iptables \
    iputils \
    iw \
    lrzsz \
    net-tools \
    nftables \
    ntp \
    openssh \
    openssh-keygen \
    openssh-scp \
    openssh-sftp \
    openlldp \
    phytool \
    radvd \
    rsync \
    tcpdump \
    traceroute \
    wget \
    wpa-supplicant \
    "

# Bluetooth
IMAGE_INSTALL += "\
    bluez5 \
    "

# Security
IMAGE_INSTALL += "\
    ca-certificates \
    gnutls \
    openssl \
    "

# Development and debug
IMAGE_INSTALL += "\
    gdb \
    ldd \
    strace \
    sysstat \
    elfutils \
    dtc \
    dtc-misc \
    pciutils \
    psmisc \
    trace-cmd \
    "

# Benchmarking
IMAGE_INSTALL += "\
    bonnie++ \
    dhrystone \
    fio \
    iozone3 \
    lmbench \
    stress-ng \
    whetstone \
    "

# Hardware tools
IMAGE_INSTALL += "\
    dosfstools \
    e2tools \
    e2fsprogs \
    e2fsprogs-mke2fs \
    e2fsprogs-tune2fs \
    i2c-tools \
    libgpiod-tools \
    mmc-utils \
    mtd-utils \
    rng-tools \
    setserial \
    usbutils \
    util-linux \
    "

# Shell and text utilities
IMAGE_INSTALL += "\
    bash \
    bash-completion \
    coreutils \
    findutils \
    gawk \
    grep \
    sed \
    file \
    htop \
    less \
    lsof \
    nano \
    procps \
    tar \
    tree \
    vim \
    which \
    "

# Multimedia
IMAGE_INSTALL += "\
    mpg123 \
    "

# Misc
IMAGE_INSTALL += "\
    libcurl \
    "

# Device tree overlays
EXTRA_IMAGEDEPENDS += "dts-overlays"

# vim: set ts=4 sw=4 sts=4 tw=120 cc=120 et ft=bitbake :
