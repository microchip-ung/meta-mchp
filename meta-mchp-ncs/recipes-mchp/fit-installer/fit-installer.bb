#
# fit-installer: Installs a FIT image to a rootfs
#
SUMMARY = "fit-installer"
DESCRIPTION = "Installs a FIT image to a rootfs"
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = ""

FILES:${PN} += "\
    /Image.itb \
"

do_install () {
    BAREFITFILE=${DEPLOY_DIR_IMAGE}/Image.itb
    if test -e ${BAREFITFILE}; then
        bbnote "Install FIT Image to RootFS: ${BAREFITFILE} ${D}/Image.itb"
        install -m 755 ${BAREFITFILE} ${D}/Image.itb
    else
        bbfatal "Could not find: ${BAREFITFILE}"
    fi
}

# Ensure that the Image.itb has been deployed
do_install[depends] += "mchp-fitimage:do_deploy"
