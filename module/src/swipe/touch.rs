use crate::sys;
use crate::uapi::*;

pub const SLOTS: usize = 32;
pub const AXES: [u16; 2] = [ABS_MT_POSITION_X, ABS_MT_POSITION_Y];
const QUEUE: usize = 256;

#[derive(Clone, Copy)]
pub struct Finger {
    pub at: [i32; 2],
    down: [i32; 2],
    need: [bool; 2],
}

pub struct Replay {
    pub fingers: [Finger; SLOTS],
    pub slot: usize,
    gain: i32,
    out: i32,
    queue: [InputEvent; QUEUE],
    queued: usize,
}

impl Replay {
    pub fn new(gain: i32, out: i32) -> Self {
        Self {
            fingers: [Finger { at: [0; 2], down: [0; 2], need: [false; 2] }; SLOTS],
            slot: 0,
            gain,
            out,
            queue: [InputEvent { time: [0; 2], kind: 0, code: 0, value: 0 }; QUEUE],
            queued: 0,
        }
    }

    pub fn select(&mut self, slot: i32) {
        self.slot = usize::try_from(slot).ok().filter(|&slot| slot < SLOTS).unwrap_or(0);
    }

    pub fn flush(&mut self) {
        if self.queued > 0 && sys::write(self.out, &self.queue[..self.queued]) < 0 {
            sys::exit(1);
        }
        self.queued = 0;
    }

    pub fn emit(&mut self, kind: u16, code: u16, value: i32) {
        self.queue[self.queued] = InputEvent { time: [0; 2], kind, code, value };
        self.queued += 1;
        if self.queued == QUEUE {
            self.flush();
        }
    }

    pub fn handle(&mut self, event: &InputEvent) {
        let mut value = event.value;
        match (event.kind, event.code) {
            (EV_SYN, SYN_DROPPED) => sys::exit(2),
            (EV_SYN, SYN_REPORT) => self.complete(),
            (EV_MSC, _) => return,
            (EV_ABS, ABS_MT_SLOT) => self.select(value),
            (EV_ABS, ABS_MT_TRACKING_ID) => self.fingers[self.slot].need = [value >= 0; 2],
            (EV_ABS, ABS_MT_POSITION_X) => value = self.stretch(0, value),
            (EV_ABS, ABS_MT_POSITION_Y) => value = self.stretch(1, value),
            _ => {}
        }
        self.emit(event.kind, event.code, value);
    }

    fn stretch(&mut self, axis: usize, value: i32) -> i32 {
        let finger = &mut self.fingers[self.slot];
        finger.at[axis] = value;
        if finger.need[axis] {
            finger.down[axis] = value;
            finger.need[axis] = false;
        }
        finger.down[axis] + (value - finger.down[axis]) * self.gain / 100
    }

    fn complete(&mut self) {
        let mut moved = false;
        for index in 0..SLOTS {
            let Finger { at, need, .. } = self.fingers[index];
            if !need[0] && !need[1] {
                continue;
            }
            self.emit(EV_ABS, ABS_MT_SLOT, index as i32);
            for axis in 0..AXES.len() {
                if need[axis] {
                    self.fingers[index].down[axis] = at[axis];
                    self.emit(EV_ABS, AXES[axis], at[axis]);
                }
            }
            self.fingers[index].need = [false; 2];
            moved = true;
        }
        if moved {
            self.emit(EV_ABS, ABS_MT_SLOT, self.slot as i32);
        }
    }
}
