package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import java.io.PrintStream;
import java.util.Scanner;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ConsoleIO {

  private static final String ERROR_BLANK = "  Value cannot be blank. Please try again.";
  private static final String ERROR_INVALID_NUMBER = "  Invalid input. Please enter a number.";

  private final Scanner scanner;
  private final PrintStream out;

  public String readRequired(final String prompt) {
    // VIOLACIÓN Regla 4: nombre abreviado "v" en lugar del nombre descriptivo "value".
    //  se usa "value" para mantener claridad y consistencia semántica.
    String value;
    do {
      out.print(prompt);
      value = scanner.nextLine().trim();
      if (value.isBlank()) {
        // VIOLACIÓN Regla 10: texto hardcodeado directamente — debe ser una constante.
        //  se usa constante ERROR_BLANK.
        out.println(ERROR_BLANK);
      }
    } while (value.isBlank());
    return value;
  }

  public String readOptional(final String prompt) {
    out.print(prompt);
    return scanner.nextLine().trim();
  }

  public int readInt(final String prompt) {
    while (true) {
      out.print(prompt);
      // VIOLACIÓN Regla 4: nombre abreviado "r" en lugar del nombre descriptivo "rawInput".
      //  se usa "rawInput".
      final String rawInput = scanner.nextLine().trim();
      try {
        return Integer.parseInt(rawInput);
      } catch (final NumberFormatException ignored) {
        // VIOLACIÓN Regla 10: texto hardcodeado directamente — debe ser una constante.
        //  se usa constante ERROR_INVALID_NUMBER.
        out.println(ERROR_INVALID_NUMBER);
      }
    }
  }

  public void println(final String message) { out.println(message); }
  public void println() { out.println(); }
  public void printf(final String format, final Object... args) { out.printf(format, args); }
}