package domain.repository;

import domain.entity.Seat;
import domain.enums.SeatStatus;

public interface SeatRepository {
    void save(Seat seat);
    Seat findById(String id);
    void updateStatus(String id, SeatStatus status);
}
