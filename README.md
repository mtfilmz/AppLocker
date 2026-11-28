# AppLocker – Super Mobile

App Android para bloquear aplicaciones con PIN o Patrón.

## Características

- 🔒 Bloqueo con **PIN** (4–6 dígitos) o **Patrón** (3×3)
- 📱 Bloquea **apps del sistema y apps instaladas**
- 🌙 Interfaz oscura moderna (dark theme)
- 🔄 Servicio en segundo plano con inicio automático al encender
- 🛡️ Contraseñas guardadas con hash SHA-256

## Cómo compilar

### Requisitos
- Android Studio Hedgehog o superior
- JDK 17
- Android SDK 34

### Pasos
1. Clona el repositorio
2. Abre el proyecto en Android Studio
3. Espera que Gradle sincronice
4. `Build > Build APK(s)` → el APK estará en `app/build/outputs/apk/`

## Permisos requeridos

| Permiso | Para qué |
|---|---|
| `PACKAGE_USAGE_STATS` | Detectar qué app está en primer plano |
| `FOREGROUND_SERVICE` | Monitoreo constante |
| `RECEIVE_BOOT_COMPLETED` | Iniciar al encender |
| `SYSTEM_ALERT_WINDOW` | Mostrar pantalla de bloqueo |

## Estructura

```
app/src/main/java/com/supermobile/applocker/
├── data/           # Base de datos Room + Preferencias
├── service/        # Servicio de monitoreo
├── receiver/       # Boot receiver
└── ui/
    ├── home/       # Pantalla principal
    ├── setup/      # Configurar PIN/Patrón
    └── lock/       # Pantalla de desbloqueo
```

---
Desarrollado para **Super Mobile** 🔧
