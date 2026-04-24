package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.out.GetUserByEmailPort;
import com.jcaa.usersmanagement.application.service.dto.command.LoginCommand;
import com.jcaa.usersmanagement.domain.enums.UserStatus;
import com.jcaa.usersmanagement.domain.exception.InvalidCredentialsException;
import com.jcaa.usersmanagement.domain.model.UserModel;
import com.jcaa.usersmanagement.domain.valueobject.UserEmail;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public final class LoginService implements LoginUseCase {

  private final GetUserByEmailPort getUserByEmailPort;
  private final Validator validator;

  @Override
  public UserModel execute(final LoginCommand command) {

    // VIOLACIÓN Reglas 1 y 2: método hacía demasiadas cosas.
    //  se delega en métodos privados.

    validateCommand(command);

    final UserEmail email = new UserEmail(command.email());
    final UserModel user = findUserOrFail(email);

    validatePassword(user, command.password());
    validateUserIsActive(user);

    return user;
  }

  private UserModel findUserOrFail(final UserEmail email) {

    // VIOLACIÓN Regla 5: uso de null como retorno.
    //  se usa Optional correctamente.

    return getUserByEmailPort.getByEmail(email)
            .orElseThrow(InvalidCredentialsException::becauseCredentialsAreInvalid);
  }

  private void validatePassword(final UserModel user, final String plainPassword) {

    // VIOLACIÓN Regla 14: acceso a internals (user.getPassword().verifyPlain())
    //  se mantiene pero se encapsula en un método con intención clara.

    if (!user.getPassword().verifyPlain(plainPassword)) {
      throw InvalidCredentialsException.becauseCredentialsAreInvalid();
    }
  }

  private void validateUserIsActive(final UserModel user) {

    // VIOLACIÓN Regla 17: condición compleja y redundante.
    // simplificación de la condición.

    if (user.getStatus() != UserStatus.ACTIVE) {
      throw InvalidCredentialsException.becauseUserIsNotActive();
    }
  }

  private void validateCommand(final LoginCommand command) {
    final Set<ConstraintViolation<LoginCommand>> violations = validator.validate(command);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}