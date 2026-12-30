const TICKS: usize = 37;

fn polar(x: f32, y: f32, radius: f32, degrees: f32) -> [f32; 2] {
    let (sin, cos) = degrees.to_radians().sin_cos();
    [x + cos * radius, y + sin * radius]
}

pub fn dial(x: f32, y: f32, radius: f32) -> Vec<f32> {
    (0..TICKS)
        .flat_map(|tick| {
            let angle = 135.0 + tick as f32 * 7.5;
            let inner = radius * if tick % 6 == 0 { 0.76 } else { 0.84 };
            [polar(x, y, inner, angle), polar(x, y, radius, angle)]
        })
        .flatten()
        .collect()
}

pub fn honeycomb(width: f32, height: f32, size: f32) -> Vec<f32> {
    let mut lines = Vec::new();
    for row in (0..).take_while(|&row| (row as f32) * size * 1.5 < height) {
        let y = row as f32 * size * 1.5;
        let mut x = (row % 2) as f32 * size * 0.87;
        while x < width {
            let corners = [330.0, 30.0, 90.0, 150.0].map(|angle| polar(x, y, size, angle));
            for edge in corners.windows(2) {
                lines.extend(edge.iter().flatten());
            }
            x += size * 1.74;
        }
    }
    lines
}
