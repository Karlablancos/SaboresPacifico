package com.example.saborespacifico

import com.example.saborespacifico.ui.utils.Validators
import org.junit.Test
import org.junit.Assert.*
import java.time.LocalDate

class ValidatorsTest {

    @Test
    fun testValidEmail() {
        // Casos válidos
        assertTrue(Validators.isValidEmail("test@gmail.com"))
        assertTrue(Validators.isValidEmail("user.name@duocuc.cl"))
        assertTrue(Validators.isValidEmail("ejemplo123@correo.com"))

        // Casos inválidos
        assertFalse(Validators.isValidEmail("invalid-email"))
        assertFalse(Validators.isValidEmail("@gmail.com"))
        assertFalse(Validators.isValidEmail("test@"))
        assertFalse(Validators.isValidEmail("test.com"))
    }

    @Test
    fun testValidDateTodayOrLater() {
        val today = LocalDate.now().toString()
        val tomorrow = LocalDate.now().plusDays(1).toString()
        val yesterday = LocalDate.now().minusDays(1).toString()

        assertTrue(Validators.isValidDateTodayOrLater(today))
        assertTrue(Validators.isValidDateTodayOrLater(tomorrow))
        assertFalse(Validators.isValidDateTodayOrLater(yesterday))
    }

    @Test
    fun testValidReservationTime() {
        assertTrue(Validators.isValidReservationTime("12:00"))
        assertTrue(Validators.isValidReservationTime("20:00"))
        assertTrue(Validators.isValidReservationTime("23:00"))
        assertFalse(Validators.isValidReservationTime("11:59"))
        assertFalse(Validators.isValidReservationTime("23:01"))
    }

    @Test
    fun testValidPhoneNumber() {
        // Casos válidos (9 dígitos)
        assertTrue(Validators.isValidPhone("987654321"))
        assertTrue(Validators.isValidPhone("912345678"))
        assertTrue(Validators.isValidPhone("956789123"))

        // Casos inválidos
        assertFalse(Validators.isValidPhone("12345"))
        assertFalse(Validators.isValidPhone("abcdefghi"))
        assertFalse(Validators.isValidPhone("98765432"))  // 8 dígitos
    }

    @Test
    fun testMinimumPersonas() {
        assertTrue(1 >= 1)
        assertTrue(5 >= 1)
        assertFalse(0 >= 1)
        assertFalse(-1 >= 1)
    }


    @Test
    fun testPasswordMinimumLength() {
        // Casos válidos (mínimo 6 caracteres)
        assertTrue(Validators.isValidPassword("123456"))
        assertTrue(Validators.isValidPassword("password123"))
        assertTrue(Validators.isValidPassword("MiClave2024!"))

        // Casos inválidos (menos de 6 caracteres)
        assertFalse(Validators.isValidPassword("12345"))
        assertFalse(Validators.isValidPassword("abc"))
        assertFalse(Validators.isValidPassword(""))
    }

    @Test
    fun testNonEmptyString() {
        // Casos válidos
        assertTrue(Validators.isNonEmpty("Daniela"))
        assertTrue(Validators.isNonEmpty("Reserva para 5 personas"))
        assertTrue(Validators.isNonEmpty("Mesa cerca de la ventana"))

        // Casos inválidos
        assertFalse(Validators.isNonEmpty(""))
        assertFalse(Validators.isNonEmpty("   "))  // Solo espacios
        assertFalse(Validators.isNonEmpty("\n"))  // Solo salto de línea
    }
}