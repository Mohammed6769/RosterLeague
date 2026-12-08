package org.rosterleague.common;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public class StandingDetails implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String leagueName;
    private final int place;
    private final String teamId;
    private final String teamName;
    private final int points;
    private final int goalsFor;
    private final int goalsAgainst;
    private final double bonus;
    private final boolean eliminated;
    /** Players of the team, with the salaries updated after this league. */
    private final List<PlayerDetails> players;

    public StandingDetails(String leagueName, int place, String teamId, String teamName, int points,
                           int goalsFor, int goalsAgainst, double bonus, boolean eliminated,
                           List<PlayerDetails> players) {
        this.leagueName = leagueName;
        this.place = place;
        this.teamId = teamId;
        this.teamName = teamName;
        this.points = points;
        this.goalsFor = goalsFor;
        this.goalsAgainst = goalsAgainst;
        this.bonus = bonus;
        this.eliminated = eliminated;
        this.players = players;
    }

    public String getLeagueName() {
        return leagueName;
    }

    public int getPlace() {
        return place;
    }

    public String getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public int getPoints() {
        return points;
    }

    public int getGoalsFor() {
        return goalsFor;
    }

    public int getGoalsAgainst() {
        return goalsAgainst;
    }

    public double getBonus() {
        return bonus;
    }

    public boolean isEliminated() {
        return eliminated;
    }

    public List<PlayerDetails> getPlayers() {
        return players;
    }

    /** Format: "&lt;League name&gt;, place &lt;X&gt;, &lt;Team name&gt;, player &lt;Px&gt; – &lt;salary&gt;" */
    public String playerLine(PlayerDetails player) {
        return leagueName + ", place " + place + ", " + teamName + ", player " + player.getName()
                + " – " + String.format("%.0f", player.getSalary());
    }

    @Override
    public String toString() {
        return place + ". " + teamName + " - " + points + " points, goals " + goalsFor + ":" + goalsAgainst
                + (bonus > 0 ? ", bonus +" + String.format("%.0f", bonus) + " per player" : "")
                + (eliminated ? " - ELIMINATED" : "");
    }
}
