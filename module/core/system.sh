tune_system() {
  for queue in /sys/block/sd*/queue /sys/block/mmcblk0/queue; do
    put "$queue/read_ahead_kb" "$READ_AHEAD"
  done
  put /proc/sys/vm/swappiness "$SWAPPINESS"
  put /proc/sys/vm/vfs_cache_pressure "$VFS_PRESSURE"
  put /proc/sys/vm/page-cluster 0
}

tune_uclamp() {
  put /dev/cpuctl/top-app/cpu.uclamp.min "$UCLAMP"
}

put_setting() {
  if [ "$2" = null ]; then settings delete system "$1" >/dev/null
  else settings put system "$1" "$2"; fi
}

set_hz() {
  hz=$(dumpsys display | grep -oE 'fps=[0-9]+' | cut -d= -f2 | sort -n | tail -n 1)
  [ -n "$hz" ] || return 0
  [ -f "$DATA/hz" ] || echo "$(settings get system min_refresh_rate) $(settings get system peak_refresh_rate)" > "$DATA/hz"
  put_setting peak_refresh_rate "$hz.0"
  put_setting min_refresh_rate "$hz.0"
}

restore_hz() {
  [ -f "$DATA/hz" ] || return 0
  read -r min peak < "$DATA/hz"
  put_setting min_refresh_rate "$min"
  put_setting peak_refresh_rate "$peak"
  rm "$DATA/hz"
}
