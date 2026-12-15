#
# TFA: Trusted Firmware for ARM
# Get the FIP image from a release and patch the BL33 with the U-Boot image built here
#
SUMMARY = "tfa"
SECTION = "network"
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = ""

COMPATIBLE_MACHINE = "(lan969x|lan966x)"

# The FIP and PV are machine specific, so the output must not be shared per tune
PACKAGE_ARCH = "${MACHINE_ARCH}"

require recipes-mchp/tfa/mchp-atf.inc

# Release of the FIP downloaded below. Update the SRC_URI sha256sums when bumped.
RV = "${MCHP_ATF_VERSION}"
PV = "${@'b0-release' if d.getVar('MACHINE') == 'lan966x' else 'a0-release'}"

SRC_URI = "\
    https://github.com/microchip-ung/arm-trusted-firmware/releases/download/${RV}/${MACHINE}_${PV}.fip.gz;name=${MACHINE};downloadfilename=${MACHINE}_${PV}-${RV}.fip.gz \
    https://github.com/microchip-ung/arm-trusted-firmware/releases/download/${RV}/${MACHINE}_${PV}-fwu_fip.bin;name=${MACHINE}_fwubin;downloadfilename=${MACHINE}_${PV}-fwu_fip-${RV}.bin \
    https://github.com/microchip-ung/arm-trusted-firmware/releases/download/${RV}/fwu-${MACHINE}_${PV}.html;name=${MACHINE}_fwu;downloadfilename=fwu-${MACHINE}_${PV}-${RV}.html \
    https://github.com/microchip-ung/arm-trusted-firmware/releases/download/${RV}/SBOM.spdx.json;name=sbom;downloadfilename=${MACHINE}_tfa_spdx.json \
"
SRC_URI:append:lan969x = " \
    https://github.com/microchip-ung/arm-trusted-firmware/releases/download/${RV}/lan969x_pcie-release.fip.gz;name=lan969x_pcie;downloadfilename=lan969x_pcie-release-${RV}.fip.gz \
"

SRC_URI[sbom.sha256sum] = "6b2f712b3c719d1ea81defdf7db8a4e0f22ced23213c717adc0e021ac4bc18fa"
SRC_URI[lan966x.sha256sum] = "27d4e1449baaeffd93389230ee6789e0783d4c556dc853b6e14bd78bf782abb4"
SRC_URI[lan966x_fwubin.sha256sum] = "1d371b8f5abeadf13d533d969f624079ca30bc29e2a1dca49ea52451cf324362"
SRC_URI[lan966x_fwu.sha256sum] = "a514a372e5e921488ee6d3366f6bb11e79226313a831f052878a9c7ecffbf192"
SRC_URI[lan969x.sha256sum] = "d2e39ef222d2794546ab7d3a43be752a3fe2cfafa54e64f660c9b2b7f8e6725c"
SRC_URI[lan969x_fwubin.sha256sum] = "5ac23a146fcf27382128d139f10b64ed843fb3e8ab6feb84a260f90688a25547"
SRC_URI[lan969x_fwu.sha256sum] = "a87baa46e01ab39f289d6ba9796d60aceb52aedced3771ea8710e129f2a0cdca"
SRC_URI[lan969x_pcie.sha256sum] = "e22b1aefc30cd722ef5e25022686daba79ee469cdfef8aec6e141806a5e6b10c"

S = "${UNPACKDIR}"

DEPENDS += " fiptool-native u-boot-mchp"

inherit deploy

SRCFILE = "${UNPACKDIR}/${MACHINE}_${PV}-${RV}.fip"
DSTFILE = "${DEPLOYDIR}/fip.bin"
UBOOTFILE = "${DEPLOY_DIR_IMAGE}/u-boot.bin"
KEYFILE = "${STAGING_DATADIR_NATIVE}/keys/bl33_ecdsa.pem"

do_compile () {
    if test -e ${SRCFILE}; then
        bbnote "Found FIP image: ${SRCFILE}"
    else
        bbfatal "No FIP image found: ${SRCFILE}"
    fi
    if test -e ${UBOOTFILE}; then
        bbnote "Found U-Boot Image: ${UBOOTFILE}"
    else
        bbfatal "No U-Boot image found: ${UBOOTFILE}"
    fi
    if test -e ${KEYFILE}; then
        bbnote "Found ${KEYFILE}"
    else
        bbfatal "No Key File found: ${KEYFILE}"
    fi
    # Create a new certificate for the U-Boot Image
    cert_create -n --ntfw-nvctr 3 --key-alg ecdsa --hash-alg sha256 --nt-fw-key ${KEYFILE} --nt-fw-cert ${MACHINE}.crt --nt-fw ${UBOOTFILE}
    before=$(fiptool --verbose info ${SRCFILE} | grep BL33)
    # Update the U-Boot Image and its certificate
    fiptool update --nt-fw-cert ${MACHINE}.crt --nt-fw ${UBOOTFILE} ${SRCFILE}
    after=$(fiptool --verbose info ${SRCFILE} | grep BL33)
    bbnote "BL33 before: ${before}"
    bbnote "BL33 after: ${after}"
    gzip -k ${SRCFILE}
    # Compress PCIe FIP if present (lan969x only, already decompressed by fetcher)
    if test -e ${UNPACKDIR}/lan969x_pcie-release-${RV}.fip; then
        gzip -k ${UNPACKDIR}/lan969x_pcie-release-${RV}.fip
    fi
}

do_deploy () {
    if test -e ${SRCFILE}; then
        cd ${S}
        bbnote "Deploying FIP image"
        install -Dm 0644 ${MACHINE}_${PV}-${RV}.fip ${DEPLOYDIR}/fip.bin
        install -Dm 0644 ${MACHINE}_${PV}-${RV}.fip.gz ${DEPLOYDIR}/fip.bin.gz
        bbnote "Deploying FWU binary"
        install -Dm 0644 ${MACHINE}_${PV}-fwu_fip-${RV}.bin ${DEPLOYDIR}/fwu_fip.bin
        bbnote "Deploying FWU page"
        install -Dm 0644 fwu-${MACHINE}_${PV}-${RV}.html ${DEPLOYDIR}/fwu.html
        if test -e ${UNPACKDIR}/lan969x_pcie-release-${RV}.fip; then
            bbnote "Deploying PCIe FIP image"
            install -Dm 0644 ${UNPACKDIR}/lan969x_pcie-release-${RV}.fip ${DEPLOYDIR}/pcie_fip.bin
            install -Dm 0644 ${UNPACKDIR}/lan969x_pcie-release-${RV}.fip.gz ${DEPLOYDIR}/pcie_fip.bin.gz
        fi
        bbnote "Deploying TFA SBOM"
        install -Dm 0644 ${MACHINE}_tfa_spdx.json ${DEPLOYDIR}
    else
        bbwarn "Missing FIP image: ${SRCFILE}"
    fi
}

addtask deploy before do_install after do_compile
