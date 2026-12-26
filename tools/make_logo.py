#!/usr/bin/env python3
"""Sakura & Jade premium original logo: sakura blossom + jade dragon-scale wave,
Japan pink + China jade-green, gold ring, Fuji silhouette. Drawn procedurally."""
import math, os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = os.path.expanduser("~/workspace/sakura-jade")
SS = 4  # supersample

def font(size, bold=True):
    for p in ("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
              "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"):
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()

def lerp(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))

def vgrad(w, h, top, bottom):
    img = Image.new("RGB", (w, h))
    d = ImageDraw.Draw(img)
    for y in range(h):
        d.line([(0, y), (w, y)], fill=lerp(top, bottom, y / max(1, h - 1)))
    return img

def petal_points(cx, cy, length, width, angle):
    """Sakura petal: pointed oval with notched tip, rotated by angle (rad, 0=up)."""
    pts = []
    for i in range(41):
        t = i / 40  # 0 base -> 1 tip, right side
        y = -length * t
        x = width * math.sin(math.pi * min(1, t * 1.08)) ** 0.8 * (1 - 0.25 * t)
        pts.append((x, y))
    # notch at tip
    pts.append((width * 0.16, -length * 0.965))
    pts.append((0, -length * 0.90))
    pts.append((-width * 0.16, -length * 0.965))
    for i in range(40, -1, -1):
        t = i / 40
        y = -length * t
        x = -width * math.sin(math.pi * min(1, t * 1.08)) ** 0.8 * (1 - 0.25 * t)
        pts.append((x, y))
    ca, sa = math.cos(angle), math.sin(angle)
    return [(cx + x * ca - y * sa, cy + x * sa + y * ca) for x, y in pts]

def draw_blossom(d, cx, cy, R, alpha=255):
    # outer petals deep pink, inner lighter, gold stamens
    for layer, (scale, col, off) in enumerate([
            (1.0, (232, 84, 138), 0.0), (0.78, (246, 143, 183), math.pi / 5),
            (0.52, (252, 199, 220), 0.0)]):
        for i in range(5):
            a = off + i * 2 * math.pi / 5
            pts = petal_points(cx, cy, R * scale, R * 0.42 * scale, a)
            d.polygon(pts, fill=col + (alpha,))
            # petal vein
            tip = (cx + math.sin(a) * R * scale * 0.88, cy - math.cos(a) * R * scale * 0.88)
            d.line([(cx, cy), tip], fill=(255, 235, 244, alpha), width=max(2, int(R * 0.02)))
    # stamens
    for i in range(10):
        a = i * 2 * math.pi / 10 + 0.3
        x2, y2 = cx + math.sin(a) * R * 0.30, cy - math.cos(a) * R * 0.30
        d.line([(cx, cy), (x2, y2)], fill=(255, 214, 120, alpha), width=max(2, int(R * 0.025)))
        r = R * 0.055
        d.ellipse([x2 - r, y2 - r, x2 + r, y2 + r], fill=(255, 190, 60, alpha))
    r = R * 0.10
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(255, 226, 150, alpha))

def draw_jade_wave(d, cx, cy, R):
    """Jade dragon-scale arc sweeping under the blossom."""
    for row in range(3):
        rr = R * (1.02 - row * 0.16)
        cols = [(16, 122, 96), (24, 158, 122), (52, 196, 152)]
        n = 9 - row
        for i in range(n):
            a = math.radians(18 + i * (144 / max(1, n - 1)) + row * 7)
            x, y = cx + math.cos(a) * rr, cy + math.sin(a) * rr * 0.92
            s = R * (0.30 - row * 0.045)
            # scale: downward arc segment
            d.pieslice([x - s, y - s, x + s, y + s], 0, 180,
                       fill=cols[row] + (255,), outline=(220, 255, 240, 255),
                       width=max(2, int(R * 0.018)))

