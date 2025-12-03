package com.example.saborespacifico.ui.utils

object Validators {

    // Validar nombre (mínimo 2 caracteres, solo letras, espacios, guión y apóstrofe)
    fun validateName(name: String): Boolean {
        val nameRegex = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ\\s'-]{2,60}$".toRegex()
        return name.trim().matches(nameRegex)
    }

    // Validar email
    fun validateEmail(email: String): ValidationResult {
        val errors = mutableListOf<String>()
        val trimmedEmail = email.trim()

        if (trimmedEmail.isEmpty()) {
            errors.add("El correo no puede estar vacío")
            return ValidationResult(false, errors)
        }

        if (!trimmedEmail.contains("@")) {
            errors.add("Falta el '@' en el correo")
            return ValidationResult(false, errors)
        }

        val parts = trimmedEmail.split("@")
        if (parts.size != 2) {
            errors.add("El correo debe tener un solo '@'")
            return ValidationResult(false, errors)
        }

        val (local, domain) = parts

        if (local.isEmpty()) errors.add("Falta texto antes de '@'")
        if (domain.isEmpty()) {
            errors.add("Falta el dominio después de '@'")
            return ValidationResult(false, errors)
        }

        if (!domain.contains(".")) {
            errors.add("Al dominio le falta un punto (ej. .cl, .com)")
        }

        return if (errors.isEmpty()) {
            ValidationResult(true, emptyList())
        } else {
            ValidationResult(false, errors)
        }
    }

    // Validar teléfono chileno (9 dígitos)
    fun validatePhone(phone: String): Boolean {
        val phoneOnlyDigits = phone.replace(Regex("\\D+"), "")
        return phoneOnlyDigits.matches("^\\d{9}$".toRegex())
    }

    // Validar RUT chileno
    fun validateChileanRUT(rut: String): ValidationResult {
        val cleanRut = rut.trim().uppercase().replace(".", "").replace(" ", "")

        if (cleanRut.isEmpty()) {
            return ValidationResult(false, listOf("El RUT no puede estar vacío"))
        }

        val parts = cleanRut.split("-")
        if (parts.size != 2) {
            return ValidationResult(false, listOf("Formato de RUT inválido. Usa 12.345.678-5"))
        }

        val body = parts[0]
        val dv = parts[1]

        if (!body.matches("^\\d{7,8}$".toRegex())) {
            return ValidationResult(false, listOf("El cuerpo del RUT debe tener 7 u 8 dígitos"))
        }

        if (!dv.matches("^[0-9K]$".toRegex())) {
            return ValidationResult(false, listOf("El dígito verificador debe ser 0-9 o K"))
        }

        // Calcular dígito verificador
        var sum = 0
        var mul = 2
        for (i in body.length - 1 downTo 0) {
            sum += body[i].toString().toInt() * mul
            mul = if (mul == 7) 2 else mul + 1
        }

        val rest = 11 - (sum % 11)
        val dvCalc = when (rest) {
            11 -> "0"
            10 -> "K"
            else -> rest.toString()
        }

        return if (dvCalc == dv) {
            ValidationResult(true, emptyList())
        } else {
            ValidationResult(false, listOf("RUT inválido: el dígito verificador no coincide"))
        }
    }

    // Validar fecha (hoy o posterior)
    fun isValidDateTodayOrLater(dateString: String): Boolean {
        if (dateString.isEmpty()) return false

        return try {
            val parts = dateString.split("-")
            if (parts.size != 3) return false

            val year = parts[0].toInt()
            val month = parts[1].toInt()
            val day = parts[2].toInt()

            val selectedDate = java.util.Calendar.getInstance().apply {
                set(year, month - 1, day, 0, 0, 0)
                set(java.util.Calendar.MILLISECOND, 0)
            }

            val today = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
            }

            selectedDate.timeInMillis >= today.timeInMillis
        } catch (e: Exception) {
            false
        }
    }

    // Validar hora de reserva (12:00 - 23:00)
    fun isValidReservationTime(time: String, openHour: Int = 12, closeHour: Int = 23): Boolean {
        if (!time.matches("^\\d{2}:\\d{2}$".toRegex())) return false

        val parts = time.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()

        if (minute < 0 || minute > 59) return false
        if (hour < openHour) return false
        if (hour > closeHour) return false
        if (hour == closeHour && minute > 0) return false

        return true
    }


    // Validar email (versión simplificada para tests)
    fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        return email.matches(emailRegex.toRegex())
    }

    // Validar teléfono (versión simplificada para tests)
    fun isValidPhone(phone: String): Boolean {
        val phoneRegex = "^[0-9]{9}$"
        return phone.matches(phoneRegex.toRegex())
    }

    // Validar contraseña mínimo 6 caracteres
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    // Validar texto no vacío
    fun isNonEmpty(text: String): Boolean {
        return text.isNotBlank()
    }
}

// Clase para resultados de validación
data class ValidationResult(
    val ok: Boolean,
    val errors: List<String>
)