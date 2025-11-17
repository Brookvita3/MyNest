package software.project.apartment.dto.revenue;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevenueResponse {
    private int year;
    private List<MonthlyRevenueDTO> monthlyRevenueBySource;
}