def emblem(size, bg=True, ring=True):
    S = size * SS
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    if bg:
        base = vgrad(S, S, (10, 18, 42), (6, 42, 44)).convert("RGBA")
        # radial glow
        glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
        gd = ImageDraw.Draw(glow)
        gd.ellipse([S*0.08, S*0.02, S*0.92, S*0.86], fill=(255, 150, 190, 70))
        glow = glow.filter(ImageFilter.GaussianBlur(S * 0.09))
        base.alpha_composite(glow)
        img.alpha_composite(base)
    d = ImageDraw.Draw(img)
    cx, cy, R = S / 2, S * 0.46, S * 0.30
    # Fuji silhouette behind
    fuji = [(cx - R*1.25, cy + R*0.95), (cx - R*0.30, cy - R*1.12),
            (cx + R*0.30, cy - R*1.12), (cx + R*1.25, cy + R*0.95)]
    d.polygon(fuji, fill=(38, 64, 110, 255))
    snow = [(cx - R*0.30, cy - R*1.12), (cx + R*0.30, cy - R*1.12),
            (cx + R*0.52, cy - R*0.72), (cx + R*0.18, cy - R*0.84),
            (cx - R*0.05, cy - R*0.70), (cx - R*0.30, cy - R*0.86),
            (cx - R*0.52, cy - R*0.72)]
    d.polygon(snow, fill=(240, 248, 255, 255))
    # TWIN crest: left half sakura blossom, right half jade dragon
    # jade dragon half (right): scale field + eye + horn + whisker
    dragon = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    dd = ImageDraw.Draw(dragon)
    dd.ellipse([cx - R*1.02, cy - R*1.02, cx + R*1.02, cy + R*1.02], fill=(13, 92, 74, 255))
    for row in range(6):
        for col_i in range(6):
            x = cx - R*0.9 + col_i * R*0.36 + (row % 2) * R*0.18
            y = cy - R*0.95 + row * R*0.34
            sr = R*0.21
            dd.pieslice([x-sr, y-sr, x+sr, y+sr], 0, 180,
                        fill=[(16,122,96),(24,158,122),(52,196,152)][row % 3] + (255,),
                        outline=(220,255,240,255), width=max(2,int(R*0.016)))
    # dragon eye (gold, fierce brow)
    ex, ey = cx + R*0.42, cy - R*0.34
    dd.ellipse([ex-R*0.20, ey-R*0.13, ex+R*0.20, ey+R*0.13], fill=(255,240,200,255))
    dd.ellipse([ex-R*0.07, ey-R*0.11, ex+R*0.07, ey+R*0.11], fill=(20,20,30,255))
    dd.line([(ex-R*0.30, ey-R*0.26), (ex+R*0.28, ey-R*0.10)], fill=(212,164,55,255), width=max(3,int(R*0.07)))
    # horn sweeping back
    dd.polygon([(cx+R*0.22, cy-R*0.72), (cx+R*0.78, cy-R*1.02), (cx+R*0.55, cy-R*0.48)],
               fill=(255,226,150,255))
    # snout + whisker + fang
    dd.arc([cx+R*0.30, cy+R*0.05, cx+R*1.25, cy+R*0.75], 300, 80, fill=(255,226,150,255), width=max(3,int(R*0.045)))
    dd.polygon([(cx+R*0.78, cy+R*0.52), (cx+R*0.90, cy+R*0.52), (cx+R*0.84, cy+R*0.74)],
               fill=(255,255,255,255))
    # mask to right half of crest circle
    mask = Image.new("L", (S, S), 0)
    md = ImageDraw.Draw(mask)
    md.pieslice([cx - R*1.02, cy - R*1.02, cx + R*1.02, cy + R*1.02], -90, 90, fill=255)
    img.paste(dragon, (0, 0), mask)
    # blossom half (left)
    blossom = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    draw_blossom(ImageDraw.Draw(blossom), cx, cy, R)
    mask2 = Image.new("L", (S, S), 0)
    ImageDraw.Draw(mask2).pieslice(
        [cx - R*1.06, cy - R*1.06, cx + R*1.06, cy + R*1.06], 90, 270, fill=255)
    img.paste(blossom, (0, 0), mask2)
    d = ImageDraw.Draw(img)
    # gold centre seam
    d.line([(cx, cy - R*1.02), (cx, cy + R*1.02)], fill=(212,164,55,255), width=max(3,int(S*0.008)))
    # falling petals
    for (fx, fy, fr, fa) in [(0.20, 0.24, 0.045, 0.7), (0.82, 0.30, 0.038, 2.2),
                             (0.74, 0.16, 0.03, 1.4), (0.26, 0.68, 0.032, 2.8)]:
        d.polygon(petal_points(S*fx, S*fy, S*fr, S*fr*0.45, fa),
                  fill=(250, 170, 200, 235))
    if ring:
        for wdt, col in [(0.016, (212, 164, 55)), (0.006, (255, 226, 150))]:
            m = S * 0.035
            d.ellipse([m, m, S - m, S - m], outline=col + (255,),
                      width=max(2, int(S * wdt)))
    return img.resize((size, size), Image.LANCZOS)

