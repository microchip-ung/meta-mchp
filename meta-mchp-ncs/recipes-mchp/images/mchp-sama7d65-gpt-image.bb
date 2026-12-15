SUMMARY = "MCHP SAMA7D65 SD Card Image"
DESCRIPTION = "SD card bootable image for SAMA7D65 Curiosity board"
LICENSE = "MIT"

inherit image

COMPATIBLE_MACHINE = "(sama7d65)"

require mchp-sama7d65-image.bb
do_image[depends] += "mchp-sama7d65-image:do_image"

# The SD card do_deploy copies the FIT deployed by the base image recipe
do_deploy[depends] += "mchp-sama7d65-image:do_deploy"

# Skip redundant license deployment for the SD card variant
do_populate_lic_deploy[noexec] = "1"

require mchp-sama7d65-sdcard-common.inc

# vim: set ts=4 sw=4 sts=4 tw=120 cc=120 et ft=bitbake :
