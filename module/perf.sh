MODDIR=${0%/*}
DATA=/data/adb/perfboost
STOCK=$DATA/stock
MODES="battery balance performance extreme"

for part in node cpu gpu system thermal ram overlay net game swipe; do . "$MODDIR/core/$part.sh"; done
mkdir -p "$STOCK"

current() {
  cat "$DATA/mode" 2>/dev/null || echo balance
}

apply() {
  case " $MODES " in *" $1 "*) ;; *) echo "Chế độ không hợp lệ: $1"; return 1 ;; esac
  restore
  restore_hz
  start_thermal
  THERMAL_OFF=0
  LOCK=0
  HZ=0
  UCLAMP=20
  if [ -f "$MODDIR/profiles/$1.sh" ]; then
    . "$MODDIR/profiles/$1.sh"
    tune_cpu
    tune_gpu
    tune_system
    [ "$HZ" = 1 ] && set_hz
    [ "$THERMAL_OFF" = 1 ] && stop_thermal
  fi
  tune_uclamp
  echo "$1" > "$DATA/mode"
  echo "Đang dùng: $1"
}

case $1 in
  boot) rm -f "$STOCK"/* "$DATA"/netstock/* "$DATA/stopped" "$DATA/swiping" "$DATA/swipehold"; apply "$(current)"; net_resume; game_resume ;;
  reapply) apply "$(current)"; net_resume ;;
  current) current ;;
  info) cpu_info ;;
  ram) free_ram ;;
  keep|drop|stats) $1 ;;
  watch)
    tick=0
    while sleep 5; do
      watch_app
      net_watch
      game_watch $tick
      tick=$(((tick + 1) % 12))
    done
    ;;
  games) games_list ;;
  gameadd) game_add "$2" ;;
  gameremove) game_remove "$2" ;;
  gamekeep) game_keep "$2" ;;
  gameclean) game_clean "$2" ;;
  gamegain) game_gain "$2" ;;
  gamescale) game_scale "$2" ;;
  gamestate) game_state ;;
  net) net_toggle ;;
  netstate) net_state ;;
  *) apply "$1" ;;
esac
