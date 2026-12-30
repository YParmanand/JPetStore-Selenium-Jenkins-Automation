
package Utilies;

import java.awt.Desktop;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import testBase.BaseClass;

public class ExtentReportManager implements ITestListener {

    private ExtentReports extent;

    private String reportPath;

    private final ConcurrentMap<String, ExtentTest> tests =
            new ConcurrentHashMap<>();

    private final String reportId =
            new SimpleDateFormat("yyyyMMddHHmmssSSS")
                    .format(new Date());

    @Override
    public void onStart(ITestContext context) {

        try {

            File directory = new File(
                    System.getProperty("user.dir"), "reports");

            if (!directory.exists()) {
                directory.mkdirs();
            }

            String reportName = "JPetStore-Report-"
                    + reportId + ".html";

            reportPath = new File(directory, reportName)
                    .getAbsolutePath();

            ExtentSparkReporter reporter =
                    new ExtentSparkReporter(reportPath);

            reporter.config().setDocumentTitle(
                    "JPetStore Automation Report");

            reporter.config().setReportName(
                    "JPetStore Functional Testing");

            reporter.config().setTheme(Theme.DARK);

            extent = new ExtentReports();

            extent.attachReporter(reporter);

            extent.setSystemInfo("Application", "JPetStore");
            extent.setSystemInfo("Module", "Functional Testing");
            extent.setSystemInfo("User", System.getProperty("user.name"));
            extent.setSystemInfo("Environment", "QA");

            if (context.getCurrentXmlTest() != null) {

                String os = context.getCurrentXmlTest()
                        .getParameter("os");

                String browser = context.getCurrentXmlTest()
                        .getParameter("browser");

                if (os != null) {
                    extent.setSystemInfo("Operating System", os);
                }

                if (browser != null) {
                    extent.setSystemInfo("Browser", browser);
                }

                extent.setSystemInfo(
                        "Test Name",
                        context.getCurrentXmlTest().getName());
            }

            System.out.println(
                    "Extent Report Initialized: " + reportPath);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to initialize Extent Report.", e);
        }
    }

    private ExtentTest getTest(ITestResult result) {

        String key = result.getMethod().getQualifiedName()
                + "_" + result.getMethod().getCurrentInvocationCount();

        return tests.computeIfAbsent(key, k -> {

            ExtentTest extentTest =
                    extent.createTest(result.getName());

            extentTest.assignCategory(
                    result.getMethod().getGroups());

            return extentTest;
        });
    }

    @Override
    public void onTestSuccess(ITestResult result) {

        if (extent != null) {
            getTest(result).log(
                    Status.PASS,
                    result.getName() + " executed successfully.");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {

        if (extent == null) {
            return;
        }

        ExtentTest test = getTest(result);

        test.log(Status.FAIL,
                result.getName() + " failed.");

        if (result.getThrowable() != null) {
            test.log(Status.INFO,
                    result.getThrowable().toString());
        }

        try {

            if (BaseClass.driver != null) {

                String imagePath =
                        new BaseClass().captureScreen(result.getName());

                test.addScreenCaptureFromPath(imagePath);
            }

        } catch (Exception e) {

            test.log(Status.WARNING,
                    "Screenshot could not be captured: "
                            + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {

        if (extent != null) {

            ExtentTest test = getTest(result);

            test.log(Status.SKIP,
                    result.getName() + " was skipped.");

            if (result.getThrowable() != null) {
                test.log(Status.INFO,
                        result.getThrowable().toString());
            }
        }
    }

    @Override
    public void onFinish(ITestContext context) {

        if (extent == null) {
            return;
        }

        extent.flush();

        System.out.println(
                "Extent Report generated: " + reportPath);

        // Do not automatically open the report during Quartz
        // or Jenkins execution.
        if (Boolean.getBoolean("jpetstore.autoOpenReports")
                && System.getenv("JENKINS_HOME") == null) {

            try {

                File report = new File(reportPath);

                if (Desktop.isDesktopSupported()
                        && report.exists()) {

                    Desktop.getDesktop().browse(
                            report.toURI());
                }

            } catch (Exception e) {

                System.out.println(
                        "Unable to open Extent Report: "
                                + e.getMessage());
            }
        }
    }
}
