available() {
  awk '/MemAvailable/ { print int($2 / 1024) }' /proc/meminfo
}

free_ram() {
  before=$(available)
  spare=
  if [ -f "$KEEPGAMES" ]; then
    spare=$(games_list)
    clean_background
  else
    am kill-all
  fi
  for app in $(others $spare); do am send-trim-memory "$app" RUNNING_CRITICAL; done >/dev/null 2>&1
  sync
  echo 3 > /proc/sys/vm/drop_caches
  echo 1 > /proc/sys/vm/compact_memory
  freed=$(($(available) - before))
  echo "Đã giải phóng $((freed > 0 ? freed : 0)) MB"
}
