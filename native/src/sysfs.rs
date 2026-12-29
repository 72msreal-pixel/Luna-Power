use std::{fs::File, io::Read, path::Path};

pub fn text<'a>(path: &Path, buffer: &'a mut [u8]) -> Option<&'a str> {
    let size = File::open(path).ok()?.read(buffer).ok()?;
    std::str::from_utf8(&buffer[..size]).ok()
}

pub fn number(path: &Path) -> Option<u64> {
    text(path, &mut [0; 32])?.trim().parse().ok()
}
