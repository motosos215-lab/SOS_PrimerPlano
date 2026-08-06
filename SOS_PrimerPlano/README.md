# Moto SOS

Proyecto Android modular con Clean Architecture, MVVM, Jetpack Compose, Hilt, StateFlow y controles base DevSecOps.

## Arbol

```text
SOS_PrimerPlano/
├── app/                         # Composition root: Application, MainActivity, manifiesto y recursos de app.
├── core/
│   ├── common/                  # Utilidades transversales sin dependencia de features.
│   └── security/                # Cifrado local, EncryptedSharedPreferences y contratos de seguridad.
├── data/
│   ├── local/                   # Data sources locales, entidades y mappers.
│   ├── network/                 # Retrofit/OkHttp, APIs, DTOs, certificate pinning, headers y redaccion.
│   └── repository/              # Implementaciones de repositorios del dominio.
├── domain/                      # Modelos, contratos de repositorio, casos de uso y resultados.
├── ui/
│   ├── designsystem/            # Tema Material 3, tokens y componentes Compose reutilizables.
│   ├── emergency/               # Feature SOS: Route, Screen, ViewModel, StateFlow, UI actions/effects.
│   └── navigation/              # Grafo de navegacion Compose.
├── config/
│   ├── dependency-check/        # Supresiones auditables para SCA OWASP Dependency-Check.
│   ├── detekt/                  # Reglas y baseline de analisis estatico Kotlin.
│   └── lint/                    # Reglas Android Lint con foco en seguridad.
├── gradle/libs.versions.toml    # Version catalog centralizado para plugins y dependencias.
├── build.gradle.kts             # Plugins raiz, Detekt, SCA, CycloneDX y Lint por subproyecto.
└── settings.gradle.kts          # Registro de modulos para trabajo paralelo por equipos.
```

## Capas

- `domain`: no depende de Android. Define el lenguaje de negocio, repositorios como interfaces y use cases.
- `data`: implementa los contratos de dominio. `network` centraliza TLS, pinning, serializacion y redaccion; `local` consume seguridad local; `repository` orquesta fuentes.
- `ui`: Compose + MVVM. Cada feature mantiene `UiState`, `UiAction`, `UiEffect`, `Route`, `Screen` y `ViewModel` con `StateFlow`.
- `core:security`: punto unico para secretos locales. La implementacion por defecto usa `EncryptedSharedPreferences` con `MasterKey` AES-256.
- `di`: los modulos Hilt viven cerca de lo que proveen para reducir conflictos de Git y mantener ownership claro.

## DevSecOps

- SCA: `org.owasp.dependencycheck` falla el build con CVSS >= 7 y `org.cyclonedx.bom` genera SBOM.
- Analisis estatico: Android Lint aborta en errores y Detekt usa configuracion centralizada.
- Red segura: cleartext deshabilitado, `network_security_config`, interceptores de headers, logging sin tokens y factory para certificate pinning.
- Datos locales: backups deshabilitados en manifiesto y reglas XML; preferencias sensibles cifradas.

## Verificacion

```bash
./gradlew assembleDebug testDebugUnitTest lintDebug detekt dependencyCheckAnalyze cyclonedxBom
```
