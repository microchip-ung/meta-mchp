SUMMARY = "MCHP Standalone Image"
DESCRIPTION = "An image for Ethernet Switches"
LICENSE = "MIT"
PR = "r1"

inherit image fitimage-assembly

# Set the image name for FIT generation
FITIMAGE_INITRAMFS_IMAGE = "mchp-standalone-image"

COMPATIBLE_MACHINE = "(sparx5|lan969x|lan966x|rpi4cm)"

IMAGE_INSTALL += "\
    base-files \
    base-passwd \
    ${VIRTUAL-RUNTIME_base-utils} \
    netbase \
    ${VIRTUAL-RUNTIME_login_manager} \
    ${VIRTUAL-RUNTIME_init_manager} \
    ${VIRTUAL-RUNTIME_dev_manager} \
    bridge-utils \
    dosfstools \
    openssh \
    openssh-keygen \
    openssh-scp \
    openssh-sftp \
    e2fsprogs \
    e2fsprogs-mke2fs \
    e2fsprogs-resize2fs \
    e2fsprogs-tune2fs \
    e2tools \
    ebtables \
    ethtool \
    iperf3 \
    iproute2 \
    iproute2-bridge \
    iproute2-devlink \
    iproute2-tc \
    iptables \
    iputils \
    libev \
    libgpiod-tools \
    libnl \
    libsocketcan \
    mtd-utils \
    mtd-utils-ubifs \
    openlldp \
    phytool \
    procps \
    setserial  \
    system-files \
    tcpdump \
    util-linux \
    watchdog-keepalive \
"

# Provides /etc/init.d/functions, sourced by the sysvinit scripts that
# openssh-sshd and watchdog ship. This busybox-init image (INIT_MANAGER =
# "mdev-busybox") does not pull in the full initscripts package, so add the
# functions library explicitly.
IMAGE_INSTALL += "initscripts-functions"

MACHINE_FEATURES += "serial"

IMAGE_INSTALL += "\
    linux-ptp \
    mrp \
    mstpd-mstpd \
    multicast-tools \
    qos-utils \
    vcap \
    xz-embedded \
    "

IMAGE_INSTALL:append:lan969x = "\
    otp \
    "

IMAGE_INSTALL:append:lan966x = "\
    napi-cfg \
    otp \
    "

# dts-overlays
EXTRA_IMAGEDEPENDS:append:lan966x = " dts-overlays"
EXTRA_IMAGEDEPENDS:append:lan969x = " dts-overlays"
