#!/usr/bin/env python3
"""
Generates the twelve cat chess pieces (res/drawable/cat_{w,b}_{king,...}.xml).

    python3 tools/generate_cat_pieces.py [preview.svg]

Every piece is a cat bust on a small pedestal. What makes it a PIECE and not just a cat
is the headgear, and each type has its own silhouette so that they stay apart at
24 dp (the captured row) just as at board size:

    king    tall gold crown with a cross on top
    queen   lower gold crown with pearls on the points, lashes, pink bow
    rook    stone turret with battlements
    bishop  pointed violet mitre with a gold cross
    knight  steel helmet with a visor slit and a red plume
    pawn    no headgear, smaller and lower - the plain cat

The two sides differ by fur: white = cream cat, black = dark cat with glowing eyes.
Drawn in a 100x100 box; the same layer data feeds the vector drawables and the preview.
The art is original to this project (Apache-2.0 like the rest).
"""
import pathlib, sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "android-app/app/src/main/res/drawable"

LINE = "#1E1E24"
GOLD, GOLD_D = "#F5C542", "#B8860B"
PINK = "#F28CA0"
STONE, STONE_D = "#A9AEB8", "#6F7480"
STEEL, STEEL_D = "#C9D1DC", "#7B8594"
VIOLET, VIOLET_D = "#8E5CC8", "#5B3A8C"
RED = "#D8433B"

FUR = {"w": ("#FFF6E6", "#E8D5B5"), "b": ("#3A3A44", "#24242B")}  # fur, shade


def circle(cx, cy, r):
    return f"M{cx - r},{cy} a{r},{r} 0 1,0 {2 * r},0 a{r},{r} 0 1,0 {-2 * r},0 Z"


def ellipse(cx, cy, rx, ry):
    return f"M{cx - rx},{cy} a{rx},{ry} 0 1,0 {2 * rx},0 a{rx},{ry} 0 1,0 {-2 * rx},0 Z"


def F(d, c, a=1.0):
    return ("fill", d, c, a, 0)


def S(d, c, w=2.4, a=1.0):
    return ("stroke", d, c, a, w)


def FS(d, fill, line=LINE, w=2.4):
    return [F(d, fill), S(d, line, w)]


def cat(side, dy, scale):
    """Pedestal, body and head. dy/scale shrink the pawn."""
    fur, shade = FUR[side]
    out = []
    # pedestal
    out += FS("M20,95 L20,89 Q20,86 24,86 L76,86 Q80,86 80,89 L80,95 Z", fur if side == "w" else shade)
    # body (chest) - sits on the pedestal
    out += FS("M30,86 Q28,72 36,66 L64,66 Q72,72 70,86 Z", fur)
    out += [F("M44,66 L56,66 L50,86 Z", shade, 0.55)]
    # ears (the headgear is drawn over them)
    for e in ("M27,56 L21,28 L44,42 Z", "M73,56 L79,28 L56,42 Z"):
        out += FS(e, fur)
    for e in ("M28,50 L25,34 L38,43 Z", "M72,50 L75,34 L62,43 Z"):
        out += [F(e, PINK)]
    # head
    head = ellipse(50, 56, 27, 21)
    out += FS(head, fur)
    # eyes, nose, mouth, whiskers
    if side == "w":
        for cx in (40, 60):
            out += [F(circle(cx, 53, 4.6), LINE), F(circle(cx + 1.6, 51.4, 1.5), "#FFFFFF")]
    else:
        for cx in (40, 60):
            out += [F(circle(cx, 53, 4.9), "#C8F060"), F(ellipse(cx, 53, 1.7, 4.2), LINE),
                    F(circle(cx + 1.6, 51.4, 1.3), "#FFFFFF")]
    out += [F("M46.5,60 L53.5,60 L50,64 Z", PINK), S("M50,64 Q50,68 45.5,68", LINE, 1.6),
            S("M50,64 Q50,68 54.5,68", LINE, 1.6)]
    for w in ("M30,62 L16,59", "M30,65 L16,67", "M70,62 L84,59", "M70,65 L84,67"):
        out += [S(w, LINE if side == "w" else "#D9D9E0", 1.3, 0.8)]
    return out


def king():
    crown = "M31,38 L28,12 L40,24 L50,8 L60,24 L72,12 L69,38 Z"
    l = FS(crown, GOLD)
    l += [S("M31,33 L69,33", GOLD_D, 2.0)]
    l += [F(circle(40, 33, 2.4), RED), F(circle(50, 33, 2.4), "#4C8DF0"), F(circle(60, 33, 2.4), RED)]
    l += [S("M50,8 L50,-1", LINE, 5.6), S("M50,8 L50,-1", GOLD, 3.0), S("M45.5,3.5 L54.5,3.5", LINE, 5.6),
          S("M45.5,3.5 L54.5,3.5", GOLD, 3.0)]
    return l


def queen():
    crown = "M32,38 L30,18 L40,28 L50,14 L60,28 L70,18 L68,38 Z"
    l = FS(crown, GOLD)
    l += [S("M32,33 L68,33", GOLD_D, 2.0)]
    for cx, cy in ((30, 15), (50, 11), (70, 15)):
        l += [F(circle(cx, cy, 4.2), "#FFFFFF"), S(circle(cx, cy, 4.2), LINE, 1.8)]
    l += [F(circle(50, 33, 2.6), "#E0457B")]
    return l


def queen_extras(side):
    """Lashes and a pink bow at the chest - the queen reads as female at a glance."""
    l = [S("M34,50 L31,46", LINE, 1.8), S("M36,48.5 L35,44", LINE, 1.8),
         S("M66,50 L69,46", LINE, 1.8), S("M64,48.5 L65,44", LINE, 1.8)]
    bow = "M50,82 L40,77.5 L40,86 Z"
    bow2 = "M50,82 L60,77.5 L60,86 Z"
    l += FS(bow, "#E0457B", LINE, 1.8) + FS(bow2, "#E0457B", LINE, 1.8) + [F(circle(50, 82, 2.4), "#B02A5C")]
    return l


