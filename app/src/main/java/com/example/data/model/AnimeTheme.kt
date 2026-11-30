package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.R

data class AnimeTheme(
    val id: String,
    val name: String,
    val character: String,
    val quote: String,
    val primaryColor: Color,
    val primaryContainerColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val backgroundColor: Color,
    val surfaceColor: Color,
    val cardColor: Color,
    val onSurfaceColor: Color,
    val glowColor: Color,
    val isTrending: Boolean = false,
    val customImageRes: Int? = null,
    val visualMotif: String = "manga"
)

object AnimeThemePresets {
    val BOXER_YU = AnimeTheme(
        id = "the_boxer",
        name = "The Boxer",
        character = "Yu",
        quote = "Se não houver sentido na vida, vou lutar até encontrá-lo.",
        primaryColor = Color(0xFFE50914),          // Boxer red
        primaryContainerColor = Color(0xFF4A0004),
        secondaryColor = Color(0xFFD32F2F),
        accentColor = Color(0xFFFF1744),           // Crimson glow
        backgroundColor = Color(0xFF09090C),       // Dark manga ink
        surfaceColor = Color(0xFF131318),
        cardColor = Color(0xFF1A1A22),
        onSurfaceColor = Color(0xFFECECEC),
        glowColor = Color(0xFFFF2A4B),
        isTrending = true,
        customImageRes = R.drawable.img_yu_the_boxer,
        visualMotif = "boxing_gloves"
    )

    val SOLO_LEVELING = AnimeTheme(
        id = "solo_leveling",
        name = "Solo Leveling",
        character = "Sung Jin-Woo",
        quote = "Erga-se. O Monarca das Sombras acordou.",
        primaryColor = Color(0xFF4D7CFF),
        primaryContainerColor = Color(0xFF1E1E4D),
        secondaryColor = Color(0xFF7B2CBF),
        accentColor = Color(0xFF00E5FF),
        backgroundColor = Color(0xFF070814),
        surfaceColor = Color(0xFF0E1126),
        cardColor = Color(0xFF15193B),
        onSurfaceColor = Color(0xFFF0F4FF),
        glowColor = Color(0xFF00E5FF),
        isTrending = true,
        visualMotif = "shadow_monarch"
    )

    val JUJUTSU_KAISEN = AnimeTheme(
        id = "jujutsu_kaisen",
        name = "Jujutsu Kaisen",
        character = "Gojo & Sukuna",
        quote = "Expansão de Domínio: Vazio Ilimitado.",
        primaryColor = Color(0xFF8A2BE2),
        primaryContainerColor = Color(0xFF330850),
        secondaryColor = Color(0xFFE91E63),
        accentColor = Color(0xFFB388FF),
        backgroundColor = Color(0xFF0C0714),
        surfaceColor = Color(0xFF170E28),
        cardColor = Color(0xFF22143D),
        onSurfaceColor = Color(0xFFF3EBFF),
        glowColor = Color(0xFFBF55EC),
        isTrending = true,
        visualMotif = "curse_energy"
    )

    val DEMON_SLAYER = AnimeTheme(
        id = "demon_slayer",
        name = "Demon Slayer",
        character = "Tanjiro & Nezuko",
        quote = "Respiração da Água. Dança do Deus do Fogo!",
        primaryColor = Color(0xFF00C853),
        primaryContainerColor = Color(0xFF003814),
        secondaryColor = Color(0xFFE91E63),
        accentColor = Color(0xFFFF5252),
        backgroundColor = Color(0xFF0A120D),
        surfaceColor = Color(0xFF102116),
        cardColor = Color(0xFF173020),
        onSurfaceColor = Color(0xFFE8F5E9),
        glowColor = Color(0xFF00E676),
        isTrending = true,
        visualMotif = "checkered_pattern"
    )

    val ATTACK_ON_TITAN = AnimeTheme(
        id = "attack_on_titan",
        name = "Attack on Titan",
        character = "Eren Yeager",
        quote = "Tatakae! Se você não lutar, você não pode vencer.",
        primaryColor = Color(0xFF2E7D32),
        primaryContainerColor = Color(0xFF153316),
        secondaryColor = Color(0xFFC49A45),
        accentColor = Color(0xFFFFB300),
        backgroundColor = Color(0xFF0E0F0D),
        surfaceColor = Color(0xFF181C17),
        cardColor = Color(0xFF242B23),
        onSurfaceColor = Color(0xFFEDEFEA),
        glowColor = Color(0xFF43A047),
        isTrending = true,
        visualMotif = "scout_regiment"
    )

