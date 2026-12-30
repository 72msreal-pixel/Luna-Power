use crate::sysfs::number;
use std::{path::PathBuf, sync::OnceLock};

struct Core {
    now: PathBuf,
    limit: PathBuf,
    max: OnceLock<u64>,
}

impl Core {
    fn max(&self) -> Option<u64> {
        if let Some(&max) = self.max.get() {
            return Some(max);
        }
        let max = number(&self.limit)?;
        Some(*self.max.get_or_init(|| max))
    }
}

fn cores() -> &'static [Core] {
    static CORES: OnceLock<Vec<Core>> = OnceLock::new();
    CORES.get_or_init(|| {
        (0..16)
            .map(|index| {
                let dir = PathBuf::from(format!("/sys/devices/system/cpu/cpu{index}/cpufreq"));
                Core {
                    now: dir.join("scaling_cur_freq"),
                    limit: dir.join("cpuinfo_max_freq"),
                    max: OnceLock::new(),
                }
            })
            .collect()
    })
}

pub fn read() -> (u32, u32) {
    let (now, max) = cores().iter().fold((0, 0), |(now, max), core| {
        match number(&core.now) {
            Some(value) => (value.max(now), core.max().unwrap_or(0).max(max)),
            None => (now, max),
        }
    });
    ((now / 1000) as u32, (max / 1000) as u32)
}
