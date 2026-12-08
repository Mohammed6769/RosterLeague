package org.rosterleague.ejb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.Logger;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.rosterleague.common.MatchDetails;
import org.rosterleague.common.PlayerDetails;
import org.rosterleague.common.StandingDetails;
import org.rosterleague.common.Tournament;
import org.rosterleague.entities.*;

/**
 * Plays the Roster League tournaments: round robin matches with random scores,
 * standings (3 / 1 / 0 points), salary bonuses for the first 3 places and elimination of the last team.
 */
@Stateless
public class TournamentBean implements Tournament, Serializable {

    private static final Logger logger = Logger.getLogger(TournamentBean.class.getName());

    /** Salary bonus for every player of the teams on places 1, 2 and 3. */
    public static final double[] BONUSES = {30000, 20000, 10000};
    /** Random scores are generated between 0 and MAX_GOALS goals. */
    public static final int MAX_GOALS = 5;

    /** Orders ids like "T2" before "T10" and "P2" before "P10". */
    static final Comparator<String> NATURAL_ID_ORDER =
            Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder());

    private final Random random = new Random();

    @PersistenceContext
    private EntityManager em;

    private CriteriaBuilder cb;

    @PostConstruct
    private void init() {
        cb = em.getCriteriaBuilder();
    }

    @Override
    public List<MatchDetails> playLeague(String leagueId) {
        logger.info("playLeague " + leagueId);
        try {
            League league = em.find(League.class, leagueId);
            List<Team> teams = getActiveTeams();

            for (Team team : teams) {
                league.addTeam(team);
                team.addLeague(league);
            }

            List<MatchDetails> details = new ArrayList<>();
            int matchNumber = 1;
            for (int i = 0; i < teams.size(); i++) {
                for (int j = i + 1; j < teams.size(); j++) {
                    Match match = new Match(leagueId + "-M" + matchNumber, matchNumber, league,
                            teams.get(i), teams.get(j), random.nextInt(MAX_GOALS + 1), random.nextInt(MAX_GOALS + 1));
                    em.persist(match);
                    details.add(toDetails(match));
                    matchNumber++;
                }
            }
            return details;
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    @Override
    public List<StandingDetails> computeStandings(String leagueId, boolean eliminateLast) {
        logger.info("computeStandings " + leagueId);
        try {
            League league = em.find(League.class, leagueId);

            // points, goals scored, goals conceded for every team that played in the league
            Map<Team, int[]> table = new HashMap<>();
            for (Match match : getMatchesOfLeague(leagueId)) {
                add(table, match.getTeamA(), match.getPointsA(), match.getGoalsA(), match.getGoalsB());
                add(table, match.getTeamB(), match.getPointsB(), match.getGoalsB(), match.getGoalsA());
            }

            // ranking: points, then goal difference, then goals scored, then team name
            List<Team> ranking = new ArrayList<>(table.keySet());
            ranking.sort(Comparator
                    .comparingInt((Team t) -> -table.get(t)[0])
                    .thenComparingInt(t -> -(table.get(t)[1] - table.get(t)[2]))
                    .thenComparingInt(t -> -table.get(t)[1])
                    .thenComparing(Team::getName));

            List<StandingDetails> details = new ArrayList<>();
            for (int place = 1; place <= ranking.size(); place++) {
                Team team = ranking.get(place - 1);
                int[] row = table.get(team);
                double bonus = place <= BONUSES.length ? BONUSES[place - 1] : 0;
                boolean eliminated = eliminateLast && place == ranking.size();

                for (Player player : team.getPlayers()) {
                    player.setSalary(player.getSalary() + bonus);
                }
                if (eliminated) {
                    team.setEliminated(true);
                }

                Standing standing = new Standing(leagueId + "-" + team.getId(), league, team, place,
                        row[0], row[1], row[2], bonus, eliminated);
                em.persist(standing);

                details.add(new StandingDetails(league.getName(), place, team.getId(), team.getName(),
                        row[0], row[1], row[2], bonus, eliminated, playersOf(team)));
            }
            return details;
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    private List<Team> getActiveTeams() {
        CriteriaQuery<Team> cq = cb.createQuery(Team.class);
        Root<Team> team = cq.from(Team.class);
        cq.where(cb.isFalse(team.get(Team_.eliminated)));
        cq.select(team);
        List<Team> teams = new ArrayList<>(em.createQuery(cq).getResultList());
        teams.sort(Comparator.comparing(Team::getId, NATURAL_ID_ORDER));
        return teams;
    }

    private List<Match> getMatchesOfLeague(String leagueId) {
        CriteriaQuery<Match> cq = cb.createQuery(Match.class);
        Root<Match> match = cq.from(Match.class);
        cq.where(cb.equal(match.get(Match_.league).get(League_.id), leagueId));
        cq.orderBy(cb.asc(match.get(Match_.matchNumber)));
        cq.select(match);
        return em.createQuery(cq).getResultList();
    }

    private static void add(Map<Team, int[]> table, Team team, int points, int scored, int conceded) {
        int[] row = table.computeIfAbsent(team, t -> new int[3]);
        row[0] += points;
        row[1] += scored;
        row[2] += conceded;
    }

    private static List<PlayerDetails> playersOf(Team team) {
        List<PlayerDetails> players = new ArrayList<>();
        for (Player player : team.getPlayers()) {
            players.add(new PlayerDetails(player.getId(), player.getName(), player.getPosition(), player.getSalary()));
        }
        players.sort(Comparator.comparing(PlayerDetails::getId, NATURAL_ID_ORDER));
        return players;
    }

    private static MatchDetails toDetails(Match match) {
        return new MatchDetails(match.getId(), match.getLeague().getName(),
                match.getTeamA().getName(), match.getTeamB().getName(),
                match.getGoalsA(), match.getGoalsB(), match.getPointsA(), match.getPointsB());
    }
}
