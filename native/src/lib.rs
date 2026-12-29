mod cpu;
mod gpu;
mod mem;
mod sysfs;

use std::ffi::c_void;

type Jni = *const c_void;

macro_rules! export {
    ($name:ident, $read:path) => {
        #[no_mangle]
        pub extern "system" fn $name(_env: Jni, _class: Jni) -> i64 {
            let (now, max) = $read();
            i64::from(now) << 32 | i64::from(max)
        }
    };
}

export!(Java_dev_luna_power_core_stats_Native_cpu, cpu::read);
export!(Java_dev_luna_power_core_stats_Native_gpu, gpu::read);
export!(Java_dev_luna_power_core_stats_Native_ram, mem::read);
