
package scheduler;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public class ExcelResultUpdater {

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

    // Update final execution result.
    public static synchronized void updateResult(
            String excelPath,
            int excelRowIndex,
            TestNGExecutionEngine.ExecutionOutcome outcome)
            throws Exception {

        if (outcome == null) {
            throw new IllegalArgumentException(
                    "Execution outcome cannot be null.");
        }

        File file = new File(excelPath);

        if (!file.exists()) {
            throw new IllegalArgumentException(
                    "Excel file not found: " + excelPath);
        }

        Workbook workbook;

        try (FileInputStream fis = new FileInputStream(file)) {
            workbook = WorkbookFactory.create(fis);
        }

        try (workbook) {

            Sheet sheet = workbook.getSheet("Sheet1");

            if (sheet == null) {
                throw new IllegalArgumentException(
                        "Sheet1 not found in Excel.");
            }

            Row row = sheet.getRow(excelRowIndex);

            if (row == null) {
                row = sheet.createRow(excelRowIndex);
            }

            // Column H: Status
            setCellValue(row, 7, outcome.getStatus());

            // Column I: Start Time
            setCellValue(
                    row,
                    8,
                    formatDate(outcome.getStartTime())
            );

            // Column J: End Time
            setCellValue(
                    row,
                    9,
                    formatDate(outcome.getEndTime())
            );

            // Column K: Duration in seconds
            setCellValue(
                    row,
                    10,
                    String.format("%.2f seconds",
                            outcome.getDuration() / 1000.0)
            );

            // Column L: Error Message
            setCellValue(
                    row,
                    11,
                    outcome.getErrorMessage() == null
                            ? ""
                            : outcome.getErrorMessage()
            );

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
        }

        System.out.println(
                "Excel result updated for row: "
                        + (excelRowIndex + 1));
    }

    // Update status before execution or after an exception.
    public static synchronized void updateStatus(
            String excelPath,
            int excelRowIndex,
            String status,
            String errorMessage) throws Exception {

        File file = new File(excelPath);

        if (!file.exists()) {
            throw new IllegalArgumentException(
                    "Excel file not found: " + excelPath);
        }

        Workbook workbook;

        try (FileInputStream fis = new FileInputStream(file)) {
            workbook = WorkbookFactory.create(fis);
        }

        try (workbook) {

            Sheet sheet = workbook.getSheet("Sheet1");

            if (sheet == null) {
                throw new IllegalArgumentException(
                        "Sheet1 not found in Excel.");
            }

            Row row = sheet.getRow(excelRowIndex);

            if (row == null) {
                row = sheet.createRow(excelRowIndex);
            }

            // Column H: Status
            setCellValue(row, 7, status);

            // Column L: Error Message
            setCellValue(
                    row,
                    11,
                    errorMessage == null ? "" : errorMessage
            );

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
        }

        System.out.println(
                "Excel status updated for row: "
                        + (excelRowIndex + 1)
                        + " | Status: " + status);
    }

    private static void setCellValue(
            Row row,
            int columnIndex,
            String value) {

        Cell cell = row.getCell(columnIndex);

        if (cell == null) {
            cell = row.createCell(columnIndex);
        }

        cell.setCellValue(value);
    }

    private static String formatDate(java.util.Date date) {

        if (date == null) {
            return "";
        }

        return DATE_FORMAT.format(date);
    }
}
