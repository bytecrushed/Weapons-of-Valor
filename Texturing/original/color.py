
import subprocess
import shutil
from pathlib import Path

# --------------------------------------------------
# SETTINGS
# --------------------------------------------------

INPUT_FOLDER = Path("original")
OUTPUT_FOLDER = Path("recoloured")

MAGICK = shutil.which("magick") or shutil.which("convert")

if not MAGICK:
    raise RuntimeError(
        "ImageMagick was not found. Install it and make sure "
        "'magick' or 'convert' is available in PATH."
    )


# --------------------------------------------------
# ORIGINAL SOURCE COLOURS
# Darkest to lightest
# --------------------------------------------------

SOURCE_COLOURS = [
    "#2A2A2A",
    "#555555",
    "#7F7F7F",
    "#AAAAAA",
    "#D4D4D4",
    "#FFFFFF",
]

SOURCE_STICK_COLOURS = [
    "#1E0E04",
    "#381812",
    "#7A4E2C",
    "#A36430",
]

METAL_PALETTES = {
    # =========================================================================
    # 1. DIRECT COMPLEMENTARY SHIFTS (BLUE/INDIGO -> HOT ORANGE/GOLD/YELLOW)
    # The green bridge is cut out; midtones pass through neutral smoky grey
    # into distinct warm ochres, pumpkins, and golds.
    # =========================================================================

    # Inky navy shadow -> slate violet -> smoky taupe -> radiant butter-gold
    "navy_to_warm_gold": [
        "#0D131C", "#182230", "#2C3442",
        "#4B4C4C", "#7C775E", "#F0E4AD"
    ],

    # Deep cobalt shadow -> cool violet-grey -> toasted umber -> fire amber
    "cobalt_to_amber": [
        "#0E1424", "#1B243B", "#31364B",
        "#534B4B", "#856A54", "#EDB87C"
    ],

    # Dark lapis black -> muted denim -> warm sepia -> glowing apricot
    "lapis_to_apricot": [
        "#101221", "#1E2238", "#353648",
        "#564E4D", "#896E60", "#F0BA95"
    ],

    # Deep twilight blue -> moody steel -> sand-taupe -> raw canary yellow
    "twilight_to_canary": [
        "#0F1722", "#1C293C", "#333E4D",
        "#4E504F", "#7F7E58", "#F6EE80"
    ],

    # Blue-black iron shadow -> violet-charcoal -> dried clay -> antique brass
    "blue_iron_to_brass": [
        "#0E1018", "#1B1D2C", "#303241",
        "#4E4A47", "#7D6F52", "#E8D08B"
    ],

    # =========================================================================
    # 2. VIOLET, PURPLE & PLUM -> PALE GOLD, YELLOW & PEACH
    # Deep cool magentas/purples rising into warm champagne and yellow speculars
    # =========================================================================

    # Deep imperial purple -> dark amethyst -> warm grey -> sharp sulfur gold
    "amethyst_to_sulfur": [
        "#140E1B", "#261A33", "#3F2E4F",
        "#574D59", "#827E5C", "#EFEA8A"
    ],

    # Blackened plum shadow -> dusty rose iron -> warm tan -> bright champagne
    "plum_to_champagne": [
        "#150F16", "#271B28", "#423140",
        "#5D4D55", "#897669", "#EDE2C7"
    ],

    # Nightshade violet -> smoky mauve -> terracotta -> pale peach-cream
    "nightshade_to_peach": [
        "#130F1A", "#241B2E", "#3D3145",
        "#5B494F", "#8B6B67", "#F3C5BA"
    ],

    # Midnight indigo-purple -> soot violet -> ochre brown -> rich maize gold
    "indigo_to_maize": [
        "#12101F", "#201E35", "#38364F",
        "#574E4E", "#8A794E", "#F7DF79"
    ],

    # =========================================================================
    # 3. BURNT WARM TO COLD SKY/CYAN (ORANGE/RED/BROWN -> ICE BLUE)
    # Fire scale, tempered steel, and quenched iron without murky olive midtones
    # =========================================================================

    # Roasted coffee bean -> warm cinnamon -> cool steel -> chalky zinc-sky
    "roasted_umber_to_sky": [
        "#18110D", "#302016", "#483733",
        "#525763", "#6E839B", "#C0E1F4"
    ],

    # Blood iron shadow -> rust terracotta -> neutral slate -> glacier cyan
    "rust_to_glacier": [
        "#1C0F0E", "#351B17", "#4D3430",
        "#525762", "#6E869E", "#B8E3F2"
    ],

    # Dark mahogany core -> warm walnut -> dusty lavender -> electric arctic
    "mahogany_to_arctic": [
        "#1A1014", "#311F24", "#4A3B43",
        "#555567", "#747EA2", "#C9E2FB"
    ],

    # Scorched leather brown -> dried umber -> mist blue -> bright ice
    "scorched_to_ice": [
        "#16120E", "#2B2118", "#443936",
        "#515967", "#6E87A5", "#CEEBFA"
    ],

    # =========================================================================
    # 4. REDS, COPPER & CORAL -> MINT & TURQUOISE PATINA
    # High-contrast hue split: hot reds/pinks shifting directly across into green/cyan
    # =========================================================================

    # Deep wine-red copper -> crimson umber -> muted taupe -> powdery aqua
    "wine_to_aqua_patina": [
        "#190C11", "#33161F", "#4B2C33",
        "#4B4A4B", "#597E7E", "#A4EDE7"
    ],

    # Burnt terracotta copper -> salmon dust -> neutral slate -> mint verdigris
    "terracotta_to_mint": [
        "#1A0E0B", "#321912", "#4D3025",
        "#4F4D4A", "#5D7E6C", "#ADEBBE"
    ],

    # Ruby heat bloom -> hot coral -> cool zinc -> neon turquoise flash
    "ruby_to_turquoise": [
        "#1B0B13", "#361421", "#542431",
        "#514B53", "#517E86", "#8EF4EB"
    ],

    # =========================================================================
    # 5. COOL GREYS, CHARCOALS & VIOLET BLACKS (SLATE & SILVER SPAN)
    # Strictly zero greens/olives: true cold neuters, graphite, and purplish blacks
    # =========================================================================

    # Pure neutral carbon shadow -> ash grey -> silver mid -> blazing white
    "neutral_carbon_to_white": [
        "#121213", "#222224", "#37373A",
        "#525256", "#7C7C83", "#F2F3F7"
    ],

    # Deep violet-slate -> smoky iris -> cold silver-grey -> arctic chrome
    "violet_slate_to_chrome": [
        "#14121B", "#22202E", "#373546",
        "#535263", "#7D7C92", "#E3E4F4"
    ],

    # Steel navy shadow -> muted denim grey -> platinum sheen -> crisp white
    "navy_slate_to_platinum": [
        "#10141C", "#1D232F", "#323A48",
        "#4E5766", "#788394", "#E4E9F2"
    ],

    # Soot black -> graphite -> cold pencil lead -> high-specular tin
    "graphite_to_tin": [
        "#111114", "#202025", "#35353C",
        "#50505A", "#7B7B87", "#DCE0EB"
    ],

    # Warm charcoal -> smoky pewter -> neutral aluminum -> clean specular
    "smoke_to_aluminum": [
        "#141312", "#252322", "#3A3836",
        "#565452", "#82807D", "#EBEAE6"
    ],

    # =========================================================================
    # 6. WARM TANNED BLACKS, GOLDS & BRONZES
    # Rich espresso, chocolate, and yellow-brass (no green cast)
    # =========================================================================

    # Dark bitter cocoa -> roasted chestnut -> warm bronze -> bright gold
    "cocoa_to_rich_gold": [
        "#160F09", "#2B1D11", "#46331D",
        "#68512C", "#9A8043", "#FBE37B"
    ],

    # Deep coffee shadow -> dark caramel -> antique brass -> pale lemon yellow
    "caramel_to_lemon_brass": [
        "#171109", "#2E2111", "#49381A",
        "#6E5828", "#A0883E", "#FAEA7F"
    ],

    # Black-red shadow -> warm auburn iron -> copper rose -> pale champagne
    "auburn_to_champagne": [
        "#180E0F", "#2E1B1B", "#493130",
        "#694E4B", "#997A73", "#F0DFD7"
    ],
    # =========================================================================
    # 1. CROSS-TEMPERATURE STEELS, IRONS & BLACKS (BLUE/INDIGO -> WARM OCHRE/AMBER/GOLD)
    # Heavy undertone shift: deep cold blues/violets climbing to warm zinc/brass/gold highlights
    # =========================================================================

    # Deep ink-navy shadow sweeping across desaturated grey into a pale brassy zinc glare
    "ink_to_zinc_bloom": [
        "#0E141C", "#1B2430", "#334149",
        "#5D645E", "#96947B", "#DBD7AE"
    ],

    # Cold steel-blue base warming up through neutral slate into a champagne highlight
    "blue_steel_to_champagne": [
        "#111823", "#222F3E", "#3F4F5B",
        "#697576", "#A1A494", "#E4E3CB"
    ],

    # Blackened navy shadow rising into a weathered sulfur/pyrite sheen
    "black_iron_to_pyrite": [
        "#0F1318", "#1A2328", "#333E3B",
        "#596452", "#8E9374", "#D5D8A5"
    ],

    # Deep violet-slate shadow blooming into an antique pale-gold rim light
    "midnight_slate_to_gold": [
        "#14131F", "#242533", "#41444E",
        "#6B6C6C", "#9F9E8E", "#E3DEBA"
    ],

    # Cold gunmetal fading across weathered lead into raw flaxen amber
    "cold_gunmetal_to_amber": [
        "#10161C", "#1E2A32", "#3A474A",
        "#646960", "#9A9578", "#DDCFA1"
    ],

    # Deep oceanic teal-black shadow lifting to a warm sandy zinc highlight
    "deep_abyssal_to_sand": [
        "#0D171A", "#172C30", "#2E4748",
        "#576760", "#8F937E", "#D8D9B6"
    ],

    # Charcoal-blue undertone climbing through industrial grey to ivory butter
    "coal_blue_to_ivory_gold": [
        "#11141B", "#212732", "#3F464E",
        "#696E6D", "#9F9F8F", "#E6E2BF"
    ],

    # Extreme cross-temp steel: navy shadow -> cold cyan mid -> warm pale straw
    "bimetal_cyan_to_straw": [
        "#101923", "#1B303C", "#33515A",
        "#5C746E", "#969F8B", "#DCE2BA"
    ],

    # =========================================================================
    # 2. INVERSE SHIFTS (WARM / BURNT SHADOWS -> COOL BLUE/CYAN/CHALK HIGHLIGHTS)
    # The look of fire-scale, quench-lines, and natural blueing on tool steels
    # =========================================================================

    # Burnt coffee-brown shadow lifting into cool, chalky zinc-sky
    "burnt_iron_to_sky_zinc": [
        "#1A1310", "#312620", "#4B4443",
        "#676D74", "#8B9FA8", "#BDD7E1"
    ],

    # Auburn scale shadow climbing up into a frosty glacial blue-grey
    "quench_temper_scale": [
        "#1E1210", "#37231E", "#514041",
        "#6D6973", "#8FA0AE", "#BED4E2"
    ],

    # Raw umber iron rising through neutral graphite to a cold silver-cyan sheen
    "umber_to_silver_cyan": [
        "#1B1612", "#322D26", "#4C4A47",
        "#677176", "#8AA1A9", "#C0D8DE"
    ],

    # Deep mahogany cast fading out to a bleached, salty sea-grey
    "forge_black_to_salt": [
        "#1B1113", "#302224", "#4A3E42",
        "#69656E", "#8F96A0", "#CBD5DF"
    ],

    # =========================================================================
    # 3. ZINC, LEAD, PEWTER & AGED INDUSTRIAL GREYS
    # Mineral, passivated, and galvanized metals with subtle olive, cyan, and chalk shifts
    # =========================================================================

    # Galvanized zinc bloom: petrol-slate shadow shifting into chalky mint-grey
    "galvanized_zinc": [
        "#131A1C", "#212E31", "#374A4B",
        "#566D6B", "#829B96", "#C0D8D0"
    ],

    # Deep lead-purple shadow rising into a dull, flat mineral-green grey
    "weathered_lead": [
        "#18161D", "#29272F", "#404245",
        "#5E6663", "#85928B", "#BAC5BD"
    ],

    # Aged church-pewter: warm olive shadow lifting into crisp cool pewter-silver
    "aged_pewter": [
        "#171712", "#2B2A20", "#45443A",
        "#656860", "#8F9691", "#C6D1CB"
    ],

    # Dull zinc oxide: dusky blue-grey shadow fading into a powdery lime-grey
    "passivated_zinc": [
        "#151C21", "#233139", "#3C4E52",
        "#5E706F", "#8E9E94", "#CFDDD0"
    ],

    # Heavy cast-iron pot: deep sooty violet shadow rising to an earthy grey-bone
    "cast_iron": [
        "#161418", "#272428", "#3F3C3F",
        "#605F5F", "#8E8E89", "#C8C8BE"
    ],

    # =========================================================================
    # 4. SILVERS, CHROMES & MIRROR STEELS
    # Deeply desaturated bodies with wide spectral undertones between shadows and speculars
    # =========================================================================

    # Deep purple-slate base blooming directly into a warm sunlit-silver specular
    "spectral_silver": [
        "#1A1724", "#2B283A", "#444658",
        "#696E78", "#9DA4A1", "#EDEBE0"
    ],

    # Dark cobalt shadow running into a pure ice-cold mirror chrome
    "mirror_chrome": [
        "#101621", "#1B2739", "#324458",
        "#566D81", "#89A1B5", "#D8E6F0"
    ],

    # Smoked antique silver: warm sepia shadow sweeping across to an arctic rim light
    "tarnished_silver": [
        "#1B1612", "#2E2721", "#494747",
        "#6A7279", "#97A8B1", "#DBE8ED"
    ],

    # Industrial bright nickel: greenish-bronze undertones finishing in white-gold
    "bright_nickel": [
        "#181A16", "#2A2E26", "#444B41",
        "#697368", "#9BA493", "#E3E8DC"
    ],

    # Deep charcoal base climbing through sterile laboratory steel to pearlescent highlight
    "surgical_steel": [
        "#141619", "#23282D", "#3B444B",
        "#5F6C73", "#8F9CA2", "#D8DFE2"
    ],

    # =========================================================================
    # 5. WEATHERED COPPER, BRONZE & VERDIGRIS
    # Heavy undertone migrations: deep oxides transitioning across into powdery crusts
    # =========================================================================

    # Raw burnt copper core oxidizing up into chalky mineral verdigris
    "copper_to_verdigris": [
        "#1E100D", "#341E1C", "#473837",
        "#566260", "#739F99", "#A6E2D5"
    ],

    # Deep statuary bronze shadow lifting into pale lime-patina highlight
    "patinated_statuary": [
        "#181310", "#2C231A", "#3F3D2F",
        "#52634E", "#779878", "#B4DDB8"
    ],

    # Thermal burn on copper sheet: violet shadow -> flame midtone -> pale brass sheen
    "heat_stained_copper": [
        "#1E101B", "#381926", "#5C2B2F",
        "#874B3B", "#B87F55", "#E4C085"
    ],

    # Sunken shipwreck bronze: dark umber shadow blooming into salty seafoam green
    "marine_bronze": [
        "#17120F", "#27221C", "#373E37",
        "#4B685F", "#6D9F91", "#A8DECF"
    ],

    # =========================================================================
    # 6. EXPANDED GOLDS, BRASSES & ANCIENT ALLOYS
    # Deep cool/wine shadows rising into authentic warm metal highlights
    # =========================================================================

    # Wine/maroon shadow shifting across muddy olive into pale ancient gold
    "ancient_electrum": [
        "#1C1215", "#322521", "#4F4332",
        "#786F4A", "#ABA870", "#E4E3AE"
    ],

    # Dark chocolate shadow climbing into a vivid lemon-brass rim light
    "cartridge_brass": [
        "#19140B", "#312613", "#52431E",
        "#7E6D2B", "#B4A346", "#F2E57F"
    ],

    # Plum shadow rising through copper-red into frosted champagne
    "nordic_rose_gold": [
        "#201216", "#3B2125", "#5E393D",
        "#8A5E5E", "#B98F88", "#E6CBC3"
    ],

    # Cool slate shadow shifting upward into rich golden honey
    "gilded_iron": [
        "#14171E", "#232832", "#414445",
        "#706A57", "#B09E6A", "#F5DF93"
    ]
}


