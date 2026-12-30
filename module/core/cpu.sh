CPUFREQ=/sys/devices/system/cpu/cpufreq

tune_cpu() {
  for policy in "$CPUFREQ"/policy*; do
    top=$(cat "$policy/cpuinfo_max_freq")
    set_governor "$policy/scaling_available_governors" "$policy/scaling_governor" "$CPU_GOVERNOR"
    put "$policy/scaling_max_freq" "$(percent "$top" "$CPU_MAX")"
    [ "$CPU_MIN" -gt 0 ] && put "$policy/scaling_min_freq" "$(percent "$top" "$CPU_MIN")"
  done
}

cpu_info() {
  out=
  for p in "$CPUFREQ"/policy*; do
    out="$out${p##*/}: đang $(($(cat "$p/scaling_cur_freq") / 1000)), trần $(($(cat "$p/scaling_max_freq") / 1000)) / $(($(cat "$p/cpuinfo_max_freq") / 1000)) MHz;"
  done
  gpu="không hỗ trợ"
  for g in $(gpu_nodes); do
    gpu="trần $(($(cat "$g/max_freq") / 1000000)) MHz"
  done
  echo "${out}GPU: $gpu"
}

highest() {
  cat "$CPUFREQ"/policy*/$1 | sort -n | tail -n 1
}

stats() {
  gpu=$(gpu_nodes | head -n 1)
  echo "$(highest scaling_cur_freq) $(highest cpuinfo_max_freq) $(cat "$gpu/cur_freq" 2>/dev/null || echo 0) $(cat "$gpu/max_freq" 2>/dev/null || echo 0)"
}
