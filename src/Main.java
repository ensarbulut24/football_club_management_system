import application.RefundService;
import application.SeasonTicketService;
import application.TicketPurchaseService;
import application.TicketTransferService;
import domain.entity.Match;
import domain.entity.RegisteredFan;
import domain.entity.SeasonTicketHolder;
import domain.entity.Ticket;
import domain.entity.Seat;
import domain.value.Team;
import domain.value.MatchSlot;
import domain.service.LeagueFixtureGenerator;
import infrastructure.InMemorySeatRepository;
import infrastructure.InMemoryTicketRepository;
import infrastructure.InMemoryUserRepository;
import infrastructure.InMemoryMatchRepository;
import infrastructure.PaymentGatewayAPI;
import presentation.MatchController;
import shared.Response;
import presentation.TicketController;
import application.AdminService;
import presentation.AdminController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Main {

    // ===== Infrastructure =====
    private static InMemoryUserRepository userRepo;
    private static InMemoryTicketRepository ticketRepo;
    private static InMemorySeatRepository seatRepo;
    private static InMemoryMatchRepository matchRepo;
    private static infrastructure.InMemorySeasonPassRepository seasonPassRepo;
    private static PaymentGatewayAPI paymentAPI;
    private static MatchController matchController;
    private static TicketController ticketController;
    private static RefundService refundService;
    private static AdminController adminController;

    // ===== Session State =====
    private static domain.entity.User loggedInUser = null;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // ===== League Data =====
    private static List<Team> leagueTeams;
    private static final LocalDate SEASON_START = LocalDate.of(2026, 9, 5);
    private static final String SEASON_YEAR = "2026-2027";

    // ===== Seat Configuration =====
    private static final List<String[]> SEAT_CONFIG = new ArrayList<>();
    static {
        SEAT_CONFIG.add(new String[]{"VIP", "4", "2500.0"});
        SEAT_CONFIG.add(new String[]{"Standard", "6", "750.0"});
    }

    // ========================================================================
    //                              MAIN METHOD
    // ========================================================================
    public static void main(String[] args) {
        setupSystem();
        seedLeagueFixture();

        Scanner scanner = new Scanner(System.in);
        boolean systemRunning = true;

        while (systemRunning) {
            loggedInUser = null;

            System.out.println("\n===============================================================");
            System.out.println("       DEU PASOLIG - SUPER LIG " + SEASON_YEAR);
            System.out.println("===============================================================");

            // ===== LOGIN / REGISTER LOOP =====
            while (loggedInUser == null) {
                System.out.println("  1. Giris Yap (Mevcut Kullanici)");
                System.out.println("  2. Kayit Ol (Yeni Kullanici)");
                System.out.print("  Seciminiz => ");
                String loginChoice = scanner.nextLine().trim();

                if (loginChoice.equals("1")) {
                    handleLogin(scanner);
                } else if (loginChoice.equals("2")) {
                    handleRegister(scanner);
                } else {
                    System.out.println("  [-] HATA: Gecersiz secim.\n");
                }
            }

            // ===== MAIN MENU LOOP =====
            boolean loggedIn = true;
            while (loggedIn) {
                System.out.println("\n===============================================================");
                System.out.println("  Hos geldiniz, " + loggedInUser.getFullName() + "!");
                System.out.println("===============================================================");

                int menuIndex = 1;
                int fixtureOption = -1, seasonOption = -1, listOption = -1;
                int cancelOption = -1, transferOption = -1;
                int adminMatchManageOption = -1;
                int adminFinancialReportOption = -1;
                int adminKombineReportOption = -1;

                if (loggedInUser instanceof RegisteredFan) {
                    fixtureOption = menuIndex++;
                    System.out.println("  " + fixtureOption + ". Fikstur Goruntule & Tekli Bilet Al");

                    seasonOption = menuIndex++;
                    System.out.println("  " + seasonOption + ". Sezonluk Kombine Al");

                    listOption = menuIndex++;
                    System.out.println("  " + listOption + ". Biletlerimi Gor");

                    cancelOption = menuIndex++;
                    System.out.println("  " + cancelOption + ". Bileti Iptal Et ve Iade Al");

                    if (loggedInUser instanceof SeasonTicketHolder) {
                        transferOption = menuIndex++;
                        System.out.println("  " + transferOption + ". Bilet Transfer Et");
                    }
                }
                if (loggedInUser instanceof domain.entity.SystemAdmin) {
                    adminMatchManageOption = menuIndex++;
                    System.out.println("  " + adminMatchManageOption + ". [Admin] Haftalik Fikstur Goruntule ve Mac Yonetimi");

                    adminFinancialReportOption = menuIndex++;
                    System.out.println("  " + adminFinancialReportOption + ". [Admin] Haftalik Satis ve Gelir Raporu (Sadece Tekli Biletler)");

                    adminKombineReportOption = menuIndex++;
                    System.out.println("  " + adminKombineReportOption + ". [Admin] Kombine Satis ve Toplam Gelir Raporu");
                }
                System.out.println("  0. Cikis (Log out)");
                System.out.println("===============================================================");
                System.out.print("  Seciminiz => ");

                String choice = scanner.nextLine().trim();

                if (choice.equals("0")) {
                    loggedIn = false;
                    printSuccess("Cikis yapiliyor. Iyi gunler!");
                } else if (choice.equals(String.valueOf(fixtureOption)) && fixtureOption != -1) {
                    handleFixtureAndBuyTicket(scanner);
                } else if (choice.equals(String.valueOf(seasonOption)) && seasonOption != -1) {
                    handleBuySeasonTicket(scanner);
                } else if (choice.equals(String.valueOf(listOption)) && listOption != -1) {
                    handleListTickets();
                    pauseScreen(scanner);
                } else if (choice.equals(String.valueOf(cancelOption)) && cancelOption != -1) {
                    handleCancelTicket(scanner);
                    pauseScreen(scanner);
                } else if (choice.equals(String.valueOf(transferOption)) && transferOption != -1) {
                    handleTransferTicket(scanner);
                    pauseScreen(scanner);
                } else if (choice.equals(String.valueOf(adminMatchManageOption)) && adminMatchManageOption != -1) {
                    handleAdminMatchManagement(scanner);
                } else if (choice.equals(String.valueOf(adminFinancialReportOption)) && adminFinancialReportOption != -1) {
                    handleAdminWeeklyReport(scanner);
                    pauseScreen(scanner);
                } else if (choice.equals(String.valueOf(adminKombineReportOption)) && adminKombineReportOption != -1) {
                    handleAdminKombineReport(scanner);
                    pauseScreen(scanner);
                } else {
                    printError("Gecersiz secim! Lutfen listedeki numaralardan birini giriniz.");
                    pauseScreen(scanner);
                }
            }

            System.out.println("\nTekrar giris yapmak ister misiniz? (Evet icin 1'e, cikis yapmak icin Enter'a basiniz)");
            String restartChoice = scanner.nextLine().trim();
            if (!restartChoice.equals("1")) {
                systemRunning = false;
                printSuccess("Sistem kapatiliyor. Iyi gunler!");
            }
        }
        scanner.close();
    }

    // ========================================================================
    //                           LOGIN & REGISTER
    // ========================================================================
    private static void handleLogin(Scanner scanner) {
        System.out.print("  TCKN veya Kullanici Adi Giriniz: ");
        String loginId = scanner.nextLine().trim();

        domain.entity.User u = userRepo.findByUsername(loginId);
        if (u == null) {
            u = userRepo.findByTckn(loginId);
        }

        if (u == null) {
            System.out.println("  [-] HATA: Kullanici bulunamadi! Lutfen tekrar deneyin.\n");
            return;
        }

        boolean firstAttempt = true;
        while (true) {
            if (firstAttempt) {
                System.out.print("  Sifre Giriniz: ");
            } else {
                System.out.print("  Sifre Giriniz (Geri donmek icin 0): ");
            }

            String pass = scanner.nextLine().trim();
            if (!firstAttempt && pass.equals("0")) {
                break;
            }

            if (u.login(pass)) {
                loggedInUser = u;
                break;
            } else {
                System.out.println("  [-] HATA: Sifre yanlis! Lutfen tekrar giriniz.\n");
                firstAttempt = false;
            }
        }
    }

    private static void handleRegister(Scanner scanner) {
        String newFullName = "";
        while (true) {
            System.out.print("  Ad Soyad Giriniz (Ana menuye donmek icin 0): ");
            newFullName = scanner.nextLine().trim();
            if (newFullName.equals("0")) return;
            if (newFullName.isEmpty()) {
                System.out.println("  [-] HATA: Ad Soyad bos olamaz!");
                continue;
            }
            String[] words = newFullName.split("\\s+");
            if (words.length < 2) {
                System.out.println("  [-] HATA: Lutfen ad ve soyadinizi bosluk birakarak tam giriniz.");
                continue;
            }
            break;
        }

        String newTckn = "";
        while (true) {
            System.out.print("  TCKN Giriniz (Ana menuye donmek icin 0): ");
            newTckn = scanner.nextLine().trim();
            if (newTckn.equals("0")) return;

            if (!shared.TCKimlikValidator.isTcKimlikGecerli(newTckn)) {
                System.out.println("  [-] HATA: Gecersiz TC Kimlik Numarasi! Lutfen gecerli bir TC Kimlik giriniz.\n");
            } else if (userRepo.findByTckn(newTckn) != null) {
                System.out.println("  [-] HATA: Bu TCKN sisteme zaten kayitli! Lutfen baska bir TC Kimlik giriniz.\n");
            } else {
                break;
            }
        }

        String newUsername = "";
        while (true) {
            System.out.print("  Kullanici Adi Belirleyiniz (Ana menuye donmek icin 0): ");
            newUsername = scanner.nextLine().trim();
            if (newUsername.equals("0")) return;

            if (userRepo.findByUsername(newUsername) != null) {
                System.out.println("  [-] HATA: Bu kullanici adi alinmis! Lutfen farkli bir kullanici adi giriniz.\n");
            } else {
                break;
            }
        }

        String newPass1 = "";
        String newPass2 = "";
        while (true) {
            System.out.print("  Sifre Belirleyiniz (Ana menuye donmek icin 0): ");
            newPass1 = scanner.nextLine().trim();
            if (newPass1.equals("0")) return;

            System.out.print("  Sifreyi Tekrar Giriniz (Ana menuye donmek icin 0): ");
            newPass2 = scanner.nextLine().trim();
            if (newPass2.equals("0")) return;

            if (!newPass1.equals(newPass2)) {
                System.out.println("  [-] HATA: Sifreler uyusmuyor! Lutfen tekrar giriniz.\n");
            } else {
                break;
            }
        }

        String newUserId = "U-FAN-" + (System.currentTimeMillis() % 10000);
        RegisteredFan newFan = new RegisteredFan(newUserId, newTckn, newFullName, newUsername, newPass1);
        userRepo.save(newFan);
        System.out.println("  [+] BASARILI: Kayit tamamlandi! Simdi giris yapabilirsiniz.\n");
    }

    // ========================================================================
    //                        FIXTURE VIEW & BUY TICKET
    // ========================================================================
    private static void handleFixtureAndBuyTicket(Scanner scanner) {
        while (true) {
            printHeader("FIKSTUR GORUNTULE - SUPER LIG " + SEASON_YEAR);
            System.out.println("  Hafta seciniz (1-34), 0 = Geri Don");
            System.out.print("  Hafta => ");
            String weekInput = scanner.nextLine().trim();

            if (weekInput.equals("0")) return;

            int weekNum;
            try {
                weekNum = Integer.parseInt(weekInput);
            } catch (NumberFormatException e) {
                printError("Gecersiz hafta numarasi!");
                pauseScreen(scanner);
                continue;
            }
            if (weekNum < 1 || weekNum > 34) {
                printError("Hafta numarasi 1-34 arasinda olmalidir!");
                pauseScreen(scanner);
                continue;
            }

            // List matches for this week
            List<Match> allMatches = matchController.getUpcomingMatches();
            List<Match> weekMatches = new ArrayList<>();
            for (Match m : allMatches) {
                if (getWeekNumber(m) == weekNum) {
                    weekMatches.add(m);
                }
            }
            weekMatches.sort(Comparator.comparing(Match::getMatchDateTime));

            if (weekMatches.isEmpty()) {
                printError("Bu hafta icin mac bulunamadi.");
                pauseScreen(scanner);
                continue;
            }

            System.out.println("\n  === HAFTA " + weekNum + " FIKSTURU ===");
            for (int i = 0; i < weekMatches.size(); i++) {
                Match m = weekMatches.get(i);
                System.out.printf("  %d. %-20s vs %-20s [%s] (%s)%n",
                    (i + 1),
                    m.getHomeTeam(),
                    m.getAwayTeam(),
                    m.getMatchDateTime().format(formatter),
                    m.getVenue());
            }
            System.out.println("  0. Geri Don");
            System.out.print("\n  Bilet almak istediginiz maci seciniz (Geri donmek icin 0'a basiniz) => ");
            String matchChoice = scanner.nextLine().trim();

            if (matchChoice.equals("0")) continue;

            int matchIdx;
            try {
                matchIdx = Integer.parseInt(matchChoice);
            } catch (NumberFormatException e) {
                printError("Gecersiz secim!");
                pauseScreen(scanner);
                continue;
            }
            if (matchIdx < 1 || matchIdx > weekMatches.size()) {
                printError("Gecersiz mac numarasi!");
                pauseScreen(scanner);
                continue;
            }

            Match selectedMatch = weekMatches.get(matchIdx - 1);

            if (loggedInUser instanceof RegisteredFan) {
                RegisteredFan fan = (RegisteredFan) loggedInUser;
                // Single Ticket Rule
                boolean alreadyHasTicket = fan.getTickets().stream()
                    .anyMatch(t -> selectedMatch.getMatchId().equals(t.getMatchId()) && t.getStatus() == domain.enums.TicketStatus.ACTIVE);
                
                // Kombine Rule 1 (Season pass covering home team)
                String homeTeam = selectedMatch.getHomeTeam();
                boolean ownsKombineForHomeTeam = fan.getTickets().stream()
                    .anyMatch(t -> homeTeam.equals(t.getTeamName()) && t.getStatus() == domain.enums.TicketStatus.ACTIVE);

                if (alreadyHasTicket || ownsKombineForHomeTeam) {
                    printError("Senin zaten bu maca biletin var.");
                    pauseScreen(scanner);
                    return; // Return straight to main menu!
                }
            }

            handleBuyTicketForMatch(scanner, selectedMatch);
            pauseScreen(scanner);
        }
    }

    private static void handleBuyTicketForMatch(Scanner scanner, Match match) {
        printHeader("TEKLI BILET AL");
        System.out.printf("\n  Mac: %s vs %s%n", match.getHomeTeam(), match.getAwayTeam());
        System.out.printf("  Stadyum: %s | Tarih: %s%n", match.getVenue(), match.getMatchDateTime().format(formatter));
        System.out.println("  --------------------------------------------------");
        System.out.println("  --------------------------------------------------");
        System.out.printf("  %-15s %-12s %-10s %-10s%n", "KOLTUK KODU", "KATEGORI", "DURUM", "FIYAT");
        System.out.println("  --------------------------------------------------");

        match.getSeats().forEach(seat -> {
            domain.enums.SeatStatus currentStatus = seatRepo.findById(seat.getSeatId()).getStatus();
            String shortCode = extractSeatSuffix(seat.getSeatId());
            System.out.printf("  %-15s %-12s %-10s %.2f TL%n",
                shortCode, seat.getCategory(), currentStatus, seat.getPrice());
        });

        while (true) {
            Seat seat = null;
            String fullSeatId = "";
            while (true) {
                System.out.print("  Koltuk seciniz (Ornek: V1, M2) (Geri donmek icin 0) => ");
                String shortCode = scanner.nextLine().trim();
                if (shortCode.equals("0")) return;
                if (shortCode.isEmpty()) {
                    System.out.println("  [-] HATA: Koltuk Kodu bos olamaz!");
                    continue;
                }
                fullSeatId = "SEAT-" + match.getMatchId() + "-" + shortCode.toUpperCase();
                seat = seatRepo.findById(fullSeatId);
                if (seat == null) {
                    System.out.println("  [-] HATA: Gecersiz Koltuk Kodu! Lutfen listedeki koltuklardan birini giriniz.");
                } else if (!seat.getMatchId().equals(match.getMatchId())) {
                    System.out.println("  [-] HATA: Secilen koltuk bu maca ait degil!");
                    seat = null;
                } else if (seat.getStatus() != domain.enums.SeatStatus.EMPTY) {
                    System.out.println("  [-] HATA: Bu koltuk satilmis! Lutfen baska bos bir koltuk seciniz.");
                } else {
                    break;
                }
            }

            String payment = getPaymentInfo(scanner);
            if (payment == null) return;

            Response res = ticketController.purchaseTicket(loggedInUser.getUserId(), match.getMatchId(), fullSeatId, payment);

            if (res.isSuccess()) {
                ((RegisteredFan) loggedInUser).addTicket((Ticket) res.getData());
                printSuccess(res.getMessage());
                return;
            } else {
                printError("Odeme reddedildi.");
            }
        }
    }

    // ========================================================================
    //                          SEASON TICKET (KOMBINE)
    // ========================================================================
    private static void handleBuySeasonTicket(Scanner scanner) {
        printHeader("SEZONLUK KOMBINE AL - " + SEASON_YEAR);

        // 1. Show teams
        System.out.println("\n  === TAKIM SECINIZ ===");
        for (int i = 0; i < leagueTeams.size(); i++) {
            System.out.printf("  %2d. %-25s (%s)%n", (i + 1), leagueTeams.get(i).getName(), leagueTeams.get(i).getHomeStadium());
        }
        System.out.println("   0. Geri Don");
        System.out.print("\n  Seciminiz => ");
        String teamChoice = scanner.nextLine().trim();

        if (teamChoice.equals("0")) return;

        int teamIdx;
        try {
            teamIdx = Integer.parseInt(teamChoice);
        } catch (NumberFormatException e) {
            printError("Gecersiz secim!");
            pauseScreen(scanner);
            return;
        }
        if (teamIdx < 1 || teamIdx > leagueTeams.size()) {
            printError("Gecersiz takim numarasi!");
            pauseScreen(scanner);
            return;
        }

        Team selectedTeam = leagueTeams.get(teamIdx - 1);
        String teamName = selectedTeam.getName();

        if (loggedInUser instanceof RegisteredFan) {
            RegisteredFan fan = (RegisteredFan) loggedInUser;
            boolean alreadyOwnsKombine = fan.getTickets().stream()
                .anyMatch(t -> teamName.equals(t.getTeamName()) && t.getStatus() == domain.enums.TicketStatus.ACTIVE);
            if (alreadyOwnsKombine) {
                printError("Senin zaten bu takimin kombinesi var.");
                pauseScreen(scanner);
                return;
            }

            List<Match> homeMatches = matchRepo.findByHomeTeam(teamName);
            boolean alreadyHasSingleHomeMatchTicket = fan.getTickets().stream()
                .filter(t -> t.getStatus() == domain.enums.TicketStatus.ACTIVE && !t.isSeasonTicket())
                .anyMatch(t -> homeMatches.stream().anyMatch(m -> m.getMatchId().equals(t.getMatchId())));

            if (alreadyHasSingleHomeMatchTicket) {
                printError("Bu takimin bazi ev sahibi maclarina zaten tekli biletiniz var. Kombine almak icin once onlari iptal etmelisiniz.");
                pauseScreen(scanner);
                return;
            }
        }

        // 2. Show home fixture for this team
        List<Match> homeMatches = matchRepo.findByHomeTeam(teamName);
        if (homeMatches.isEmpty()) {
            printError("Bu takim icin ev maci bulunamadi.");
            pauseScreen(scanner);
            return;
        }

        System.out.println("\n  === " + teamName.toUpperCase() + " EV MAC PROGRAMI (" + homeMatches.size() + " Mac) ===");
        int idx = 1;
        for (Match m : homeMatches) {
            System.out.printf("  Ev Maci #%2d: %-20s vs %-20s [%s]%n",
                idx++, m.getHomeTeam(), m.getAwayTeam(), m.getMatchDateTime().format(formatter));
        }

        // 3. Show available seats from first match as reference
        Match refMatch = homeMatches.get(0);
        boolean isBig4 = teamName.equalsIgnoreCase("Besiktas") || teamName.equalsIgnoreCase("Fenerbahce") ||
                         teamName.equalsIgnoreCase("Galatasaray") || teamName.equalsIgnoreCase("Trabzonspor");

        System.out.println("\n  === MEVCUT KOLTUK SECENEKLERI (Referans Mac: " + refMatch.getHomeTeam() + " vs " + refMatch.getAwayTeam() + ") ===");
        System.out.printf("  %-25s %-12s %-10s %-15s %-15s%n", "KOLTUK", "KATEGORI", "DURUM", "TEK MAC FIYATI", "KOMBINE FIYATI");
        System.out.println("  " + "-".repeat(80));
        refMatch.getSeats().forEach(seat -> {
            domain.enums.SeatStatus status = seatRepo.findById(seat.getSeatId()).getStatus();
            String suffix = extractSeatSuffix(seat.getSeatId());
            String cat = seat.getCategory();
            double kombinePrice;
            if (isBig4) {
                if (cat.equalsIgnoreCase("VIP")) {
                    kombinePrice = 18000.0;
                } else if (cat.equalsIgnoreCase("Maraton")) {
                    kombinePrice = 12000.0;
                } else {
                    kombinePrice = 5000.0;
                }
            } else {
                if (cat.equalsIgnoreCase("VIP")) {
                    kombinePrice = 12000.0;
                } else if (cat.equalsIgnoreCase("Maraton")) {
                    kombinePrice = 8000.0;
                } else {
                    kombinePrice = 2500.0;
                }
            }
            System.out.printf("  %-25s %-12s %-10s %.2f TL      %.2f TL%n", suffix, cat, status, seat.getPrice(), kombinePrice);
        });

        // 4. Select seat suffix & Payment Loop
        while (true) {
            String seatSuffix = "";
            double totalPrice = 0.0;
            while (true) {
                System.out.print("  Koltuk seciniz (Ornek: V1, M2) (Geri donmek icin 0) => ");
                seatSuffix = scanner.nextLine().trim();
                if (seatSuffix.equals("0")) return;
                if (seatSuffix.isEmpty()) {
                    System.out.println("  [-] HATA: Koltuk secimi bos olamaz!");
                    continue;
                }
                // Validate the seat exists in the reference match
                String checkSeatId = "SEAT-" + refMatch.getMatchId() + "-" + seatSuffix.toUpperCase();
                Seat checkSeat = seatRepo.findById(checkSeatId);
                if (checkSeat == null) {
                    System.out.println("  [-] HATA: Gecersiz koltuk! Listedeki koltuk kodlarindan birini giriniz.");
                } else if (checkSeat.getStatus() != domain.enums.SeatStatus.EMPTY) {
                    System.out.println("  [-] HATA: Bu koltuk musait degil!");
                } else {
                    String cat = checkSeat.getCategory();
                    if (isBig4) {
                        if (cat.equalsIgnoreCase("VIP")) {
                            totalPrice = 18000.0;
                        } else if (cat.equalsIgnoreCase("Maraton")) {
                            totalPrice = 12000.0;
                        } else {
                            totalPrice = 5000.0;
                        }
                    } else {
                        if (cat.equalsIgnoreCase("VIP")) {
                            totalPrice = 12000.0;
                        } else if (cat.equalsIgnoreCase("Maraton")) {
                            totalPrice = 8000.0;
                        } else {
                            totalPrice = 2500.0;
                        }
                    }
                    System.out.printf("\n  Secilen Koltuk: %s (%s)%n", seatSuffix.toUpperCase(), checkSeat.getCategory());
                    System.out.printf("  TOPLAM KOMBINE FIYATI: %.2f TL (%d Mac için ev sahibi koltugu rezerve edilecektir)%n", totalPrice, homeMatches.size());
                    seatSuffix = seatSuffix.toUpperCase(); // Ensure uppercase is passed
                    break;
                }
            }

            // 5. Payment
            String payment = getPaymentInfo(scanner);
            if (payment == null) return;

            Response res = ticketController.purchaseSeasonTicket(loggedInUser.getUserId(), teamName, seatSuffix, payment);

            if (res.isSuccess()) {
                @SuppressWarnings("unchecked")
                List<Ticket> seasonTickets = (List<Ticket>) res.getData();

                // Refresh the loggedInUser context from repository since upgrading/persistence is fully managed inside SeasonTicketService
                loggedInUser = userRepo.findById(loggedInUser.getUserId());

                printSuccess(res.getMessage());
                System.out.println("\n  === OLUSTURULAN BILETLER ===");
                for (Ticket t : seasonTickets) {
                    Match m = matchRepo.findById(t.getMatchId());
                    if (m != null) {
                        System.out.printf("  Ev Maci #%2d: %s vs %s [%s]  Bilet: %s%n",
                            t.getHomeMatchIndex(),
                            m.getHomeTeam(), m.getAwayTeam(),
                            m.getMatchDateTime().format(formatter),
                            t.getTicketId());
                    }
                }
                pauseScreen(scanner);
                return;
            } else {
                printError("Odeme reddedildi.");
            }
        }
    }

    // ========================================================================
    //                          LIST MY TICKETS
    // ========================================================================
    private static void handleListTickets() {
        printHeader("BILETLERIM");

        RegisteredFan fan = (RegisteredFan) loggedInUser;

        List<Ticket> tickets = fan.getTickets();
        if (tickets.isEmpty()) {
            printError("Sisteme kayitli biletiniz bulunamadi.");
            return;
        }

        // Sort tickets chronologically by match date
        List<Ticket> sortedTickets = new ArrayList<>(tickets);
        sortedTickets.sort((a, b) -> {
            Match ma = matchRepo.findById(a.getMatchId());
            Match mb = matchRepo.findById(b.getMatchId());
            if (ma == null || mb == null) return 0;
            return ma.getMatchDateTime().compareTo(mb.getMatchDateTime());
        });

        System.out.printf("  %-18s %-65s %-25s %-15s %-20s%n",
            "BILET ID", "MAC", "TARIH", "DURUM", "MACA KALAN");
        System.out.println("  " + "-".repeat(145));

        for (Ticket t : sortedTickets) {
            Match m = matchRepo.findById(t.getMatchId());
            String matchName = (m != null) ? m.getHomeTeam() + " vs " + m.getAwayTeam() : t.getMatchId();
            String dateStr = (m != null) ? m.getMatchDateTime().format(formatter) : "?";
            String remaining = getTimeRemaining(m);
            String label = "";
            if (t.getTeamName() != null && t.getHomeMatchIndex() > 0) {
                label = " (Ev Maci #" + t.getHomeMatchIndex() + ")";
            }

            System.out.printf("  %-18s %-65s %-25s %-15s %-20s%n",
                t.getTicketId(), matchName + label, dateStr, t.getStatus(), remaining);
        }

        System.out.println("  " + "-".repeat(145));
        long activeCount = tickets.stream().filter(t -> t.getStatus() == domain.enums.TicketStatus.ACTIVE).count();
        System.out.println("  Toplam bilet: " + tickets.size() + " | Aktif: " + activeCount);
    }

    // ========================================================================
    //                          CANCEL TICKET
    // ========================================================================
    private static void handleCancelTicket(Scanner scanner) {
        printHeader("BILET IPTAL VE IADE");

        RegisteredFan fan = (RegisteredFan) loggedInUser;

        List<Ticket> activeTickets = new ArrayList<>();
        for (Ticket t : fan.getTickets()) {
            if (t.getStatus() == domain.enums.TicketStatus.ACTIVE) {
                activeTickets.add(t);
            }
        }

        if (activeTickets.isEmpty()) {
            printError("Sistemde uzerinize kayitli aktif bilet bulunamadi.");
            return;
        }

        // Sort chronologically
        activeTickets.sort((a, b) -> {
            Match ma = matchRepo.findById(a.getMatchId());
            Match mb = matchRepo.findById(b.getMatchId());
            if (ma == null || mb == null) return 0;
            return ma.getMatchDateTime().compareTo(mb.getMatchDateTime());
        });

        System.out.println("  Aktif Biletleriniz:");
        System.out.printf("  %-5s %-18s %-65s %-25s %-20s%n", "#", "BILET ID", "MAC", "TARIH", "MACA KALAN");
        System.out.println("  " + "-".repeat(150));
        for (int i = 0; i < activeTickets.size(); i++) {
            Ticket t = activeTickets.get(i);
            Match m = matchRepo.findById(t.getMatchId());
            String matchName = (m != null) ? m.getHomeTeam() + " vs " + m.getAwayTeam() : t.getMatchId();
            String dateStr = (m != null) ? m.getMatchDateTime().format(formatter) : "?";
            String remaining = getTimeRemaining(m);
            String label = "";
            if (t.getTeamName() != null && t.getHomeMatchIndex() > 0) {
                label = " (Ev Maci #" + t.getHomeMatchIndex() + ")";
            }
            System.out.printf("  %-5d %-18s %-65s %-25s %-20s%n",
                (i + 1), t.getTicketId(), matchName + label, dateStr, remaining);
        }

        Ticket targetTicket = null;
        String promptMsg = "\n  Iptal Edilecek Bilet ID => ";
        while (true) {
            System.out.print(promptMsg);
            String ticketId = scanner.nextLine().trim();
            if (ticketId.equals("0")) {
                printError("Iptal islemi iptal edildi.");
                return;
            }

            final String searchId = ticketId;
            targetTicket = activeTickets.stream()
                .filter(t -> t.getTicketId().equalsIgnoreCase(searchId))
                .findFirst()
                .orElse(null);

            if (targetTicket == null) {
                promptMsg = "\n  [-] HATA: Gecersiz Bilet ID! Lutfen listedeki gecerli bir Bilet ID giriniz (Cikmak/Iptal icin 0) => ";
            } else {
                break;
            }
        }

        Response res = ticketController.cancelTicket(targetTicket.getTicketId());

        if (res.isSuccess()) {
            if (targetTicket.isSeasonTicket()) {
                printSuccess("Bilet kulübe devredilmiştir.");
            } else {
                printSuccess(res.getMessage());
            }
        } else {
            printError(res.getMessage());
        }
    }

    // ========================================================================
    //                          TRANSFER TICKET
    // ========================================================================
    private static void handleTransferTicket(Scanner scanner) {
        printHeader("BILET TRANSFER ET");

        RegisteredFan owner = (RegisteredFan) loggedInUser;

        // Find active tickets
        List<Ticket> activeTickets = new ArrayList<>();
        for (Ticket t : owner.getTickets()) {
            if (t.getStatus() == domain.enums.TicketStatus.ACTIVE) {
                activeTickets.add(t);
            }
        }

        if (activeTickets.isEmpty()) {
            printError("Sistemde uzerinize kayitli aktif bilet bulunamadi.");
            return;
        }

        // Sort chronologically
        activeTickets.sort((a, b) -> {
            Match ma = matchRepo.findById(a.getMatchId());
            Match mb = matchRepo.findById(b.getMatchId());
            if (ma == null || mb == null) return 0;
            return ma.getMatchDateTime().compareTo(mb.getMatchDateTime());
        });

        System.out.println("  Aktif Biletleriniz:");
        System.out.printf("  %-5s %-18s %-65s %-25s%n", "#", "BILET ID", "MAC", "TARIH");
        System.out.println("  " + "-".repeat(120));
        for (int i = 0; i < activeTickets.size(); i++) {
            Ticket t = activeTickets.get(i);
            Match m = matchRepo.findById(t.getMatchId());
            String matchName = (m != null) ? m.getHomeTeam() + " vs " + m.getAwayTeam() : t.getMatchId();
            String dateStr = (m != null) ? m.getMatchDateTime().format(formatter) : "?";
            String label = "";
            if (t.getTeamName() != null && t.getHomeMatchIndex() > 0) {
                label = " (Ev Maci #" + t.getHomeMatchIndex() + ")";
            }
            System.out.printf("  %-5d %-18s %-65s %-25s%n",
                (i + 1), t.getTicketId(), matchName + label, dateStr);
        }

        // Select ticket by ID
        System.out.print("\n  Transfer Edilecek Bilet ID => ");
        String ticketId = scanner.nextLine().trim();

        // Validate ticketId exists in active tickets
        boolean validTicket = activeTickets.stream().anyMatch(t -> t.getTicketId().equalsIgnoreCase(ticketId));
        if (!validTicket) {
            printError("Gecersiz Bilet ID! Listeden bir bilet ID giriniz.");
            return;
        }

        // Final validated ticketId to use in transfer logic
        String targetTicketId = activeTickets.stream()
            .filter(t -> t.getTicketId().equalsIgnoreCase(ticketId))
            .findFirst()
            .get()
            .getTicketId();

        // Outer retry loop for failed transfers
        while (true) {
            // TCKN validation loop
            String recipientTckn = "";
            boolean firstInput = true;
            while (true) {
                if (firstInput) {
                    System.out.print("  Alicinin TCKN'si (Geri donmek/Iptal icin 0) => ");
                } else {
                    System.out.print("  Hatalı TC Kimlik numarası girdiniz. Lütfen tekrar giriniz (İptal için 0): ");
                }
                recipientTckn = scanner.nextLine().trim();
                if (recipientTckn.equals("0")) {
                    printError("Bilet transferi iptal edildi.");
                    return;
                }
                if (!shared.TCKimlikValidator.isTcKimlikGecerli(recipientTckn)) {
                    firstInput = false;
                } else {
                    break;
                }
            }

            // Recipient Name Loop (Name + Surname validation)
            String recipientName = "";
            while (true) {
                System.out.print("  Devredilecek Kisinin Ad Soyad => ");
                recipientName = scanner.nextLine().trim();
                if (recipientName.isEmpty()) {
                    System.out.println("  [-] HATA: Ad Soyad bos olamaz!");
                    continue;
                }
                String[] words = recipientName.split("\\s+");
                if (words.length < 2) {
                    System.out.println("  [-] HATA: Lutfen soyad da giriniz.");
                    continue;
                }
                break;
            }

            // Register recipient dynamically if not exists in DB
            domain.entity.User recipientObj = userRepo.findByTckn(recipientTckn);
            if (recipientObj == null) {
                String newUserId = "U-FAN-" + (System.currentTimeMillis() % 10000);
                String username = "fan_" + recipientTckn.substring(7);
                recipientObj = new RegisteredFan(newUserId, recipientTckn, recipientName, username, "123");
                userRepo.save(recipientObj);
            } else {
                recipientName = recipientObj.getFullName();
            }

            System.out.println("\n  -- Islem Basladi --");
            Response res = ticketController.requestTransfer(owner.getUserId(), targetTicketId, recipientTckn);

            if (res.isSuccess()) {
                printSuccess("Bilet basariyla " + recipientName + " (TCKN: " + recipientTckn + ") adina devredildi.");
                break; // transfer succeeded, exit loop!
            } else {
                printError(res.getMessage());
                // loop back to TCKN prompt
            }
        }
    }

    // ========================================================================
    //                      ADMIN: MATCH & FINANCES MANAGEMENT
    // ========================================================================
    private static void handleAdminMatchManagement(Scanner scanner) {
        while (true) {
            printHeader("HAFTALIK FIKSTUR VE MAC YONETIMI");
            System.out.print("  Hangi haftanin fiksturunu gormek istersiniz? (1-34, 0 = Geri Don) => ");
            String weekInput = scanner.nextLine().trim();

            if (weekInput.equals("0")) return;

            int weekNum;
            try {
                weekNum = Integer.parseInt(weekInput);
            } catch (NumberFormatException e) {
                printError("Gecersiz hafta numarasi!");
                pauseScreen(scanner);
                continue;
            }
            if (weekNum < 1 || weekNum > 34) {
                printError("Hafta numarasi 1-34 arasinda olmalidir!");
                pauseScreen(scanner);
                continue;
            }

            // Fetch matches for this week
            List<Match> allMatches = matchController.getUpcomingMatches();
            List<Match> weekMatches = new ArrayList<>();
            for (Match m : allMatches) {
                if (getWeekNumber(m) == weekNum) {
                    weekMatches.add(m);
                }
            }
            weekMatches.sort(Comparator.comparing(Match::getMatchDateTime));

            if (weekMatches.isEmpty()) {
                printError("Bu hafta icin mac bulunamadi.");
                pauseScreen(scanner);
                continue;
            }

            System.out.println("\n  === HAFTA " + weekNum + " FIKSTURU ===");
            for (int i = 0; i < weekMatches.size(); i++) {
                Match m = weekMatches.get(i);
                System.out.printf("  %d. %-20s vs %-20s [%s] (%s)%n",
                    (i + 1),
                    m.getHomeTeam(),
                    m.getAwayTeam(),
                    m.getMatchDateTime().format(formatter),
                    m.getVenue());
            }
            System.out.println("  0. Geri Don");
            System.out.print("\n  Islem yapmak istediginiz maci seciniz (1-9, 0 = Geri Don) => ");
            String matchChoice = scanner.nextLine().trim();

            if (matchChoice.equals("0")) continue;

            int matchIdx;
            try {
                matchIdx = Integer.parseInt(matchChoice);
            } catch (NumberFormatException e) {
                printError("Gecersiz secim!");
                pauseScreen(scanner);
                continue;
            }
            if (matchIdx < 1 || matchIdx > weekMatches.size()) {
                printError("Gecersiz mac numarasi!");
                pauseScreen(scanner);
                continue;
            }

            Match selectedMatch = weekMatches.get(matchIdx - 1);
            handleMatchSubMenu(scanner, selectedMatch);
        }
    }

    private static void handleMatchSubMenu(Scanner scanner, Match selectedMatch) {
        while (true) {
            System.out.println("\n===============================================================");
            System.out.println("  SECILI MAC: " + selectedMatch.getHomeTeam() + " vs " + selectedMatch.getAwayTeam());
            System.out.println("===============================================================");
            System.out.println("  1. Guncel Bos Koltuklari Goruntule");
            System.out.println("  2. Koltuk Fiyati Degistir");
            System.out.println("  0. Geri Don");
            System.out.println("===============================================================");
            System.out.print("  Seciminiz => ");
            String subChoice = scanner.nextLine().trim();

            if (subChoice.equals("0")) {
                break;
            } else if (subChoice.equals("1")) {
                printHeader("GUNCEL BOS KOLTUKLAR");
                System.out.printf("  %-15s %-12s %-10s%n", "KOLTUK KODU", "KATEGORI", "FIYAT");
                System.out.println("  --------------------------------------------------");
                long[] emptyCount = {0};
                selectedMatch.getSeats().forEach(seat -> {
                    Seat currentSeat = seatRepo.findById(seat.getSeatId());
                    if (currentSeat != null && currentSeat.getStatus() == domain.enums.SeatStatus.EMPTY) {
                        String shortCode = extractSeatSuffix(currentSeat.getSeatId());
                        System.out.printf("  %-15s %-12s %.2f TL%n",
                            shortCode, currentSeat.getCategory(), currentSeat.getPrice());
                        emptyCount[0]++;
                    }
                });
                System.out.println("  --------------------------------------------------");
                System.out.println("  Toplam Bos Koltuk: " + emptyCount[0]);
                pauseScreen(scanner);
            } else if (subChoice.equals("2")) {
                while (true) {
                    printHeader("KOLTUK FIYATI DEGISTIR");
                    System.out.print("  Fiyati degistirilecek Koltuk Kodu giriniz (Orn: V1, M2) (Iptal/Geri donmek icin 0) => ");
                    String shortCode = scanner.nextLine().trim();
                    if (shortCode.equals("0")) {
                        break;
                    }
                    String seatId = "SEAT-" + selectedMatch.getMatchId() + "-" + shortCode.toUpperCase();

                    Seat seat = seatRepo.findById(seatId);
                    if (seat == null || !seat.getMatchId().equals(selectedMatch.getMatchId())) {
                        printError("Gecersiz Koltuk Kodu veya bu koltuk bu maca ait degil!");
                        pauseScreen(scanner);
                        continue;
                    }

                    if (seat.getStatus() == domain.enums.SeatStatus.SOLD) {
                        printError("Bu koltuk satilmis, fiyatini degistiremezsin.");
                        pauseScreen(scanner);
                        continue;
                    }

                    System.out.print("  Yeni Fiyat (TL) => ");
                    String newPriceInput = scanner.nextLine().trim();
                    double newPrice;
                    try {
                        newPrice = Double.parseDouble(newPriceInput);
                        if (newPrice < 0) {
                            printError("Fiyat negatif olamaz!");
                            pauseScreen(scanner);
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        printError("Gecersiz fiyat girisi!");
                        pauseScreen(scanner);
                        continue;
                    }

                    Response res = adminController.changeSeatPrice(loggedInUser.getUserId(), seatId, newPrice);
                    if (res.isSuccess()) {
                        printSuccess(res.getMessage());
                    } else {
                        printError(res.getMessage());
                    }
                    pauseScreen(scanner);
                    break;
                }
            } else {
                printError("Gecersiz secim!");
                pauseScreen(scanner);
            }
        }
    }

    private static void handleAdminWeeklyReport(Scanner scanner) {
        printHeader("HAFTALIK SATIS VE GELIR RAPORU");
        System.out.print("  Hangi haftanin raporunu goruntulemek istersiniz? (1-34) => ");
        String weekInput = scanner.nextLine().trim();

        int weekNum;
        try {
            weekNum = Integer.parseInt(weekInput);
        } catch (NumberFormatException e) {
            printError("Gecersiz hafta numarasi!");
            return;
        }
        if (weekNum < 1 || weekNum > 34) {
            printError("Hafta numarasi 1-34 arasinda olmalidir!");
            return;
        }

        Response res = adminController.getWeeklyFinancialReport(loggedInUser.getUserId(), weekNum);
        if (res.isSuccess()) {
            AdminService.WeeklyReportData report = (AdminService.WeeklyReportData) res.getData();
            printHeader("RAPOR SONUCLARI - HAFTA " + weekNum);
            System.out.printf("  Toplam Satilan Bilet Adeti : %d%n", report.getTicketsSold());
            System.out.printf("  Toplam Elde Edilen Gelir   : %.2f TL%n", report.getTotalRevenue());
            System.out.println("===============================================================");
        } else {
            printError(res.getMessage());
        }
    }

    private static void handleAdminKombineReport(Scanner scanner) {
        printHeader("KOMBINE SATIS VE TOPLAM GELIR RAPORU");
        Response res = adminController.getKombineFinancialReport(loggedInUser.getUserId());
        if (res.isSuccess()) {
            AdminService.KombineReportData report = (AdminService.KombineReportData) res.getData();
            System.out.printf("  Toplam Satilan Kombine Adeti : %d%n", report.getTotalSold());
            System.out.printf("  Toplam Elde Edilen Gelir     : %.2f TL%n", report.getTotalRevenue());
            System.out.println("===============================================================");
        } else {
            printError(res.getMessage());
        }
    }

    // ========================================================================
    //                       PAYMENT HELPER
    // ========================================================================
    private static String getPaymentInfo(Scanner scanner) {
        while (true) {
            System.out.print("  Kredi Karti No (Iptal icin 'DECLINE' yazin, Geri donmek icin 0) => ");
            String cardNo = scanner.nextLine().trim();

            if (cardNo.equals("0")) {
                return null;
            }
            if (cardNo.equalsIgnoreCase("DECLINE")) {
                return "DECLINE";
            }

            System.out.print("  Son Kullanma Tarihi (AA/YY veya AAYY) => ");
            String expiry = scanner.nextLine().trim();
            System.out.print("  CVV/CVC => ");
            String cvv = scanner.nextLine().trim();

            if (!shared.PaymentValidator.isValidLuhn(cardNo)) {
                System.out.println("\n  [-] HATA: Gecersiz odeme bilgisi: Luhn dogrulamasi basarisiz. Lütfen dogru kart bilgileri giriniz (Geri donmek icin 0 basin)\n");
                continue;
            }
            if (!shared.PaymentValidator.isValidExpiry(expiry)) {
                System.out.println("\n  [-] HATA: Gecersiz odeme bilgisi: Gecersiz veya gecmis son kullanma tarihi. Lütfen dogru kart bilgileri giriniz (Geri donmek icin 0 basin)\n");
                continue;
            }
            if (!shared.PaymentValidator.isValidCvv(cvv)) {
                System.out.println("\n  [-] HATA: Gecersiz odeme bilgisi: Hatali CVV/CVC. Lütfen dogru kart bilgileri giriniz (Geri donmek icin 0 basin)\n");
                continue;
            }

            System.out.println("\n  -- Islem Basladi --");

            if (expiry.length() == 4 && !expiry.contains("/")) {
                expiry = expiry.substring(0, 2) + "/" + expiry.substring(2);
            }

            return cardNo + "," + expiry + "," + cvv;
        }
    }

    // ========================================================================
    //                       SYSTEM SETUP & FIXTURE SEEDING
    // ========================================================================
    private static void setupSystem() {
        userRepo = new InMemoryUserRepository();
        ticketRepo = new InMemoryTicketRepository();
        seatRepo = new InMemorySeatRepository();
        matchRepo = new InMemoryMatchRepository();
        seasonPassRepo = new infrastructure.InMemorySeasonPassRepository();
        paymentAPI = new PaymentGatewayAPI();

        domain.factory.TicketFactory ticketFactory = new domain.factory.TicketFactory();

        TicketPurchaseService purchaseService = new TicketPurchaseService(seatRepo, ticketRepo, paymentAPI, ticketFactory, userRepo, matchRepo);
        SeasonTicketService seasonService = new SeasonTicketService(seatRepo, paymentAPI, ticketFactory, matchRepo, ticketRepo, userRepo, seasonPassRepo);
        refundService = new RefundService(ticketRepo, userRepo, seatRepo, paymentAPI, matchRepo);
        TicketTransferService transferService = new TicketTransferService(userRepo, ticketRepo, ticketFactory);

        application.TicketManagementFacade ticketFacade = new application.TicketManagementFacade(purchaseService, seasonService, refundService, transferService);

        matchController = new MatchController(userRepo, matchRepo, seatRepo);
        ticketController = new TicketController(ticketFacade);

        AdminService adminServiceObj = new AdminService(userRepo, matchRepo, seatRepo, ticketRepo);
        adminController = new AdminController(adminServiceObj);

        // Setup default season pass for pre-populated U-STH-1
        SeasonTicketHolder defaultFan2 = (SeasonTicketHolder) userRepo.findById("U-STH-1");
        if (defaultFan2 != null) {
            domain.entity.SeasonPass defaultPass = new domain.entity.SeasonPass("SP-DEFAULT", SEASON_YEAR, "U-STH-1");
            defaultFan2.setSeasonPass(defaultPass);
            userRepo.save(defaultFan2);
        }
    }

    private static void initLeagueTeams() {
        leagueTeams = new ArrayList<>();
        leagueTeams.add(new Team("T01", "Besiktas", "Tupras Stadyumu"));
        leagueTeams.add(new Team("T02", "Galatasaray", "RAMS Park"));
        leagueTeams.add(new Team("T03", "Fenerbahce", "Chobani Stadyumu"));
        leagueTeams.add(new Team("T04", "Trabzonspor", "Papara Park"));
        leagueTeams.add(new Team("T05", "Goztepe", "Gursel Aksel Stadyumu"));
        leagueTeams.add(new Team("T06", "Basaksehir", "Basaksehir Fatih Terim Stadyumu"));
        leagueTeams.add(new Team("T07", "Caykur Rizespor", "Caykur Didi Stadyumu"));
        leagueTeams.add(new Team("T08", "Konyaspor", "Konya Buyuksehir Stadyumu"));
        leagueTeams.add(new Team("T09", "Antalyaspor", "Corendon Airlines Park"));
        leagueTeams.add(new Team("T10", "Eyupspor", "Esenyurt Necmi Kadioglu Stadyumu"));
        leagueTeams.add(new Team("T11", "Kasimpasa", "Recep Tayyip Erdogan Stadyumu"));
        leagueTeams.add(new Team("T12", "Gaziantep FK", "Kalyon Stadyumu"));
        leagueTeams.add(new Team("T13", "Alanyaspor", "Bahcesehir Okullari Stadyumu"));
        leagueTeams.add(new Team("T14", "Sivasspor", "Yeni 4 Eylul Stadyumu"));
        leagueTeams.add(new Team("T15", "Adana Demirspor", "Yeni Adana Stadyumu"));
        leagueTeams.add(new Team("T16", "Fatih Karagumruk", "Ataturk Olimpiyat Stadyumu"));
        leagueTeams.add(new Team("T17", "Samsunspor", "Yeni 19 Mayis Stadyumu"));
        leagueTeams.add(new Team("T18", "Kocaelispor", "Turka Kocaeli Stadyumu"));
    }

    private static void seedLeagueFixture() {
        initLeagueTeams();

        // Generate fixture using Circle Method (Berger Tables)
        List<MatchSlot> fixture = LeagueFixtureGenerator.generateFixture(leagueTeams, SEASON_START);

        int matchCounter = 0;
        for (MatchSlot slot : fixture) {
            matchCounter++;
            String matchId = String.format("M-W%02d-%d", slot.getWeekNumber(), ((matchCounter - 1) % 9) + 1);

            String homeTeam = slot.getHomeTeam().getName();
            boolean isBig4 = homeTeam.equalsIgnoreCase("Besiktas") || homeTeam.equalsIgnoreCase("Fenerbahce") ||
                             homeTeam.equalsIgnoreCase("Galatasaray") || homeTeam.equalsIgnoreCase("Trabzonspor");

            double vipPrice = isBig4 ? 5000.0 : 2500.0;
            double maratonPrice = isBig4 ? 2500.0 : 1250.0;
            double kaleArkasiPrice = isBig4 ? 750.0 : 250.0;

            List<String[]> dynamicSeatConfig = new ArrayList<>();
            dynamicSeatConfig.add(new String[]{"VIP", "3", String.valueOf(vipPrice)});
            dynamicSeatConfig.add(new String[]{"Maraton", "3", String.valueOf(maratonPrice)});
            dynamicSeatConfig.add(new String[]{"Kale Arkasi", "3", String.valueOf(kaleArkasiPrice)});

            Response res = matchController.createMatch(
                "U-ADMIN-1",
                matchId,
                slot.getHomeTeam().getName(),
                slot.getAwayTeam().getName(),
                slot.getScheduledDateTime(),
                slot.getHomeTeam().getHomeStadium(),
                dynamicSeatConfig
            );

            if (res.isSuccess()) {
                Match m = (Match) res.getData();
                m.getSeats().forEach(seat -> seatRepo.save(seat));
            }
        }
    }

    // ========================================================================
    //                          UTILITY METHODS
    // ========================================================================
    private static void pauseScreen(Scanner scanner) {
        System.out.println("\nDevam etmek icin 'Enter' tusuna basiniz...");
        scanner.nextLine();
    }

    private static void printHeader(String title) {
        System.out.println("\n===============================================================");
        System.out.println("                      " + title);
        System.out.println("===============================================================");
    }

    private static void printSuccess(String message) {
        System.out.println("\n  [+] BASARILI: " + message);
    }

    private static void printError(String message) {
        System.out.println("\n  [-] HATA: " + message);
    }

    private static String getTimeRemaining(Match m) {
        if (m == null) return "?";
        Duration dur = Duration.between(LocalDateTime.now(), m.getMatchDateTime());
        if (dur.isNegative()) return "Basladi/Bitti";

        long days = dur.toDays();
        long hours = dur.toHours() % 24;
        long minutes = dur.toMinutes() % 60;

        if (days > 0) {
            return days + "g " + hours + "s";
        } else if (hours > 0) {
            return hours + "s " + minutes + "dk";
        } else {
            return minutes + " dk";
        }
    }

    /**
     * Extracts the week number from a match ID (e.g., "M-W05-3" -> 5).
     * Falls back to 0 for manually created matches.
     */
    private static int getWeekNumber(Match m) {
        String matchId = m.getMatchId();
        if (matchId.startsWith("M-W")) {
            try {
                String weekPart = matchId.substring(3, 5);
                return Integer.parseInt(weekPart);
            } catch (Exception e) {
                return 0;
            }
        }
        return 0;
    }

    /**
     * Extracts the seat suffix from a full seat ID.
     * e.g., "SEAT-M-W01-1-V1" -> "V1"
     */
    private static String extractSeatSuffix(String seatId) {
        int lastDash = seatId.lastIndexOf('-');
        if (lastDash >= 0 && lastDash < seatId.length() - 1) {
            return seatId.substring(lastDash + 1);
        }
        return seatId;
    }
}