# --------------------------------------------------
# HANDLE PALETTES
# Four shades, darkest to lightest
# --------------------------------------------------

HANDLE_PALETTES = {

    "default": [
        "#1E0E04", "#381812", "#7A4E2C", "#A36430"
    ],

    "darkwood": [
        "#120B08", "#291710", "#573321", "#81502E"
    ],

    "walnut": [
        "#1B100D", "#38221A", "#69452F", "#98704C"
    ],

    "redwood": [
        "#28100E", "#4B1F19", "#843D2C", "#B76548"
    ],

    "pale_wood": [
        "#49301C", "#76502D", "#B1844F", "#D8B77E"
    ],

    "ashwood": [
        "#34302A", "#62594B", "#9A8D76", "#C9BBA0"
    ],

    "ebony": [
        "#08090B", "#17191D", "#30343A", "#51565C"
    ],

    "black": [
        "#090A0C", "#181A1E", "#30343A", "#50565D"
    ],

    "charcoal": [
        "#17191C", "#30343A", "#555D64", "#828A90"
    ],

    "bone": [
        "#514B3E", "#827963", "#B8AC8D", "#E4D8B9"
    ],

    "burgundy": [
        "#260D16", "#491725", "#762D3C", "#A64D5A"
    ],

    "navy": [
        "#101B2C", "#1D3049", "#354E6B", "#58728D"
    ],

    "forest_green": [
        "#102219", "#1D3A2A", "#345A40", "#5C805B"
    ],

    "olive": [
        "#242414", "#444326", "#6D7040", "#98965F"
    ],

    "deep_red": [
        "#250D0D", "#491719", "#76272A", "#A9433F"
    ],

    "royal_purple": [
        "#21152C", "#3A264B", "#60416E", "#896A94"
    ],

    "slate_blue": [
        "#1B2733", "#344656", "#596F7F", "#8299A5"
    ],

    "teal": [
        "#102526", "#1F4140", "#376765", "#5C8983"
    ],

    "copper": [
        "#30180F", "#572A19", "#87472B", "#B66C45"
    ],

    "silver": [
        "#33363A", "#555B61", "#858D93", "#C0C6C9"
    ],
}