    val NARUTO = AnimeTheme(
        id = "naruto",
        name = "Naruto",
        character = "Naruto & Sasuke",
        quote = "Esse é o meu jeito ninja! Rasengan!",
        primaryColor = Color(0xFFFF6D00),
        primaryContainerColor = Color(0xFF4E2000),
        secondaryColor = Color(0xFF2979FF),
        accentColor = Color(0xFFFFAB00),
        backgroundColor = Color(0xFF140D07),
        surfaceColor = Color(0xFF24150B),
        cardColor = Color(0xFF331E0F),
        onSurfaceColor = Color(0xFFFFF3E0),
        glowColor = Color(0xFFFF9100),
        isTrending = true,
        visualMotif = "leaf_village"
    )

    val ONE_PIECE = AnimeTheme(
        id = "one_piece",
        name = "One Piece",
        character = "Monkey D. Luffy",
        quote = "Eu vou ser o Rei dos Piratas! Gear 5!",
        primaryColor = Color(0xFFD50000),
        primaryContainerColor = Color(0xFF3E0000),
        secondaryColor = Color(0xFFFFD600),
        accentColor = Color(0xFF00B0FF),
        backgroundColor = Color(0xFF120808),
        surfaceColor = Color(0xFF221111),
        cardColor = Color(0xFF331919),
        onSurfaceColor = Color(0xFFFFEBEE),
        glowColor = Color(0xFFFF5252),
        isTrending = true,
        visualMotif = "straw_hat"
    )

    val BLEACH = AnimeTheme(
        id = "bleach",
        name = "Bleach",
        character = "Ichigo Kurosaki",
        quote = "Bankai! Tensa Zangetsu!",
        primaryColor = Color(0xFFFF5722),
        primaryContainerColor = Color(0xFF3E1205),
        secondaryColor = Color(0xFFECEFF1),
        accentColor = Color(0xFFFF9800),
        backgroundColor = Color(0xFF08080A),
        surfaceColor = Color(0xFF141418),
        cardColor = Color(0xFF202028),
        onSurfaceColor = Color(0xFFF5F5F5),
        glowColor = Color(0xFFFF7043),
        isTrending = true,
        visualMotif = "hollow_mask"
    )

    val CHAINSAW_MAN = AnimeTheme(
        id = "chainsaw_man",
        name = "Chainsaw Man",
        character = "Denji",
        quote = "Puxe o gatilho no meu peito!",
        primaryColor = Color(0xFFFF3D00),
        primaryContainerColor = Color(0xFF4A1000),
        secondaryColor = Color(0xFFFFC107),
        accentColor = Color(0xFFFF6E40),
        backgroundColor = Color(0xFF120805),
        surfaceColor = Color(0xFF20100A),
        cardColor = Color(0xFF2E1710),
        onSurfaceColor = Color(0xFFFBE9E7),
        glowColor = Color(0xFFFF3D00),
        isTrending = true,
        visualMotif = "chainsaw_rip"
    )

    val DRAGON_BALL = AnimeTheme(
        id = "dragon_ball",
        name = "Dragon Ball",
        character = "Son Goku",
        quote = "Kamehameha! Além do Instinto Superior!",
        primaryColor = Color(0xFFFF9100),
        primaryContainerColor = Color(0xFF4A2A00),
        secondaryColor = Color(0xFF2979FF),
        accentColor = Color(0xFFFFD600),
        backgroundColor = Color(0xFF120E05),
        surfaceColor = Color(0xFF221A0A),
        cardColor = Color(0xFF332710),
        onSurfaceColor = Color(0xFFFFF8E1),
        glowColor = Color(0xFFFFAB00),
        isTrending = false,
        visualMotif = "dragon_balls"
    )

