package com.phamdinhthuan.example205.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.phamdinhthuan.example205.dto.AbateDTO;
import com.phamdinhthuan.example205.Entity.Abate;
import com.phamdinhthuan.example205.mapper.AbateMapper;
import com.phamdinhthuan.example205.repository.AbateRepository;
import com.phamdinhthuan.example205.service.AbateService;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class AbateServiceImpl implements AbateService {

    @Autowired
    private AbateRepository abateRepository;

    @Override
    public Abate saveAbate(AbateDTO dto) {
        try {
            System.out.println("Sản phẩm nhận được: " + dto.getProducts());
            Abate abate = AbateMapper.toEntity(dto);
            // Gán mặc định status = 0 (chờ xác nhận)
            abate.setAbateStatus(0);
            return abateRepository.save(abate);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Lỗi khi chuyển đổi dữ liệu sản phẩm", e);
        }
    }

    @Override
    public List<Abate> getAllAbates() {
        return abateRepository.findAll();
    }

    @Override
    public Abate getAbateById(Long id) {
        return abateRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteAbate(Long id) {
        abateRepository.deleteById(id);
    }

    @Override
    public List<Abate> getAbatesByUserIdAndStatus(Long userId, int status) {
        return abateRepository.findByUserIdAndAbateStatus(userId, status);
    }

    @Override
    public boolean updateAbateStatus(Long id, int fromStatus, int toStatus) {
        Abate abate = abateRepository.findById(id).orElse(null);
        if (abate != null && abate.getAbateStatus() == fromStatus) {
            abate.setAbateStatus(toStatus);
            abateRepository.save(abate);
            return true;
        }
        return false;
    }

    @Override
    public Abate findByTxnRef(String txnRef) {
        return abateRepository.findByTxnRef(txnRef).orElse(null);
    }

    @Override
    public void updateAbate(Abate abate) {
        abateRepository.save(abate);
    }

    @Override
    public ByteArrayInputStream exportAbatesToExcel() throws IOException {
     List<Abate> abates = abateRepository.findAll();

    
    try (Workbook workbook = new XSSFWorkbook();
         ByteArrayOutputStream out = new ByteArrayOutputStream()) {

        Sheet sheet = workbook.createSheet("Abates");
        Row headerRow = sheet.createRow(0);

        String[] columns = {
            "ID", "User ID", "Name", "Phone", "Email", "Total Money", "Products", 
            "Provinces", "District", "Wards", "Address", "Status", "Created At", "Updated At"
        };

        for (int i = 0; i < columns.length; i++) {
            headerRow.createCell(i).setCellValue(columns[i]);
        }

        int rowIdx = 1;
        for (Abate abate : abates) {
            Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(abate.getId() != null ? abate.getId() : 0);
                row.createCell(1).setCellValue(abate.getUserId() != null ? abate.getUserId() : 0);
                row.createCell(2).setCellValue(abate.getName() != null ? abate.getName() : "");
                row.createCell(3).setCellValue(abate.getPhone() != null ? abate.getPhone() : "");
                row.createCell(4).setCellValue(abate.getEmail() != null ? abate.getEmail() : "");
                row.createCell(5).setCellValue(abate.getTotalMoney() != null ? abate.getTotalMoney().doubleValue() : 0.0);
                row.createCell(6).setCellValue(abate.getProducts() != null ? abate.getProducts() : "");
                row.createCell(7).setCellValue(abate.getProvinces() != null ? abate.getProvinces() : "");
                row.createCell(8).setCellValue(abate.getDistrict() != null ? abate.getDistrict() : "");
                row.createCell(9).setCellValue(abate.getWards() != null ? abate.getWards() : "");
                row.createCell(10).setCellValue(abate.getAddress() != null ? abate.getAddress() : "");

                String statusText = switch (abate.getAbateStatus()) {
                    case 0 -> "Chờ xác nhận";
                    case 1 -> "Đã xác nhận";
                    case 2 -> "Đơn hàng đã hủy";
                    default -> "Không xác định";
                };
                row.createCell(11).setCellValue(statusText);

                row.createCell(12).setCellValue(abate.getCreatedAt() != null ? abate.getCreatedAt().toString() : "");
                row.createCell(13).setCellValue(abate.getUpdatedAt() != null ? abate.getUpdatedAt().toString() : "");



        }

        workbook.write(out);
        return new ByteArrayInputStream(out.toByteArray());

    } catch (Exception e) {
        throw new IOException("Lỗi khi xuất file Excel Abate: " + e.getMessage(), e);
    }
}

}
