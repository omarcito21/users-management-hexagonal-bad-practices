package com.jcaa.usersmanagement.domain.exception;

public final class InvalidCredentialsException extends DomainException {

  // constantes para evitar textos hardcodeados (Regla 10)
  private static final String ERROR_INVALID_CREDENTIALS =
          "Correo o contraseña incorrectos.";

  private static final String ERROR_USER_NOT_ACTIVE =
          "Tu cuenta no está activa. Contacta al administrador.";

  private InvalidCredentialsException(final String message) {
    super(message);
  }

  public static InvalidCredentialsException becauseCredentialsAreInvalid() {
    // VIOLACIÓN Regla 10: texto de error hardcodeado directamente.
    //  se usa constante descriptiva.
    return new InvalidCredentialsException(ERROR_INVALID_CREDENTIALS);
  }

  public static InvalidCredentialsException becauseUserIsNotActive() {
    // VIOLACIÓN Regla 10: texto de error hardcodeado directamente.
    //  se usa constante descriptiva.
    return new InvalidCredentialsException(ERROR_USER_NOT_ACTIVE);
  }
}