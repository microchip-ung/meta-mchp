#
# xz-embedded
#
SUMMARY = "xz-embedded"
SECTION = "files"
LICENSE = "0BSD"
LIC_FILES_CHKSUM = "file://COPYING;md5=6b6035ee33bdca298fbbe04ecfe301df"

FILESEXTRAPATHS:prepend := "${THISDIR}:"

SRC_URI = "http://tukaani.org/xz/xz-embedded-${PV}.tar.gz \
           file://0001-add-cmake.patch \
          "
SRC_URI[sha256sum] = "19577e9f68a2d4e08bb5564e3946e35c6323276cb6749c101c86e26505e3bf0e"

inherit cmake

FILES:${PN} += "/usr/lib/libxz-embedded.so*"