def text_center(d, cx, y, text, fnt, fill, spacing=0):
    if spacing:
        widths = [d.textlength(ch, font=fnt) for ch in text]
        total = sum(widths) + spacing * (len(text) - 1)
        x = cx - total / 2
        for ch, w in zip(text, widths):
            d.text((x, y), ch, font=fnt, fill=fill)
            x += w + spacing
        return total
    w = d.textlength(text, font=fnt)
    d.text((cx - w / 2, y), text, font=fnt, fill=fill)
    return w

def banner(w=1920, h=640):
    img = vgrad(w, h, (10, 18, 42), (6, 42, 44)).convert("RGBA")
    glow = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ImageDraw.Draw(glow).ellipse([w*0.02, -h*0.5, w*0.55, h*1.1], fill=(255, 120, 180, 60))
    img.alpha_composite(glow.filter(ImageFilter.GaussianBlur(90)))
    em = emblem(520, bg=False, ring=False)
    img.alpha_composite(em, (70, 60))
    d = ImageDraw.Draw(img)
    text_center(d, w*0.63, h*0.20, "TWIN EMPIRES", font(118), (255, 255, 255, 255), spacing=6)
    text_center(d, w*0.63, h*0.47, "SAKURA & JADE  •  JAPAN — CHINA",
                font(44), (255, 205, 225, 255), spacing=3)
    text_center(d, w*0.63, h*0.63, "24 chapters  •  338 missions  •  4K / 120 fps",
                font(40), (150, 240, 210, 255), spacing=2)
    d.line([(w*0.36, h*0.44), (w*0.90, h*0.44)], fill=(212, 164, 55, 255), width=4)
    return img.convert("RGB")

def splash(w=1920, h=1080):
    img = vgrad(w, h, (10, 18, 42), (6, 42, 44)).convert("RGBA")
    em = emblem(640, bg=False, ring=True)
    img.alpha_composite(em, (w//2 - 320, 90))
    d = ImageDraw.Draw(img)
    text_center(d, w/2, 770, "TWIN EMPIRES", font(96), (255, 255, 255, 255), spacing=8)
    text_center(d, w/2, 895, "SAKURA & JADE  •  JAPAN — CHINA",
                font(38), (255, 205, 225, 255), spacing=4)
    return img.convert("RGB")

def main():
    os.makedirs(os.path.join(ROOT, "res/drawable"), exist_ok=True)
    os.makedirs(os.path.join(ROOT, "screenshots"), exist_ok=True)
    # launcher icon (legacy) + store icon
    emblem(512).save(os.path.join(ROOT, "res/drawable/icon.png"))
    emblem(512).save(os.path.join(ROOT, "logo.png"))
    # adaptive icon: foreground (transparent, safe-zone scaled) + background
    fg = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
    em = emblem(340, bg=False, ring=False)
    fg.alpha_composite(em, (46, 46))
    fg.save(os.path.join(ROOT, "res/drawable/ic_launcher_foreground.png"))
    vgrad(432, 432, (10, 18, 42), (6, 42, 44)).save(
        os.path.join(ROOT, "res/drawable/ic_launcher_background.png"))
    # title-screen logo (transparent) + splash + banner
    emblem(768, bg=False, ring=True).save(os.path.join(ROOT, "assets/logo_title.png"))
    splash().save(os.path.join(ROOT, "screenshots/03-splash-logo.png"))
    banner().save(os.path.join(ROOT, "screenshots/04-logo-banner.png"))
    # launcher-size proof sheet: 192/144/96/72/48 on dark+light
    sheet = Image.new("RGB", (1100, 420), (24, 28, 40))
    d = ImageDraw.Draw(sheet)
    x = 30
    for sz in (192, 144, 96, 72, 48):
        ic = emblem(sz)
        sheet.paste(ic, (x, 60), ic)
        d.text((x, 60 + sz + 14), f"{sz}px", font=font(26), fill=(220, 230, 245))
        x += sz + 46
    sheet.save(os.path.join(ROOT, "screenshots/05-icon-sizes.png"))
    print("logo assets done")

if __name__ == "__main__":
    main()
