
package testCases;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;

import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.myAccountPage;
import testBase.BaseClass;

@Epic("JPetStore Automation Framework")
@Feature("User Authentication")

public class TC_002_LoginTest extends BaseClass {

    // Excel file location
    private static final String EXCEL_PATH =
            System.getProperty("user.dir")
            + File.separator + "testData"
            + File.separator + "LoginTestCases.xlsx";

    // --------------------------------------------------
    // STEP 1: READ LOGIN DATA FROM EXCEL
    // --------------------------------------------------

    @DataProvider(name = "loginData")
    public Object[][] getLoginData() {

        List<Object[]> loginDataList = new ArrayList<>();

        File excelFile = new File(EXCEL_PATH);

        if (!excelFile.exists()) {
            throw new RuntimeException(
                    "Login Excel file not found: " + excelFile.getAbsolutePath()
            );
        }

        DataFormatter formatter = new DataFormatter();

        try (FileInputStream fis = new FileInputStream(excelFile);
             Workbook workbook = WorkbookFactory.create(fis)) {

            // Read first worksheet
            Sheet sheet = workbook.getSheetAt(0);

            if (sheet == null || sheet.getPhysicalNumberOfRows() < 2) {
                throw new RuntimeException(
                        "Login Excel sheet is empty or contains no test data."
                );
            }

            // Read header row
            Row headerRow = sheet.getRow(0);

            if (headerRow == null) {
                throw new RuntimeException("Excel header row is missing.");
            }

            int testCaseIdCol = -1;
            int usernameCol = -1;
            int passwordCol = -1;
            int expectedMessageCol = -1;
            int enabledCol = -1;

            // Identify columns using header names
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {

                String header = formatter.formatCellValue(
                        headerRow.getCell(i)
                ).trim();

                switch (header.toLowerCase()) {

                    case "testcase_id":
                        testCaseIdCol = i;
                        break;

                    case "username":
                        usernameCol = i;
                        break;

                    case "password":
                        passwordCol = i;
                        break;

                    case "expected_message":
                        expectedMessageCol = i;
                        break;

                    case "enabled":
                        enabledCol = i;
                        break;
                }
            }

            // Validate required Excel columns
            if (testCaseIdCol == -1
                    || usernameCol == -1
                    || passwordCol == -1
                    || expectedMessageCol == -1
                    || enabledCol == -1) {

                throw new RuntimeException(
                        "Required Excel columns are missing. "
                        + "Expected: TestCase_ID, Username, Password, "
                        + "Expected_Message, Enabled"
                );
            }

            // Read test data from row 2 onwards
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                String testCaseId = formatter.formatCellValue(
                        row.getCell(testCaseIdCol)
                ).trim();

                String username = formatter.formatCellValue(
                        row.getCell(usernameCol)
                ).trim();

                String password = formatter.formatCellValue(
                        row.getCell(passwordCol)
                ).trim();

                String expectedMessage = formatter.formatCellValue(
                        row.getCell(expectedMessageCol)
                ).trim();

                String enabled = formatter.formatCellValue(
                        row.getCell(enabledCol)
                ).trim();

                // Skip empty rows
                if (testCaseId.isEmpty()) {
                    continue;
                }

                // Execute only enabled test cases
                if (!enabled.equalsIgnoreCase("YES")) {

                    logger.info(
                            "Skipping disabled login test case: "
                            + testCaseId
                    );

                    continue;
                }

                // Validate enabled test data
                if (username.isEmpty()
                        || password.isEmpty()
                        || expectedMessage.isEmpty()) {

                    throw new RuntimeException(
                            "Incomplete login data for test case: "
                            + testCaseId
                    );
                }

                loginDataList.add(new Object[] {
                        testCaseId,
                        username,
                        password,
                        expectedMessage
                });

                logger.info(
                        "Login test data loaded successfully: " + testCaseId
                );
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to read LoginTestCases.xlsx", e
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Error while reading login test data: "
                    + e.getMessage(), e
            );
        }

        if (loginDataList.isEmpty()) {
            throw new RuntimeException(
                    "No enabled login test cases found in LoginTestCases.xlsx."
            );
        }

        logger.info(
                "Total enabled login test cases: " + loginDataList.size()
        );

