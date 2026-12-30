put() {
  [ -f "$1" ] && [ -n "$2" ] || return 0
  backup="$STOCK/$(echo "$1" | tr / :)"
  [ -f "$backup" ] || cat "$1" > "$backup"
  write "$1" "$2"
  [ "$LOCK" = 1 ] && chmod 444 "$1"
  return 0
}

write() {
  chmod u+w "$1" 2>/dev/null
  echo "$2" > "$1" 2>/dev/null
}

oom() {
  value=$1
  shift
  for pid; do echo "$value" > /proc/$pid/oom_score_adj; done 2>/dev/null
}

restore() {
  for pass in 1 2; do
    for backup in "$STOCK"/*; do
      [ -f "$backup" ] && write "$(basename "$backup" | tr : /)" "$(cat "$backup")"
    done
  done
}

percent() {
  echo $(($1 / 100 * $2))
}

has_word() {
  grep -qw "$2" "$1" 2>/dev/null
}

set_governor() {
  has_word "$1" "$3" && put "$2" "$3"
}
