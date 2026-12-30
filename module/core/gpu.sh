gpu_nodes() {
  for node in /sys/class/kgsl/kgsl-3d0/devfreq /sys/class/devfreq/*mali*; do
    [ -d "$node" ] && echo "$node"
  done
}

tune_gpu() {
  for gpu in $(gpu_nodes); do
    top=$(tr ' ' '\n' < "$gpu/available_frequencies" 2>/dev/null | sort -n | tail -n 1)
    [ -n "$top" ] || top=$(cat "$gpu/max_freq")
    set_governor "$gpu/available_governors" "$gpu/governor" "$GPU_GOVERNOR"
    put "$gpu/max_freq" "$(percent "$top" "$GPU_MAX")"
    [ "$GPU_MIN" -gt 0 ] && put "$gpu/min_freq" "$(percent "$top" "$GPU_MIN")"
  done
}
