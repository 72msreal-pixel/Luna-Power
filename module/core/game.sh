GAMES=$DATA/games
KEEPGAMES=$DATA/keepgames
CLEANONCE=$DATA/cleanonce
SCALES=$DATA/scales
CLEANED=$DATA/cleaned
HELD=$DATA/held
WHITELIST=$DATA/whitelisted

on_top() {
  for pid in $(pidof "$1"); do
    group=
    read -r group 2>/dev/null < /proc/$pid/cpuset
    [ "$group" = /top-app ] && return 0
  done
  return 1
}

foreground() {
  for pkg in $(games_list); do
    on_top "$pkg" && return 0
  done
  return 1
}

is_game() {
  [ -n "$1" ] && grep -qxF "$1" "$GAMES" 2>/dev/null
}

allow() {
  dumpsys deviceidle whitelist | grep -q ",$1," && return 0
  dumpsys deviceidle whitelist +"$1" >/dev/null
  echo "$1" >> "$WHITELIST"
}

disallow() {
  grep -qxF "$1" "$WHITELIST" 2>/dev/null || return 0
  dumpsys deviceidle whitelist -"$1" >/dev/null
  sed -i "/^$1\$/d" "$WHITELIST"
}

fresh() {
  seen=
  read -r seen 2>/dev/null < "$1/$2"
  [ "$seen" != "$3" ] || return 1
  mkdir -p "$1"
  echo "$3" > "$1/$2"
}

hold() {
  pids=$(pidof "$1") || return 0
  oom -800 $pids
  fresh "$HELD" "$1" "${pids%% *}" || return 0
  cmd activity set-inactive "$1" false
  cmd activity set-standby-bucket "$1" active
  for id in $pids; do cmd activity unfreeze --sticky "$id"; done
} >/dev/null 2>&1

protect() {
  allow "$1"
  appops set "$1" RUN_ANY_IN_BACKGROUND allow
  rm -f "$HELD/$1"
  hold "$1"
}

unprotect() {
  disallow "$1"
  rm -f "$HELD/$1"
  oom 0 $(pidof "$1")
}

load_scale() {
  scale=100
  read -r scale 2>/dev/null < "$SCALES/$1"
}

sdk() {
  : "${SDK:=$(getprop ro.build.version.sdk)}"
}

factor() {
  echo 0.$(($1 / 10))
}

intervention() {
  echo "mode=2,downscaleFactor=$(factor "$1")"
}

game_mode() {
  cmd game list-modes "$1" 2>/dev/null | grep -q "current mode: $2"
}

scaled() {
  sdk
  if [ "$SDK" -ge 34 ]; then
    game_mode "$1" custom
  else
    [ "$(cmd device_config get game_overlay "$1" 2>/dev/null)" = "$(intervention "$2")" ] && ! game_mode "$1" standard
  fi
}

set_scale() {
  sdk
  [ "$SDK" -lt 33 ] && [ "$2" -lt 50 ] && return 1
  if [ "$SDK" -ge 34 ]; then
    if [ "$2" = 100 ]; then
      cmd game mode standard "$1"
      cmd game reset "$1"
    else
      cmd game set --downscale "$(factor "$2")" "$1"
      cmd game mode custom "$1"
      scaled "$1" "$2"
    fi
  elif [ "$SDK" -ge 31 ]; then
    if [ "$2" = 100 ]; then
      cmd device_config delete game_overlay "$1"
      cmd game mode standard "$1"
    else
      cmd device_config put game_overlay "$1" "$(intervention "$2")" && cmd game mode performance "$1"
    fi
  else
    return 1
  fi >/dev/null 2>&1
}

valid() {
  case $1 in ""|*[!A-Za-z0-9._]*) return 1 ;; esac
}

games_list() {
  echo $(cat "$GAMES" 2>/dev/null)
}

