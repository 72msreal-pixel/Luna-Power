use crate::mem;
use std::sync::Mutex;

const LENGTH: usize = 60;
const GB_PER_KB: f32 = 1024.0 / 1e9;

static HISTORY: Mutex<Vec<f32>> = Mutex::new(Vec::new());

pub fn sample() -> Vec<f32> {
    let (used, total) = mem::read();
    let mut history = HISTORY.lock().unwrap();
    if history.len() == LENGTH {
        history.remove(0);
    }
    history.push(used as f32 * GB_PER_KB);
    let low = history.iter().copied().fold(f32::MAX, f32::min);
    let high = history.iter().copied().fold(0.0, f32::max);
    let middle = (low + high) / 2.0;
    let half = ((high - low) * 0.6).max(0.05);
    let head = [total as f32 * GB_PER_KB, middle - half, middle + half];
    head.into_iter().chain(history.iter().copied()).collect()
}
