SWIPE=$MODDIR/bin/lunaswipe
GAINS=$DATA/gains
SWIPING=$DATA/swiping
SWIPEHOLD=$DATA/swipehold

load_gain() {
  gain=100
  read -r gain 2>/dev/null < "$GAINS/$1"
}

awake() {
  dumpsys power | grep -q mWakefulness=Awake
}

# keeps the multiplier alive only while the game stays on top
swipe_run() {
  "$SWIPE" "$2" &
  child=$!
  oom -1000 $child
  ( while sleep 1 && on_top "$1"; do :; done; kill $child ) 2>/dev/null &
  guard=$!
  wait $child
  kill $guard 2>/dev/null
}

swipe_off() {
  [ -f "$SWIPING" ] || return 0
  kill $(pidof lunaswipe) 2>/dev/null
  rm -f "$SWIPING"
}

# Escape hatch for broken touch: once the screen goes off while multiplying,
# stay off until the game is left or a level is picked again.
swipe_guard() {
  [ -f "$SWIPING" ] && ! awake || return 0
  touch "$SWIPEHOLD"
  swipe_off
}

swipe_release() {
  [ ! -f "$SWIPEHOLD" ] || ! awake || rm -f "$SWIPEHOLD"
}

swipe_on() {
  load_gain "$1"
  [ "$gain" != 100 ] && [ ! -f "$SWIPEHOLD" ] || { swipe_off; return 0; }
  awake || return 0
  applied=
  read -r applied 2>/dev/null < "$SWIPING"
  [ "$applied" = "$gain" ] && pidof lunaswipe >/dev/null && return 0
  swipe_off
  echo "$gain" > "$SWIPING"
  swipe_run "$1" "$gain" </dev/null >/dev/null 2>&1 &
}

game_gain() {
  foreground || { echo "Hãy thêm app đang mở trước"; return; }
  case $1 in 100|120|140|160|200|250|300) ;; *) echo "Mức không hợp lệ"; return ;; esac
  if [ "$1" != 100 ] && ! "$SWIPE" 0 2>/dev/null; then
    echo "Máy này không hỗ trợ bù vuốt"
    return
  fi
  mkdir -p "$GAINS"
  rm -f "$SWIPEHOLD"
  echo "$1" > "$GAINS/$pkg"
  if [ "$1" = 100 ]; then
    swipe_off
    echo "Bù vuốt: đã tắt"
  else
    echo "Bù vuốt x$(($1 / 100)).$(($1 / 10 % 10)): chạy sau vài giây. Cảm ứng lỗi thì tắt màn hình 10 giây"
  fi
}
