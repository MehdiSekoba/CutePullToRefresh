package ir.mehdisekoba.cutepulltorefresh.model


/**
 * Various phases of the pull-to-refresh animation
 */
enum class RefreshPhase {
    IDLE,          // Resting state
    PULLING,       // Being pulled downward by the user
    SEARCHING,     // Looking around / hand moving left and right
    GRABBING,      // Hand clenching into a fist and grabbing the screen fabric
    PULLING_UP     // Pulling the screen fabric upward, causing it to wrinkle
}