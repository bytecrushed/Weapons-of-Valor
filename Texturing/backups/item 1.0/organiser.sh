
#!/usr/bin/env bash
set -e

mkdir -p axe dagger greatsword katana longsword spear sword gauntlets

mv -n {battleaxe,glaive,greataxe,tomahawk}.png axe/
mv -n {dagger,butcher,knife,quillon}.png dagger/
mv -n {greatsword,claymore,executioner_sword,vanguard_sword}.png greatsword/
mv -n {katana,ninjato,odachi}.png katana/
mv -n {longsword,machete,scimitar}.png longsword/
mv -n {javelin,lance,quarterstaff,staff}.png spear/
mv -n {cutlass,gladius,rapier,saber,sickle}.png sword/
mv -n {gauntlets,heavy_gauntlets,duelist_gauntlets}.png gauntlets/

echo "Weapons organised."
