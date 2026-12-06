#!/usr/bin/env python3
"""Validate that every TMX warp destination exists before building the game."""

from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

MAP_DIR = Path("android/assets/tilemaps")
MAP_RE = re.compile(r"^targetMapID:\s*(\d+)\s*,\s*warpTargetID:\s*(\d+)\s*$")
TARGET_RE = re.compile(r"^warpTargetID:\s*(\d+)\s*$")


def properties(obj):
    result = {}
    for prop in obj.findall("./properties/property"):
        result[prop.get("name", "")] = prop.get("value", prop.text or "").strip()
    return result


def main():
    maps = {}
    errors = []
    for path in sorted(MAP_DIR.glob("*.tmx")):
        try:
            root = ET.parse(path).getroot()
        except ET.ParseError as exc:
            errors.append(f"{path}: XML inválido: {exc}")
            continue
        maps[int(path.stem)] = root

    if not maps:
        errors.append(f"No se encontraron mapas TMX en {MAP_DIR}")
        return errors

    for map_id, root in sorted(maps.items()):
        for obj in root.findall(".//object"):
            name = obj.get("name", "")
            props = properties(obj)

            if name == "warpField":
                try:
                    target_map = int(props["targetID"])
                    target_field = int(props["targetWarpPointID"])
                except (KeyError, ValueError):
                    errors.append(f"Mapa {map_id}, objeto {obj.get('id', '?')}: warpField sin destino válido")
                    continue
                if target_map not in maps:
                    errors.append(f"Mapa {map_id}: warpField apunta al mapa inexistente {target_map}")
                    continue
                fields = {
                    int(p["fieldID"])
                    for target in maps[target_map].findall(".//object")
                    if target.get("name") == "startField"
                    for p in [properties(target)]
                    if p.get("fieldID", "").isdigit()
                }
                if target_field not in fields:
                    errors.append(
                        f"Mapa {map_id}: warpField apunta al campo {target_field} "
                        f"que no existe en el mapa {target_map}"
                    )

            elif name == "warpStart":
                raw = props.get("WarpStartComponent", "")
                match = MAP_RE.match(raw)
                if not match:
                    errors.append(f"Mapa {map_id}, objeto {obj.get('id', '?')}: WarpStartComponent inválido ({raw})")
                    continue
                target_map, target_id = map(int, match.groups())
                if target_map not in maps:
                    errors.append(f"Mapa {map_id}: warpStart apunta al mapa inexistente {target_map}")
                    continue
                target_ids = set()
                for target in maps[target_map].findall(".//object"):
                    if target.get("name") in ("warpTarget", "startField"):
                        value = properties(target).get("WarpTargetComponent", "")
                        target_match = TARGET_RE.match(value)
                        if target_match:
                            target_ids.add(int(target_match.group(1)))
                if target_id not in target_ids:
                    errors.append(
                        f"Mapa {map_id}: warpStart apunta al warpTarget {target_id} "
                        f"que no existe en el mapa {target_map}"
                    )

    return errors


if __name__ == "__main__":
    problems = main()
    if problems:
        print("\n".join(problems), file=sys.stderr)
        sys.exit(1)
    print("OK: todos los destinos warpField y warpStart existen.")
