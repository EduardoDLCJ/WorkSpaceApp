# WorkSpace - Aplicación IoT para Android

Aplicación Android desarrollada en Kotlin para la gestión y control de dispositivos IoT (Internet of Things). Permite a los usuarios conectarse a dispositivos mediante Bluetooth, gestionar entornos inteligentes y monitorear sensores.

## 📱 Características

- **Autenticación de usuarios**: Sistema de login y registro
- **Gestión de dispositivos IoT**: Control de luces, ventiladores, aires acondicionados, sensores, etc.
- **Navegación intuitiva**: Interfaz con Navigation Drawer y navegación entre fragmentos
- **Monitoreo de sensores**: Visualización de datos de temperatura, humedad y movimiento
- **Gestión de entornos**: Creación y gestión de entornos inteligentes personalizados
- **Interfaz moderna**: Diseño Material Design con animaciones Lottie

## 🛠️ Tecnologías Utilizadas

- **Lenguaje**: Kotlin
- **SDK Mínimo**: Android 10 (API 29)
- **SDK Objetivo**: Android 15 (API 35)
- **Arquitectura**: MVVM (Model-View-ViewModel)
- **View Binding**: Habilitado
- **Data Binding**: Habilitado
- **Navegación**: Android Navigation Component

### Librerías Principales

- **AndroidX Core KTX**: Extensiones de Kotlin para Android
- **Material Design**: Componentes de Material Design
- **Navigation Component**: Navegación entre fragmentos
- **Lifecycle Components**: ViewModel y LiveData
- **OkHttp**: Cliente HTTP para comunicación con APIs
- **Gson**: Serialización/deserialización JSON
- **Lottie**: Animaciones vectoriales
- **SwipeRefreshLayout**: Pull-to-refresh

## 📋 Requisitos Previos

- Android Studio Hedgehog o superior
- JDK 11 o superior
- Gradle 8.10.1
- Dispositivo Android con API 29+ o emulador

## 🚀 Instalación

1. Clona el repositorio:
```bash
git clone <url-del-repositorio>
cd WorkSpace
```

2. Abre el proyecto en Android Studio

3. Sincroniza las dependencias de Gradle (Android Studio lo hará automáticamente)

4. Configura el archivo `local.properties` con la ruta de tu SDK de Android (si no existe, Android Studio lo creará automáticamente)

5. Ejecuta la aplicación:
   - Conecta un dispositivo Android o inicia un emulador
   - Haz clic en "Run" (▶️) o presiona `Shift + F10`

## 📁 Estructura del Proyecto

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/edu/workspace/
│   │   │   ├── adapter/          # Adaptadores para RecyclerView
│   │   │   │   ├── BluetoothDevicesAdapter.kt
│   │   │   │   └── SensoresAdapter.kt
│   │   │   ├── model/            # Modelos de datos
│   │   │   │   ├── DeviceUI.kt
│   │   │   │   └── IoTDevice.kt
│   │   │   ├── network/          # Configuración de red
│   │   │   │   └── ApiEndpoints.kt
│   │   │   ├── repository/       # Repositorios de datos
│   │   │   │   └── DeviceRepository.kt
│   │   │   ├── ui/               # Fragmentos y ViewModels
│   │   │   │   ├── home/
│   │   │   │   ├── sensores/
│   │   │   │   ├── gallery/
│   │   │   │   ├── slideshow/
│   │   │   │   └── creare/
│   │   │   ├── LoginActivity.kt
│   │   │   ├── MainActivity.kt
│   │   │   └── RegistroActivity.kt
│   │   ├── res/                  # Recursos (layouts, drawables, strings, etc.)
│   │   └── AndroidManifest.xml
│   ├── androidTest/              # Pruebas de instrumentación
│   └── test/                     # Pruebas unitarias
├── build.gradle.kts
└── proguard-rules.pro
```

## 🔐 Permisos

La aplicación requiere los siguientes permisos:

- `INTERNET`: Para comunicación con APIs


## 🎯 Funcionalidades Principales

### Login y Registro
- Autenticación de usuarios
- Opción de "Recordarme"
- Navegación a la pantalla principal tras login exitoso

### Pantalla Principal
- Navigation Drawer para navegación entre secciones
- FAB (Floating Action Button) para crear nuevos entornos
- Menú de opciones con función de cerrar sesión

### Gestión de Dispositivos
- Visualización de dispositivos IoT conectados
- Control de estado (encendido/apagado)
- Ajuste de valores (brillo, temperatura, etc.)
- Tipos de dispositivos soportados:
  - Luces
  - Ventiladores
  - Aires acondicionados
  - Sensores de temperatura
  - Sensores de humedad
  - Enchufes inteligentes
  - Cortinas
  - Sensores de movimiento
  - Purificadores de aire

### Sensores
- Monitoreo en tiempo real de sensores
- Visualización de datos históricos
- Actualización mediante pull-to-refresh

## 🧪 Pruebas

El proyecto incluye pruebas unitarias y de instrumentación:

- **Pruebas unitarias**: Ubicadas en `app/src/test/java/`
- **Pruebas de instrumentación**: Ubicadas en `app/src/androidTest/java/`

Para ejecutar las pruebas:
```bash
./gradlew test          # Pruebas unitarias
./gradlew connectedAndroidTest  # Pruebas de instrumentación
```

## 📦 Construcción

### Build de Debug
```bash
./gradlew assembleDebug
```

### Build de Release
```bash
./gradlew assembleRelease
```

El APK se generará en: `app/build/outputs/apk/`

## 🔧 Configuración

### Variables de Entorno
Asegúrate de configurar las URLs de tu API en `ApiEndpoints.kt` si es necesario.

### ProGuard
El proyecto incluye reglas de ProGuard en `app/proguard-rules.pro` para builds de release.

## 📝 Notas

- La aplicación utiliza `usesCleartextTraffic="true"` para permitir conexiones HTTP (no HTTPS). Considera cambiar esto en producción.
- El `minSdk` está configurado en 29 (Android 10) para soportar las características de Bluetooth modernas.

## 🤝 Contribución

Las contribuciones son bienvenidas. Por favor:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto es privado. Todos los derechos reservados.

## 👤 Autor

**Eduardo DLCJ**

## 📞 Contacto

Para preguntas o sugerencias, por favor abre un issue en el repositorio.

---

**Versión**: 1.0  
**Última actualización**: 2025

