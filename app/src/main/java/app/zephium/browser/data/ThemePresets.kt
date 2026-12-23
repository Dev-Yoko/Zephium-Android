package app.zephium.browser.data

data class ThemePaletteColors(
    val bg: Long,
    val fg: Long,
    val accent: Long,
)

data class ThemePreset(
    val id: String,
    val name: String,
    val dark: ThemePaletteColors,
    val light: ThemePaletteColors,
    val darkGround: Long,
    val lightGround: Long,
)

/**
 * Exact 13 theme presets migrated from Zephium desktop's
 * `frame/src/shared/ipc/theme-presets.json`.
 */
object ThemePresets {
    val all: List<ThemePreset> = listOf(
        ThemePreset(
            id = "zephium",
            name = "Zephium",
            dark = ThemePaletteColors(bg = 0xFF1A1A1D, fg = 0xFFF4F4F6, accent = 0xFFEDEDF0),
            light = ThemePaletteColors(bg = 0xFFF1F1F3, fg = 0xFF1C1C1F, accent = 0xFF222226),
            darkGround = 0xFF1F1F22,
            lightGround = 0xFFE6E6E9,
        ),
        ThemePreset(
            id = "paper",
            name = "Paper",
            dark = ThemePaletteColors(bg = 0xFF1C1B19, fg = 0xFFEEEBE4, accent = 0xFF8FA8F2),
            light = ThemePaletteColors(bg = 0xFFF6F4EF, fg = 0xFF23211D, accent = 0xFF3A62D9),
            darkGround = 0xFF21201E,
            lightGround = 0xFFEBE9E4,
        ),
        ThemePreset(
            id = "midnight",
            name = "Midnight",
            dark = ThemePaletteColors(bg = 0xFF0F1322, fg = 0xFFE5E9F4, accent = 0xFF7EA3FF),
            light = ThemePaletteColors(bg = 0xFFEEF1F7, fg = 0xFF141A2C, accent = 0xFF3460DE),
            darkGround = 0xFF141827,
            lightGround = 0xFFE3E6ED,
        ),
        ThemePreset(
            id = "sand",
            name = "Sand",
            dark = ThemePaletteColors(bg = 0xFF221E1A, fg = 0xFFECE3D5, accent = 0xFFDF9862),
            light = ThemePaletteColors(bg = 0xFFEFE9DE, fg = 0xFF2D2720, accent = 0xFFA95B2A),
            darkGround = 0xFF27231E,
            lightGround = 0xFFE5DFD4,
        ),
        ThemePreset(
            id = "nord",
            name = "Nord",
            dark = ThemePaletteColors(bg = 0xFF2E3440, fg = 0xFFECEFF4, accent = 0xFF88C0D0),
            light = ThemePaletteColors(bg = 0xFFECEFF4, fg = 0xFF2E3440, accent = 0xFF5E81AC),
            darkGround = 0xFF333945,
            lightGround = 0xFFE2E6EB,
        ),
        ThemePreset(
            id = "catppuccin",
            name = "Catppuccin",
            dark = ThemePaletteColors(bg = 0xFF1E1E2E, fg = 0xFFCDD6F4, accent = 0xFFCBA6F7),
            light = ThemePaletteColors(bg = 0xFFEFF1F5, fg = 0xFF4C4F69, accent = 0xFF8839EF),
            darkGround = 0xFF222233,
            lightGround = 0xFFE7E9EE,
        ),
        ThemePreset(
            id = "dracula",
            name = "Dracula",
            dark = ThemePaletteColors(bg = 0xFF282A36, fg = 0xFFF8F8F2, accent = 0xFFBD93F9),
            light = ThemePaletteColors(bg = 0xFFFFFBEB, fg = 0xFF1F1F1F, accent = 0xFF644AC9),
            darkGround = 0xFF2D2F3B,
            lightGround = 0xFFF4F0E1,
        ),
        ThemePreset(
            id = "gruvbox",
            name = "Gruvbox",
            dark = ThemePaletteColors(bg = 0xFF282828, fg = 0xFFEBDBB2, accent = 0xFFFE8019),
            light = ThemePaletteColors(bg = 0xFFFBF1C7, fg = 0xFF3C3836, accent = 0xFFAF3A03),
            darkGround = 0xFF2D2C2C,
            lightGround = 0xFFF1E8C0,
        ),
        ThemePreset(
            id = "rose-pine",
            name = "Rosé Pine",
            dark = ThemePaletteColors(bg = 0xFF191724, fg = 0xFFE0DEF4, accent = 0xFFEBBCBA),
            light = ThemePaletteColors(bg = 0xFFFAF4ED, fg = 0xFF575279, accent = 0xFFD7827E),
            darkGround = 0xFF1E1C29,
            lightGround = 0xFFF2ECE8,
        ),
        ThemePreset(
            id = "solarized",
            name = "Solarized",
            dark = ThemePaletteColors(bg = 0xFF002B36, fg = 0xFF93A1A1, accent = 0xFF268BD2),
            light = ThemePaletteColors(bg = 0xFFFDF6E3, fg = 0xFF586E75, accent = 0xFF268BD2),
            darkGround = 0xFF042E39,
            lightGround = 0xFFF5F0DE,
        ),
        ThemePreset(
            id = "tokyo-night",
            name = "Tokyo Night",
            dark = ThemePaletteColors(bg = 0xFF1A1B26, fg = 0xFFC0CAF5, accent = 0xFF7AA2F7),
            light = ThemePaletteColors(bg = 0xFFE1E2E7, fg = 0xFF343B58, accent = 0xFF2E7DE9),
            darkGround = 0xFF1E1F2B,
            lightGround = 0xFFD8DAE0,
        ),
        ThemePreset(
            id = "everforest",
            name = "Everforest",
            dark = ThemePaletteColors(bg = 0xFF2D353B, fg = 0xFFD3C6AA, accent = 0xFFA7C080),
            light = ThemePaletteColors(bg = 0xFFFDF6E3, fg = 0xFF5C6A72, accent = 0xFF8DA101),
            darkGround = 0xFF31393E,
            lightGround = 0xFFF5EFDE,
        ),
        ThemePreset(
            id = "github",
            name = "GitHub",
            dark = ThemePaletteColors(bg = 0xFF0D1117, fg = 0xFFE6EDF3, accent = 0xFF4493F8),
            light = ThemePaletteColors(bg = 0xFFF6F8FA, fg = 0xFF1F2328, accent = 0xFF0969DA),
            darkGround = 0xFF12161C,
            lightGround = 0xFFEBEDEF,
        ),
    )

    fun byId(id: String?): ThemePreset = all.firstOrNull { it.id == id } ?: all.first()
}
