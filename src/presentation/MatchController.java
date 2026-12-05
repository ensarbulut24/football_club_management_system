package presentation;

import domain.entity.Match;
import domain.entity.SystemAdmin;
import domain.repository.UserRepository;
import domain.repository.MatchRepository;
import domain.repository.SeatRepository;
import shared.Response;
import java.util.List;
import java.time.LocalDateTime;

/**
 * Controller handling match-related HTTP requests.
 * 
 * Entry point for Match Use Cases (e.g., Define & Publish New Match).
 */
public class MatchController {

    private UserRepository userRepository;
    private MatchRepository matchRepository;
    private SeatRepository seatRepository;

    public MatchController(UserRepository userRepo, MatchRepository matchRepo, SeatRepository seatRepo) {
        this.userRepository = userRepo;
        this.matchRepository = matchRepo;
        this.seatRepository = seatRepo;
    }

    /**
     * Retrieves a list of published upcoming matches.
     * 
     * From Class Diagram: getUpcomingMatches() : List<Match>
     */
    public List<Match> getUpcomingMatches() {
        return matchRepository.findAll();
    }

    /**
     * Handles the creation and publication of a new match.
     * 
     * From Class Diagram: createMatch(metadata) : Response
     * 
     * @param adminId     the ID of the SystemAdmin performing the action
     * @param matchId     unique identifier for the new match
     * @param homeTeam    name of the home team
     * @param awayTeam    name of the away team
     * @param matchDateTime date and time of the match
     * @param venue       stadium/venue name
     * @param seatConfigs list of seat configurations [category, count, price]
     * @return a standardized Response object
     */
    public Response createMatch(String adminId, String matchId, String homeTeam, String awayTeam, 
                                LocalDateTime matchDateTime, String venue, List<String[]> seatConfigs) {
        
        domain.entity.User user = userRepository.findById(adminId);
        
        if (user instanceof SystemAdmin) {
            SystemAdmin admin = (SystemAdmin) user;
            Match newMatch = admin.createMatch(matchId, homeTeam, awayTeam, matchDateTime, venue, seatConfigs);
            
            matchRepository.save(newMatch);
            for (domain.entity.Seat seat : newMatch.getSeats()) {
                seatRepository.save(seat);
            }
            return new Response(true, "Match successfully created and published.", newMatch);
        } else {
            return new Response(false, "Unauthorized: Only System Administrators can create matches.");
        }
    }
}
