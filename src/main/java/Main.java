import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/** Консольная программа практики № 8, вариант 9. */
public final class Main {
  private Main() {}

  /** Загружает исходный список и выводит результаты всех заданий практики. */
  public static void main(String[] args) {
    Path path = Path.of(args.length == 0 ? "players.txt" : args[0]);
    Consumer<String> printer = System.out::println;
    List<Player> players;

    try {
      players = PlayerFileReader.read(path, printer);
    } catch (IOException exception) {
      printer.accept("Не удалось прочитать файл: " + path + " (" + exception.getMessage() + ")");
      return;
    }

    printer.accept("\nИсходный список (" + players.size() + " игроков):");
    for (Player player : players) {
      printer.accept(player.toString());
    }

    printer.accept("\nГруппировка по командам (Map):");
    Map<String, List<Player>> teams = PlayerService.groupByTeam(players);
    for (Map.Entry<String, List<Player>> entry : teams.entrySet()) {
      printer.accept(entry.getKey() + ":");
      for (Player player : entry.getValue()) {
        printer.accept("  " + player);
      }
    }

    Set<String> names = PlayerService.uniqueNames(players);
    printer.accept("\nУникальные имена (Set): " + names);
    printer.accept("Размер списка: " + players.size());
    printer.accept("Количество уникальных имен: " + names.size());
    printer.accept("Повторяющихся записей имен: " + (players.size() - names.size()));

    printer.accept("\nТоп-3 по голам:");
    int place = 1;
    for (Player player : PlayerService.topThree(players)) {
      printer.accept(place++ + ". " + player);
    }

    Function<Player, String> report =
        player -> player.getName() + ": " + player.getGoals() + " гол.";
    Calculation<Player> goalsCalculation = player -> player.getGoals();
    printer.accept(
        "\nСумма голов исходного списка: " + PlayerService.sum(players, goalsCalculation));

    // Второй порог гарантирует пустой результат для любого допустимого количества голов.
    int[] thresholds = {10, Integer.MAX_VALUE};
    for (int threshold : thresholds) {
      Predicate<Player> predicate = PlayerService.aboveThreshold(threshold);
      List<Player> selected = PlayerService.filter(players, predicate);
      printer.accept("\nОтбор: голов > " + threshold + ". Найдено: " + selected.size());
      if (selected.isEmpty()) {
        printer.accept("Нет подходящих игроков.");
      }
      for (Player player : selected) {
        printer.accept(report.apply(player));
      }
      printer.accept(
          "Сумма голов отобранного списка: " + PlayerService.sum(selected, goalsCalculation));
    }
  }
}
