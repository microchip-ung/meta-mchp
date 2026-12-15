# Microchip NCS SoC Layer

## Description

OpenEmbedded/Yocto Project BSP layer for Microchip Networking and Connectivity
Solutions (NCS) Ethernet Switch evaluation boards. Compatible with the **Wrynose**
release (Yocto Project 6.0).

## Supported Machines

| Machine     | SoC / Architecture              | Serial Console | Notes                              |
|-------------|---------------------------------|----------------|------------------------------------|
| `lan969x`   | LAN969x - ARMv8a Cortex-A53    | ttyAT0@115200  | Default machine                    |
| `lan966x`   | LAN966x - ARMv7a Cortex-A8     | ttyAT0@115200  |                                    |
| `sparx5`    | Sparx5 - ARMv8a Cortex-A53     | ttyS0@115200   | Supports NOR, NAND, and eMMC       |
| `rpi4cm`    | Raspberry Pi 4 CM - ARMv8a     | ttyS0@115200   | With LAN966x/LAN969x daughter      |
| `vsc7514`   | VSC7514 (Ocelot) - MIPS32r2    | ttyS0@115200   | Mini image only                    |
| `sama7d65`  | SAMA7D65 Curiosity - ARMv7a    | ttyS0@115200   | SD card boot; LAN9645x networking  |

## Image Targets

| Target                          | Description                                                     | Machines                              |
|---------------------------------|-----------------------------------------------------------------|---------------------------------------|
| `mchp-standalone-image`         | Full-featured: iproute2, bridge-utils, ethtool, tcpdump, etc.   | lan969x, lan966x, sparx5, rpi4cm     |
| `mchp-standalone-gpt-image`     | GPT-partitioned variant of standalone image                     | lan969x, lan966x, sparx5, rpi4cm     |
| `mchp-standalone-ubi-image`     | UBI/NAND variant of standalone image                            | sparx5                                |
| `mchp-standalone-mini-image`    | Minimal BusyBox-based image                                     | vsc7514                               |
| `mchp-sama7d65-image`           | Full-featured SAMA7D65 image with LAN9645x networking stack     | sama7d65                              |
| `mchp-sama7d65-gpt-image`       | SD card bootable image for the SAMA7D65 Curiosity board         | sama7d65                              |

## Building

From the top of the BSP source folder (the directory containing `openembedded-core`,
`meta-mchp`, etc.), use the `dr` Docker wrapper tool:

```
dr "source openembedded-core/oe-init-build-env && MACHINE=lan969x bitbake mchp-standalone-gpt-image"
```

Build for a different machine:

```
dr "source openembedded-core/oe-init-build-env && MACHINE=sparx5 bitbake mchp-standalone-ubi-image"
```

Build an individual recipe:

```
dr "source openembedded-core/oe-init-build-env && MACHINE=lan969x bitbake linux-mchp"
```

Clean and rebuild a recipe:

```
dr "source openembedded-core/oe-init-build-env && bitbake linux-mchp -c cleansstate && bitbake linux-mchp"
```

## Build Artifacts

After a successful build, artifacts are in `build/tmp-mchp-glibc/deploy/images/<machine>/`:

| Artifact        | Filename Pattern                                      | Availability                 |
|-----------------|-------------------------------------------------------|------------------------------|
| Kernel Image    | `Image` / `zImage` / `vmlinux.bin` (by arch)          | All                          |
| Image FIT       | `fitImage-<image>-<machine>.bin` (kernel+DTBs+rootfs) | All                          |
| Bare FIT Image  | `Image.itb` (from `mchp-fitimage`)                    | All except vsc7514, sama7d65 |
| FIP             | `fip.bin`                                             | lan969x, lan966x             |
| SquashFS        | `mchp-standalone-<base>-<machine>.rootfs.squashfs`    | All                          |
| Ext4 Disk Image | `mchp-standalone-<variant>-<machine>.rootfs.ext4`     | All except vsc7514           |
| GPT Disk Image  | `mchp-standalone-<variant>-<machine>.rootfs.gpt`      | All except vsc7514           |
| UBI Image       | `mchp-standalone-ubi-image-<machine>.rootfs.ubifs`    | sparx5                       |
| U-Boot          | `u-boot-<machine>.bin`                                | All                          |
| U-Boot Env      | `u-boot-mchp-initial-env-<machine>`                   | All                          |
| DT Overlays     | `overlays/*.dtbo`                                     | lan969x, lan966x             |

Each image recipe generates its own FIT image containing kernel + DTBs + rootfs.

## Distribution

The `mchp-ncs-linux` distribution is configured for minimal embedded networking:

- **Init system**: BusyBox mdev (not systemd)
- **Device management**: Static `/dev` (no udev)
- **Package format**: IPK
- **Features**: acl, ext2, ipv4, ipv6, attr, pci, vfat, ldconfig
- **Not included**: X11, Wayland, Bluetooth, WiFi

## Key Recipes

### Kernel

