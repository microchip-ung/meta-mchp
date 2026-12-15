SUMMARY = "MCHP Standalone GPT Image"
DESCRIPTION = "A GPT image for Ethernet Switches"
LICENSE = "MIT"
PR = "r1"

inherit image

COMPATIBLE_MACHINE = "(sparx5|lan969x|lan966x|rpi4cm)"

# Require the base mchp-standalone-image
require mchp-standalone-image.bb
do_image[depends] += "mchp-standalone-image:do_image"

# Skip license deploy for variant image - uses same licenses as base
do_populate_lic_deploy[noexec] = "1"

# Include common GPT image logic
require mchp-standalone-gpt-common.inc
