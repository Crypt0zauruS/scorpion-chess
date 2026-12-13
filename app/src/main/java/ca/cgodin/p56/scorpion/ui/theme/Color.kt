package ca.cgodin.p56.scorpion.ui.theme

import androidx.compose.ui.graphics.Color

// La palette du Scorpion : des bruns chauds comme le plateau en bois, un roux pour la couleur principale
// et un vert olive, qui rappelle la case choisie, pour l'accent.
// Chaque rôle de Material 3 (primary, secondary...) a une couleur pour le thème clair et une pour le thème sombre.
// Le "on..." est la couleur du texte ou de l'icône posé par-dessus : OnPrimary, c'est le texte sur un bouton Primary.
// Un "Container" est une version douce du rôle, pour les grandes surfaces (l'onglet allumé, le cercle de la photo).
// Les contrastes texte/fond ont été calculés : au moins 4,5 pour 1 partout (norme WCAG AA).

// Thème clair
val PrimaryLight = Color(0xFF8A3B12)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFEE9A6B)
val OnPrimaryContainerLight = Color(0xFF380D00)
val SecondaryLight = Color(0xFF755846)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFF5DFCD)
val OnSecondaryContainerLight = Color(0xFF2B1708)
val TertiaryLight = Color(0xFF596100)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFDDE56C)
val OnTertiaryContainerLight = Color(0xFF1A1D00)
val BackgroundLight = Color(0xFFFFF8F4)
val OnBackgroundLight = Color(0xFF211A15)
val SurfaceLight = Color(0xFFFFF8F4)
val OnSurfaceLight = Color(0xFF211A15)
val SurfaceVariantLight = Color(0xFFF2DFD3)
val OnSurfaceVariantLight = Color(0xFF51443B)
val OutlineLight = Color(0xFF7F6F65)
val OutlineVariantLight = Color(0xFFD6C3B7)

// Thème sombre
val PrimaryDark = Color(0xFFFFB68F)
val OnPrimaryDark = Color(0xFF552000)
val PrimaryContainerDark = Color(0xFF733300)
val OnPrimaryContainerDark = Color(0xFFFFDBC8)
val SecondaryDark = Color(0xFFE3BFA8)
val OnSecondaryDark = Color(0xFF412A1A)
val SecondaryContainerDark = Color(0xFF5A402F)
val OnSecondaryContainerDark = Color(0xFFF5DFCD)
val TertiaryDark = Color(0xFFC4CB71)
val OnTertiaryDark = Color(0xFF2D3200)
val TertiaryContainerDark = Color(0xFF424900)
val OnTertiaryContainerDark = Color(0xFFDDE56C)
val BackgroundDark = Color(0xFF1A120D)
val OnBackgroundDark = Color(0xFFEEE0D8)
val SurfaceDark = Color(0xFF1A120D)
val OnSurfaceDark = Color(0xFFEEE0D8)
val SurfaceVariantDark = Color(0xFF51443B)
val OnSurfaceVariantDark = Color(0xFFD6C3B7)
val OutlineDark = Color(0xFFA08E83)
val OutlineVariantDark = Color(0xFF51443B)

// Les couleurs du plateau en bois, les mêmes que sur Lichess.
// Elles sont ici, avec les autres couleurs du thème, pour qu'on les change toutes au même endroit.
val CaseClaire = Color(0xFFF0D9B5)
val CaseFoncee = Color(0xFFB58863)
val CaseChoisie = Color(0xFFCDD26A)

