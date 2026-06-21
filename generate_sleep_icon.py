#!/usr/bin/env python3
"""Generate sleep culture app icon for '睡了么'."""
import struct
import zlib
import math

def create_png(width, height, color_fn):
    raw = b''
    for y in range(height):
        raw += b'\x00'
        for x in range(width):
            r, g, b, a = color_fn(x, y, width, height)
            raw += bytes([r, g, b, a])
    def chunk(ctype, data):
        c = ctype + data
        return struct.pack('>I', len(data)) + c + struct.pack('>I', zlib.crc32(c) & 0xffffffff)
    png = b'\x89PNG\r\n\x1a\n'
    png += chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
    png += chunk(b'IDAT', zlib.compress(raw))
    png += chunk(b'IEND', b'')
    return png

def sleep_icon(x, y, w, h):
    cx, cy = w // 2, h // 2
    # Background: deep navy blue with rounded corners
    border = 4
    corner_r = border + 2
    corners = [(border, border), (w-border, border), (border, h-border), (w-border, h-border)]
    for corner in corners:
        if math.sqrt((x - corner[0])**2 + (y - corner[1])**2) > corner_r:
            if (x < border and y < border) or (x >= w-border and y < border) or (x < border and y >= h-border) or (x >= w-border and y >= h-border):
                return (0, 0, 0, 0)
    dist = math.sqrt((x - cx)**2 + (y - cy)**2)
    max_dist = math.sqrt(cx**2 + cy**2)
    t = dist / max_dist
    bg_r = int(15 - t * 8)
    bg_g = int(18 - t * 8)
    bg_b = int(45 - t * 15)

    # Moon shape (crescent)
    moon_cx = int(w * 0.5)
    moon_cy = int(h * 0.38)
    moon_r = int(w * 0.22)
    moon_dist = math.sqrt((x - moon_cx)**2 + (y - moon_cy)**2)
    # Crescent: full moon minus offset circle
    cut_cx = moon_cx + int(moon_r * 0.4)
    cut_cy = moon_cy - int(moon_r * 0.2)
    cut_dist = math.sqrt((x - cut_cx)**2 + (y - cut_cy)**2)
    if moon_dist < moon_r and cut_dist > moon_r * 0.7:
        # Golden moon
        moon_t = (x - (moon_cx - moon_r)) / max(1, moon_r * 2)
        highlight = max(0, 1 - abs(moon_t - 0.4) * 2) * 0.3
        r = min(255, int(255 * (0.7 + highlight)))
        g = min(255, int(220 * (0.7 + highlight)))
        b = min(255, int(150 * (0.6 + highlight)))
        if moon_dist > moon_r - 2:
            r, g, b = int(r * 0.6), int(g * 0.5), int(b * 0.4)
        return (r, g, b, 255)

    # Stars (small golden dots)
    stars = [(0.15, 0.2), (0.8, 0.15), (0.75, 0.7), (0.2, 0.75), (0.85, 0.45), (0.1, 0.5)]
    for sx, sy in stars:
        star_x = int(w * sx)
        star_y = int(h * sy)
        star_r = int(w * 0.02)
        star_dist = math.sqrt((x - star_x)**2 + (y - star_y)**2)
        if star_dist < star_r:
            alpha = int(200 * (1 - star_dist / star_r))
            return (255, 255, 200, alpha)

    # Zzz letters (sleeping)
    zzz_cx = int(w * 0.72)
    zzz_cy = int(h * 0.65)
    for i, offset in enumerate([(0, 0), (-4, -8), (-8, -16)]):
        zx = zzz_cx + offset[0]
        zy = zzz_cy + offset[1]
        z_size = 6 - i
        if abs(x - zx) < z_size and abs(y - zy) < z_size:
            alpha = int(180 - i * 40)
            return (180, 160, 220, alpha)

    # Bed/pillow shape (bottom)
    bed_top = int(h * 0.72)
    bed_bottom = int(h * 0.85)
    bed_left = int(w * 0.2)
    bed_right = int(w * 0.8)
    if bed_left <= x <= bed_right and bed_top <= y <= bed_bottom:
        bed_t = (x - bed_left) / max(1, bed_right - bed_left)
        highlight = max(0, 1 - abs(bed_t - 0.3) * 2) * 0.2
        r = int(100 * (0.6 + highlight))
        g = int(80 * (0.6 + highlight))
        b = int(140 * (0.6 + highlight))
        if y - bed_top < 3:
            r, g, b = int(r * 0.7), int(g * 0.6), int(b * 0.8)
        return (r, g, b, 255)

    return (bg_r, bg_g, bg_b, 255)

sizes = {'mdpi': 48, 'hdpi': 72, 'xhdpi': 96, 'xxhdpi': 144, 'xxxhdpi': 192}
output_dir = '/root/sleep-tracker/android/app/src/main/res'
import os

for density, size in sizes.items():
    png_data = create_png(size, size, sleep_icon)
    path = os.path.join(output_dir, f'mipmap-{density}', 'ic_launcher.png')
    with open(path, 'wb') as f:
        f.write(png_data)
    print(f'Created {path} ({size}x{size}, {len(png_data)} bytes)')
    path_round = os.path.join(output_dir, f'mipmap-{density}', 'ic_launcher_round.png')
    with open(path_round, 'wb') as f:
        f.write(png_data)

print('\nAll sleep icons generated!')
