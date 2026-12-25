package ir.mehdisekoba.sample.ui
 enum class DemoPage(val title: String, val subtitle: String) {
    HOME("Reelix Showcase", "Explore every public capability"),
    FEED("Autoplay Feed", "Visibility-driven playback"),
    EXPLORE("Explore", "Scrollable video discovery"),
    STRATEGY("Selection Strategies", "Change which visible video wins"),
    BUCKETS("Buckets", "Independent selection groups"),
    PLAYER("Player Configuration", "Player pool and Media3 configuration"),
    PIP("Picture in Picture", "Continue playback in PiP"),
    ADS("IMA Ads", "Client-side ad insertion"),
    CALLBACKS("Playback Callbacks", "Playback event callbacks"),
    EXTERNAL("External Player Adapter", "External player integration")
}