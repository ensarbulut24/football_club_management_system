package application;

import domain.entity.Ticket;
import shared.Response;

/**
 * Acts as a Facade for the Application layer.
 * Simplifies interactions for the Presentation layer, keeping controllers
 * extremely thin and hiding the complexity of the multiple underlying services.
 */
public class TicketManagementFacade {

    private TicketPurchaseService purchaseService;
    private SeasonTicketService seasonService;
    private RefundService refundService;
    private TicketTransferService transferService;

    public TicketManagementFacade(TicketPurchaseService purchaseService, 
                                  SeasonTicketService seasonService, 
                                  RefundService refundService, 
                                  TicketTransferService transferService) {
        this.purchaseService = purchaseService;
        this.seasonService = seasonService;
        this.refundService = refundService;
        this.transferService = transferService;
    }

    public Response purchaseTicket(String userId, String matchId, String seatId, String paymentData) {
        try {
            Ticket ticket = purchaseService.processPurchase(userId, matchId, seatId, paymentData);
            if (ticket != null) {
                return new Response(true, "Bilet satin alma basarili.", ticket);
            } else {
                return new Response(false, "Bilet alinamadi (Koltuk dolu veya uygun degil).");
            }
        } catch (domain.exception.PaymentFailedException e) {
            return new Response(false, "Odeme reddedildi.");
        } catch (IllegalArgumentException e) {
            return new Response(false, "Gecersiz odeme bilgisi: " + e.getMessage());
        }
    }

    public Response purchaseSeasonTicket(String userId, String teamName, String seatSuffix, String paymentData) {
        try {
            java.util.List<domain.entity.Ticket> tickets = seasonService.processSeasonPurchase(userId, teamName, seatSuffix, paymentData);
            if (tickets != null && !tickets.isEmpty()) {
                return new Response(true, "Kombine bilet alimi basarili. " + tickets.size() + " mac icin bilet olusturuldu.", tickets);
            } else {
                return new Response(false, "Kombine bilet alinamadi. Secilen koltuk tum maclarda uygun degil.");
            }
        } catch (domain.exception.PaymentFailedException e) {
            return new Response(false, "Odeme reddedildi.");
        } catch (IllegalArgumentException e) {
            return new Response(false, "Gecersiz odeme bilgisi: " + e.getMessage());
        }
    }

    public Response cancelTicket(String ticketId) {
        try {
            boolean success = refundService.processRefund(ticketId);
            if (success) {
                return new Response(true, "Bilet iptal edilerek iade yapildi.");
            } else {
                return new Response(false, "Bilet bulunamadi.");
            }
        } catch (domain.exception.RefundRejectedException e) {
            return new Response(false, e.getMessage());
        }
    }

    public Response requestTransfer(String ownerId, String ticketId, String recipientTckn) {
        try {
            String recipientName = transferService.processTransfer(ownerId, ticketId, recipientTckn);
            if (recipientName != null) {
                return new Response(true, "Bilet basariyla " + recipientName + " (TCKN: " + recipientTckn + ") adina devredildi.");
            } else {
                return new Response(false, "Bilet devri basarisiz. Bilet bulunamadi veya alici gecersiz.");
            }
        } catch (Exception e) {
            return new Response(false, "Bilet devri sirasinda hata olustu: " + e.getMessage());
        }
    }
}
