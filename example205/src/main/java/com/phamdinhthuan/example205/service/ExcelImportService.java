package com.phamdinhthuan.example205.service;

 import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.phamdinhthuan.example205.dto.ProductDTO;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ExcelImportService {

    public List<ProductDTO> importProductsFromExcel(String filePath) throws IOException {
        List<ProductDTO> products = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(filePath)) {
            Workbook workbook = new XSSFWorkbook(fis);  // Đọc file Excel
            Sheet sheet = workbook.getSheetAt(0);  // Lấy sheet đầu tiên

            // Đọc dữ liệu từ từng dòng trong file Excel
            for (int i = 1; i <= sheet.getPhysicalNumberOfRows(); i++) {  // Bắt đầu từ dòng 1 (dòng tiêu đề)
                Row row = sheet.getRow(i);
                ProductDTO product = new ProductDTO();
                product.setId((int) row.getCell(0).getNumericCellValue());
                product.setSize(row.getCell(1).getStringCellValue());
                product.setColor(row.getCell(2).getStringCellValue());
                product.setQuantity((int) row.getCell(3).getNumericCellValue());
                product.setUserId((int) row.getCell(4).getNumericCellValue());
                product.setCategoryId((int) row.getCell(5).getNumericCellValue());
                product.setDealId((int) row.getCell(6).getNumericCellValue());
                product.setPhoto(row.getCell(7).getStringCellValue());
                product.setBrand(row.getCell(8).getStringCellValue());
                product.setName(row.getCell(9).getStringCellValue());
                product.setDescription(row.getCell(10).getStringCellValue());
                product.setDetails(row.getCell(11).getStringCellValue());
                product.setPrice(row.getCell(12).getNumericCellValue());
                product.setCreatedAt(LocalDateTime.parse(row.getCell(13).getStringCellValue()));
                product.setUpdatedAt(LocalDateTime.parse(row.getCell(14).getStringCellValue()));
                product.setCategoryName(row.getCell(15).getStringCellValue());

                products.add(product);
            }

            workbook.close();
        }
        return products;
    }
}

