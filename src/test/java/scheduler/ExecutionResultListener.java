
package scheduler;

import org.testng.IConfigurationListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ExecutionResultListener
        implements ITestListener, IConfigurationListener {

    private int passed = 0;
    private int failed = 0;
    private int skipped = 0;

    private boolean configurationFailed = false;
    private String errorMessage = "";

    @Override
    public void onTestSuccess(ITestResult result) {
        passed++;
    }

    @Override
    public void onTestFailure(ITestResult result) {
        failed++;

        if (result.getThrowable() != null) {
            errorMessage += result.getName() + ": "
                    + result.getThrowable().toString() + "\n";
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        skipped++;
    }

    @Override
    public void onConfigurationFailure(ITestResult result) {
        configurationFailed = true;

        if (result.getThrowable() != null) {
            errorMessage += "Configuration failure: "
                    + result.getThrowable().toString() + "\n";
        }
    }

    @Override
    public void onConfigurationSkip(ITestResult result) {
        // A skipped configuration alone does not necessarily mean
        // that the entire execution is broken.
    }

    public TestNGExecutionEngine.ExecutionOutcome getOutcome(
            java.util.Date startTime,
            java.util.Date endTime) {

        String status;

        if (configurationFailed) {
            status = "BROKEN";
        } else if (failed > 0) {
            status = "FAIL";
        } else if (passed > 0) {
            status = "PASS";
        } else {
            status = "SKIPPED";
        }

        return new TestNGExecutionEngine.ExecutionOutcome(
                status,
                passed,
                failed,
                skipped,
                startTime,
                endTime,
                errorMessage.isEmpty() ? "" : errorMessage
        );
    }
}