# --------------------------------------------------
# RECOLOUR IMAGE
# --------------------------------------------------

def recolour_image(
    input_file,
    output_file,
    metal_palette,
    handle_palette
):

    output_file.parent.mkdir(parents=True, exist_ok=True)

    command = [MAGICK, str(input_file)]

    # Replace metal shades
    for source, target in zip(
        SOURCE_COLOURS,
        metal_palette
    ):
        command.extend([
            "-fill", target,
            "-opaque", source
        ])

    # Replace handle shades
    for source, target in zip(
        SOURCE_STICK_COLOURS,
        handle_palette
    ):
        command.extend([
            "-fill", target,
            "-opaque", source
        ])

    command.append(str(output_file))

    subprocess.run(
        command,
        check=True,
        stdout=subprocess.DEVNULL,
        stderr=subprocess.PIPE,
        text=True
    )


# --------------------------------------------------
# MAIN
# --------------------------------------------------

def main():

    if not INPUT_FOLDER.exists():
        raise FileNotFoundError(
            f"Input folder '{INPUT_FOLDER}' does not exist."
        )

    weapon_files = sorted(INPUT_FOLDER.rglob("*.png"))

    if not weapon_files:
        print("No PNG files found in original folder.")
        return

    total_images = 0

    for input_file in weapon_files:

        relative_path = input_file.relative_to(INPUT_FOLDER)

        if len(relative_path.parts) > 1:
            weapon_name = relative_path.parts[0]
        else:
            weapon_name = input_file.stem

        weapon_output = OUTPUT_FOLDER / weapon_name

        print(f"\nProcessing: {input_file}")

        for metal_name, metal_palette in METAL_PALETTES.items():

            # --------------------------------------
            # MAIN FOLDER VERSION
            # Original handle + selected metal
            # --------------------------------------

            main_output = weapon_output / f"{metal_name}.png"

            try:
                recolour_image(
                    input_file,
                    main_output,
                    metal_palette,
                    HANDLE_PALETTES["default"]
                )

                total_images += 1

            except subprocess.CalledProcessError as error:
                print(f"Failed: {main_output}")
                print(error.stderr)

            # --------------------------------------
            # HANDLE VARIATIONS
            # Inside the metal's own folder
            # --------------------------------------

            metal_folder = weapon_output / metal_name
            metal_folder.mkdir(parents=True, exist_ok=True)

            for handle_name, handle_palette in HANDLE_PALETTES.items():

                output_file = (
                    metal_folder
                    / f"{metal_name}+{handle_name}handle.png"
                )

                try:
                    recolour_image(
                        input_file,
                        output_file,
                        metal_palette,
                        handle_palette
                    )

                    total_images += 1

                except subprocess.CalledProcessError as error:
                    print(f"Failed: {output_file}")
                    print(error.stderr)

        print(f"Finished: {weapon_name}")

    print("\n------------------------------")
    print("RECOLOURING COMPLETE")
    print("------------------------------")
    print(f"Generated images: {total_images}")
    print(f"Metal palettes: {len(METAL_PALETTES)}")
    print(f"Handle palettes: {len(HANDLE_PALETTES)}")
    print(f"Output folder: {OUTPUT_FOLDER.resolve()}")


if __name__ == "__main__":
    main()
