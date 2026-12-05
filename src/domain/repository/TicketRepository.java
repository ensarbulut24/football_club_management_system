package domain.repository;

import domain.entity.Ticket;
import java.util.List;

public interface TicketRepository {
    void save(Ticket ticket);
    Ticket findById(String id);
    List<Ticket> findAll();
    void recordKombineSale(double price);
    int getTotalKombinesSold();
    double getTotalKombineRevenue();
}
