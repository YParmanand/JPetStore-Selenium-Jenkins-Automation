
package scheduler;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

public class TestExecutionJob implements Job {

    @Override
    public void execute(JobExecutionContext context)
            throws JobExecutionException {

        String scheduleId = context.getMergedJobDataMap()
                .getString("scheduleId");

        String testCaseClass = context.getMergedJobDataMap()
                .getString("testCaseClass");

        String excelPath = context.getMergedJobDataMap()
                .getString("excelPath");

        int excelRow = context.getMergedJobDataMap()
                .getInt("excelRow");

        String os = context.getMergedJobDataMap()
                .getString("os");

        String browser = context.getMergedJobDataMap()
                .getString("browser");

        System.out.println("==================================");
        System.out.println("JPetStore Scheduled Execution");
        System.out.println("Schedule ID: " + scheduleId);
        System.out.println("Test Class: " + testCaseClass);
        System.out.println("Browser: " + browser);
        System.out.println("==================================");

        try {

            // Mark Excel row as RUNNING.
            ExcelResultUpdater.updateStatus(
                    excelPath,
                    excelRow,
                    "RUNNING",
                    ""
            );

            // Execute the selected TestNG class.
            TestNGExecutionEngine.ExecutionOutcome outcome =
                    TestNGExecutionEngine.executeTestClass(
                            testCaseClass,
                            os,
                            browser
                    );

            // Update final execution result in Excel.
            ExcelResultUpdater.updateResult(
                    excelPath,
                    excelRow,
                    outcome
            );

            System.out.println("==================================");
            System.out.println("Schedule Completed: " + scheduleId);
            System.out.println("Final Status: " + outcome.getStatus());
            System.out.println("Passed: " + outcome.getPassed());
            System.out.println("Failed: " + outcome.getFailed());
            System.out.println("Skipped: " + outcome.getSkipped());
            System.out.println(
                    "Duration: " + outcome.getDuration() + " milliseconds"
            );
            System.out.println("==================================");

        } catch (Exception e) {

            e.printStackTrace();

            try {
                ExcelResultUpdater.updateStatus(
                        excelPath,
                        excelRow,
                        "BROKEN",
                        e.toString()
                );

            } catch (Exception excelException) {
                excelException.printStackTrace();
            }

            System.out.println(
                    "Scheduled execution failed: " + scheduleId
            );

        } finally {

            QuartzScheduler.jobCompleted();
        }
    }
}
