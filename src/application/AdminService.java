package application;

import domain.entity.Match;
import domain.entity.Seat;
import domain.entity.Ticket;
import domain.entity.SystemAdmin;
import domain.repository.MatchRepository;
import domain.repository.SeatRepository;
import domain.repository.TicketRepository;
import domain.repository.UserRepository;
import shared.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class AdminService {

    private UserRepository userRepository;
    private MatchRepository matchRepository;
    private SeatRepository seatRepository;
    private TicketRepository ticketRepository;

    public AdminService(UserRepository userRepo, MatchRepository matchRepo, 
                        SeatRepository seatRepo, TicketRepository ticketRepo) {
        this.userRepository = userRepo;
        this.matchRepository = matchRepo;
        this.seatRepository = seatRepo;
        this.ticketRepository = ticketRepo;
    }

    /**
     * Updates the price of a specific seat dynamically only for a specific match.
     */
    public Response updateSeatPrice(String adminId, String seatId, double newPrice) {
        // Validate administrator role
        domain.entity.User user = userRepository.findById(adminId);
        if (!(user instanceof SystemAdmin)) {
            return new Response(false, "Yetkisiz islem: Sadece Sistem Yoneticileri fiyat guncelleyebilir.");
        }

        // Validate seat presence
        Seat seat = seatRepository.findById(seatId);
        if (seat == null) {
            return new Response(false, "Koltuk bulunamadi.");
        }

        if (newPrice < 0) {
            return new Response(false, "Fiyat negatif olamaz.");
        }

        // Dynamically update the price of that seat
        seat.setPrice(newPrice);
        seatRepository.save(seat);

        return new Response(true, "Koltuk fiyati basariyla guncellendi. Yeni Fiyat: " + newPrice + " TL", seat);
    }

    /**
     * Generates a weekly financial report containing total tickets sold and total revenue.
     */
    public Response getWeeklyFinancialReport(String adminId, int weekNumber) {
        // Validate administrator role
        domain.entity.User user = userRepository.findById(adminId);
        if (!(user instanceof SystemAdmin)) {
            return new Response(false, "Yetkisiz islem: Sadece Sistem Yoneticileri raporlari goruntuleyebilir.");
        }

        if (weekNumber < 1 || weekNumber > 34) {
            return new Response(false, "Hafta numarasi 1-34 arasinda olmalidir.");
        }

        // Get all matches and filter those scheduled for this week
        List<Match> allMatches = matchRepository.findAll();
        Set<String> weekMatchIds = new HashSet<>();
        for (Match m : allMatches) {
            if (getWeekNumber(m.getMatchId()) == weekNumber) {
                weekMatchIds.add(m.getMatchId());
            }
        }

        if (weekMatchIds.isEmpty()) {
            return new Response(true, "Secilen hafta icin mac bulunmamaktadir.", new WeeklyReportData(0, 0.0));
        }

        // Filter tickets belonging to matches of this week and sum their prices (Only Single Tickets)
        List<Ticket> allTickets = ticketRepository.findAll();
        int ticketsSold = 0;
        double totalRevenue = 0.0;

        for (Ticket t : allTickets) {
            if (weekMatchIds.contains(t.getMatchId())) {
                if (t.getStatus() == domain.enums.TicketStatus.ACTIVE || t.getStatus() == domain.enums.TicketStatus.USED) {
                    if (!t.isSeasonTicket() && t.getPurchasePrice() > 0.0) {
                        ticketsSold++;
                        totalRevenue += t.getPurchasePrice();
                    }
                }
            }
        }

        WeeklyReportData report = new WeeklyReportData(ticketsSold, totalRevenue);
        return new Response(true, "Rapor basariyla olusturuldu.", report);
    }

    /**
     * Generates a global report for season tickets (Kombines) sold and their total revenue.
     */
    public Response getKombineFinancialReport(String adminId) {
        // Validate administrator role
        domain.entity.User user = userRepository.findById(adminId);
        if (!(user instanceof SystemAdmin)) {
            return new Response(false, "Yetkisiz islem: Sadece Sistem Yoneticileri raporlari goruntuleyebilir.");
        }

        int totalSold = ticketRepository.getTotalKombinesSold();
        double totalRevenue = ticketRepository.getTotalKombineRevenue();

        KombineReportData report = new KombineReportData(totalSold, totalRevenue);
        return new Response(true, "Kombine raporu basariyla olusturuldu.", report);
    }

    private int getWeekNumber(String matchId) {
        if (matchId != null && matchId.startsWith("M-W")) {
            try {
                int wIndex = matchId.indexOf('W');
                if (wIndex != -1) {
                    int dashIndex = matchId.indexOf('-', wIndex);
                    String weekStr;
                    if (dashIndex != -1) {
                        weekStr = matchId.substring(wIndex + 1, dashIndex);
                    } else {
                        weekStr = matchId.substring(wIndex + 1);
                    }
                    return Integer.parseInt(weekStr);
                }
            } catch (Exception e) {
                return 0;
            }
        }
        return 0;
    }

    public static class WeeklyReportData {
        private final int ticketsSold;
        private final double totalRevenue;

        public WeeklyReportData(int ticketsSold, double totalRevenue) {
            this.ticketsSold = ticketsSold;
            this.totalRevenue = totalRevenue;
        }

        public int getTicketsSold() { return ticketsSold; }
        public double getTotalRevenue() { return totalRevenue; }
    }

    public static class KombineReportData {
        private final int totalSold;
        private final double totalRevenue;

        public KombineReportData(int totalSold, double totalRevenue) {
            this.totalSold = totalSold;
            this.totalRevenue = totalRevenue;
        }

        public int getTotalSold() { return totalSold; }
        public double getTotalRevenue() { return totalRevenue; }
    }
}
