use core::arch::asm;
use core::mem::{size_of_val, MaybeUninit};

pub const READ_ONLY: usize = 0;
pub const WRITE_ONLY: usize = 1;

#[cfg(target_arch = "aarch64")]
mod call {
    pub const IOCTL: usize = 29;
    pub const OPENAT: usize = 56;
    pub const CLOSE: usize = 57;
    pub const READ: usize = 63;
    pub const WRITE: usize = 64;
    pub const EXIT: usize = 94;
}

#[cfg(target_arch = "x86_64")]
mod call {
    pub const READ: usize = 0;
    pub const WRITE: usize = 1;
    pub const CLOSE: usize = 3;
    pub const IOCTL: usize = 16;
    pub const EXIT: usize = 231;
    pub const OPENAT: usize = 257;
}

#[cfg(target_arch = "aarch64")]
unsafe fn syscall(number: usize, a: usize, b: usize, c: usize) -> isize {
    let result;
    asm!("svc #0", in("x8") number, inlateout("x0") a => result, in("x1") b, in("x2") c, options(nostack));
    result
}

#[cfg(target_arch = "x86_64")]
unsafe fn syscall(number: usize, a: usize, b: usize, c: usize) -> isize {
    let result;
    asm!("syscall", inlateout("rax") number => result, in("rdi") a, in("rsi") b, in("rdx") c,
        lateout("rcx") _, lateout("r11") _, options(nostack));
    result
}

pub fn open(path: &[u8], flags: usize) -> i32 {
    const AT_FDCWD: usize = -100isize as usize;
    unsafe { syscall(call::OPENAT, AT_FDCWD, path.as_ptr() as usize, flags) as i32 }
}

pub fn close(fd: i32) {
    unsafe { syscall(call::CLOSE, fd as usize, 0, 0) };
}

pub fn read<T>(fd: i32, buffer: &mut [T]) -> isize {
    let size = size_of_val(buffer);
    unsafe { syscall(call::READ, fd as usize, buffer.as_mut_ptr() as usize, size) }
}

pub fn write<T>(fd: i32, buffer: &[T]) -> isize {
    let size = size_of_val(buffer);
    unsafe { syscall(call::WRITE, fd as usize, buffer.as_ptr() as usize, size) }
}

pub fn ioctl<T>(fd: i32, request: usize, argument: &mut T) -> isize {
    ioctl_value(fd, request, argument as *mut T as usize)
}

pub fn ioctl_value(fd: i32, request: usize, value: usize) -> isize {
    unsafe { syscall(call::IOCTL, fd as usize, request, value) }
}

pub fn info<T>(fd: i32, request: usize) -> Option<T> {
    let mut value = MaybeUninit::<T>::zeroed();
    let ok = ioctl(fd, request, &mut value) >= 0;
    ok.then(|| unsafe { value.assume_init() })
}

pub fn exit(code: i32) -> ! {
    loop {
        unsafe { syscall(call::EXIT, code as usize, 0, 0) };
    }
}