        return loginDataList.toArray(new Object[0][]);
    }

    // --------------------------------------------------
    // STEP 2: EXECUTE LOGIN TEST USING EXCEL DATA
    // --------------------------------------------------

    @Test(
            dataProvider = "loginData",
            groups = {"Sanity", "Master"}
    )
    @Story("User Login with Valid Credentials")
    @Description(
            "Verify that registered users can successfully log in "
            + "using credentials provided through an Excel file."
    )
    @Severity(SeverityLevel.CRITICAL)

    public void verify_login(
            String testCaseId,
            String username,
            String password,
            String expectedMessage
    ) throws InterruptedException {

        logger.info(
                "******** Start Execution: " + testCaseId + " ********"
        );

        Allure.step("Executing Login Test Case: " + testCaseId);

        // Step 1: Navigate to Sign In page
        Allure.step("Step 1: Navigate to JPetStore Sign In page");

        HomePage hp = new HomePage(driver);
        hp.ClicklinkSign();

        logger.info("******** HomePage Sign In link clicked ********");

        // Step 2: Enter credentials from Excel
        Allure.step("Step 2: Enter login credentials from Excel");

        LoginPage lg = new LoginPage(driver);

        lg.setUserName(username);
        lg.setPassword(password);

        logger.info(
                "Login credentials entered for test case: " + testCaseId
        );

        // Step 3: Click Login button
        Allure.step("Step 3: Click on Login button");

        Thread.sleep(1000);

        lg.clickLogin();

        logger.info("******** Login button clicked ********");

        // Step 4: Verify My Account page
        Allure.step("Step 4: Verify successful login and welcome message");

        myAccountPage myacc = new myAccountPage(driver);

        String actualMessage = myacc.getWelcomeVarificationF();

        System.out.println(
                "Test Case: " + testCaseId
                + " | Actual Message: " + actualMessage
        );

        // Step 5: Validate expected welcome message
        Allure.step("Step 5: Validate expected welcome message");

        Assert.assertEquals(
                actualMessage,
                expectedMessage,
                "Login verification failed for: " + testCaseId
        );

        logger.info(
                "******** Login Verified Successfully: "
                + testCaseId + " ********"
        );
    }

    // --------------------------------------------------
    // STEP 3: LOGIN USING CREDENTIALS GENERATED DURING REGISTRATION
    // --------------------------------------------------

    @Test(
            groups = {"RegistrationLogin"},
            dependsOnMethods = {
                    "testCases.TC_001_AccountRegistrationTest.verify_account_registration"
            }
    )
    @Story("Login Using Newly Registered Account")
    @Description(
            "Verify that a user can log in using credentials generated "
            + "during the account registration test."
    )
    @Severity(SeverityLevel.CRITICAL)
    public void verify_registered_user_login() {

        logger.info("Starting login using newly registered credentials.");

        Assert.assertTrue(
                RegistrationCredentials.areCredentialsAvailable(),
                "Registration credentials are not available. "
                + "The registration test must complete successfully first."
        );

        String username = RegistrationCredentials.getUsername();
        String password = RegistrationCredentials.getPassword();

        try {
            Allure.step("Navigate to JPetStore Sign In page");

            HomePage hp = new HomePage(driver);
            hp.ClicklinkSign();

            Allure.step("Enter credentials generated during registration");

            LoginPage lg = new LoginPage(driver);
            lg.setUserName(username);
            lg.setPassword(password);

            Allure.step("Click Login button", lg::clickLogin);

            Allure.step("Verify successful login");

            myAccountPage myacc = new myAccountPage(driver);

            Assert.assertTrue(
                    myacc.welcomeVarificationIsDisplayed(),
                    "Login failed. Welcome message was not displayed."
            );

            String actualMessage = myacc.getWelcomeVarificationF();

            Assert.assertTrue(
                    actualMessage.contains(username),
                    "Login welcome message does not contain the registered username."
            );

            System.out.println("Login successful for registered user: " + username);
            System.out.println("Login welcome message: " + actualMessage);

            logger.info("Login using newly registered credentials verified.");

        } finally {
            RegistrationCredentials.clearCredentials();
        }
    }

}