def rook():
    tower = ("M32,38 L33,12 L40,12 L40,18 L45,18 L45,12 L55,12 L55,18 L60,18 L60,12 L67,12 L68,38 Z")
    l = FS(tower, STONE)
    l += [S("M33,22 L67,22", STONE_D, 1.6), S("M33,30 L67,30", STONE_D, 1.6),
          S("M44,22 L44,30", STONE_D, 1.6), S("M58,22 L58,30", STONE_D, 1.6),
          S("M38,30 L38,38", STONE_D, 1.6), S("M52,30 L52,38", STONE_D, 1.6), S("M62,30 L62,38", STONE_D, 1.6)]
    return l


def bishop():
    mitre = "M50,4 Q71,18 68,38 L32,38 Q29,18 50,4 Z"
    l = FS(mitre, VIOLET)
    l += [S("M50,10 Q60,22 58,38", VIOLET_D, 1.6, 0.8)]
    l += [S("M50,14 L50,32", LINE, 5.0), S("M42,23 L58,23", LINE, 5.0),
          S("M50,14 L50,32", GOLD, 3.0), S("M42,23 L58,23", GOLD, 3.0)]
    l += [F(circle(50, 4, 3.4), GOLD), S(circle(50, 4, 3.4), LINE, 1.6)]
    l += [S("M31,37 L69,37", GOLD, 3.2)]
    return l


def knight():
    # dome + a cheek-guard on both sides, plume sweeping back to the right
    plume = "M56,16 Q76,2 88,22 Q76,16 66,26 Z"
    helmet = "M30,40 Q30,10 50,10 Q70,10 70,40 L63,40 L63,34 L37,34 L37,40 Z"
    l = FS(plume, RED)
    l += FS(helmet, STEEL)
    l += [S("M37,27 L63,27", LINE, 3.0), S("M50,10 L50,27", STEEL_D, 1.6)]
    l += [F("M38,29 L62,29 L62,33 L38,33 Z", LINE, 0.55)]
    return l


def pawn_extras(side):
    return []


HEADGEAR = {"king": king, "queen": queen, "rook": rook, "bishop": bishop, "knight": knight}


def piece(side, name):
    if name == "pawn":
        # smaller and lower: the plain cat, scaled about the bottom centre
        layers = cat(side, 0, 1)
        return [("scale", 0.8)] + layers
    layers = cat(side, 0, 1)
    gear = HEADGEAR[name]()
    if name == "queen":
        layers += queen_extras(side)
    return layers + gear


def xml(layers, name, side):
    scale = 1.0
    if layers and layers[0][0] == "scale":
        scale = layers[0][1]
        layers = layers[1:]
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           f"<!-- Cat {name}, {'white' if side == 'w' else 'black'} side. Generated by "
           "tools/generate_cat_pieces.py - edit that, not this file. -->",
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           '    android:width="45dp" android:height="45dp"',
           '    android:viewportWidth="100" android:viewportHeight="100">']
    if scale != 1.0:
        # scale about the bottom centre (50, 95)
        out.append(f'  <group android:scaleX="{scale}" android:scaleY="{scale}" '
                   f'android:pivotX="50" android:pivotY="95">')
    for kind, d, c, a, w in layers:
        if kind == "fill":
            alpha = f'\n        android:fillAlpha="{a}"' if a != 1.0 else ""
            out.append(f'    <path android:pathData="{d}"\n        android:fillColor="{c}"{alpha} />')
        else:
            alpha = f'\n        android:strokeAlpha="{a}"' if a != 1.0 else ""
            out.append(f'    <path android:pathData="{d}"\n        android:strokeColor="{c}"{alpha}\n'
                       f'        android:strokeWidth="{w}"\n        android:strokeLineCap="round"\n'
                       f'        android:strokeLineJoin="round" />')
    if scale != 1.0:
        out.append("  </group>")
    out.append("</vector>")
    return "\n".join(out) + "\n"


def svg_group(layers, tx):
    scale = 1.0
    if layers and layers[0][0] == "scale":
        scale = layers[0][1]
        layers = layers[1:]
    g = [f'<g transform="translate({tx},0)"><rect width="100" height="100" fill="{"#EEE"}"/>']
    if scale != 1.0:
        g.append(f'<g transform="translate(50,95) scale({scale}) translate(-50,-95)">')
    for kind, d, c, a, w in layers:
        if kind == "fill":
            g.append(f'<path d="{d}" fill="{c}" fill-opacity="{a}"/>')
        else:
            g.append(f'<path d="{d}" fill="none" stroke="{c}" stroke-opacity="{a}" stroke-width="{w}" '
                     'stroke-linecap="round" stroke-linejoin="round"/>')
    if scale != 1.0:
        g.append("</g>")
    g.append("</g>")
    return "".join(g)


def main():
    names = ["king", "queen", "rook", "bishop", "knight", "pawn"]
    sheet = []
    for row, side in enumerate("wb"):
        for col, n in enumerate(names):
            layers = piece(side, n)
            (OUT / f"cat_{side}_{n}.xml").write_text(xml(layers, n, side))
            sheet.append(f'<g transform="translate(0,{row * 100})">{svg_group(layers, col * 100)}</g>')
    if len(sys.argv) > 1:
        pathlib.Path(sys.argv[1]).write_text(
            '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 -10 600 220" width="1800" height="660">'
            '<rect x="0" y="-10" width="600" height="220" fill="#d9c9a0"/>' + "".join(sheet) + "</svg>")


main()
