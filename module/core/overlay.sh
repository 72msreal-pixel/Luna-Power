APP=dev.luna.power
FLAG=$DATA/overlay

keep() {
  touch "$FLAG"
  appops set $APP SYSTEM_ALERT_WINDOW allow
  appops set $APP RUN_ANY_IN_BACKGROUND allow
  dumpsys deviceidle whitelist +$APP >/dev/null
  echo ok
}

drop() {
  rm -f "$FLAG"
  echo ok
}

watch_app() {
  [ -f "$FLAG" ] || return 0
  pids=$(pidof $APP) || am start-foreground-service -n $APP/.BubbleService >/dev/null 2>&1
  oom -1000 $pids
}