game_add() {
  valid "$1" || { echo "Lỗi: tên app không hợp lệ"; return; }
  is_game "$1" || echo "$1" >> "$GAMES"
  [ -f "$KEEPGAMES" ] && protect "$1"
  echo "Đã thêm"
}

game_remove() {
  valid "$1" && is_game "$1" || { echo "Đã bỏ"; return; }
  if [ -f "$SCALES/$1" ]; then
    echo 100 > "$SCALES/$1"
    set_scale "$1" 100
  fi
  [ -f "$KEEPGAMES" ] && unprotect "$1"
  rm -f "$GAINS/$1"
  sed -i "/^$1\$/d" "$GAMES"
  echo "Đã bỏ"
}

flag() {
  if [ "$2" = 1 ]; then
    touch "$1"
    state=bật
  else
    rm -f "$1"
    state=tắt
  fi
}

game_keep() {
  flag "$KEEPGAMES" "$1"
  action=unprotect
  [ -f "$KEEPGAMES" ] && action=protect
  for pkg in $(games_list); do $action "$pkg"; done
  echo "Giữ game chạy nền: đã $state"
}

game_clean() {
  flag "$CLEANONCE" "$1"
  echo "Dọn nền khi vào game: đã $state"
}

game_scale() {
  foreground || { echo "Hãy thêm app đang mở trước"; return; }
  case $1 in 100|90|80|70|60|50|40|30) ;; *) echo "Mức không hợp lệ"; return ;; esac
  load_scale "$pkg"
  mkdir -p "$SCALES"
  echo "$1" > "$SCALES/$pkg"
  set_scale "$pkg" "$1" || {
    echo "$scale" > "$SCALES/$pkg"
    echo "Không chỉnh được mức này (máy hoặc app không hỗ trợ)"
    return
  }
  case $1 in
    90|80) tip=1.2 ;; 70) tip=1.4 ;; 60) tip=1.6 ;; 50) tip=2.0 ;; 40) tip=2.5 ;; 30) tip=3.0 ;; *) tip= ;;
  esac
  [ -z "$tip" ] || tip=". Vuốt chậm thì chọn Bù vuốt x$tip"
  echo "Độ phân giải $1%, đóng hẳn game rồi mở lại$tip"
}

game_state() {
  added=0 keep=0 clean=0 scale=100 gain=100
  if foreground; then
    added=1
    load_gain "$pkg"
    load_scale "$pkg"
    [ "$scale" = 100 ] || scaled "$pkg" "$scale" || scale=100
  fi
  [ -f "$KEEPGAMES" ] && keep=1
  [ -f "$CLEANONCE" ] && clean=1
  echo "$added $keep $clean $scale $gain"
}

others() {
  skip=" $APP $* "
  for app in $(pm list packages -3 | cut -d: -f2); do
    case $skip in *" $app "*) continue ;; esac
    pidof "$app" >/dev/null && echo "$app"
  done
}

clean_background() {
  for app in $(others $(games_list)); do am kill "$app"; done
}

game_sync() {
  for pkg in $(games_list); do
    load_scale "$pkg"
    [ "$scale" = 100 ] || pidof "$pkg" >/dev/null || ${1:-scaled} "$pkg" "$scale" || set_scale "$pkg" "$scale"
  done
}

game_watch() {
  [ -s "$GAMES" ] || { swipe_off; return 0; }
  swipe_guard
  if [ -f "$KEEPGAMES" ]; then
    for pkg in $(games_list); do hold "$pkg"; done
  fi
  if foreground; then
    if [ -f "$CLEANONCE" ] && fresh "$CLEANED" "$pkg" "$pid"; then
      clean_background
    fi
    swipe_on "$pkg"
  else
    swipe_off
    swipe_release
    [ "$1" != 0 ] || game_sync
  fi
}

game_resume() {
  rm -f "$CLEANED"/* "$HELD"/*
  game_sync false
}

game_reset() {
  for pkg in $(games_list); do
    [ -f "$SCALES/$pkg" ] && set_scale "$pkg" 100
    disallow "$pkg"
  done
}
