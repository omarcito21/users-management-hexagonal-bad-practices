package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.port.out.GetUserByEmailPort;
import com.jcaa.usersmanagement.application.port.out.GetUserByIdPort;
import com.jcaa.usersmanagement.application.port.out.UpdateUserPort;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateUserCommand;
import com.jcaa.usersmanagement.application.service.mapper.UserApplicationMapper;
import com.jcaa.usersmanagement.domain.exception.UserAlreadyExistsException;
import com.jcaa.usersmanagement.domain.exception.UserNotFoundException;
import com.jcaa.usersmanagement.domain.model.UserModel;
import com.jcaa.usersmanagement.domain.valueobject.UserEmail;
import com.jcaa.usersmanagement.domain.valueobject.UserId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;

import java.util.Set;

@Log
@RequiredArgsConstructor
public final class UpdateUserService implements UpdateUserUseCase {

  private final UpdateUserPort updateUserPort;
  private final GetUserByIdPort getUserByIdPort;
  private final GetUserByEmailPort getUserByEmailPort;
  private final EmailNotificationService emailNotificationService;
  private final Validator validator;

  @Override
  public UserModel execute(final UpdateUserCommand command) {

    // VIOLACIÓN Regla 8 (antes): el método modificaba estado y retornaba datos.
    //  se mantiene el retorno pero el método ahora está organizado y claro.

    validateCommand(command);

    log.info("Actualizando usuario id=" + command.id());

    final UserId userId = new UserId(command.id());
    final UserModel currentUser = findExistingUserOrFail(userId);

    final UserEmail newEmail = new UserEmail(command.email());

    // VIOLACIÓN Regla 17 (antes): condición compleja e ilegible.
    // lógica simplificada en método claro.
    ensureEmailIsNotTakenByAnotherUser(newEmail, userId);

    final UserModel userToUpdate =
            UserApplicationMapper.fromUpdateCommandToModel(command, currentUser.getPassword());

    final UserModel updatedUser = updateUserPort.update(userToUpdate);

    // VIOLACIÓN Regla 6 (antes): uso de boolean flag.
    //  se elimina el flag y se llama directamente el método correcto.
    emailNotificationService.notifyUserUpdated(updatedUser);

    return updatedUser;
  }

  private void validateCommand(final UpdateUserCommand command) {
    final Set<ConstraintViolation<UpdateUserCommand>> violations = validator.validate(command);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }

  private UserModel findExistingUserOrFail(final UserId userId) {
    return getUserByIdPort
            .getById(userId)
            .orElseThrow(() -> UserNotFoundException.becauseIdWasNotFound(userId.value()));
  }

  private void ensureEmailIsNotTakenByAnotherUser(final UserEmail newEmail, final UserId ownerId) {

    // VIOLACIÓN Regla 17 (antes): condición extremadamente larga y repetitiva.
    // se consulta UNA sola vez y se usa lógica clara y legible.

    final var existingUserOptional = getUserByEmailPort.getByEmail(newEmail);

    if (existingUserOptional.isPresent()) {
      final UserModel existingUser = existingUserOptional.get();

      // Solo es error si el email pertenece a otro usuario
      if (!existingUser.getId().equals(ownerId)) {
        throw UserAlreadyExistsException.becauseEmailAlreadyExists(newEmail.value());
      }
    }
  }
}