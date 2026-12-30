[ "$KSU" = true ] || abort "Chỉ hỗ trợ KernelSU"
set_perm_recursive "$MODPATH" 0 0 0755 0644
set_perm "$MODPATH/bin/lunaswipe" 0 0 0755
