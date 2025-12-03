# Sabores del Pacífico - App Android

Aplicación móvil para gestión de reservas de restaurante desarrollada en Android con Kotlin y Jetpack Compose.

---

## Tabla de Contenidos

1. Caso elegido y alcance
2. Requisitos y ejecución
3. Arquitectura y flujo
4. Funcionalidades
5. Endpoints

---

## 1. Caso elegido y alcance

### Sabores del Pacífico - Sistema de Reservas de Restaurante

**Funcionalidades principales:**
- Registro e inicio de sesión con JWT
- Crear, editar y cancelar reservas
- Visualizar código QR de confirmación
- Enviar sugerencias y reclamos con foto
- Ver historial de sugerencias
- Consultar carta del restaurante

La app está diseñada para que los usuarios puedan registrarse, iniciar sesión y acceder a su información de perfil. También permite gestionar sus reservas de manera intuitiva (crear, editar y cancelar), visualizar código QR de confirmación, y enviar sugerencias o reclamos adjuntando fotos. Funciona con un backend en Node.js que maneja toda la lógica de negocio.

---

## 2. Requisitos y ejecución

### Stack tecnológico

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose
- **Arquitectura:** MVVM (Model-View-ViewModel)
- **Networking:** Retrofit + OkHttp
- **Base de datos remota:** MongoDB Atlas (vía API REST)
- **Autenticación:** JWT
- **Otras dependencias:** Navigation Compose, Coroutines, Flow, ZXing (códigos QR)

### Instalación y ejecución del backend

1. Clonar el repositorio del backend
2. Instalar dependencias:
   ```bash
   npm install
   ```
3. Crear un archivo `.env` con:
   ```env
   PORT=8080
   MONGO_URI=mongodb+srv://...
   JWT_SECRET=tu_secreto_jwt
   ```
4. Ejecutar en modo desarrollo:
   ```bash
   npm run dev
   ```

El backend estará disponible en `http://localhost:8080`

### Requisitos para la app Android

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 11+
- Android SDK 34 o superior
- Dispositivo/emulador con API 24+ (Android 7.0+)

### Configuración de la app

**Configurar IP del backend en `RetrofitClient.kt`:**

```kotlin
private val BASE_URL = if (isEmulator()) {
    "http://10.0.2.2:8080/"      // Para emulador
} else {
    "http://TU_IP_LOCAL:8080/"   // Para dispositivo físico
}
```

**Agregar IP al archivo `network_security_config.xml`:**

```xml
<domain includeSubdomains="true">TU_IP_LOCAL</domain>
```

### Ejecutar la app

1. Abrir proyecto en Android Studio
2. Sync Gradle
3. Ejecutar en emulador o dispositivo físico

---

## 3. Arquitectura y flujo

### Estructura de carpetas

```
app/
├── api/                          # Servicios de red
│   ├── RetrofitClient.kt
│   └── ReservaApiService.kt
├── model/                        # Modelos de datos
│   ├── Reserva.kt
│   ├── Sugerencia.kt
│   ├── EstadoReserva.kt
│   └── EstadoSugerencia.kt
├── viewmodel/                    # Lógica de negocio (MVVM)
│   ├── AuthViewModel.kt
│   ├── ReservaViewModel.kt
│   └── SugerenciaViewModel.kt
├── ui/
│   ├── screens/                  # Pantallas
│   │   ├── LoginScreenWithAuth.kt
│   │   ├── RegisterScreen.kt
│   │   ├── HomeScreen.kt
│   │   ├── ReservaFormScreen.kt
│   │   ├── QRScreen.kt
│   │   ├── SugerenciasScreen.kt
│   │   ├── SugerenciaDetalleScreen.kt
│   │   └── CartaScreen.kt
│   ├── components/               # Componentes reutilizables
│   │   └── CameraCapture.kt
│   ├── theme/                    # Tema y colores
│   │   ├── Color.kt
│   │   └── Theme.kt
│   └── utils/
│       └── ImageUtils.kt
├── utils/
│   └── TokenManager.kt           # Gestión de sesión
└── MainActivity.kt               # Punto de entrada
```

### Patrón MVVM

- **Model:** Clases de datos (`Reserva`, `Sugerencia`, `User`)
- **View:** Composables en `ui/screens/`
- **ViewModel:** Lógica en `viewmodel/` usando StateFlow

### Gestión de estado

Cada pantalla tiene un ViewModel que maneja los estados de carga (Loading, Success, Error). Ejemplo: `AuthState` para autenticación.

La app usa **Navigation Component** para la navegación entre pantallas. El flujo principal es:

