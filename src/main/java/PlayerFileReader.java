import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Читает текстовый файл и пропускает строки с ошибками. */
public final class PlayerFileReader {
  private PlayerFileReader() {}

  /** Преобразует строку формата name;team;goals;number в объект Player. */
  public static Player parse(String line) {
    String[] fields = line.split(";", -1);
    if (fields.length != 4) {
      throw new IllegalArgumentException("Ожидалось четыре поля");
    }
    try {
      int goals = Integer.parseInt(fields[2].strip());
      int number = Integer.parseInt(fields[3].strip());
      return new Player(fields[0], fields[1], goals, number);
    } catch (NumberFormatException exception) {
      throw new IllegalArgumentException("Голы и номер должны быть целыми числами", exception);
    }
  }

  /** Загружает игроков из файла UTF-8; о некорректных строках сообщает отдельно. */
  public static List<Player> read(Path path, Consumer<String> warnings) throws IOException {
    List<Player> players = new ArrayList<>();
    try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      String line;
      int lineNumber = 0;
      while ((line = reader.readLine()) != null) {
        lineNumber++;
        try {
          players.add(parse(line));
        } catch (IllegalArgumentException exception) {
          warnings.accept("Строка " + lineNumber + " пропущена: " + exception.getMessage());
        }
      }
    }
    return players;
  }
}
