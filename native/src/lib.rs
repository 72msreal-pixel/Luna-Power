mod cpu;
mod gpu;
mod history;
mod jni;
mod mem;
mod shape;
mod sysfs;

use jni::{Array, Class, Env};

macro_rules! clocks {
    ($name:ident, $read:path) => {
        #[no_mangle]
        pub extern "system" fn $name(_env: Env, _class: Class) -> i64 {
            let (now, max) = $read();
            i64::from(now) << 32 | i64::from(max)
        }
    };
}

macro_rules! floats {
    ($name:ident($($arg:ident),*), $build:path) => {
        #[no_mangle]
        pub unsafe extern "system" fn $name(env: Env, _class: Class $(, $arg: f32)*) -> Array {
            jni::floats(env, &$build($($arg),*))
        }
    };
}

clocks!(Java_dev_luna_power_core_stats_Native_cpu, cpu::read);
clocks!(Java_dev_luna_power_core_stats_Native_gpu, gpu::read);
floats!(Java_dev_luna_power_core_stats_Native_trace(), history::sample);
floats!(Java_dev_luna_power_core_stats_Native_dial(x, y, radius), shape::dial);
floats!(Java_dev_luna_power_core_stats_Native_honeycomb(width, height, size), shape::honeycomb);
