NET=$DATA/net
TCP=/proc/sys/net/ipv4
BUFFER=16777216

scoped() (
  STOCK=$DATA/netstock
  LOCK=0
  [ -d "$STOCK" ] || mkdir -p "$STOCK"
  "$@"
)

grow() {
  read -r low mid top < "$1" || return 0
  [ "$top" -ge $BUFFER ] || put "$1" "$low $mid $BUFFER"
}

grow_buffers() {
  grow $TCP/tcp_rmem
  grow $TCP/tcp_wmem
}

tune_tcp() {
  set_governor $TCP/tcp_available_congestion_control $TCP/tcp_congestion_control bbr
  put $TCP/tcp_slow_start_after_idle 0
  put $TCP/tcp_fastopen 3
  put $TCP/tcp_mtu_probing 1
  grow_buffers
}

wifi_latency() {
  cmd wifi force-low-latency-mode "$1" >/dev/null 2>&1
}

net_on() {
  scoped tune_tcp
  wifi_latency enabled
  touch "$NET"
}

net_off() {
  scoped restore
  wifi_latency disabled
  rm -f "$NET"
}

net_toggle() {
  if [ -f "$NET" ]; then
    net_off
    echo "Tăng mạng: đã tắt"
  else
    net_on
    echo "Tăng mạng: đã bật"
  fi
}

net_state() {
  if [ -f "$NET" ]; then echo on; else echo off; fi
}

net_resume() {
  [ ! -f "$NET" ] || net_on
}

net_watch() {
  [ ! -f "$NET" ] || scoped grow_buffers
}
