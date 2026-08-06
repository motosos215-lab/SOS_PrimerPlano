package com.motosos.driver.domain.simulation

enum class SimulationScenario(val label: String) {
    Pothole("Bache"),
    HardBraking("Frenado brusco"),
    FallWithImmobility("Caida con inmovilidad"),
    CriticalImpact("Impacto critico"),
    UserNoResponse("Usuario sin respuesta"),
    FalseAlarm("Falsa alarma cancelada"),
    ManualSos("SOS manual"),
}
