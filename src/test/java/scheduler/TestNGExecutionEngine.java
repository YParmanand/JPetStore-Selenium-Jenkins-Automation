
package scheduler;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.testng.TestNG;
import org.testng.xml.XmlClass;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlTest;

import Utilies.ExtentReportManager;
import io.qameta.allure.testng.AllureTestNg;

public class TestNGExecutionEngine {

    public static class ExecutionOutcome {

        private final String status;
        private final int passed;
        private final int failed;
        private final int skipped;
        private final Date startTime;
        private final Date endTime;
        private final long duration;
        private final String errorMessage;

        public ExecutionOutcome(
                String status,
                int passed,
                int failed,
                int skipped,
                Date startTime,
                Date endTime,
                String errorMessage) {

            this.status = status;
            this.passed = passed;
            this.failed = failed;
            this.skipped = skipped;
            this.startTime = startTime;
            this.endTime = endTime;

            this.duration = (startTime != null && endTime != null)
                    ? endTime.getTime() - startTime.getTime()
                    : 0L;

            this.errorMessage = errorMessage;
        }

        public String getStatus() {
            return status;
        }

        public int getPassed() {
            return passed;
        }

        public int getFailed() {
            return failed;
        }

        public int getSkipped() {
            return skipped;
        }

        public Date getStartTime() {
            return startTime;
        }

        public Date getEndTime() {
            return endTime;
        }

        public long getDuration() {
            return duration;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    public static ExecutionOutcome executeTestClass(
            String className,
            String os,
            String browser) {

        Date startTime = new Date();

        ExecutionResultListener resultListener =
                new ExecutionResultListener();

        try {
            XmlSuite suite = new XmlSuite();
            suite.setName("ExcelScheduledSuite");

            Map<String, String> parameters = new HashMap<>();
            parameters.put("os", os);
            parameters.put("browser", browser);

            suite.setParameters(parameters);

            XmlTest test = new XmlTest(suite);
            test.setName("ScheduledTest");
            test.setParameters(parameters);

            test.setXmlClasses(
                    Collections.singletonList(new XmlClass(className))
            );

            TestNG testng = new TestNG();

            testng.setXmlSuites(
                    Collections.singletonList(suite)
            );

            testng.addListener(new ExtentReportManager());
            testng.addListener(new AllureTestNg());
            testng.addListener(resultListener);

            testng.run();

            Date endTime = new Date();

            return resultListener.getOutcome(startTime, endTime);

        } catch (Exception e) {

            Date endTime = new Date();

            return new ExecutionOutcome(
                    "BROKEN",
                    0,
                    0,
                    0,
                    startTime,
                    endTime,
                    e.toString()
            );
        }
    }

    // Compatibility method if another class calls execute().
    public static ExecutionOutcome execute(
            String className,
            String os,
            String browser) {

        return executeTestClass(className, os, browser);
    }
}
