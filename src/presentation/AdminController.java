package presentation;

import application.AdminService;
import shared.Response;

public class AdminController {

    private AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /**
     * Handles changing a seat's price.
     */
    public Response changeSeatPrice(String adminId, String seatId, double newPrice) {
        return adminService.updateSeatPrice(adminId, seatId, newPrice);
    }

    /**
     * Handles retrieving the weekly financial report.
     */
    public Response getWeeklyFinancialReport(String adminId, int weekNumber) {
        return adminService.getWeeklyFinancialReport(adminId, weekNumber);
    }

    /**
     * Handles retrieving the global Kombine financial report.
     */
    public Response getKombineFinancialReport(String adminId) {
        return adminService.getKombineFinancialReport(adminId);
    }
}
