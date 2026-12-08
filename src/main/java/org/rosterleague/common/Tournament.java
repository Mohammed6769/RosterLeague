package org.rosterleague.common;

import java.util.List;

/**
 * Business operations of the Roster League tournaments.
 */
public interface Tournament {

    /**
     * Every team that is not eliminated plays every other one once, with random scores.
     * The teams are registered in the league.
     */
    List<MatchDetails> playLeague(String leagueId);

    /**
     * Computes the standings of a league from its matches, gives the salary bonus to every player of
     * the first 3 teams (+30000, +20000, +10000) and, if requested, eliminates the last team.
     */
    List<StandingDetails> computeStandings(String leagueId, boolean eliminateLast);
}
