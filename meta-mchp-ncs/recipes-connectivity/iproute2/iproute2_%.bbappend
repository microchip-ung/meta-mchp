# Overriding the list of tools to append the DCB and RDMA tools
# RDMA also needs needs a PACKAGECONFIG entry (missing?)

PACKAGECONFIG:append = "\
    rdma \
"

IPROUTE2_MAKE_SUBDIRS = "lib tc ip bridge misc genl dcb devlink tipc rdma"

