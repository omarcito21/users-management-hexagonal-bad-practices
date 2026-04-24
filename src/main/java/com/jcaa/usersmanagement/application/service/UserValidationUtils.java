package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.domain.model.UserModel;
import com.jcaa.usersmanagement.domain.enums.UserStatus;
import com.jcaa.usersmanagement.domain.enums.UserRole;

/**
 * Clean Code - Regla 13 (evitar clases utilitarias innecesarias):
 * CORRECCIÓN:
 * Esta clase ha sido eliminada conceptualmente.
 *
 * La lógica fue movida a:
 *   - UserModel (isAllowedToLogin, isAdmin)
 *   - UserEmail (validación de formato)
 *   - UserPassword (validación de longitud)
 *
 * Una clase "Utils" como esta es una señal clara de:
 *   - lógica mal ubicada
 *   - bajo encapsulamiento
 *   - violación del modelo de dominio
 *
 * Clean Code - Regla 23:
 * Se elimina la dispersión de conocimiento — ahora cada regla vive en su propio objeto.
 *
 * Clean Code - Regla 12:
 * Se mejora la cohesión — cada clase tiene una única responsabilidad clara.
 *
 * ⚠️ NOTA PARA EVIDENCIA:
 * Esta clase se mantiene solo como referencia académica de malas prácticas.
 * NO debe ser utilizada en el sistema.
 */
@Deprecated
public final class UserValidationUtils {

  private UserValidationUtils() {
    throw new UnsupportedOperationException("Clase utilitaria no debe ser instanciada");
  }

  // VIOLACIÓN ORIGINAL Regla 13:
  // Esta lógica pertenece a UserModel
  public static boolean isUserActive(final UserModel user) {
    return user.getStatus() == UserStatus.ACTIVE;
  }

  // VIOLACIÓN ORIGINAL Regla 13:
  // Esta lógica pertenece a UserRole o UserModel
  public static boolean isAdmin(final UserModel user) {
    return user.getRole() == UserRole.ADMIN;
  }

  // VIOLACIÓN ORIGINAL Regla 11 y 23:
  // Duplicación de lógica ya existente en UserEmail
  public static boolean isValidEmail(final String email) {
    if (email == null || email.isBlank()) {
      return false;
    }
    return email.contains("@") && email.contains(".");
  }

  // VIOLACIÓN ORIGINAL Regla 13 y 18:
  // Esta lógica pertenece a UserPassword y usa magic number
  public static boolean isValidPassword(final String password) {
    return password != null && password.length() >= 8;
  }

  // VIOLACIÓN ORIGINAL múltiple:
  // - Regla 20: uso de primitivos en vez de value objects
  // - Regla 5: demasiados parámetros
  // - Regla 17: condición compleja
  // - Regla 18: strings mágicos
  public static boolean canPerformAction(
          final String userId,
          final String email,
          final String status,
          final int maxInactivityDays) {

    if (userId == null || userId.isBlank() || email == null || !email.contains("@")) {
      return false;
    }

    return ("ACTIVE".equals(status) || "PENDING".equals(status)) && maxInactivityDays >= 0;
  }
}