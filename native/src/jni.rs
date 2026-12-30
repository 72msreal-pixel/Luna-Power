use std::{ffi::c_void, mem::transmute};

type Table = *const *const c_void;
pub type Env = *const Table;
pub type Class = *const c_void;
pub type Array = *const c_void;

const NEW_FLOAT_ARRAY: usize = 181;
const SET_FLOAT_ARRAY_REGION: usize = 213;

type New = unsafe extern "system" fn(Env, i32) -> Array;
type Fill = unsafe extern "system" fn(Env, Array, i32, i32, *const f32);

pub unsafe fn floats(env: Env, values: &[f32]) -> Array {
    let table = *env;
    let new = transmute::<*const c_void, New>(*table.add(NEW_FLOAT_ARRAY));
    let fill = transmute::<*const c_void, Fill>(*table.add(SET_FLOAT_ARRAY_REGION));
    let array = new(env, values.len() as i32);
    if !array.is_null() {
        fill(env, array, 0, values.len() as i32, values.as_ptr());
    }
    array
}
