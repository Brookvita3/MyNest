package software.project.apartment.service.payment;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.project.apartment.config.vnpay.VnPayConstant;
import software.project.apartment.config.vnpay.VnPayProperties;
import software.project.apartment.entity.Bill;
import software.project.apartment.enums.BillStatus;
import software.project.apartment.repository.BillRepository;
import software.project.apartment.utils.VnPayUtils;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class VnPayService {

    private final VnPayProperties vnPayProps;
    private final BillRepository billRepository;

    /**
     * Generate VNPay payment URL
     *
     * @param request HttpServletRequest to get IP
     * @param amount  Amount (unit: VND)
     * @param orderInfo Order information
     * @return VNPay payment URL
     */
    public String createPaymentUrl(HttpServletRequest request, long amount, String orderInfo, String vnp_TxnRef) {

        // Prepare data
        String vnp_IpAddr = VnPayUtils.getIpAddress(request);
        long vnpAmount = amount * 100;
        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        String vnp_CreateDate = formatter.format(cld.getTime());
        cld.add(Calendar.MINUTE, 15);
        String vnp_ExpireDate = formatter.format(cld.getTime());

        // Create Map containing parameters
        Map<String, String> vnp_Params = new HashMap<>();
        vnp_Params.put("vnp_Version", VnPayConstant.VERSION);
        vnp_Params.put("vnp_Command", VnPayConstant.COMMAND);
        vnp_Params.put("vnp_TmnCode", vnPayProps.getTmnCode());
        vnp_Params.put("vnp_Amount", String.valueOf(vnpAmount));
        vnp_Params.put("vnp_CurrCode", VnPayConstant.CURR_CODE);
        vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
        vnp_Params.put("vnp_OrderInfo", orderInfo);
        vnp_Params.put("vnp_OrderType", VnPayConstant.ORDER_TYPE);
        vnp_Params.put("vnp_Locale", VnPayConstant.LOCALE);
        vnp_Params.put("vnp_ReturnUrl", vnPayProps.getReturnUrl());
        vnp_Params.put("vnp_IpAddr", vnp_IpAddr);
        vnp_Params.put("vnp_CreateDate", vnp_CreateDate);
        vnp_Params.put("vnp_ExpireDate", vnp_ExpireDate);

        // Create hash data string and signature
        String hashData = VnPayUtils.createHashData(vnp_Params);
        String vnp_SecureHash = VnPayUtils.hmacSHA512(hashData, vnPayProps.getHashSecret());

        List<String> fieldNames = new ArrayList<>(vnp_Params.keySet());
        Collections.sort(fieldNames);
        StringBuilder query = new StringBuilder();

        for (String fieldName : fieldNames) {
            String fieldValue = vnp_Params.get(fieldName);
            if ((fieldValue != null) && (!fieldValue.isEmpty())) {
                query.append(URLEncoder.encode(fieldName, StandardCharsets.UTF_8));
                query.append('=');
                query.append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8));
                query.append('&');
            }
        }

        query.append("vnp_SecureHash=").append(URLEncoder.encode(vnp_SecureHash, StandardCharsets.US_ASCII));

        return vnPayProps.getUrl() + "?" + query;
    }

    /**
     * New validateSignature function (for IPN, receives Map)
     * (Separated so the service doesn't depend on HttpServletRequest)
     */
    public boolean validateSignature(Map<String, String> vnpParams) {
        Map<String, String> paramsToValidate = new HashMap<>(vnpParams);
        try {
            String vnp_SecureHash = paramsToValidate.remove("vnp_SecureHash");
            paramsToValidate.remove("vnp_SecureHashType"); // Remove if exists

            String hashData = VnPayUtils.createHashData(paramsToValidate);
            String mySecureHash = VnPayUtils.hmacSHA512(hashData, vnPayProps.getHashSecret());

            return mySecureHash.equals(vnp_SecureHash);

        } catch (Exception e) {
            log.error("error when validate signature for IPN: ", e);
            return false;
        }
    }

    @Transactional
    public Map<String, String> processIpn(Map<String, String> vnpParams) {
        Map<String, String> response = new HashMap<>();

        try {
            if (!this.validateSignature(vnpParams)) {
                response.put("RspCode", "97");
                response.put("Message", "Invalid Checksum");
                return response;
            }

            String vnp_TxnRef = vnpParams.get("vnp_TxnRef");
            BigDecimal vnpAmount = BigDecimal.valueOf(Long.parseLong(vnpParams.get("vnp_Amount")) / 100);
            String vnp_ResponseCode = vnpParams.get("vnp_ResponseCode");
            String vnp_TransactionStatus = vnpParams.get("vnp_TransactionStatus");

            // 2. Check order (using findByBillingCode)
            Optional<Bill> optionalBill = billRepository.findByBillingCode(vnp_TxnRef);

            if (optionalBill.isEmpty()) {
                response.put("RspCode", "01");
                response.put("Message", "Order not found");
                return response;
            }

            Bill savedBill = optionalBill.get();

            // Check amount
            BigDecimal orderAmount = savedBill.getTotalAmount();
            if (orderAmount.compareTo(vnpAmount) != 0) {
                response.put("RspCode", "04");
                response.put("Message", "Invalid amount");
                return response;
            }

            if (savedBill.getStatus() == BillStatus.PAID) {
                response.put("RspCode", "02");
                response.put("Message", "Order already confirmed");
                return response;
            }

            if ("00".equals(vnp_ResponseCode) && "00".equals(vnp_TransactionStatus)) {
                savedBill.setStatus(BillStatus.PAID);
                billRepository.save(savedBill);
            }

            response.put("RspCode", "00");
            response.put("Message", "Confirm Success");
            return response;

        } catch (Exception e) {
            log.error("error when process IPN", e);
            response.put("RspCode", "99");
            response.put("Message", "Unknown error");
            return response;
        }
    }
}
