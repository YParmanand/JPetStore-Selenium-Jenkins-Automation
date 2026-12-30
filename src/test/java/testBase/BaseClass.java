
package testBase;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Properties;

import org.apache.commons.lang3.RandomStringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;

public class BaseClass {

    public static WebDriver driver;

    public Logger logger;

    public Properties p;

    // ==========================================
    // 1. Browser Setup
    // ==========================================

    @BeforeClass(alwaysRun = true)
    @Parameters({"os", "browser"})
    public void setup(String os, String br) throws IOException {

        logger = LogManager.getLogger(this.getClass());
        String selectedOs = System.getProperty("os", os);
        String selectedBrowser = System.getProperty("browser", br);

        if (!"windows".equalsIgnoreCase(selectedOs.trim())) {
            throw new IllegalArgumentException("Only Windows execution is supported. Selected OS: " + selectedOs);
        }

        System.out.println("==================================");
        System.out.println("JPetStore Browser Initialization");
        System.out.println("Operating System: " + selectedOs);
        System.out.println("Browser: " + selectedBrowser);
        System.out.println("==================================");

        // Load config.properties
        Path configPath = Paths.get(
                System.getProperty("user.dir"),
                "src", "test", "resources", "config.properties"
        );

        p = new Properties();

        try (java.io.Reader reader =
                     Files.newBufferedReader(configPath)) {

            p.load(reader);
        }

        // Load private login credentials from environment variables.
        String testUsername = System.getenv("JPETSTORE_USERNAME");
        String testPassword = System.getenv("JPETSTORE_PASSWORD");

        if (testUsername != null && !testUsername.trim().isEmpty()) {
            p.setProperty("Username", testUsername);
        }

        if (testPassword != null && !testPassword.trim().isEmpty()) {
            p.setProperty("password", testPassword);
        }


        // Validate application URL
        String appUrl = p.getProperty("appUrl");

        if (appUrl == null || appUrl.trim().isEmpty()) {
            throw new IllegalStateException(
                    "appUrl is missing in config.properties"
            );
        }

        // Validate browser name
        if (selectedBrowser == null || selectedBrowser.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Browser parameter cannot be empty."
            );
        }

        // Launch selected browser
        switch (selectedBrowser.trim().toLowerCase()) {

            case "chrome":
                driver = new ChromeDriver();
                break;

            case "edge":
                driver = new EdgeDriver();
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported browser: " + selectedBrowser + ". Choose Chrome or Edge."
                );
        }

        try {

            driver.manage().deleteAllCookies();

            driver.manage().timeouts()
                    .implicitlyWait(Duration.ofSeconds(10));

            driver.manage().window().maximize();

            driver.get(appUrl);

            logger.info("Browser launched successfully: " + selectedBrowser);

        } catch (Exception e) {

            if (driver != null) {
                driver.quit();
                driver = null;
            }

            throw new IllegalStateException(
                    "Unable to initialize browser: " + br, e
            );
        }
    }

    // ==========================================
    // 2. Browser Teardown
    // ==========================================

    @AfterClass(alwaysRun = true)
    public void tearDown() {

        if (driver != null) {

            try {

                driver.quit();

                System.out.println(
                        "Browser closed successfully."
                );

            } catch (Exception e) {

                System.out.println(
                        "Browser shutdown issue: "
                        + e.getMessage()
                );

            } finally {

                driver = null;
            }
        }
    }

    // ==========================================
    // 3. Generate Random Username
    // ==========================================

    public String randomUserName() {

        return RandomStringUtils.randomAlphabetic(5);
    }

    // ==========================================
    // 4. Generate Random Password
    // ==========================================

    public String generatePassword() {

        return RandomStringUtils.randomAlphanumeric(6);
    }

    // ==========================================
    // 5. Capture Screenshot
    // ==========================================

    public String captureScreen(String tname)
            throws IOException {

        if (driver == null) {

            throw new IllegalStateException(
                    "WebDriver is not initialized. "
                    + "Cannot capture screenshot."
            );
        }

        // Generate timestamp
        String timeStamp = new SimpleDateFormat(
                "yyyyMMddHHmmss"
        ).format(new java.util.Date());

        // Capture screenshot
        TakesScreenshot takesScreenshot =
                (TakesScreenshot) driver;

        File sourceFile =
                takesScreenshot.getScreenshotAs(OutputType.FILE);

        // Create screenshots directory
        Path screenshotDirectory = Paths.get(
                System.getProperty("user.dir"),
                "screenshots"
        );

        Files.createDirectories(screenshotDirectory);

        // Create destination file
        String safeName = tname.replaceAll(
                "[^a-zA-Z0-9_-]", "_"
        );

        Path targetFile = screenshotDirectory.resolve(
                safeName + "-" + timeStamp + ".png"
        );

        // Copy screenshot
        Files.copy(
                sourceFile.toPath(),
                targetFile,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
        );

        return targetFile.toAbsolutePath().toString();
    }
}
