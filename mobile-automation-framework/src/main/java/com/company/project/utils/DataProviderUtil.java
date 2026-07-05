package com.company.project.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.annotations.DataProvider;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * DataProviderUtil - Centralized TestNG DataProvider sourcing from JSON and Excel files.
 *
 * @author Senior Automation Engineer
 * @version 1.0
 */
public class DataProviderUtil {

    private static final Logger log = LogManager.getLogger(DataProviderUtil.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private DataProviderUtil() { /* utility class */ }

    // =========================================================================
    // JSON Data Providers
    // =========================================================================

    /**
     * Provides login test data from src/test/resources/testdata/loginData.json.
     * Returns Object[][] with: [username, password, expectSuccess]
     */
    @DataProvider(name = "loginDataProvider", parallel = false)
    public static Object[][] loginDataProvider() {
        log.info("Loading login test data from loginData.json");
        try (InputStream is = DataProviderUtil.class.getClassLoader()
                .getResourceAsStream("testdata/loginData.json")) {

            if (is == null) {
                log.warn("loginData.json not found - using inline fallback data");
                return getFallbackLoginData();
            }

            List<Map<String, Object>> testData = objectMapper.readValue(is,
                    new TypeReference<>() {});

            return testData.stream()
                    .map(row -> new Object[]{
                            row.getOrDefault("username", "").toString(),
                            row.getOrDefault("password", "").toString(),
                            Boolean.parseBoolean(row.getOrDefault("expectSuccess", "false").toString())
                    })
                    .toArray(Object[][]::new);

        } catch (IOException e) {
            log.error("Failed to load loginData.json: {}", e.getMessage());
            return getFallbackLoginData();
        }
    }

    // =========================================================================
    // Excel Data Providers
    // =========================================================================

    /**
     * Provides user test data from src/test/resources/testdata/userData.xlsx.
     * Returns Object[][] of row values.
     */
    @DataProvider(name = "userDataProvider", parallel = false)
    public static Object[][] userDataProvider() {
        log.info("Loading user data from userData.xlsx");
        return readExcelData("testdata/userData.xlsx", "Users");
    }

    // =========================================================================
    // Excel Reader Utility
    // =========================================================================

    /**
     * Reads an Excel sheet and returns data as Object[][].
     * First row is treated as header (skipped).
     *
     * @param resourcePath classpath-relative path to the xlsx file
     * @param sheetName    name of the sheet to read
     * @return 2D object array of cell values
     */
    public static Object[][] readExcelData(String resourcePath, String sheetName) {
        List<Object[]> data = new ArrayList<>();

        try (InputStream is = DataProviderUtil.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                log.warn("Excel file not found: {} - returning empty data", resourcePath);
                return new Object[0][0];
            }

            Workbook workbook = new XSSFWorkbook(is);
            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                log.warn("Sheet '{}' not found in {}", sheetName, resourcePath);
                workbook.close();
                return new Object[0][0];
            }

            int firstDataRow = 1; // Row 0 = headers
            int lastRow = sheet.getLastRowNum();

            for (int i = firstDataRow; i <= lastRow; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                int cellCount = row.getLastCellNum();
                Object[] rowData = new Object[cellCount];

                for (int j = 0; j < cellCount; j++) {
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    rowData[j] = getCellValue(cell);
                }
                data.add(rowData);
            }
            workbook.close();
            log.info("Loaded {} rows from {}/{}", data.size(), resourcePath, sheetName);

        } catch (IOException e) {
            log.error("Failed to read Excel file {}: {}", resourcePath, e.getMessage());
        }

        return data.toArray(new Object[0][]);
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static Object getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getDateCellValue().toString()
                    : String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> cell.getBooleanCellValue();
            case FORMULA -> cell.getCellFormula();
            default      -> "";
        };
    }

    private static Object[][] getFallbackLoginData() {
        return new Object[][]{
                {"standard_user",          "secret_sauce", true },
                {"locked_out_user",        "secret_sauce", false},
                {"performance_glitch_user","secret_sauce", true },
                {"invalid_user",           "wrong_pass",   false}
        };
    }
}
