
package scheduler;

import java.io.File;
import java.io.FileInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.impl.StdSchedulerFactory;

public class QuartzScheduler {

    private static final String EXCEL_PATH =
            "testData" + File.separator + "TestExecutionSchedule.xlsx";

    private static final String SHEET_NAME = "Sheet1";

    private static final ZoneId ZONE =
            ZoneId.of("Asia/Kolkata");

    private static volatile CountDownLatch completionLatch;

    public static void main(String[] args) throws Exception {

        System.out.println("======================================");
        System.out.println("JPetStore Excel-Driven Scheduler");
        System.out.println("======================================");

        File excelFile = new File(
                System.getProperty("user.dir"),
                EXCEL_PATH
        );

        String excelPath = excelFile.getAbsolutePath();

        if (!excelFile.exists()) {
            throw new IllegalArgumentException(
                    "Excel file not found: " + excelPath
            );
        }

        // Configure Quartz for sequential execution.
        Properties quartzProperties = new Properties();

        quartzProperties.setProperty(
                "org.quartz.scheduler.instanceName",
                "JPetStoreExcelScheduler"
        );

        quartzProperties.setProperty(
                "org.quartz.threadPool.class",
                "org.quartz.simpl.SimpleThreadPool"
        );

        quartzProperties.setProperty(
                "org.quartz.threadPool.threadCount",
                "1"
        );

        quartzProperties.setProperty(
                "org.quartz.threadPool.threadPriority",
                "5"
        );

        StdSchedulerFactory factory = new StdSchedulerFactory();
        factory.initialize(quartzProperties);

        Scheduler scheduler = factory.getScheduler();

        int scheduledCount = 0;

        try {

            // Read Excel schedule.
            try (FileInputStream fis = new FileInputStream(excelFile);
                 Workbook workbook = WorkbookFactory.create(fis)) {

                Sheet sheet = workbook.getSheet(SHEET_NAME);

                if (sheet == null) {
                    throw new IllegalArgumentException(
                            "Worksheet not found: " + SHEET_NAME
                    );
                }

                DataFormatter formatter =
                        new DataFormatter(Locale.ROOT);

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                    Row row = sheet.getRow(i);

                    if (row == null) {
                        continue;
                    }

                    String scheduleId =
                            getCell(row, 0, formatter);

                    String testClass =
                            getCell(row, 1, formatter);

                    String executionDate =
                            getCell(row, 2, formatter);

                    String executionTime =
                            getCell(row, 3, formatter);

                    String enabled =
                            getCell(row, 4, formatter);

                    String os =
                            getCell(row, 5, formatter);

                    String browser =
                            getCell(row, 6, formatter);

                    if (scheduleId.isEmpty() && testClass.isEmpty()) {
                        continue;
                    }

                    if (!enabled.equalsIgnoreCase("YES")) {
                        System.out.println(
                                "Disabled schedule: " + scheduleId
                        );
                        continue;
                    }

                    try {

                        // Validate mandatory Excel values.
                        if (scheduleId.isEmpty()
                                || testClass.isEmpty()
                                || executionDate.isEmpty()
                                || executionTime.isEmpty()
                                || os.isEmpty()
                                || browser.isEmpty()) {

                            throw new IllegalArgumentException(
                                    "Missing mandatory information."
                            );
                        }

                        // Support both simple and fully qualified names.
                        testClass = normalizeClassName(testClass);

                        // Verify that the TestNG class exists.
                        Class.forName(testClass);

                        System.out.println(
                                "Test class found: " + testClass
                        );

                        // Parse date and time.
                        LocalDate date = parseDate(executionDate);
                        LocalTime time = parseTime(executionTime);

                        LocalDateTime dateTime =
                                LocalDateTime.of(date, time);

                        Date executionDateTime = Date.from(
                                dateTime.atZone(ZONE).toInstant()
                        );

                        // Ignore past schedules.
                        if (!executionDateTime.after(new Date())) {

                            System.out.println(
                                    "Past schedule ignored: " + scheduleId
                            );

                            continue;
                        }

                        // Create JobDataMap.
                        JobDataMap dataMap = new JobDataMap();

                        dataMap.put("scheduleId", scheduleId);
                        dataMap.put("testCaseClass", testClass);
                        dataMap.put("excelRow", i);
                        dataMap.put("excelPath", excelPath);
                        dataMap.put("os", os);
                        dataMap.put("browser", browser);

                        String safeId = scheduleId.replaceAll(
                                "[^a-zA-Z0-9_-]",
                                "_"
                        );

                        // Create Quartz job.
                        JobDetail job = JobBuilder
                                .newJob(TestExecutionJob.class)
                                .withIdentity(
                                        "job_" + safeId,
                                        "jpetstoreGroup"
                                )
                                .usingJobData(dataMap)
                                .build();

                        // Create one-time trigger.
                        Trigger trigger = TriggerBuilder
                                .newTrigger()
                                .withIdentity(
                                        "trigger_" + safeId,
                                        "jpetstoreGroup"
                                )
                                .startAt(executionDateTime)
                                .forJob(job)
                                .build();

                        scheduler.scheduleJob(job, trigger);

                        scheduledCount++;

                        System.out.println("--------------------------------");
                        System.out.println("Schedule ID: " + scheduleId);
                        System.out.println("Test Class: " + testClass);
                        System.out.println("Date: " + date);
                        System.out.println("Time: " + time);
                        System.out.println("OS: " + os);
                        System.out.println("Browser: " + browser);
                        System.out.println("Status: SCHEDULED");

                    } catch (Exception rowException) {

                        System.err.println(
                                "Error in Excel row " + (i + 1)
                        );

                        rowException.printStackTrace();

                        try {
                            ExcelResultUpdater.updateStatus(
                                    excelPath,
                                    i,
                                    "BROKEN",
                                    rowException.toString()
                            );
                        } catch (Exception excelException) {
                            System.err.println(
                                    "Could not update Excel row "
                                            + (i + 1)
                            );
                            excelException.printStackTrace();
                        }
                    }
                }
            }

            // Check whether any jobs were scheduled.
            if (scheduledCount == 0) {

                System.out.println(
                        "No enabled future schedules found."
                );

                scheduler.shutdown();
                return;
            }

            // Initialize before starting Quartz.
            completionLatch = new CountDownLatch(scheduledCount);

            // Start scheduler.
            scheduler.start();

            System.out.println("======================================");
            System.out.println("Quartz Scheduler Started!");
            System.out.println(
                    "Total Scheduled Tests: " + scheduledCount
            );
            System.out.println("Timezone: Asia/Kolkata");
            System.out.println("Execution Mode: Sequential");
            System.out.println("======================================");

            // Wait for all jobs to complete.
            completionLatch.await();

            // Graceful shutdown.
            scheduler.shutdown(true);

            System.out.println("======================================");
            System.out.println("All Scheduled Jobs Completed!");
            System.out.println("Quartz Scheduler Stopped.");
            System.out.println("======================================");

            System.out.println(
                    "Next step: Generate Allure report using Maven."
            );

        } catch (InterruptedException e) {

            scheduler.shutdown(false);
            Thread.currentThread().interrupt();
            throw e;

        } catch (Exception e) {

            if (!scheduler.isShutdown()) {
                scheduler.shutdown(false);
            }

            throw e;
        }
    }

    // Called by TestExecutionJob after every scheduled job.
    public static void jobCompleted() {

        CountDownLatch latch = completionLatch;

        if (latch != null) {
            latch.countDown();
        }
    }

    // Read Excel cell safely.
    private static String getCell(
            Row row,
            int column,
            DataFormatter formatter) {

        if (row.getCell(column) == null) {
            return "";
        }

        return formatter.formatCellValue(
                row.getCell(column)
        ).trim();
    }

    // Convert simple class name into fully qualified class name.
    private static String normalizeClassName(String className) {

        className = className.trim();

        if (!className.contains(".")) {
            className = "testCases." + className;
        }

        return className;
    }

    // Parse Excel date.

