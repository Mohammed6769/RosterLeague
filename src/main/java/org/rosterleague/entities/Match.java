package org.rosterleague.entities;

import java.io.Serial;
import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * A match played between two teams inside a league.
 * Points per match: win = 3, draw = 1, loss = 0.
 */
@Entity
@Table(name = "PERSISTENCE_ROSTER_MATCH")
public class Match implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public static final int POINTS_WIN = 3;
    public static final int POINTS_DRAW = 1;
    public static final int POINTS_LOSS = 0;

    private String id;
    private int matchNumber;
    private League league;
    private Team teamA;
    private Team teamB;
    private int goalsA;
    private int goalsB;
    private int pointsA;
    private int pointsB;

    /** Creates a new instance of Match */
    public Match() {
    }

    public Match(String id, int matchNumber, League league, Team teamA, Team teamB, int goalsA, int goalsB) {
        this.id = id;
        this.matchNumber = matchNumber;
        this.league = league;
        this.teamA = teamA;
        this.teamB = teamB;
        this.goalsA = goalsA;
        this.goalsB = goalsB;
        if (goalsA > goalsB) {
            this.pointsA = POINTS_WIN;
            this.pointsB = POINTS_LOSS;
        } else if (goalsA < goalsB) {
            this.pointsA = POINTS_LOSS;
            this.pointsB = POINTS_WIN;
        } else {
            this.pointsA = POINTS_DRAW;
            this.pointsB = POINTS_DRAW;
        }
    }

    @Id
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    /** Order of the match inside its league (1, 2, 3, ...). */
    public int getMatchNumber() {
        return matchNumber;
    }

    public void setMatchNumber(int matchNumber) {
        this.matchNumber = matchNumber;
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
    @JoinColumn(name = "TEAM_A_ID")
    public Team getTeamA() {
        return teamA;
    }

    public void setTeamA(Team teamA) {
        this.teamA = teamA;
    }

    @ManyToOne
    @JoinColumn(name = "TEAM_B_ID")
    public Team getTeamB() {
        return teamB;
    }

    public void setTeamB(Team teamB) {
        this.teamB = teamB;
    }

    public int getGoalsA() {
        return goalsA;
    }

    public void setGoalsA(int goalsA) {
        this.goalsA = goalsA;
    }

    public int getGoalsB() {
        return goalsB;
    }

    public void setGoalsB(int goalsB) {
        this.goalsB = goalsB;
    }

    public int getPointsA() {
        return pointsA;
    }

    public void setPointsA(int pointsA) {
        this.pointsA = pointsA;
    }

    public int getPointsB() {
        return pointsB;
    }

    public void setPointsB(int pointsB) {
        this.pointsB = pointsB;
    }
}
