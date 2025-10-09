package software.project.apartment.enums;

import lombok.Getter;

@Getter
public enum RentalTerm {
    ONE_MONTH(1),
    SIX_MONTHS(6),
    ONE_YEAR(12);

    private final int months;

    RentalTerm(int months) {
        this.months = months;
    }
}
