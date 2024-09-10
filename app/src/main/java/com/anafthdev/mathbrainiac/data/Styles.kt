package com.anafthdev.mathbrainiac.data

interface Styles {
    /**
     * Style as latex
     */
    val style: String
    val previewAssetPath: String
}

enum class MultiplicationStyle: Styles {
    Times,
    Dot,
    Bullet,
    Asterisk;

    override val style: String
        get() = when (this) {
            Times -> "\\times"
            Dot -> "\\cdot"
            Bullet -> "\\bullet"
            Asterisk -> "*"
        }

    override val previewAssetPath: String
        get() = when (this) {
            Times -> "images/multiplication_times.png"
            Dot -> "images/multiplication_dot.png"
            Bullet -> "images/multiplication_bullet.png"
            Asterisk -> "images/multiplication_asterisk.png"
        }

}

enum class DivisionStyle: Styles {
    Slash,
    Obelus;

    override val style: String
        get() = when (this) {
            Slash -> "/"
            Obelus -> "\\div"
        }

    override val previewAssetPath: String
        get() = when (this) {
            Slash -> "images/division_slash.png"
            Obelus -> "images/division_obelus.png"
        }
}

enum class ModuloStyle: Styles {
    Bmod,
    Percent;

    override val style: String
        get() = when (this) {
            Bmod -> "\\bmod"
            Percent -> "\\%"
        }

    override val previewAssetPath: String
        get() = when (this) {
            Bmod -> "images/modulo_bmod.png"
            Percent -> "images/modulo_percent.png"
        }
}

enum class MatrixStyle: Styles {
    Rect,
    Curly,
    Round;

    override val style: String
        get() = matrixCode

    val matrixCode: String
        get() = when (this) {
            Rect -> "bmatrix"
            Curly -> "Bmatrix"
            Round -> "pmatrix"
        }

    override val previewAssetPath: String
        get() = when (this) {
            Rect -> "images/matrix_rect.png"
            Round -> "images/matrix_round.png"
            Curly -> "images/matrix_curly.png"
        }
}
