use crate::sys;
use crate::touch::{Replay, AXES, SLOTS};
use crate::uapi::*;
use core::mem::{size_of, zeroed};

pub const UINPUT: &[u8] = b"/dev/uinput\0";
const NAME: &[u8] = b"lunaswipe\0";

pub fn bit(bits: &[u8], index: usize) -> bool {
    bits[index / 8] >> (index % 8) & 1 != 0
}

pub fn find() -> Option<i32> {
    (0..64u8).find_map(|number| {
        let mut path = *b"/dev/input/event\0\0\0";
        let digits = [b'0' + number / 10, b'0' + number % 10];
        let used = if number < 10 { &digits[1..] } else { &digits[..] };
        path[16..16 + used.len()].copy_from_slice(used);
        let fd = sys::open(&path, sys::READ_ONLY);
        if fd < 0 {
            return None;
        }
        if is_panel(fd) {
            return Some(fd);
        }
        sys::close(fd);
        None
    })
}

fn is_panel(fd: i32) -> bool {
    let mut props = [0u8; 8];
    let mut axes = [0u8; ABS_CNT / 8];
    let mut name = [0u8; 64];
    sys::ioctl(fd, eviocgprop(props.len()), &mut props);
    sys::ioctl(fd, eviocgbit(EV_ABS, axes.len()), &mut axes);
    sys::ioctl(fd, eviocgname(name.len() - 1), &mut name);
    bit(&props, INPUT_PROP_DIRECT)
        && bit(&axes, ABS_MT_SLOT.into())
        && bit(&axes, ABS_MT_POSITION_X.into())
        && !name.starts_with(NAME)
}

fn check(result: isize) {
    if result < 0 {
        sys::exit(1);
    }
}

fn enable(fd: i32, request: usize, code: usize) {
    check(sys::ioctl_value(fd, request, code));
}

pub fn clone_of(source: i32) -> i32 {
    let fd = sys::open(UINPUT, sys::WRITE_ONLY);
    check(fd as isize);

    let mut keys = [0u8; KEY_CNT / 8];
    let mut axes = [0u8; ABS_CNT / 8];
    sys::ioctl(source, eviocgbit(EV_KEY, keys.len()), &mut keys);
    sys::ioctl(source, eviocgbit(EV_ABS, axes.len()), &mut axes);

    enable(fd, UI_SET_EVBIT, EV_KEY.into());
    enable(fd, UI_SET_EVBIT, EV_ABS.into());
    enable(fd, UI_SET_PROPBIT, INPUT_PROP_DIRECT);
    for code in (0..KEY_CNT).filter(|&code| bit(&keys, code)) {
        enable(fd, UI_SET_KEYBIT, code);
    }
    for code in (0..ABS_CNT).filter(|&code| bit(&axes, code)) {
        let Some(mut info) = sys::info::<AbsInfo>(source, eviocgabs(code as u16)) else { sys::exit(1) };
        info.value = 0;
        info.fuzz = 0;
        enable(fd, UI_SET_ABSBIT, code);
        check(sys::ioctl(fd, UI_ABS_SETUP, &mut AbsSetup { code: code as u16, info }));
    }

    let mut device: Setup = unsafe { zeroed() };
    sys::ioctl(source, EVIOCGID, &mut device.id);
    device.id.bustype = BUS_VIRTUAL;
    device.name[..NAME.len()].copy_from_slice(NAME);
    check(sys::ioctl(fd, UI_DEV_SETUP, &mut device));
    check(sys::ioctl_value(fd, UI_DEV_CREATE, 0));
    fd
}

#[repr(C)]
struct Slots {
    code: u32,
    values: [i32; SLOTS],
}

pub fn load_slots(source: i32, replay: &mut Replay) {
    let mut slots = Slots { code: 0, values: [0; SLOTS] };
    for (axis, code) in AXES.into_iter().enumerate() {
        slots.code = code.into();
        if sys::ioctl(source, eviocgmtslots(size_of::<Slots>()), &mut slots) >= 0 {
            for (finger, value) in replay.fingers.iter_mut().zip(slots.values) {
                finger.at[axis] = value;
            }
        }
    }
    if let Some(info) = sys::info::<AbsInfo>(source, eviocgabs(ABS_MT_SLOT)) {
        if (0..SLOTS as i32).contains(&info.value) {
            replay.select(info.value);
        }
    }
}
