package software.project.apartment.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import software.project.apartment.dto.ResponseObject;
import software.project.apartment.dto.bill.BillFilterParam;
import software.project.apartment.dto.bill.CreateBillRequest;
import software.project.apartment.dto.bill.UpdateBillRequest;
import software.project.apartment.enums.BillStatus;
import software.project.apartment.service.bill.BillService;

import java.time.YearMonth;

@RestController
@RequestMapping(path = "${app.version}/landlord/dashboard")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @PostMapping("/bill")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> createBill(@RequestBody CreateBillRequest request) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Create bill successfully")
                        .data(billService.createBill(request))
                        .build());
    }

    @PutMapping("/bill/{id}")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> updateBill(@PathVariable Long id, @RequestBody UpdateBillRequest request) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Bill updated successfully")
                        .data(billService.updateBill(id, request))
                        .build());
    }

    @DeleteMapping("/bill/{id}")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> deleteBill(@PathVariable Long id) {
        billService.deleteBill(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Bill deleted successfully")
                        .data(null)
                        .build());
    }

    @GetMapping("/bill/{id}")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> getBillWithId(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Get bill with id successfully")
                        .data(billService.getBillWithId(id))
                        .build());
    }

    @GetMapping("/bill")
    @PreAuthorize("hasRole('ROLE_LANDLORD')")
    public ResponseEntity<ResponseObject> getBillsWithFilter(
            @RequestParam(required = false) String time,
            @RequestParam(required = false) String status) {

        YearMonth filterTime = null;
        if (time != null && !time.isEmpty()) {
            filterTime = YearMonth.parse(time);
        }

        BillStatus filterStatus = null;
        if (status != null && !status.isEmpty()) {
            filterStatus = BillStatus.valueOf(status.toUpperCase());
        }

        BillFilterParam filterParam = BillFilterParam.builder()
                .time(filterTime)
                .status(filterStatus)
                .build();

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseObject.builder()
                        .message("Get all bill with filter successfully")
                        .data(billService.getBillWithFilter(filterParam))
                        .build());
    }
}
