package org.rosterleague.servlet;

import java.io.*;
import java.util.List;
import java.util.Random;

import jakarta.inject.Inject;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import org.rosterleague.common.LeagueDetails;
import org.rosterleague.common.MatchDetails;
import org.rosterleague.common.PlayerDetails;
import org.rosterleague.common.Request;
import org.rosterleague.common.StandingDetails;
import org.rosterleague.common.TeamDetails;
import org.rosterleague.common.Tournament;

/**
 * Roster League: every request clears the database, creates the leagues, teams and players
 * and plays the three tournaments, printing the matches, standings and updated salaries.
 */
@WebServlet(name = "mainServlet", value = "/")
public class MainServlet extends HttpServlet {

    /** Leagues in the order the tournaments are played. */
    private static final String[][] LEAGUES = {
            {"L1", "Champions League"},
            {"L2", "UEFA Super Cup"},
            {"L3", "FIFA International Cup"}};

    private static final String[][] TEAMS = {
            {"T1", "Real Madrid", "Madrid"},
            {"T2", "Barcelona", "Barcelona"},
            {"T3", "Manchester United", "Manchester"},
            {"T4", "Bayern Munchen", "Munchen"},
            {"T5", "Juventus", "Torino"}};

    private static final String[] POSITIONS = {"goalkeeper", "defender", "defender", "midfielder", "forward"};
    private static final int PLAYERS_PER_TEAM = 5;
    private static final int MIN_SALARY = 1000;
    private static final int MAX_SALARY = 10000;

    @Inject
    Request ejbRequest;

    @Inject
    Tournament tournament;

    PrintWriter printer;

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");
        printer = response.getWriter();

        ejbRequest.clearAllEntities();
        insertInfo();
        playTournaments();
    }

    private void insertInfo() {
        try {
            // Leagues (soccer -> SummerLeague)
            for (String[] league : LEAGUES) {
                ejbRequest.createLeague(new LeagueDetails(league[0], league[1], "Soccer"));
            }

            // Teams; they are registered in a league when they play in it
            for (String[] team : TEAMS) {
                ejbRequest.createTeam(new TeamDetails(team[0], team[1], team[2]));
            }

            // Players P1..P25, 5 per team, random salary in [1000, 10000]
            Random random = new Random();
            int playerNo = 1;
            for (String[] team : TEAMS) {
                for (int i = 0; i < PLAYERS_PER_TEAM; i++) {
                    String id = "P" + playerNo++;
                    double salary = MIN_SALARY + random.nextInt(MAX_SALARY - MIN_SALARY + 1);
                    ejbRequest.createPlayer(id, id, POSITIONS[i], salary);
                    ejbRequest.addPlayer(id, team[0]);
                }
            }

            printer.println("Initial players and salaries: ");
            for (String[] team : TEAMS) {
                for (PlayerDetails player : sorted(ejbRequest.getPlayersOfTeam(team[0]))) {
                    printer.println(team[1] + ", player " + player.getName() + " – "
                            + String.format("%.0f", player.getSalary()));
                }
            }
            printer.println();

        } catch (Exception ex) {
            printer.println("Caught an exception: " + ex.getClass() + " : " + ex.getMessage());
            ex.printStackTrace(printer);
        }
    }

    private void playTournaments() {
        try {
            for (int round = 0; round < LEAGUES.length; round++) {
                String leagueId = LEAGUES[round][0];
                boolean lastRound = round == LEAGUES.length - 1;

                printer.println("==================== Round " + (round + 1) + ": "
                        + ejbRequest.getLeague(leagueId).getName() + " ====================");
                printer.println();

                printer.println("Matches: ");
                List<MatchDetails> matches = tournament.playLeague(leagueId);
                printDetailsList(matches);

                printer.println("Standings: ");
                List<StandingDetails> standings = tournament.computeStandings(leagueId, !lastRound);
                printDetailsList(standings);

                printer.println("Players and updated salaries: ");
                for (StandingDetails standing : standings) {
                    for (PlayerDetails player : standing.getPlayers()) {
                        printer.println(standing.playerLine(player));
                    }
                }
                printer.println();
            }
        } catch (Exception ex) {
            printer.println("Caught an exception: " + ex.getClass() + " : " + ex.getMessage());
            ex.printStackTrace(printer);
        }
    }

    private static List<PlayerDetails> sorted(List<PlayerDetails> players) {
        players.sort((a, b) -> a.getId().length() != b.getId().length()
                ? Integer.compare(a.getId().length(), b.getId().length())
                : a.getId().compareTo(b.getId()));
        return players;
    }

    private void printDetailsList(List<?> list) {
        for (Object details : list) {
            printer.println(details.toString());
        }
        printer.println();
    }
}