    val DEATH_NOTE = AnimeTheme(
        id = "death_note",
        name = "Death Note",
        character = "Light & L",
        quote = "Eu sou a justiça! Eu me tornarei o Deus do novo mundo.",
        primaryColor = Color(0xFFB71C1C),
        primaryContainerColor = Color(0xFF2C0606),
        secondaryColor = Color(0xFF757575),
        accentColor = Color(0xFFE53935),
        backgroundColor = Color(0xFF0A0A0A),
        surfaceColor = Color(0xFF141414),
        cardColor = Color(0xFF1F1F1F),
        onSurfaceColor = Color(0xFFE0E0E0),
        glowColor = Color(0xFFEF5350),
        isTrending = false,
        visualMotif = "shinigami"
    )

    val HUNTER_X_HUNTER = AnimeTheme(
        id = "hunter_x_hunter",
        name = "Hunter x Hunter",
        character = "Gon & Killua",
        quote = "Jajanken! Godspeed ilumina a escuridão.",
        primaryColor = Color(0xFF2E7D32),
        primaryContainerColor = Color(0xFF0F3012),
        secondaryColor = Color(0xFF7C4DFF),
        accentColor = Color(0xFF69F0AE),
        backgroundColor = Color(0xFF08120B),
        surfaceColor = Color(0xFF112015),
        cardColor = Color(0xFF1B3020),
        onSurfaceColor = Color(0xFFE8F5E9),
        glowColor = Color(0xFF00E676),
        isTrending = false,
        visualMotif = "nen_aura"
    )

    val FRIEREN = AnimeTheme(
        id = "frieren",
        name = "Frieren",
        character = "Frieren",
        quote = "Eu queria ter conhecido melhor os humanos. A jornada continua.",
        primaryColor = Color(0xFF009688),
        primaryContainerColor = Color(0xFF002F2A),
        secondaryColor = Color(0xFFB2DFDB),
        accentColor = Color(0xFF80CBC4),
        backgroundColor = Color(0xFF061110),
        surfaceColor = Color(0xFF0E1E1C),
        cardColor = Color(0xFF162D2A),
        onSurfaceColor = Color(0xFFE0F2F1),
        glowColor = Color(0xFF26A69A),
        isTrending = true,
        visualMotif = "magic_grimoire"
    )

    val MY_HERO_ACADEMIA = AnimeTheme(
        id = "my_hero_academia",
        name = "My Hero Academia",
        character = "Izuku Midoriya (Deku)",
        quote = "Plus Ultra! Detroit Smash!",
        primaryColor = Color(0xFF00897B),
        primaryContainerColor = Color(0xFF002B27),
        secondaryColor = Color(0xFFD32F2F),
        accentColor = Color(0xFF64FFDA),
        backgroundColor = Color(0xFF071412),
        surfaceColor = Color(0xFF0E221E),
        cardColor = Color(0xFF16322C),
        onSurfaceColor = Color(0xFFE0F2F1),
        glowColor = Color(0xFF1DE9B6),
        isTrending = false,
        visualMotif = "one_for_all"
    )

    val TOKYO_GHOUL = AnimeTheme(
        id = "tokyo_ghoul",
        name = "Tokyo Ghoul",
        character = "Ken Kaneki",
        quote = "O que é errado não sou eu, o que está errado é esse mundo.",
        primaryColor = Color(0xFFC2185B),
        primaryContainerColor = Color(0xFF380619),
        secondaryColor = Color(0xFF616161),
        accentColor = Color(0xFFFF4081),
        backgroundColor = Color(0xFF0C0609),
        surfaceColor = Color(0xFF180D13),
        cardColor = Color(0xFF25141D),
        onSurfaceColor = Color(0xFFFCE4EC),
        glowColor = Color(0xFFFF4081),
        isTrending = false,
        visualMotif = "ghoul_kagune"
    )

    val ONE_PUNCH_MAN = AnimeTheme(
        id = "one_punch_man",
        name = "One Punch Man",
        character = "Saitama",
        quote = "Apenas um herói por diversão. Soco Sério!",
        primaryColor = Color(0xFFFFB300),
        primaryContainerColor = Color(0xFF3E2C00),
        secondaryColor = Color(0xFFD50000),
        accentColor = Color(0xFFFFD54F),
        backgroundColor = Color(0xFF141107),
        surfaceColor = Color(0xFF241F0C),
        cardColor = Color(0xFF332C12),
        onSurfaceColor = Color(0xFFFFF8E1),
        glowColor = Color(0xFFFFC107),
        isTrending = false,
        visualMotif = "serious_punch"
    )

