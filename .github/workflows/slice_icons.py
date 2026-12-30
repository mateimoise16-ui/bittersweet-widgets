
import os, shutil
from collections import deque

def strip_white_border(im, lum=175, sat=40):
    im = im.convert("RGBA")
    w, h = im.size
    px = im.load()
    q = deque()
    seen = set()

    def is_removable(r, g, b, a):
        if a < 40:
            return True
        hi, lo = max(r, g, b), min(r, g, b)
        return lo >= lum and (hi - lo) <= sat

    for x in range(w):
        for y in (0, h - 1):
            if is_removable(*px[x, y]):
                q.append((x, y))
                seen.add((x, y))
    for y in range(h):
        for x in (0, w - 1):
            if (x, y) not in seen and is_removable(*px[x, y]):
                q.append((x, y))
                seen.add((x, y))

    while q:
        x, y = q.popleft()
        px[x, y] = (0, 0, 0, 0)
        for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
            if 0 <= nx < w and 0 <= ny < h and (nx, ny) not in seen:
                if is_removable(*px[nx, ny]):
                    seen.add((nx, ny))
                    q.append((nx, ny))
    return im
from collections import deque
from PIL import Image, ImageFilter

src = "app/src/main/res/drawable/Duck-ai-image-2026-12-29-16-43.jpeg"
tmp = "/tmp/sheet.jpg"
shutil.move(src, tmp)

im = Image.open(tmp).convert("RGBA")
W, H = im.size

def clear_outer_checker(crop):
    cw, ch = crop.size
    px = crop.load()
    seen = bytearray(cw * ch)
    q = deque()
    for x in range(cw):
        q.append((x, 0))
        q.append((x, ch - 1))
    for y in range(ch):
        q.append((0, y))
        q.append((cw - 1, y))
    while q:
        x, y = q.popleft()
        idx = y * cw + x
        if seen[idx]:
            continue
        seen[idx] = 1
        r, g, b, a = px[x, y]
        sat = max(r, g, b) - min(r, g, b)
        lum = (r + g + b) / 3.0
        if a == 0 or (sat < 26 and lum >= 165):
            px[x, y] = (0, 0, 0, 0)
            if x > 0: q.append((x - 1, y))
            if x + 1 < cw: q.append((x + 1, y))
            if y > 0: q.append((x, y - 1))
            if y + 1 < ch: q.append((x, y + 1))
    return crop

def add_contact_bevel(icon, gap=2, ring=7):
pad = gap + ring + 4
base = Image.new("RGBA", (icon.width + pad * 2, icon.height + pad * 2), (0, 0, 0, 0))
base.paste(icon, (pad, pad), icon)
bw, bh = base.size
alpha = base.split()[3].point(lambda v: 255 if v > 210 else 0)
alpha = alpha.filter(ImageFilter.MinFilter(3)).filter(ImageFilter.MaxFilter(3))
base.putalpha(base.split()[3].point(lambda v: 0 if v <= 210 else v).filter(ImageFilter.MinFilter(3)))

inner_mask = alpha.filter(ImageFilter.MaxFilter(gap * 2 + 1))
outer_mask = alpha.filter(ImageFilter.MaxFilter((gap + ring) * 2 + 1))

# Vertical glossy white-to-silver gradient matching bs_phone.png's frame
grad = Image.new("RGBA", (bw, bh), (0, 0, 0, 0))
gpx = grad.load()
for y in range(bh):
    t = y / max(1, bh - 1)
    if t < 0.5:
        k = t / 0.5
        v = int(252 - 34 * k)
    else:
        k = (t - 0.5) / 0.5
        v = int(218 + 20 * k)
    for x in range(bw):
        gpx[x, y] = (v, min(255, v + 2), v, 255)

out = Image.new("RGBA", (bw, bh), (0, 0, 0, 0))

out.paste(grad, (0, 0), outer_mask)
dark_seam = Image.new("RGBA", (bw, bh), (20, 26, 20, 255))
out.paste(dark_seam, (0, 0), inner_mask)
out.alpha_composite(base)
return out

needs_outline = {
"bs_gmail.png",
"bs_messages.png",
"bs_whatsapp.png",
"bs_myfiles.png",
"bs_settings.png",
}

slots = [
("bs_gmail.png",    0.03,  0.11, 0.35, 0.39),
("bs_messages.png", 0.355, 0.11, 0.63, 0.39),
("bs_whatsapp.png", 0.635, 0.11, 0.94, 0.39),
("bs_myfiles.png",  0.03,  0.40, 0.35, 0.68),
("bs_phone.png",    0.32,  0.40, 0.64, 0.68),
("bs_settings.png", 0.61,  0.40, 0.94, 0.68),
("bs_camera.png",   0.17,  0.66, 0.47, 0.95),
("bs_opera.png",    0.47,  0.66, 0.78, 0.95),
]

out_dir = "app/src/main/res/drawable"
for name, x0, y0, x1, y1 in slots:
crop = im.crop((int(x0 * W), int(y0 * H), int(x1 * W), int(y1 * H)))
crop = clear_outer_checker(crop)
crop = strip_white_border(crop)
bbox = crop.getbbox()
if bbox:
    crop = crop.crop(bbox)

cw, ch = crop.size
side = max(cw, ch) + 12
canvas = Image.new("RGBA", (side, side), (0, 0, 0, 0))
canvas.paste(crop, ((side - cw) // 2, (side - ch) // 2))
