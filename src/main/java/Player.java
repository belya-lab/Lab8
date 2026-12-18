/** Футболист: имя, команда, забитые голы и игровой номер. */
public final class Player {
  private final String name;
  private final String team;
  private final int goals;
  private final int number;

  /** Создает футболиста и проверяет корректность полей. */
  public Player(String name, String team, int goals, int number) {
    if (name == null || name.isBlank() || team == null || team.isBlank()) {
      throw new IllegalArgumentException("Имя и команда не должны быть пустыми");
    }
    if (goals < 0 || number <= 0) {
      throw new IllegalArgumentException(
          "Голы должны быть неотрицательными, номер — положительным");
    }
    this.name = name.strip();
    this.team = team.strip();
    this.goals = goals;
    this.number = number;
  }

  public String getName() {
    return name;
  }

  public String getTeam() {
    return team;
  }

  public int getGoals() {
    return goals;
  }

  public int getNumber() {
    return number;
  }

  @Override
  public String toString() {
    return name + " | " + team + " | голов: " + goals + " | № " + number;
  }
}
