package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.out.GetUserByEmailPort;
import com.jcaa.usersmanagement.application.port.out.SaveUserPort;
import com.jcaa.usersmanagement.application.service.dto.command.CreateUserCommand;
import com.jcaa.usersmanagement.application.service.mapper.UserApplicationMapper;
import com.jcaa.usersmanagement.domain.exception.UserAlreadyExistsException;
import com.jcaa.usersmanagement.domain.model.UserModel;
import com.jcaa.usersmanagement.domain.valueobject.UserEmail;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;

import java.util.Set;

@Log
@RequiredArgsConstructor
public final class CreateUserService implements CreateUserUseCase {

  private final SaveUserPort saveUserPort;
  private final GetUserByEmailPort getUserByEmailPort;
  private final EmailNotificationService emailNotificationService;
  private final Validator validator;

  @Override
  public UserModel execute(final CreateUserCommand command) {

    // VIOLACIÓN Reglas 1, 2 y 3: método con múltiples responsabilidades.
    //  se divide en métodos privados con responsabilidad única.

    validateCommand(command);
    ensureEmailNotExists(command);

    final UserModel userToSave = buildUser(command);
    final UserModel savedUser = saveUserPort.save(userToSave);

    notifyUser(savedUser, command);

    return savedUser;
  }

  private void validateCommand(final CreateUserCommand command) {
    final Set<ConstraintViolation<CreateUserCommand>> violations = validator.validate(command);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }

  private void ensureEmailNotExists(final CreateUserCommand command) {
    final UserEmail email = new UserEmail(command.email());
    if (getUserByEmailPort.getByEmail(email).isPresent()) {
      throw UserAlreadyExistsException.becauseEmailAlreadyExists(email.value());
    }
  }

  private UserModel buildUser(final CreateUserCommand command) {
    // VIOLACIÓN Regla 3: construcción manual del modelo en la capa de aplicación.
    //  se usa el mapper existente.
    return UserApplicationMapper.fromCreateCommandToModel(command);
  }

  private void notifyUser(final UserModel savedUser, final CreateUserCommand command) {
    // VIOLACIÓN Regla 6: logging de datos sensibles (PII).
    //  se elimina cualquier log de email o datos del usuario.
    emailNotificationService.notifyUserCreated(savedUser, command.password());
  }
}