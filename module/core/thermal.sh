stop_thermal() {
  getprop | sed -n 's/^\[init\.svc\.\(.*thermal.*\)\]: \[running\]$/\1/p' | grep -Ev 'hal|hardware' | while read -r name; do
    stop "$name" && echo "$name" >> "$DATA/stopped"
  done
  put /sys/class/kgsl/kgsl-3d0/throttling 0
}

start_thermal() {
  [ -f "$DATA/stopped" ] || return 0
  while read -r name; do start "$name"; done < "$DATA/stopped"
  rm "$DATA/stopped"
}
