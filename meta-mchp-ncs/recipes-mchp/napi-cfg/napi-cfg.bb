SUMMARY = "Apply per NAPI and DSA conduit network settings at boot"
DESCRIPTION = "Machine specific /etc/napi-cfg.conf and a boot service that applies it with \
napi-cfg from qos-utils, turns GRO off on the DSA conduits and sets net.core.gro_normal_batch"
SECTION = "network"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "\
    file://napi-cfg.conf \
    file://napi-cfg.service \
    file://S39napi-cfg \
    file://napi-cfg-conduit \
    file://90-napi-cfg.conf \
    "

S = "${UNPACKDIR}"

PACKAGE_ARCH = "${MACHINE_ARCH}"

inherit systemd

SYSTEMD_SERVICE:${PN} = "napi-cfg.service"

RDEPENDS:${PN} = "qos-utils ethtool procps"

CONFFILES:${PN} = "${sysconfdir}/napi-cfg.conf"

do_install() {
    install -Dm 0644 ${S}/napi-cfg.conf ${D}${sysconfdir}/napi-cfg.conf
    install -Dm 0644 ${S}/90-napi-cfg.conf ${D}${sysconfdir}/sysctl.d/90-napi-cfg.conf
    install -Dm 0755 ${S}/napi-cfg-conduit ${D}${libexecdir}/napi-cfg-conduit
    if ${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'true', 'false', d)}; then
        install -Dm 0644 ${S}/napi-cfg.service ${D}${systemd_system_unitdir}/napi-cfg.service
    fi
    install -Dm 0755 ${S}/S39napi-cfg ${D}${sysconfdir}/init.d/S39napi-cfg
    install -d ${D}${sysconfdir}/rcS.d
    ln -rs ${D}${sysconfdir}/init.d/S39napi-cfg ${D}${sysconfdir}/rcS.d/S39napi-cfg
}

RMINITDIR = ""

FILES:${PN} += "${sysconfdir}/init.d/S39napi-cfg ${sysconfdir}/rcS.d/S39napi-cfg \
    ${sysconfdir}/sysctl.d/90-napi-cfg.conf ${libexecdir}/napi-cfg-conduit"