    val BLUE_LOCK = AnimeTheme(
        id = "blue_lock",
        name = "Blue Lock",
        character = "Yoichi Isagi",
        quote = "Eu sou um egoísta! Encontre as peças do quebra-cabeça.",
        primaryColor = Color(0xFF00B0FF),
        primaryContainerColor = Color(0xFF002B40),
        secondaryColor = Color(0xFF00E5FF),
        accentColor = Color(0xFF80D8FF),
        backgroundColor = Color(0xFF051017),
        surfaceColor = Color(0xFF0B1F2D),
        cardColor = Color(0xFF112E43),
        onSurfaceColor = Color(0xFFE1F5FE),
        glowColor = Color(0xFF00B0FF),
        isTrending = true,
        visualMotif = "ego_puzzle"
    )

    val BLACK_CLOVER = AnimeTheme(
        id = "black_clover",
        name = "Black Clover",
        character = "Asta",
        quote = "Minha magia é não desistir! Anti-Magia!",
        primaryColor = Color(0xFFC62828),
        primaryContainerColor = Color(0xFF330909),
        secondaryColor = Color(0xFFFFB300),
        accentColor = Color(0xFFFF5252),
        backgroundColor = Color(0xFF100909),
        surfaceColor = Color(0xFF1F1212),
        cardColor = Color(0xFF2E1A1A),
        onSurfaceColor = Color(0xFFFFEBEE),
        glowColor = Color(0xFFFF1744),
        isTrending = false,
        visualMotif = "five_leaf_clover"
    )

    val RANMA_HALF = AnimeTheme(
        id = "ranma_half",
        name = "Ranma ½",
        character = "Ranma Saotome",
        quote = "Água quente ou água fria? Artes Marciais do Estilo Saotome!",
        primaryColor = Color(0xFFE91E63),
        primaryContainerColor = Color(0xFF42081C),
        secondaryColor = Color(0xFF00BCD4),
        accentColor = Color(0xFFFF4081),
        backgroundColor = Color(0xFF12070D),
        surfaceColor = Color(0xFF220E19),
        cardColor = Color(0xFF311524),
        onSurfaceColor = Color(0xFFFCE4EC),
        glowColor = Color(0xFFFF4081),
        isTrending = true,
        visualMotif = "yin_yang_martial"
    )

    val APOTHECARY_DIARIES = AnimeTheme(
        id = "apothecary_diaries",
        name = "The Apothecary Diaries",
        character = "Maomao",
        quote = "Isso é veneno? Que fascinante...",
        primaryColor = Color(0xFF43A047),
        primaryContainerColor = Color(0xFF102812),
        secondaryColor = Color(0xFF8E24AA),
        accentColor = Color(0xFF81C784),
        backgroundColor = Color(0xFF071208),
        surfaceColor = Color(0xFF0E2210),
        cardColor = Color(0xFF153318),
        onSurfaceColor = Color(0xFFE8F5E9),
        glowColor = Color(0xFF66BB6A),
        isTrending = true,
        visualMotif = "apothecary_herbs"
    )

    val ALL_THEMES: List<AnimeTheme> = listOf(
        BOXER_YU,
        SOLO_LEVELING,
        JUJUTSU_KAISEN,
        DEMON_SLAYER,
        ATTACK_ON_TITAN,
        NARUTO,
        ONE_PIECE,
        BLEACH,
        CHAINSAW_MAN,
        DRAGON_BALL,
        DEATH_NOTE,
        HUNTER_X_HUNTER,
        FRIEREN,
        MY_HERO_ACADEMIA,
        TOKYO_GHOUL,
        ONE_PUNCH_MAN,
        BLUE_LOCK,
        BLACK_CLOVER,
        RANMA_HALF,
        APOTHECARY_DIARIES
    )

    fun getThemeById(id: String): AnimeTheme {
        return ALL_THEMES.find { it.id == id } ?: BOXER_YU
    }
}
