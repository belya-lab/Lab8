import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/** Выполняет операции над коллекциями игроков без Stream API. */
public final class PlayerService {
  private PlayerService() {}

  /** Группирует футболистов по командам. */
  public static Map<String, List<Player>> groupByTeam(List<Player> players) {
    Map<String, List<Player>> groups = new LinkedHashMap<>();
    for (Player player : players) {
      groups.computeIfAbsent(player.getTeam(), team -> new ArrayList<>()).add(player);
    }
    return groups;
  }

  /** Возвращает уникальные имена футболистов. */
  public static Set<String> uniqueNames(List<Player> players) {
    Set<String> names = new LinkedHashSet<>();
    for (Player player : players) {
      names.add(player.getName());
    }
    return names;
  }

  /** Выбирает до трех футболистов по убыванию количества голов. */
  public static List<Player> topThree(List<Player> players) {
    List<Player> sorted = new ArrayList<>(players);
    Comparator<Player> byGoals = Comparator.comparingInt(Player::getGoals).reversed();
    sorted.sort(byGoals);
    return new ArrayList<>(sorted.subList(0, Math.min(3, sorted.size())));
  }

  /** Создает условие отбора игроков, у которых число голов строго больше порога. */
  public static Predicate<Player> aboveThreshold(int threshold) {
    return player -> player.getGoals() > threshold;
  }

  /** Отбирает игроков, удовлетворяющих условию. */
  public static List<Player> filter(List<Player> players, Predicate<Player> predicate) {
    List<Player> selected = new ArrayList<>();
    for (Player player : players) {
      if (predicate.test(player)) {
        selected.add(player);
      }
    }
    return selected;
  }

  /** Суммирует вычисляемые значения элементов списка любого типа. */
  public static <T> double sum(List<T> values, Calculation<T> calculation) {
    double total = 0;
    for (T value : values) {
      total += calculation.calculate(value);
    }
    return total;
  }
}
