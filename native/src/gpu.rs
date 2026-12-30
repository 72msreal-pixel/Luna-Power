use crate::sysfs::number;
use std::{
    fs,
    path::{Path, PathBuf},
    sync::OnceLock,
};

const FIXED: [(&str, &str, &str); 3] = [
    ("/sys/class/kgsl/kgsl-3d0", "gpuclk", "max_gpuclk"),
    ("/sys/class/kgsl/kgsl-3d0/devfreq", "cur_freq", "max_freq"),
    ("/sys/kernel/gpu", "gpu_clock", "gpu_max_clock"),
];

const SCANNED: [&str; 2] = ["/sys/class/devfreq", "/sys/class/misc/mali0/device/devfreq"];

struct Source {
    now: PathBuf,
    max: PathBuf,
}

impl Source {
    fn new(dir: PathBuf, now: &str, max: &str) -> Self {
        Self { now: dir.join(now), max: dir.join(max) }
    }
}

fn mhz(path: &Path) -> u32 {
    let raw = number(path).unwrap_or(0);
    let scale = match raw {
        10_000_000.. => 1_000_000,
        10_000.. => 1_000,
        _ => 1,
    };
    (raw / scale) as u32
}

fn find() -> Option<Source> {
    let fixed = FIXED
        .iter()
        .map(|&(dir, now, max)| Source::new(dir.into(), now, max));
    let scanned = SCANNED
        .iter()
        .filter_map(|root| fs::read_dir(root).ok())
        .flatten()
        .filter_map(Result::ok)
        .filter(|entry| {
            let name = entry.file_name().to_string_lossy().to_lowercase();
            ["mali", "gpu", "kgsl"].iter().any(|key| name.contains(key))
        })
        .map(|entry| Source::new(entry.path(), "cur_freq", "max_freq"));
    fixed.chain(scanned).find(|source| number(&source.now).is_some() && mhz(&source.max) > 0)
}

pub fn read() -> (u32, u32) {
    static SOURCE: OnceLock<Option<Source>> = OnceLock::new();
    match SOURCE.get_or_init(find) {
        Some(source) => (mhz(&source.now), mhz(&source.max)),
        None => (0, 0),
    }
}
