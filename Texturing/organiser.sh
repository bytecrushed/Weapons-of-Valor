
#!/usr/bin/env bash
set -euo pipefail

if [[ "${1:-}" == "--undo" ]]; then
    for folder in axe dagger greatsword katana longsword spear sword gauntlets; do
        [[ -d "$folder" ]] || continue

        find "$folder" -maxdepth 1 -type f -exec mv -n -t . -- {} +
        rmdir -- "$folder" 2>/dev/null || true
    done

    echo "Undo complete."
    exit 0
fi

if [[ $# -ne 0 ]]; then
    echo "Usage: $0 [--undo]"
    exit 1
fi

mkdir -p axe dagger greatsword katana longsword spear sword gauntlets

mv -n -- {battleaxe,glaive,greataxe,tomahawk}.png axe/ 2>/dev/null || true
mv -n -- {dagger,butcher,knife,quillon}.png dagger/ 2>/dev/null || true
mv -n -- {greatsword,claymore,executioner_sword,vanguard_sword}.png greatsword/ 2>/dev/null || true
mv -n -- {katana,ninjato,odachi}.png katana/ 2>/dev/null || true
mv -n -- {longsword,machete,scimitar}.png longsword/ 2>/dev/null || true
mv -n -- {javelin,lance,quarterstaff,staff}.png spear/ 2>/dev/null || true
mv -n -- {cutlass,gladius,rapier,saber,sickle}.png sword/ 2>/dev/null || true
mv -n -- {gauntlets,heavy_gauntlets,duelist_gauntlets}.png gauntlets/ 2>/dev/null || true

echo "Weapons organised. Run '$0 --undo' to restore."
