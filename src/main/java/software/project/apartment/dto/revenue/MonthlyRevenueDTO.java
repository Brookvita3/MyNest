package software.project.apartment.dto.revenue;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MonthlyRevenueDTO {
    private int month;
    private long rent;
    private long electricity;
    private long water;
    private long others;
}
