use crate::sysfs::text;
use std::path::Path;

pub fn read() -> (u32, u32) {
    let mut buffer = [0; 256];
    let info = text(Path::new("/proc/meminfo"), &mut buffer).unwrap_or("");
    let field = |name: &str| -> u32 {
        info.lines()
            .find_map(|line| line.strip_prefix(name)?.split_whitespace().next()?.parse().ok())
            .unwrap_or(0)
    };
    let total = field("MemTotal:");
    (total.saturating_sub(field("MemAvailable:")), total)
}
