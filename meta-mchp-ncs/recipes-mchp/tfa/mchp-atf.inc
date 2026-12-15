# Shared Microchip ARM Trusted Firmware release.
# tfa.bb downloads the FIP for this release; fiptool-native checks out the same
# release so the BL33 signing key (keys/bl33_ecdsa.pem) always matches the key
# certificate in the FIP. Bump both values together (SRCREV is the tag commit).
MCHP_ATF_VERSION = "v2.8.17-mchp4"
MCHP_ATF_SRCREV = "dd04e20143b14286237df064338a28637cc4c449"
