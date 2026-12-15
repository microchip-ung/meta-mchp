FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append = " file://mchp_fragment.cfg"
# vsc7514 builds only mchp-standalone-mini-image
SRC_URI:append:vsc7514 = " file://mchp_mini_fragment.cfg"

SRC_URI:append = " file://0001-readlink-implement-the-e-option.patch"

# mchp_fragment.cfg disables CONFIG_SYSLOGD so there will be no busybox-syslog.service installed
SYSTEMD_SERVICE:${PN}-syslog = ""

