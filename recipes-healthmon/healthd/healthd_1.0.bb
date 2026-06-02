SUMMARY = "Health Monitor Daemon"
DESCRIPTION = "Lightweight system health monitoring daemon that reports \
CPU load and memory statistics to the journal every second."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=4ba70a1f59722956ac95f7b09db76d65"

SRC_URI = "git://github.com/mhtahir/health_repo.git;branch=main;protocol=https \
           file://healthd.service \
          "
SRCREV = "${AUTOREV}"
PV = "1.0+git"

S = "${WORKDIR}/git"

inherit systemd useradd

USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "-r healthd"
USERADD_PARAM:${PN} = "-r -g healthd -d / -s /sbin/nologin -c 'healthd daemon' healthd"

SYSTEMD_SERVICE:${PN} = "healthd.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_compile() {
    oe_runmake CXX="${CXX}" CXXFLAGS="${CXXFLAGS}" LDFLAGS="${LDFLAGS}"
}

do_install() {
    install -d "${D}${sbindir}"
    install -d "${D}${systemd_system_unitdir}"

    install -m 0755 "${S}/healthd"        "${D}${sbindir}/healthd"
    install -m 0644 "${WORKDIR}/healthd.service" "${D}${systemd_system_unitdir}/healthd.service"

    install -d "${D}${libdir}/healthd"
    cat > "${D}${libdir}/healthd/test.sh" <<'SMOKE'
#!/bin/sh
set -e
BINARY="/usr/sbin/healthd"
if [ ! -f "$BINARY" ]; then
    echo "FAIL: $BINARY not found"
    exit 1
fi
if [ ! -x "$BINARY" ]; then
    echo "FAIL: $BINARY is not executable"
    exit 1
fi
echo "PASS: $BINARY exists and is executable"
exit 0
SMOKE
    chmod 0755 "${D}${libdir}/healthd/test.sh"
}

FILES:${PN} = "${sbindir}/healthd \
               ${systemd_system_unitdir}/healthd.service \
               ${libdir}/healthd/test.sh \
              "
