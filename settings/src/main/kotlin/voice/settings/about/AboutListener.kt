package voice.settings.about

interface AboutListener {
  fun close()
  fun onRateClick()
  fun onMoreAppClick()
  fun onPrivacyClick()
}
