import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PlayerServiceTest {
  private final Player first = new Player("Иванов", "Амур", 12, 9);
  private final Player second = new Player("Петров", "Восток", 25, 10);
  private final Player third = new Player("Иванов", "Амур", 4, 8);
  private final Player fourth = new Player("Сидоров", "Восток", 10, 7);
  private final List<Player> players = List.of(first, second, third, fourth);

  @Test
  void parseValidLine() {
    Player player = PlayerFileReader.parse("  Иванов ; Амур ; 0 ; 9 ");
    assertEquals("Иванов", player.getName());
    assertEquals("Амур", player.getTeam());
    assertEquals(0, player.getGoals());
    assertEquals(9, player.getNumber());
  }

  @Test
  void readSkipsInvalidLines(@TempDir Path tempDir) throws IOException {
    Path file = tempDir.resolve("players.txt");
    Files.writeString(
        file,
        "Иванов;Амур;12;9\nошибка\nПетров;Восток;abc;10\nСидоров;Амур;-4;8\n" + "Орлов;Амур;0;1\n");
    List<String> warnings = new ArrayList<>();

    List<Player> result = PlayerFileReader.read(file, warnings::add);

    assertEquals(2, result.size());
    assertEquals(3, warnings.size());
    assertTrue(warnings.get(0).contains("Строка 2"));
    assertTrue(warnings.get(1).contains("Строка 3"));
    assertTrue(warnings.get(2).contains("Строка 4"));
    assertEquals("Орлов", result.get(1).getName());
  }

  @Test
  void groupAndFindUniqueNames() {
    Map<String, List<Player>> groups = PlayerService.groupByTeam(players);
    assertEquals(2, groups.size());
    assertEquals(List.of(first, third), groups.get("Амур"));
    assertEquals(List.of(second, fourth), groups.get("Восток"));
    Set<String> names = PlayerService.uniqueNames(players);
    assertEquals(Set.of("Иванов", "Петров", "Сидоров"), names);
    assertEquals(3, names.size());
    assertEquals(4, players.size());
  }

  @Test
  void topThreeSortsDescendingWithoutChangingSource() {
    assertEquals(List.of(second, first, fourth), PlayerService.topThree(players));
    assertEquals(List.of(first, second, third, fourth), players);
    assertEquals(List.of(first), PlayerService.topThree(List.of(first)));
    assertTrue(PlayerService.topThree(List.of()).isEmpty());
  }

  @Test
  void filterAndSumForBothThresholds() {
    Predicate<Player> aboveTen = PlayerService.aboveThreshold(10);
    List<Player> selected = PlayerService.filter(players, aboveTen);
    List<Player> empty =
        PlayerService.filter(players, PlayerService.aboveThreshold(Integer.MAX_VALUE));
    Calculation<Player> calculation = player -> player.getGoals();
    assertEquals(List.of(first, second), selected);
    assertTrue(empty.isEmpty());
    assertEquals(51.0, PlayerService.sum(players, calculation), 1e-9);
    assertEquals(37.0, PlayerService.sum(selected, calculation), 1e-9);
    assertEquals(0.0, PlayerService.sum(empty, calculation), 1e-9);
    assertEquals(6.0, PlayerService.sum(List.of(1, 2, 3), value -> value), 1e-9);
  }
}
