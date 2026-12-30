package testCases;

import java.time.Duration;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import pageObjects.AccountRegistrationPage;
import pageObjects.HomePage;
import testBase.BaseClass;

@Epic("JPetStore Application")
@Feature("Account Registration")
public class TC_001_AccountRegistrationTest extends BaseClass {

    @Test(groups = {"Regression", "Master"})
    @Story("New User Account Registration")
    @Description("Verify that a new user can successfully register an account in JPetStore.")
    @Severity(SeverityLevel.CRITICAL)
    public void verify_account_registration() throws InterruptedException {

        logger.info("*** Starting Account Registration Test ***");
        Allure.step("Starting Account Registration Test");

        HomePage hp = new HomePage(driver);

        Allure.step("Click on Sign In link", hp::ClicklinkSign);
        Allure.step("Click on Register link", hp::ClickRegister);

        AccountRegistrationPage regpage = new AccountRegistrationPage(driver);

        String uname = randomUserName();
        String password = generatePassword();

        Allure.step("Enter new user registration details", () -> {
            regpage.setUserName(uname);
            regpage.setPassword(password);
            regpage.setRepeatePassword(password);
            regpage.setFirstName(uname);
            regpage.setLastName("kumar");
            regpage.setEmail(uname + "@gmail.com");
            regpage.setTelephone("1234567890");
            regpage.setAddress1("hyd");
            regpage.setAddress2("bangalore");
            regpage.setCity("Hi-tech");
            regpage.setState("AP");
            regpage.setZip("121212");
            regpage.setCountry("India");
            regpage.clickMylist();
            regpage.clickMyBanner();
        });

        Thread.sleep(Duration.ofSeconds(1));

        Allure.step("Click on Register button", regpage::clickRegister);

        Allure.step("Wait for registration form submission to complete",
                regpage::waitForRegistrationSubmission);

        RegistrationCredentials.setCredentials(uname, password);

        logger.info("Registration form submitted; credentials stored for login verification.");
        Allure.step("Registration submitted and credentials stored for login.");
    }
}
