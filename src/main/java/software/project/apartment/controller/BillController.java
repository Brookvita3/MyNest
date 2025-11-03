package software.project.apartment.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import software.project.apartment.dto.ResponseObject;
import software.project.apartment.dto.bill.BillFilterParam;
import software.project.apartment.dto.bill.CreateBillRequest;
import software.project.apartment.dto.bill.UpdateBillRequest;
import software.project.apartment.enums.BillStatus;
import software.project.apartment.service.bill.BillService;
import software.project.apartment.utils.QRCodeUtils;
import software.project.apartment.service.payment.VnPayService;

import java.io.IOException;
import java.time.YearMonth;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping(path = "${app.version}/landlord/dashboard")
@RequiredArgsConstructor
public class BillController {

    private static final Logger log = LoggerFactory.getLogger(BillController.class);
    private final BillService billService;
    private final VnPayService vnPayService;
    private final QRCodeUtils qrCodeUtils;

    @Value("${vnpay.redirectUrl}")
    private String redirectUrl;

    @PostMapping("/bill")
    //@PreAuthorize("hasRole('ROLE_LANDLORD')")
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

    /**
     * Endpoint to generate VNPay payment QR code
     *
     * @param amount  Amount in VND
     * @param request HttpServletRequest (injected by Spring)
     * @return PNG image (QR code)
     */
    @GetMapping(value = "/create-qr-vnpay", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ROLE_LANDLORD', 'ROLE_RENTER')")
    public ResponseEntity<Map<String, Object>> createVnPayPaymentQr(
            @RequestParam long amount,
            @RequestParam String vnp_TxnRef,
            HttpServletRequest request) {

        try {
            String orderInfo = String.format("Thanh toan cho hoa don %s voi so tien : %d", vnp_TxnRef, amount);

            String paymentUrl = vnPayService.createPaymentUrl(request, amount, orderInfo, vnp_TxnRef);
            byte[] qrCodeImage = qrCodeUtils.generateQrCode(paymentUrl, 300, 300);

            String base64Image = Base64.getEncoder().encodeToString(qrCodeImage);

            Map<String, Object> response = new HashMap<>();
            response.put("paymentUrl", paymentUrl);
            response.put("qrCodeBase64", base64Image);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error when create QR for payment: ", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Endpoint to handle Return URL
     * (Displays result to user)
     */
    @GetMapping("/vnpay-result")
    public void handleVnPayReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {

        Map<String, String> vnpParams = new HashMap<>();
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String paramValue = request.getParameter(paramName);
            vnpParams.put(paramName, paramValue);
        }

        // Validate signature
        boolean isValid = vnPayService.validateSignature(vnpParams);

        if (isValid) {
            String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
            String vnp_TxnRef = request.getParameter("vnp_TxnRef");
            String vnp_Amount = request.getParameter("vnp_Amount");

            if ("00".equals(vnp_ResponseCode)) {
                response.sendRedirect(String.format("%s/%s?vnp_TxnRef=%s&vnp_ResponseCode=%s", 
                    redirectUrl, vnp_TxnRef, vnp_TxnRef, vnp_ResponseCode));
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Transaction failed, code: " + vnp_ResponseCode);
            }
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid signature!");
        }
    }

    /**
     * Endpoint to handle Return URL
     * (Displays result to user)
     */
    @GetMapping("/vnpay-ipn")
    public ResponseEntity<Map<String, String>> handleVnPayIPN(HttpServletRequest request) {

        // Get all parameters from VNPay request
        Map<String, String> vnpParams = new HashMap<>();
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String paramValue = request.getParameter(paramName);
            vnpParams.put(paramName, paramValue);
        }

        Map<String, String> response = vnPayService.processIpn(vnpParams);

        return ResponseEntity.ok(response);

    }
}
