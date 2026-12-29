use crate::sysfs::number;
use std::{
    fs,
    path::{Path, PathBuf},
    sync::OnceLock,
};

const HZ: u64 = 1_000_000;

const FIXED: [(&str, &str, &str, u64); 3] = [
    ("/sys/class/kgsl/kgsl-3d0", "gpuclk", "max_gpuclk", HZ),
    ("/sys/class/kgsl/kgsl-3d0/devfreq", "cur_freq", "max_freq", HZ),
    ("/sys/kernel/gpu", "gpu_clock", "gpu_max_clock", 1),
];

const SCANNED: [&str; 2] = ["/sys/class/devfreq", "/sys/class/misc/mali0/device/devfreq"];

struct Source {
    now: PathBuf,
    max: PathBuf,
    per_mhz: u64,
}

impl Source {
    fn new(dir: PathBuf, now: &str, max: &str, per_mhz: u64) -> Self {
        Self { now: dir.join(now), max: dir.join(max), per_mhz }
    }

    fn mhz(&self, path: &Path) -> u32 {
        (number(path).unwrap_or(0) / self.per_mhz) as u32
    }
}

fn find() -> Option<Source> {
    let fixed = FIXED
        .iter()
        .map(|&(dir, now, max, per_mhz)| Source::new(dir.into(), now, max, per_mhz));
    let scanned = SCANNED
        .iter()
        .filter_map(|root| fs::read_dir(root).ok())
        .flatten()
        .filter_map(Result::ok)
        .filter(|entry| {
            let name = entry.file_name().to_string_lossy().to_lowercase();
            ["mali", "gpu", "kgsl"].iter().any(|key| name.contains(key))
        })
        .map(|entry| Source::new(entry.path(), "cur_freq", "max_freq", HZ));
    fixed.chain(scanned).find(|source| number(&source.now).is_some() && source.mhz(&source.max) > 0)
}

pub fn read() -> (u32, u32) {
    static SOURCE: OnceLock<Option<Source>> = OnceLock::new();
    match SOURCE.get_or_init(find) {
        Some(source) => (source.mhz(&source.now), source.mhz(&source.max)),
        None => (0, 0),
    }
}
