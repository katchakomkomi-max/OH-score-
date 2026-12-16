package com.example.model

enum class Competition(
  val code: String,
  val displayName: String,
  val shortLabel: String,
  val countryLabel: String,
) {
  LIGUE_1("FL1", "Ligue 1", "L1", "France"),
  PREMIER_LEAGUE("PL", "Premier League", "PL", "Angleterre"),
  LA_LIGA("PD", "Liga", "LIGA", "Espagne"),
  SERIE_A("SA", "Serie A", "SA", "Italie"),
  CHAMPIONS_LEAGUE("CL", "Ligue des Champions", "UCL", "Europe"),
}