1. **Login** → (si exitoso) → **Home** → (opciones):
   - Nueva reserva → Formulario → QR
   - Ver carta
   - Sugerencias → Detalle de sugerencia

### Navegación

El `MainActivity.kt` contiene el `NavHost` que define todas las rutas disponibles.

---

## 4. Funcionalidades

### 1. Registro e inicio de sesión

- Formulario con validación de campos (nombre, RUT, email, contraseña)
- Autenticación JWT con persistencia de sesión (SharedPreferences)
- Cierre de sesión

### 2. Gestión de reservas

- **Crear reserva:** Selección de fecha (hoy o posterior), hora (12:00-23:00), número de personas, mensaje opcional
- **Ver reservas:** Lista con estados (PENDIENTE, CONFIRMADA, CANCELADA)
- **Editar reserva:** Modificar datos de reserva existente
- **Cancelar reserva:** Eliminación de reserva
- **Ver código QR:** Generación de QR con datos de la reserva usando ZXing

### 3. Sugerencias y reclamos

- **Enviar sugerencia:** Descripción + foto del platillo (captura con cámara nativa)
- **Ver historial:** Lista de sugerencias con estados (RECIBIDA, EN REVISIÓN, RESUELTA)
- **Ver detalle:** Pantalla con descripción completa y foto recuperada desde Base64

### 4. Carta del restaurante

- Consulta del menú sin necesidad de autenticación

### 5. Validaciones

- Email válido
- Fecha hoy o posterior
- Hora entre 12:00 y 23:00
- Teléfono 9 dígitos
- Personas mínimo 1
- Contraseña mínimo 6 caracteres
- Campos obligatorios no vacíos

---

## 5. Endpoints

### Base URL
```
http://localhost:8080/api
```

### Autenticación

| Método | Ruta | Body | Respuesta |
|--------|------|------|-----------|
| POST | `/auth/register` | `{ name, rut, email, password }` | `{ token, user }` |
| POST | `/auth/login` | `{ email, password }` | `{ token, user }` |
| GET | `/auth/profile` | Header: `Authorization: Bearer <token>` | `{ user }` |

### Reservas

| Método | Ruta | Headers | Body | Respuesta |
|--------|------|---------|------|-----------|
| GET | `/reservas` | `Authorization: Bearer <token>` | - | `{ reservas[] }` |
| POST | `/reservas` | `Authorization: Bearer <token>` | `{ fecha, hora, personas, mensaje }` | `{ reserva }` |
| PUT | `/reservas/:id` | `Authorization: Bearer <token>` | `{ fecha, hora, personas, mensaje }` | `{ reserva }` |
| DELETE | `/reservas/:id` | `Authorization: Bearer <token>` | - | `{ message }` |

### Sugerencias

| Método | Ruta | Headers | Body | Respuesta |
|--------|------|---------|------|-----------|
| GET | `/sugerencias` | `Authorization: Bearer <token>` | - | `{ sugerencias[] }` |
| POST | `/sugerencias` | `Authorization: Bearer <token>` | `{ descripcion, fotoPlatillo }` | `{ sugerencia }` |

---

## 6. User Flows

### Flujo principal

1. **Usuario nuevo** → Registro → Login → Home → Funcionalidades disponibles
2. **Usuario existente** → Login → Home → Ver reservas, crear nueva, ver sugerencias

### Casos de uso

**Crear reserva:**
1. Usuario autenticado en Home
2. Presiona "Nueva Reserva"
3. Completa formulario (fecha, hora, personas, mensaje)
4. Envía reserva
5. Visualiza código QR de confirmación

**Enviar sugerencia:**
1. Usuario en Home presiona "Sugerencias y/o Reclamos"
2. Completa descripción
3. Toma foto del platillo con cámara
4. Envía sugerencia
5. Ve confirmación de envío exitoso

**Editar reserva:**
1. Usuario ve lista de reservas en Home
2. Presiona "Editar" en una reserva PENDIENTE
3. Modifica datos
4. Guarda cambios
5. Regresa a Home con reserva actualizada

### Permisos requeridos

- **Cámara:** Para captura de fotos en sugerencias



## Notas Adicionales
- Los tokens JWT expiran en 30 días
- Las imágenes se convierten a Base64 para envío al backend
- Formato de fechas: DD-MM-YYYY para visualización
- Estados de reserva: PENDIENTE, CONFIRMADA, CANCELADA
- Estados de sugerencia: RECIBIDA, EN_REVISION, RESUELTA
- Tests unitarios disponibles en `app/src/test/` (7 tests de validación)

