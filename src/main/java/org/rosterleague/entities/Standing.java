package org.rosterleague.entities;

import java.io.Serial;
import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * The final position of a team in a league, after all the matches of the league were played.
 */
@Entity
@Table(name = "PERSISTENCE_ROSTER_STANDING")
public class Standing implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private League league;
    private Team team;
    private int place;
    private int points;
    private int goalsFor;
    private int goalsAgainst;
    private double bonus;
    private boolean eliminated;

    /** Creates a new instance of Standing */
    public Standing() {
    }

    public Standing(String id, League league, Team team, int place, int points, int goalsFor, int goalsAgainst,
                    double bonus, boolean eliminated) {
        this.id = id;
        this.league = league;
        this.team = team;
        this.place = place;
        this.points = points;
        this.goalsFor = goalsFor;
        this.goalsAgainst = goalsAgainst;
        this.bonus = bonus;
        this.eliminated = eliminated;
    }

    @Id
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @ManyToOne
    @JoinColumn(name = "LEAGUE_ID")
    public League getLeague() {
        return league;
    }

    public void setLeague(League league) {
        this.league = league;
    }

    @ManyToOne
    @JoinColumn(name = "TEAM_ID")
    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    @Column(name = "PLACE_NO")
    public int getPlace() {
        return place;
    }

    public void setPlace(int place) {
        this.place = place;
    }

    @Column(name = "TOTAL_POINTS")
    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getGoalsFor() {
        return goalsFor;
    }

    public void setGoalsFor(int goalsFor) {
        this.goalsFor = goalsFor;
    }

    public int getGoalsAgainst() {
        return goalsAgainst;
    }

    public void setGoalsAgainst(int goalsAgainst) {
        this.goalsAgainst = goalsAgainst;
    }

    /** Salary bonus received by every player of the team for this place. */
    public double getBonus() {
        return bonus;
    }

    public void setBonus(double bonus) {
        this.bonus = bonus;
    }

    /** True if the team finished last in this league and was eliminated from the next tournaments. */
    public boolean isEliminated() {
        return eliminated;
    }

    public void setEliminated(boolean eliminated) {
        this.eliminated = eliminated;
    }
}
