# Create the sshd_config.d directory required by the Include directive in sshd_config
do_install:append() {
    install -d ${D}${sysconfdir}/ssh/sshd_config.d

    # Read-only rootfs: generate and use host keys in writable /var/run/ssh.
    install -d ${D}${sysconfdir}/default
    echo 'SYSCONFDIR=/var/run/ssh' > ${D}${sysconfdir}/default/ssh
    echo "SSHD_OPTS='-f /etc/ssh/sshd_config_readonly'" >> ${D}${sysconfdir}/default/ssh
}

FILES:${PN}-sshd += "${sysconfdir}/default/ssh"
