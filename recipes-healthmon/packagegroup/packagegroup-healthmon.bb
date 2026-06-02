SUMMARY = "Health monitoring package group"
LICENSE = "MIT"

inherit packagegroup

RDEPENDS:${PN} = "healthd sysstat"
