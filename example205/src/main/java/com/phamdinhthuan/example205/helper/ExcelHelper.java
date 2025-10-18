package com.phamdinhthuan.example205.helper;

import com.phamdinhthuan.example205.dto.AbateDTO;
import com.phamdinhthuan.example205.dto.AbateDTO.ProductItem;
import com.phamdinhthuan.example205.dto.ProductDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

 import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class ExcelHelper {

    public static Integer getIntCellValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) return null; // Trả về null nếu ô trống
        if (cell.getCellType() == CellType.NUMERIC) return (int) cell.getNumericCellValue();
        if (cell.getCellType() == CellType.STRING) {
            try {
                return Integer.parseInt(cell.getStringCellValue().trim());
            } catch (NumberFormatException e) {
                // Nếu có lỗi khi chuyển đổi, trả về giá trị mặc định (ví dụ: 0)
                return 0; // Hoặc xử lý theo cách khác (ví dụ: ném ngoại lệ hoặc ghi log)
            }
        }
        throw new IllegalArgumentException("Không thể chuyển đổi ô sang Integer: " + cell);
    }
    

    public static String getStringCellValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) return null;
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf(cell.getNumericCellValue());
        return cell.toString();
    }
    public static Double getDoubleCellValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) return null;
        if (cell.getCellType() == CellType.NUMERIC) return cell.getNumericCellValue();
        if (cell.getCellType() == CellType.STRING) return Double.parseDouble(cell.getStringCellValue().trim());
        throw new IllegalArgumentException("Không thể chuyển đổi ô sang Double: " + cell);
    }
    public static String getStringCellValueString(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) return null;
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf(cell.getNumericCellValue());
        return cell.toString();
    }
    
    public static List<ProductDTO> excelToProducts(InputStream is) {
        try {
            Workbook workbook = new XSSFWorkbook(is);
            Sheet sheet = workbook.getSheetAt(0);
            List<ProductDTO> productList = new ArrayList<>();
    
            Iterator<Row> rows = sheet.iterator();
            int rowNumber = 0;
            while (rows.hasNext()) {
                Row currentRow = rows.next();
                if (rowNumber++ == 0) continue; // Skip header
    
                ProductDTO dto = new ProductDTO();
    
                // Đọc giá trị id và kiểm tra tính hợp lệ
                Integer id = getIntCellValue(currentRow.getCell(0));
                if (id == null || id == 0) {
                    // Nếu id bị thiếu hoặc không hợp lệ, bỏ qua dòng này hoặc gán giá trị mặc định
                    System.out.println("Cảnh báo: Id không hợp lệ tại dòng " + rowNumber + ". Bỏ qua dòng này.");
                    continue; // Bỏ qua dòng này hoặc xử lý theo cách khác (ví dụ: gán id mặc định)
                }
                dto.setId(id);
    
                dto.setName(getStringCellValue(currentRow.getCell(1)));
                dto.setDescription(getStringCellValue(currentRow.getCell(2)));
                dto.setPrice(getDoubleCellValue(currentRow.getCell(3)));
                dto.setQuantity(getIntCellValue(currentRow.getCell(4)));
                dto.setBrand(getStringCellValue(currentRow.getCell(5)));
                dto.setSize(getStringCellValue(currentRow.getCell(6)));
                dto.setColor(getStringCellValue(currentRow.getCell(7)));
                dto.setUserId(getIntCellValue(currentRow.getCell(8)));
                dto.setCategoryId(getIntCellValue(currentRow.getCell(9)));
                dto.setDealId(getIntCellValue(currentRow.getCell(10)));
                dto.setPhoto(getStringCellValueString(currentRow.getCell(11)));
                dto.setDetails(getStringCellValue(currentRow.getCell(12)));
    
 
                productList.add(dto);
            }
    
            workbook.close();
            return productList;
    
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi đọc dữ liệu Excel: " + e.getMessage());
        }
    }
    
    public static boolean hasExcelFormat(MultipartFile file) {
        return Objects.requireNonNull(file.getContentType()).equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    public static List<AbateDTO> excelToAbates(InputStream is) {
    try {
        Workbook workbook = new XSSFWorkbook(is);
        Sheet sheet = workbook.getSheetAt(0);
        List<AbateDTO> abateList = new ArrayList<>();

        Iterator<Row> rows = sheet.iterator();
        int rowNumber = 0;
        while (rows.hasNext()) {
            Row currentRow = rows.next();
            if (rowNumber++ == 0) continue; // Skip header

            AbateDTO dto = new AbateDTO();

            dto.setUserId(getIntCellValue(currentRow.getCell(0)));
            dto.setName(getStringCellValue(currentRow.getCell(1)));
            dto.setPhone(getStringCellValue(currentRow.getCell(2)));
            dto.setEmail(getStringCellValue(currentRow.getCell(3)));
            dto.setTotalMoney(new BigDecimal(getDoubleCellValue(currentRow.getCell(4))));
            dto.setProvinces(getStringCellValue(currentRow.getCell(5)));
            dto.setDistrict(getStringCellValue(currentRow.getCell(6)));
            dto.setWards(getStringCellValue(currentRow.getCell(7)));
            dto.setAddress(getStringCellValue(currentRow.getCell(8)));

            // Mặc định status là 0, hoặc đọc thêm từ file nếu có cột status (cột 9)
            if (currentRow.getPhysicalNumberOfCells() > 9) {
                dto.setAbateStatus(getIntCellValue(currentRow.getCell(9)));
            }

            // Tạo danh sách ProductItem từ các cột tiếp theo (nếu có)
            // Giả sử 1 dòng chứa 1 sản phẩm duy nhất
            ProductItem product = new ProductItem();
            product.setName(getStringCellValue(currentRow.getCell(10)));
            product.setQuantity(getIntCellValue(currentRow.getCell(11)));
            product.setPrice(getDoubleCellValue(currentRow.getCell(12)));
            product.setProductId((long) getIntCellValue(currentRow.getCell(13)));
            product.setStockId((long) getIntCellValue(currentRow.getCell(14)));
            product.setPhoto(getStringCellValue(currentRow.getCell(15)));

            List<ProductItem> products = new ArrayList<>();
            products.add(product);
            dto.setProducts(products);

            abateList.add(dto);
        }

        workbook.close();
        return abateList;

    } catch (Exception e) {
        throw new RuntimeException("Lỗi khi đọc dữ liệu Abate từ Excel: " + e.getMessage());
    }
}
} 