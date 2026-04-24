package com.jcaa.usersmanagement.domain.valueobject;

import com.jcaa.usersmanagement.domain.exception.InvalidUserEmailException;
import java.util.Objects;
import java.util.regex.Pattern;

public record UserEmail(String value) {

  // VIOLACIÓN Regla 6: logging en capa de dominio (el dominio no debe tener logs)
  // se elimina el logger para respetar la pureza del dominio.

  private static final Pattern EMAIL_PATTERN =
          Pattern.compile("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");

  public UserEmail {
    final String normalizedValue =
            Objects.requireNonNull(value, "UserEmail cannot be null").trim().toLowerCase();

    // VIOLACIÓN Regla 6: se loguea un dato PII (el email del usuario) en capa de dominio
    // se elimina el logging para evitar exposición de datos sensibles y cumplir la regla.

    // Clean Code - Regla 23 (minimizar conocimiento disperso):
    validateNotEmpty(normalizedValue);
    validateFormat(normalizedValue);

    value = normalizedValue;
  }

  private static void validateNotEmpty(final String normalizedValue) {
    if (normalizedValue.isEmpty()) {
      throw InvalidUserEmailException.becauseValueIsEmpty();
    }
  }

  private static void validateFormat(final String normalizedValue) {
    if (!EMAIL_PATTERN.matcher(normalizedValue).matches()) {
      throw InvalidUserEmailException.becauseFormatIsInvalid(normalizedValue);
    }
  }

  @Override
  public String toString() {
    return value;
  }
}