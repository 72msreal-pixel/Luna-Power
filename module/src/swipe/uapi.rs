use core::mem::size_of;

pub const EV_SYN: u16 = 0;
pub const EV_KEY: u16 = 1;
pub const EV_ABS: u16 = 3;
pub const EV_MSC: u16 = 4;
pub const SYN_REPORT: u16 = 0;
pub const SYN_DROPPED: u16 = 3;
pub const ABS_MT_SLOT: u16 = 0x2f;
pub const ABS_MT_POSITION_X: u16 = 0x35;
pub const ABS_MT_POSITION_Y: u16 = 0x36;
pub const ABS_MT_TRACKING_ID: u16 = 0x39;
pub const INPUT_PROP_DIRECT: usize = 1;
pub const BTN_TOUCH: usize = 0x14a;
pub const ABS_CNT: usize = 0x40;
pub const KEY_CNT: usize = 0x300;
pub const BUS_VIRTUAL: u16 = 6;

#[repr(C)]
#[derive(Clone, Copy)]
pub struct InputEvent {
    pub time: [i64; 2],
    pub kind: u16,
    pub code: u16,
    pub value: i32,
}

#[repr(C)]
pub struct AbsInfo {
    pub value: i32,
    pub minimum: i32,
    pub maximum: i32,
    pub fuzz: i32,
    pub flat: i32,
    pub resolution: i32,
}

#[repr(C)]
pub struct InputId {
    pub bustype: u16,
    pub vendor: u16,
    pub product: u16,
    pub version: u16,
}

#[repr(C)]
pub struct AbsSetup {
    pub code: u16,
    pub info: AbsInfo,
}

#[repr(C)]
pub struct Setup {
    pub id: InputId,
    pub name: [u8; 80],
    pub ff_effects_max: u32,
}

const NONE: usize = 0;
const WRITE: usize = 1;
const READ: usize = 2;
const EVDEV: u8 = b'E';
const UINPUT: u8 = b'U';
const INT: usize = size_of::<i32>();

const fn request(direction: usize, group: u8, number: usize, size: usize) -> usize {
    direction << 30 | size << 16 | (group as usize) << 8 | number
}

pub const EVIOCGID: usize = request(READ, EVDEV, 0x02, size_of::<InputId>());
pub const EVIOCGRAB: usize = request(WRITE, EVDEV, 0x90, INT);
pub const UI_DEV_CREATE: usize = request(NONE, UINPUT, 1, 0);
pub const UI_DEV_SETUP: usize = request(WRITE, UINPUT, 3, size_of::<Setup>());
pub const UI_ABS_SETUP: usize = request(WRITE, UINPUT, 4, size_of::<AbsSetup>());
pub const UI_SET_EVBIT: usize = request(WRITE, UINPUT, 100, INT);
pub const UI_SET_KEYBIT: usize = request(WRITE, UINPUT, 101, INT);
pub const UI_SET_ABSBIT: usize = request(WRITE, UINPUT, 103, INT);
pub const UI_SET_PROPBIT: usize = request(WRITE, UINPUT, 110, INT);

pub const fn eviocgname(size: usize) -> usize {
    request(READ, EVDEV, 0x06, size)
}

pub const fn eviocgprop(size: usize) -> usize {
    request(READ, EVDEV, 0x09, size)
}

pub const fn eviocgmtslots(size: usize) -> usize {
    request(READ, EVDEV, 0x0a, size)
}

pub const fn eviocgkey(size: usize) -> usize {
    request(READ, EVDEV, 0x18, size)
}

pub const fn eviocgbit(kind: u16, size: usize) -> usize {
    request(READ, EVDEV, 0x20 + kind as usize, size)
}

pub const fn eviocgabs(code: u16) -> usize {
    request(READ, EVDEV, 0x40 + code as usize, size_of::<AbsInfo>())
}
