# vantage_healthmon

Yocto layer (`meta-healthmon`) that adds a health monitoring daemon to a Poky image. The daemon logs CPU load and memory usage to the journal every second.

## Setup (Docker on macOS)

```bash
# 1. Run an Ubuntu 22.04 container with your workspace mounted
docker run -it --name yocto-dev --privileged \
    -v ~/work/vantage_robotics:/workspace ubuntu:22.04

# 2. Install Yocto build dependencies
apt update && apt install -y \
    gawk wget git diffstat unzip texinfo gcc \
    build-essential chrpath socat cpio python3 \
    python3-pip python3-pexpect xz-utils debianutils \
    iputils-ping python3-git python3-jinja2 \
    libegl1-mesa libsdl1.2-dev pylint xterm \
    zstd liblz4-tool file locales vim

# 3. Clone Poky (scarthgap branch)
cd /opt/yocto
git clone https://github.com/yoctoproject/poky.git
cd poky
git checkout scarthgap
```

## Build

```bash
# 4. Initialize the build environment
source /opt/yocto/poky/oe-init-build-env /opt/yocto/build

# 5. Add the healthmon layer
bitbake-layers add-layer /workspace/vantage_healthmon

# 6. Build the image
bitbake core-image-minimal
```

## Verify on target

```bash
# Check healthd is running
systemctl status healthd

# Watch the journal output
journalctl -u healthd -f
```

## Restarting the container

```bash
docker start -ai yocto-dev

#Build the target image as per our configuration and then deploy/test it. I am using qe
# install qemu
$> apt install -y qemu-system-aarch64
```

NOTE: Get md5 hash and replace the value in healthd_1.0.bb recipie file.
$> md5 -q /vantage_healthmon/recipes-healthmon/healthd/files/LICENSE

```bash
# Check the systemd logs that your service is running and spitting logs
journalctl -u healthd -f
```

```bash
# To run and test your image inside the container or use RPi hardware
$> apt install -y qemu-system-aarch64
$> runqemu qemuarm64 nographic slirp

# Verify your service is running
$> systemctl status healthd

# Watch the logs
journalctl -u healthd -f
```