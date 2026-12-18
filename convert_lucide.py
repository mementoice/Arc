import urllib.request
import re
import xml.etree.ElementTree as ET

# Icon mapping: name -> Lucide SVG file name
ICON_MAP = {
    "house": "house.svg",
    "bookmark": "bookmark.svg",
    "settings": "settings.svg",
    "clock": "clock.svg",
    "trash": "trash.svg",
    "share": "share-2.svg",
    "arrow_left": "arrow-left.svg",
    "type": "type.svg",
    "palette": "palette.svg",
    "x": "x.svg",
    "check": "check.svg",
    "search": "search.svg",
    "clipboard_paste": "clipboard-paste.svg",
    "alert_circle": "circle-alert.svg",
    "book_open": "book-open.svg",
    "sun": "sun.svg",
    "moon": "moon.svg",
    "monitor": "monitor.svg",
    "book": "book.svg",
    "zoom_in": "zoom-in.svg",
    "zoom_out": "zoom-out.svg",
    "arrow_up_down": "arrow-up-down.svg",
    "space": "space.svg",
    "baseline": "baseline.svg",
    "paintbrush": "paintbrush.svg",
    "chevron_up": "chevron-up.svg",
    "chevron_down": "chevron-down.svg",
    "menu": "menu.svg",
    "sparkles": "sparkles.svg"
}

def svg_to_vector_drawable(svg_content, icon_name):
    # Lucide SVGs are 24x24, stroke="currentColor", stroke-width="2", stroke-linecap="round", stroke-linejoin="round"
    root = ET.fromstring(svg_content)
    
    paths_xml = []
    
    for child in root:
        tag = child.tag.split('}')[-1] # strip namespace
        
        if tag == 'path':
            d = child.attrib.get('d', '')
            paths_xml.append(f'''    <path
        android:pathData="{d}"
        android:strokeColor="#FF000000"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />''')
        elif tag == 'circle':
            cx = float(child.attrib.get('cx', '0'))
            cy = float(child.attrib.get('cy', '0'))
            r = float(child.attrib.get('r', '0'))
            # Approximate circle as two arcs
            d = f"M {cx-r},{cy} A {r},{r} 0 1,0 {cx+r},{cy} A {r},{r} 0 1,0 {cx-r},{cy}"
            paths_xml.append(f'''    <path
        android:pathData="{d}"
        android:strokeColor="#FF000000"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />''')
        elif tag == 'line':
            x1 = child.attrib.get('x1', '0')
            y1 = child.attrib.get('y1', '0')
            x2 = child.attrib.get('x2', '0')
            y2 = child.attrib.get('y2', '0')
            d = f"M {x1},{y1} L {x2},{y2}"
            paths_xml.append(f'''    <path
        android:pathData="{d}"
        android:strokeColor="#FF000000"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />''')
        elif tag == 'rect':
            x = float(child.attrib.get('x', '0'))
            y = float(child.attrib.get('y', '0'))
            w = float(child.attrib.get('width', '0'))
            h = float(child.attrib.get('height', '0'))
            rx = float(child.attrib.get('rx', '0'))
            ry = float(child.attrib.get('ry', rx))
            if rx == 0 and ry == 0:
                d = f"M {x},{y} h {w} v {h} h {-w} Z"
            else:
                d = f"M {x+rx},{y} h {w-2*rx} a {rx},{ry} 0 0 1 {rx},{ry} v {h-2*ry} a {rx},{ry} 0 0 1 {-rx},{ry} h {-(w-2*rx)} a {rx},{ry} 0 0 1 {-rx},{-ry} v {-(h-2*ry)} a {rx},{ry} 0 0 1 {rx},{-ry} Z"
            paths_xml.append(f'''    <path
        android:pathData="{d}"
        android:strokeColor="#FF000000"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />''')
        elif tag == 'polyline' or tag == 'polygon':
            points = child.attrib.get('points', '').strip().split()
            pts = []
            for p in points:
                if ',' in p:
                    pts.extend(p.split(','))
                else:
                    pts.append(p)
            if len(pts) >= 2:
                d = f"M {pts[0]},{pts[1]}"
                for i in range(2, len(pts), 2):
                    d += f" L {pts[i]},{pts[i+1]}"
                if tag == 'polygon':
                    d += " Z"
                paths_xml.append(f'''    <path
        android:pathData="{d}"
        android:strokeColor="#FF000000"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />''')

    body = "\n".join(paths_xml)
    vector_xml = f'''<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
{body}
</vector>'''
    return vector_xml

base_url = "https://raw.githubusercontent.com/lucide-icons/lucide/main/icons/"

for key, svg_file in ICON_MAP.items():
    url = base_url + svg_file
    try:
        req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
        with urllib.request.urlopen(req) as resp:
            svg_content = resp.read().decode("utf-8")
            vector_xml = svg_to_vector_drawable(svg_content, key)
            out_file = f"app/src/main/res/drawable/lucide_{key}.xml"
            with open(out_file, "w", encoding="utf-8") as f:
                f.write(vector_xml)
            print(f"Generated {out_file}")
    except Exception as e:
        print(f"Error {key}: {e}")

