package software.project.apartment.service.revenue;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import software.project.apartment.dto.revenue.MonthlyRevenueDTO;
import software.project.apartment.dto.revenue.RevenueResponse;
import software.project.apartment.repository.BillRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RevenueService {
    private final BillRepository billRepository;

    public RevenueResponse getMonthlyRevenue(int year) {

        List<Object[]> rawData = billRepository.findMonthlyRevenueDetailByYear(year);

        List<MonthlyRevenueDTO> monthlyList = rawData.stream()
                .map(row -> MonthlyRevenueDTO.builder()
                        .month(((Number) row[0]).intValue())
                        .rent(((Number) row[1]).longValue())
                        .electricity(((Number) row[2]).longValue())
                        .water(((Number) row[3]).longValue())
                        .others(0L)
                        .build()
                )
                .toList();

        return RevenueResponse.builder()
                .year(year)
                .monthlyRevenueBySource(monthlyList)
                .build();
    }
}
