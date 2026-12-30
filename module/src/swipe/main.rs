#![no_std]
#![no_main]

mod panel;
mod sys;
mod touch;
mod uapi;

use core::arch::global_asm;
use core::mem::{size_of_val, zeroed};
use touch::Replay;
use uapi::*;

const BATCH: usize = 64;

#[cfg(target_arch = "aarch64")]
global_asm!(".global _start", "_start:", "mov x0, sp", "and sp, x0, #-16", "b {}", sym start);

#[cfg(target_arch = "x86_64")]
global_asm!(".global _start", "_start:", "mov rdi, rsp", "and rsp, -16", "call {}", sym start);

#[panic_handler]
fn panic(_: &core::panic::PanicInfo) -> ! {
    sys::exit(134)
}

unsafe extern "C" fn start(stack: *const usize) -> ! {
    let gain = if *stack == 2 { number(*stack.add(2) as *const u8) } else { -1 };
    sys::exit(run(gain))
}

unsafe fn number(mut text: *const u8) -> i32 {
    let mut value = 0;
    while (*text).is_ascii_digit() && value < 10000 {
        value = value * 10 + i32::from(*text - b'0');
        text = text.add(1);
    }
    if *text == 0 { value } else { -1 }
}

fn run(gain: i32) -> i32 {
    if gain != 0 && !(100..=300).contains(&gain) {
        return 64;
    }
    let Some(source) = panel::find() else { return 3 };
    if gain == 0 {
        return i32::from(sys::open(panel::UINPUT, sys::WRITE_ONLY) < 0);
    }
    let out = panel::clone_of(source);

    let mut events: [InputEvent; BATCH] = unsafe { zeroed() };
    loop {
        let mut held = [0u8; KEY_CNT / 8];
        if sys::ioctl(source, eviocgkey(held.len()), &mut held) < 0 {
            return 1;
        }
        if !panel::bit(&held, BTN_TOUCH) {
            break;
        }
        if sys::read(source, &mut events) <= 0 {
            return 1;
        }
    }
    if sys::ioctl_value(source, EVIOCGRAB, 1) < 0 {
        return 4;
    }
    let mut replay = Replay::new(gain, out);
    panel::load_slots(source, &mut replay);
    replay.emit(EV_ABS, ABS_MT_SLOT, replay.slot as i32);

    loop {
        let size = sys::read(source, &mut events);
        if size <= 0 {
            return 1;
        }
        let count = size as usize / (size_of_val(&events) / BATCH);
        events.iter().take(count).for_each(|event| replay.handle(event));
        replay.flush();
    }
}
