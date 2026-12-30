MODDIR=${0%/*}
until [ "$(getprop sys.boot_completed)" = 1 ]; do sleep 5; done
sleep 30
sh "$MODDIR/perf.sh" boot

exec sh "$MODDIR/perf.sh" watch
