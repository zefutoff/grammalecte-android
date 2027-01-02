package fr.grammalecteandroid.engine

enum class TypographicRule(
    internal val upstreamId: String,
) {
    EXTRA_SPACES("between_words"),
    PUNCTUATION_SPACES("nbsp_before_punctuation"),
    FRENCH_QUOTES("nbsp_within_quotation_marks"),
    APOSTROPHES("ts_apostrophe"),
    ELLIPSIS("ts_ellipsis"),
}
