package software.project.apartment.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.revenue.RevenueResponse;
import software.project.apartment.service.revenue.RevenueService;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "${app.version}/landlord/dashboard/revenues")
@PreAuthorize("hasRole('LANDLORD')")
public class RevenueController {

    private final RevenueService revenueService;

    @GetMapping("")
    public ResponseEntity<RevenueResponse> getAnnualRevenue(@RequestParam Integer year) {
        return ResponseEntity.ok().body(revenueService.getMonthlyRevenue(year));
    }
}