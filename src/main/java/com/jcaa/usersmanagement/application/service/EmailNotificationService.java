package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.UserModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;

@Log
@RequiredArgsConstructor
public final class EmailNotificationService {

  private static final String SUBJECT_CREATED = "Tu cuenta ha sido creada — Gestión de Usuarios";
  private static final String SUBJECT_UPDATED = "Tu cuenta ha sido actualizada — Gestión de Usuarios";

  private static final String TEMPLATE_CREATED = "user-created.html";
  private static final String TEMPLATE_UPDATED = "user-updated.html";

  private static final String TOKEN_NAME = "name";
  private static final String TOKEN_EMAIL = "email";
  private static final String TOKEN_PASSWORD = "password";
  private static final String TOKEN_ROLE = "role";
  private static final String TOKEN_STATUS = "status";

  private final EmailSenderPort emailSenderPort;

  public void notifyUserCreated(final UserModel user, final String plainPassword) {

    // VIOLACIÓN Reglas 3, 25 y 26: lógica comprimida y mezcla de niveles
    // pasos claros y separados

    final String template = loadTemplate(TEMPLATE_CREATED);
    final Map<String, String> values = buildCreatedTokens(user, plainPassword);
    final String body = renderTemplate(template, values);
    final EmailDestinationModel destination = buildDestination(user, SUBJECT_CREATED, body);

    sendEmail(destination);
  }

  public void notifyUserUpdated(final UserModel user) {

    // VIOLACIÓN Regla 11: duplicación de lógica
    //  reutilización de pasos comunes

    final String template = loadTemplate(TEMPLATE_UPDATED);
    final Map<String, String> values = buildUpdatedTokens(user);
    final String body = renderTemplate(template, values);
    final EmailDestinationModel destination = buildDestination(user, SUBJECT_UPDATED, body);

    sendEmail(destination);
  }

  //  → boolean flag (Regla 6)
  // ya existen métodos específicos

  private Map<String, String> buildCreatedTokens(final UserModel user, final String password) {
    return Map.of(
            TOKEN_NAME, user.getName().value(),
            TOKEN_EMAIL, user.getEmail().value(),
            TOKEN_PASSWORD, password,
            TOKEN_ROLE, user.getRole().name()
    );
  }

  private Map<String, String> buildUpdatedTokens(final UserModel user) {
    return Map.of(
            TOKEN_NAME, user.getName().value(),
            TOKEN_EMAIL, user.getEmail().value(),
            TOKEN_ROLE, user.getRole().name(),
            TOKEN_STATUS, user.getStatus().name()
    );
  }

  private static EmailDestinationModel buildDestination(
          final UserModel user, final String subject, final String body) {

    return new EmailDestinationModel(
            user.getEmail().value(),
            user.getName().value(),
            subject,
            body
    );
  }

  private String loadTemplate(final String templateName) {
    final String path = "/templates/" + templateName;

    try (InputStream inputStream = openResourceStream(path)) {

      if (Objects.isNull(inputStream)) {
        throw EmailSenderException.becauseSendFailed(
                new IllegalStateException("Template not found: " + path));
      }

      return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

    } catch (final IOException exception) {
      throw EmailSenderException.becauseSendFailed(exception);
    }
  }

  InputStream openResourceStream(final String path) {
    return getClass().getResourceAsStream(path);
  }

  // VIOLACIÓN Regla 4: método sin estado no era static
  //  ahora es static
  private static String renderTemplate(
          final String template, final Map<String, String> values) {

    String result = template;

    for (final Map.Entry<String, String> entry : values.entrySet()) {
      final String token = "{{" + entry.getKey() + "}}";
      result = result.replace(token, entry.getValue());
    }

    return result;
  }

  // VIOLACIÓN Regla 7: nombre ambiguo (sendOrLog)
  //  nombre claro según responsabilidad
  private void sendEmail(final EmailDestinationModel destination) {
    try {
      emailSenderPort.send(destination);
    } catch (final EmailSenderException exception) {

      log.log(
              Level.WARNING,
              "[EmailNotificationService] Error enviando correo a: {0}",
              destination.getDestinationEmail()
      );

      throw exception;
    }
  }
}