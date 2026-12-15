# Configure the root shell
# vim: set ts=4 sw=4 sts=4 tw=80 et cc=80 ft=sh :
#
export TERM=linux
export TZ=CET-1

alias h='history'
alias ll='ls -la'
alias pse='ps -e'
alias level='cat /proc/sys/kernel/printk'
alias quiet='echo 4 > /proc/sys/kernel/printk'
alias noisy='echo 9 > /proc/sys/kernel/printk'