Two recipes, both tracking Microchip-maintained kernel trees and using
`alldefconfig` on top of a machine-specific defconfig. The recipe builds a
plain kernel image; `fitimage-assembly.bbclass` assembles the FIT (kernel plus
multiple DTBs, optional embedded rootfs, sha256 node hashes). `mchp-fitimage.bb`
uses it to build the bare `Image.itb`.

| Recipe                            | Machines                                  | Source                            |
|-----------------------------------|-------------------------------------------|-----------------------------------|
| `linux-mchp_6.%.bb`               | lan966x, lan969x, sparx5, rpi4cm, vsc7514 | Bitbucket `unge/sw-webstax-linux` |
| `linux-mchp-sama7d65_6.%.bb`      | sama7d65                                  | Bitbucket `unge/sw-webstax-linux` |

Shared configuration for the main recipe lives in
`recipes-kernel/linux/linux-mchp.inc`.

### Bootloader: u-boot-mchp

Four versions for different platforms:

| Recipe                    | Platforms                  |
|---------------------------|----------------------------|
| `u-boot-mchp_2025.04.bb` | sama7d65                   |
| `u-boot-mchp_2024.04.bb` | lan969x, lan966x, sparx5   |
| `u-boot-mchp_2021.04.bb` | rpi4cm                     |
| `u-boot-mchp_2019.10.bb` | vsc7514                    |

### Trusted Firmware: fiptool-native

Downloads pre-built TFA FIP from GitHub and builds `fiptool` for creating
Firmware Image Packages. Required by lan969x and lan966x.

### Switch Management Tools

| Recipe           | Description                                                | Machines                                   |
|------------------|------------------------------------------------------------|--------------------------------------------|
| `symreg`         | Register viewer/modifier via UIO (GitHub `microchip-ung/symreg-tool`). The installed `symreg` binary is a small dispatcher that picks the right per-SoC `symreg_<soc>` build at runtime. | sparx5, lan966x, lan969x, rpi4cm, sama7d65 |
| `vcap`           | VLAN Capability management (GitHub `microchip-ung/vcap-tool`, requires libnl). | All                                        |
| `qos-utils`      | Quality of Service configuration (requires libnl).         | All                                        |
| `mrp`            | Media Redundancy Protocol                                  | All                                        |
| `cfm`            | Connectivity Fault Management                              | All                                        |
| `otp`            | OTP memory read/write                                      | lan969x, lan966x                           |
| `pmac`           | PMAC table configuration                                   | lan966x                                    |
| `dts-overlays`   | Device tree overlays                                       | lan969x, lan966x, sama7d65                 |

### Networking and Test Tools

| Recipe             | Description                              |
|--------------------|------------------------------------------|
| `linux-ptp`        | PTP4L with one-step sync                 |
| `multicast-tools`  | Multicast sender/receiver                |
| `easyframes`       | Frame testing utility                    |
| `easyrun`          | Packet injection/testing                 |
| `ef-loop`          | Frame looping utility                    |
| `gpio-ctrl`        | GPIO line control                        |
| `fit-installer`    | Installs bare FIT image to rootfs        |

## Bridge Networking

By default, each Ethernet interface runs independently with its own IP address
via DHCP. To bridge all `eth*` interfaces into a single `br0` interface (useful
for switch evaluation boards where you want one management IP), enable the
bridge PACKAGECONFIG for `system-files` in your `local.conf`:

```
PACKAGECONFIG:append:pn-system-files:<machine> = " bridge"
```

Replace `<machine>` with the target machine name (e.g. `lan969x`, `lan966x`,
`sparx5`), or omit the machine override to enable it for all machines.

## Layer Structure

```
meta-mchp-ncs/
├── conf/
│   ├── machine/            Machine configurations (lan969x, sparx5, ...)
│   ├── distro/             mchp-ncs-linux distribution config
│   ├── layer.conf          Layer metadata (priority 10, wrynose)
│   └── templates/default/  Build configuration templates
├── classes/
│   ├── fitimage-assembly.bbclass     FIT assembly (Image.itb, image FITs)
│   └── shallow-tarball-check.bbclass SRCREV validation for shallow clones
├── recipes-bsp/            U-Boot and fiptool recipes
├── recipes-kernel/         linux-mchp kernel recipe
├── recipes-mchp/
│   ├── images/             Image recipes
│   ├── vcap/               VLAN Capability management
│   ├── symreg/             Register access tool
│   └── ...                 Network tools, switch utilities
└── recipes-*/              Core system customizations
```

## Layer Dependencies

This layer depends on:

- **openembedded-core/meta** - `git://git.openembedded.org/openembedded-core`
- **meta-openembedded** - `git://git.yoctoproject.org/meta-openembedded`
  - layers: meta-oe, meta-python, meta-networking, meta-filesystems

## Documentation

- [NCS BSP User Guide](https://microchip-ung.github.io/bsp-doc/bsp) - Board
  details, boot instructions, development guides
- [conf-notes.txt](conf/templates/default/conf-notes.txt) - Full machine/target
  matrix and artifact reference
