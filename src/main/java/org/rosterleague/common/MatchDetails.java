package org.rosterleague.common;

import java.io.Serial;
import java.io.Serializable;

public class MatchDetails implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String leagueName;
    private final String teamA;
    private final String teamB;
    private final int goalsA;
    private final int goalsB;
    private final int pointsA;
    private final int pointsB;

    public MatchDetails(String id, String leagueName, String teamA, String teamB,
                        int goalsA, int goalsB, int pointsA, int pointsB) {
        this.id = id;
        this.leagueName = leagueName;
        this.teamA = teamA;
        this.teamB = teamB;
        this.goalsA = goalsA;
        this.goalsB = goalsB;
        this.pointsA = pointsA;
        this.pointsB = pointsB;
    }

    public String getId() {
        return id;
    }

    public String getLeagueName() {
        return leagueName;
    }

    public String getTeamA() {
        return teamA;
    }

    public String getTeamB() {
        return teamB;
    }

    public int getGoalsA() {
        return goalsA;
    }

    public int getGoalsB() {
        return goalsB;
    }

    public int getPointsA() {
        return pointsA;
    }

    public int getPointsB() {
        return pointsB;
    }


    @Override
    public String toString() {
        return teamA + ":" + pointsA + " - " + teamB + ":" + pointsB + " - " + goalsA + ":" + goalsB;
    }
}
