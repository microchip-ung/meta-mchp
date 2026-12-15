# UBOOT_CONFIG type deployed as <machine>.u-boot.config, every other type as <machine>.u-boot.<type>.config
UBOOT_CONFIG_DEFAULT_TYPE ??= ""

# Deploy the u-boot .config as <machine>.u-boot.config, or per UBOOT_CONFIG type
do_deploy:append() {
    if [ -n "${UBOOT_CONFIG}" ]; then
        unset i j
        for config in ${UBOOT_MACHINE}; do
            i=$(expr $i + 1)
            for type in ${UBOOT_CONFIG}; do
                j=$(expr $j + 1)
                if [ $j -eq $i ]; then
                    if [ "$type" = "${UBOOT_CONFIG_DEFAULT_TYPE}" ]; then
                        install -m 0644 ${B}/${config}-${type}/.config ${DEPLOYDIR}/${MACHINE}.u-boot.config
                    else
                        install -m 0644 ${B}/${config}-${type}/.config ${DEPLOYDIR}/${MACHINE}.u-boot.${type}.config
                    fi
                fi
            done
            unset j
        done
        unset i
    else
        install -m 0644 ${B}/.config ${DEPLOYDIR}/${MACHINE}.u-boot.config
    fi
}
