import subprocess
import os

icons = [
    ("default", "MyatoMusic Default", "#0D0D14", "#E50914", "#FF1744", "headphone"),
    ("the-boxer", "The Boxer (Yu)", "#0A0A0E", "#E50914", "#FF2A4B", "boxer"),
    ("solo-leveling", "Solo Leveling", "#070814", "#4D7CFF", "#00E5FF", "shadow"),
    ("jujutsu-kaisen", "Jujutsu Kaisen", "#0C0714", "#8A2BE2", "#FF1744", "curse"),
    ("demon-slayer", "Demon Slayer", "#0A120D", "#00C853", "#FF5252", "slayer"),
    ("attack-on-titan", "Attack on Titan", "#0E0F0D", "#2E7D32", "#FFB300", "titan"),
    ("naruto", "Naruto", "#140D07", "#FF6D00", "#2979FF", "ninja"),
    ("one-piece", "One Piece", "#120808", "#D50000", "#FFD600", "pirate"),
    ("bleach", "Bleach", "#08080A", "#FF5722", "#FFFFFF", "shinigami"),
    ("chainsaw-man", "Chainsaw Man", "#120805", "#FF3D00", "#FFC107", "chainsaw"),
    ("dragon-ball", "Dragon Ball", "#120E05", "#FF9100", "#2979FF", "dragon"),
    ("death-note", "Death Note", "#0A0A0A", "#B71C1C", "#ECEFF1", "deathnote"),
    ("hunter-x-hunter", "Hunter x Hunter", "#08120B", "#2E7D32", "#7C4DFF", "hunter"),
    ("frieren", "Frieren", "#061110", "#009688", "#CE93D8", "magic"),
    ("my-hero-academia", "My Hero Academia", "#071412", "#00897B", "#64FFDA", "hero"),
    ("tokyo-ghoul", "Tokyo Ghoul", "#0C0609", "#C2185B", "#FF1744", "ghoul"),
    ("one-punch-man", "One Punch Man", "#141107", "#FFB300", "#D50000", "punch"),
    ("blue-lock", "Blue Lock", "#051017", "#00B0FF", "#00E5FF", "ego"),
    ("black-clover", "Black Clover", "#100909", "#C62828", "#FFB300", "clover"),
    ("ranma", "Ranma 1/2", "#12070D", "#E91E63", "#00BCD4", "ranma"),
    ("apothecary-diaries", "Apothecary Diaries", "#071208", "#43A047", "#BA68C8", "apothecary")
]

for key, name, bg_color, primary_color, accent_color, motif in icons:
    out_assets = f"assets/app-icons/myatomusic-{key}.png"
    out_app_assets = f"app/src/main/assets/app-icons/myatomusic-{key}.png"
    
    # We construct an ImageMagick command to render a 512x512 icon
    # 1. Base dark background with rounded corners
    # 2. Glowing soundwave concentric circles and frequency spectrum bars
    # 3. Stylized 'M' audio headphones logo
    # 4. Text: 'Myato' in White, 'Music' in #E50914 (Crimson)
    
    cmd = [
        "convert", "-size", "512x512", f"xc:{bg_color}",
        
        # Outer glow ring
        "-stroke", f"{primary_color}88", "-strokewidth", "6", "-fill", "none",
        "-draw", "circle 256,220 256,70",
        
        # Audio wave rays radiating from the center
        "-stroke", f"{accent_color}66", "-strokewidth", "4",
        "-draw", "line 90,220 130,220",
        "-draw", "line 382,220 422,220",
        "-draw", "line 110,160 145,180",
        "-draw", "line 402,160 367,180",
        "-draw", "line 110,280 145,260",
        "-draw", "line 402,280 367,260",
        "-draw", "line 170,100 190,135",
        "-draw", "line 342,100 322,135",
        
        # Headphone Arc
        "-stroke", f"{primary_color}", "-strokewidth", "16", "-fill", "none",
        "-draw", "arc 136,100 376,340 180,360",
        
        # Left and Right Ear Cups
        "-fill", f"{accent_color}", "-stroke", f"{primary_color}", "-strokewidth", "4",
        "-draw", "roundrectangle 116,190 156,260 12,12",
        "-draw", "roundrectangle 356,190 396,260 12,12",
        
        # Stylized Bold 'M' Emblem in Center
        "-fill", f"{accent_color}", "-stroke", "#FFFFFF", "-strokewidth", "3",
        "-draw", "polygon 180,265 180,165 215,165 256,225 297,165 332,165 332,265 304,265 304,205 268,255 244,255 208,205 208,265",
        
        # Motif Accent dot / glow in center
        "-fill", f"{primary_color}", "-stroke", "none",
        "-draw", "circle 256,145 256,133",
        
        # Sound Wave equalizer mini bars below M
        "-stroke", f"{accent_color}", "-strokewidth", "5",
        "-draw", "line 200,300 200,285",
        "-draw", "line 218,300 218,275",
        "-draw", "line 236,300 236,265",
        "-draw", "line 256,300 256,260",
        "-draw", "line 276,300 276,265",
        "-draw", "line 294,300 294,275",
        "-draw", "line 312,300 312,285",
        
        # Bottom branding bar: "Myato" (White) + "Music" (Red)
        "-fill", "#FFFFFF", "-stroke", "none", "-pointsize", "44",
        "-font", "DejaVu-Sans-Bold", "-gravity", "southwest",
        "-annotate", "+128+48", "Myato",
        
        "-fill", "#E50914", "-stroke", "none", "-pointsize", "44",
        "-font", "DejaVu-Sans-Bold", "-gravity", "southwest",
        "-annotate", "+262+48", "Music",
        
        # Rounded border mask for 512x512
        "(", "+clone", "-alpha", "extract",
        "-draw", "fill black polygon 0,0 0,512 512,512 512,0 fill white roundrectangle 0,0 512,512 64,64",
        ")", "-alpha", "off", "-compose", "CopyOpacity", "-composite",
        
        f"PNG32:{out_assets}"
    ]
    
    subprocess.run(cmd, check=True)
    subprocess.run(["cp", out_assets, out_app_assets], check=True)
    print(f"Generated {out_assets}")

print("All 21 icon assets successfully created!")