private static LocalDate parseDate(String dateText) {

    if (dateText == null || dateText.trim().isEmpty()) {
        throw new IllegalArgumentException("Execution date is empty.");
    }

    String date = dateText.trim();

    DateTimeFormatter[] formatters = {
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("d/M/yyyy"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("d-M-yyyy"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd")
    };

    for (DateTimeFormatter formatter : formatters) {
        try {
            return LocalDate.parse(date, formatter);
        } catch (DateTimeParseException ignored) {
            // Try the next supported format.
        }
    }

    throw new IllegalArgumentException(
        "Invalid Excel date: " + dateText
        + ". Supported formats: dd/MM/yyyy, dd-MM-yyyy, yyyy-MM-dd"
    );
}


    // Parse Excel time.
    private static LocalTime parseTime(String value) {

        String[] formats = {
                "HH:mm",
                "H:mm",
                "HH:mm:ss",
                "h:mm a",
                "hh:mm a"
        };

        for (String format : formats) {

            try {
                return LocalTime.parse(
                        value,
                        DateTimeFormatter.ofPattern(
                                format,
                                Locale.ENGLISH
                        )
                );

            } catch (DateTimeParseException ignored) {
                // Try next format.
            }
        }

        throw new IllegalArgumentException(
                "Invalid Excel time: " + value
        );
    }
}
