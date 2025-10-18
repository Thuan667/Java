package com.phamdinhthuan.example205.VNPAY;

import java.io.IOException;
import java.util.Collections;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
 import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.phamdinhthuan.example205.Entity.Abate;
import com.phamdinhthuan.example205.dto.AbateDTO;
import com.phamdinhthuan.example205.service.AbateService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private VNPayService vnPayService;

    @Autowired
    private AbateService abateService;

    @PostMapping("/create")
    public ResponseEntity<?> createPayment(@RequestBody AbateDTO dto) {
        String txnRef = UUID.randomUUID().toString();
        dto.setTxnRef(txnRef);
        Abate abate = abateService.saveAbate(dto);
        String paymentUrl = vnPayService.createPaymentUrl(dto.getTotalMoney(), "Thanh toán đơn hàng", txnRef);
        return ResponseEntity.ok(Collections.singletonMap("paymentUrl", paymentUrl));
    }

    @GetMapping("/vnpay-return")
    public void vnpayReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String txnRef = request.getParameter("vnp_TxnRef");
        String responseCode = request.getParameter("vnp_ResponseCode");

        Abate abate = abateService.findByTxnRef(txnRef);
        if (abate != null) {
            if ("00".equals(responseCode)) {
                abate.setPaymentStatus("PAID");
                abate.setAbateStatus(1);
                abateService.updateAbate(abate);
                response.sendRedirect("http://localhost:3000"); // về trang chủ
            } else {
                abate.setPaymentStatus("FAILED");
                abateService.updateAbate(abate);
                response.sendRedirect("http://localhost:3000"); // hoặc trang báo lỗi
            }
        } else {
            response.sendRedirect("http://localhost:3000"); // đơn hàng không tồn tại
        }
    }

}
