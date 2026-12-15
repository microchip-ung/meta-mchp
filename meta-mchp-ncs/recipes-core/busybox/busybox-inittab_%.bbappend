FILESEXTRAPATHS:prepend := "${THISDIR}/busybox-inittab:"

# For lan966x, use a machine-specific inittab with empty tty fields so
# busybox init doesn't try to open the device. ttyrun handles device
# detection. lan9662 uses ttyS0, lan9668 uses ttyGS0.
# Clear SERIAL_CONSOLES for this recipe so it doesn't append entries
# on top of the ones already in the machine-specific inittab file.
SERIAL_CONSOLES:lan966x = ""
