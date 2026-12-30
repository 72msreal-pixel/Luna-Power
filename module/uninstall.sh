DATA=/data/adb/perfboost
. "${0%/*}/core/system.sh"
. "${0%/*}/core/game.sh"

(
  until [ "$(getprop sys.boot_completed)" = 1 ]; do sleep 5; done
  restore_hz
  game_reset
  rm -rf "$DATA"
) >/dev/null 2>&1 &
