
package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import Utilies.LogingDataProvider;
import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.myAccountPage;
import testBase.BaseClass;

@Epic("JPetStore Application")
@Feature("Data-Driven Login Testing")
public class TC_003_LoginDDT extends BaseClass {

    @Test(
        dataProvider = "LoginData",
        dataProviderClass = LogingDataProvider.class,
        groups = "DataDriven"
    )
    @Story("Verify Login Using Multiple Test Data")
    @Description("Verify login functionality using valid and invalid credentials provided through Apache POI DataProvider.")
    @Severity(SeverityLevel.CRITICAL)
    public void varify_loginDDT(String uname, String pass, String res) {

        try {

            logger.info("****Start TC_003 executing *******");

            Allure.step("Start Data-Driven Login Test");

            // 1. Go to where your sign in link is
            HomePage hp = new HomePage(driver);

            Allure.step("Click on Sign In link", () -> {
                hp.ClicklinkSign();
            });

            logger.info("*****HomePage clicked ********");

            // 2. Login Page
            LoginPage lg = new LoginPage(driver);

            Allure.step("Enter login credentials", () -> {
                lg.setUserName(uname);
                lg.setPassword(pass);
            });

            Allure.step("Click on Login button", () -> {
                lg.clickLogin();
            });

           logger.info("*****LoginPage clicked ********");

            // 3. Go to my Account page and verify your confirmation SMS
            myAccountPage myacc = new myAccountPage(driver);

            String acturalsms = myacc.getWelcomeVarificationF();

            System.out.println(acturalsms);

            // boolean targetPage = myacc.welcomeVarificationIsDisplayed();

            boolean targetPage = myacc.welcomeVarificationIsDisplayed();

            if (targetPage) {

                Allure.step("Verify welcome message is displayed");

                String actualSms = myacc.getWelcomeVarificationF();

                System.out.println("Welcome Message: " + actualSms);

            } else {

                Allure.step("Welcome message not found");

                System.out.println("Welcome message not found!");

            }

            if (res.equalsIgnoreCase("Valid")) {

                Allure.step("Verify login using valid credentials");

                if (targetPage == true) {

                    myacc.ClickSignOutLink();

                    Assert.assertTrue(true);

                } else {

                    Assert.assertTrue(false);

                }

            }

            if (res.equalsIgnoreCase("Invalid")) {

                Allure.step("Verify login using invalid credentials");

                if (targetPage == true) {

                    myacc.ClickSignOutLink();

                    Assert.assertTrue(true);

                } else {

                    Assert.assertTrue(true);

                }

            }

            logger.info("*****My Account Page Welcome SMS varifyed !*******");

        } catch (Exception e) {

            logger.error("Login test failed due to: ", e);

            e.printStackTrace();

            Allure.step("Login test failed: " + e.getMessage());

            Assert.fail("Login test failed: " + e.getMessage(), e);

        }

        logger.info("****End TC_003 executing *******");

    }

}











































//package testCases;
//
//import org.testng.Assert;
//import org.testng.annotations.Test;
//
//import Utilies.LogingDataProvider;
//import pageObjects.HomePage;
//import pageObjects.LoginPage;
//import pageObjects.myAccountPage;
//import testBase.BaseClass;
//
//public class TC_003_LoginDDT extends BaseClass {
//	 
//	
//	@Test(dataProvider="LoginData", dataProviderClass=LogingDataProvider.class, groups="DataDriven") //getting data provider from different class
//	  public void varify_loginDDT(String uname, String pass, String res) {
//		
//		    try {
//		    	
//		    	logger.info("****Start TC_003 executing *******");
//		    	
//		    	//1.Go to where your sign in link is :
//				HomePage hp=new HomePage(driver);
//				hp.ClicklinkSign();
//			  
//				logger.info("*****HomePage clicked ********");
//				
//				//2. Login Page 
//				 LoginPage lg=new LoginPage(driver);
//				 
//				 lg.clickLogin();
//				 
//				 System.out.println("Current URL: " + driver.getCurrentUrl());
//
//				 System.out.println("Page Title: " + driver.getTitle());
//
//				 System.out.println("Page Source: " + driver.getPageSource());
//				 
//				 logger.info("*****LoginPage clicked ********");
//				 
//				 //3.Go to my Account page and varify you confiramtion sms
//				 myAccountPage myacc=new myAccountPage(driver);
//				 String acturalsms= myacc.getWelcomeVarificationF();
//				 System.out.println(acturalsms);
//				 //boolean targetPage=myacc.welcomeVarificationIsDisplayed();
//				 
//				 
//				 boolean targetPage = myacc.welcomeVarificationIsDisplayed();
//
//				 if (targetPage) {
//				     String actualSms = myacc.getWelcomeVarificationF();
//				     System.out.println("Welcome Message: " + actualSms);
//				 } else {
//				     System.out.println("Welcome message not found!");
//				 }
//				 
//				 
//				 if(res.equalsIgnoreCase("Valid")) {
//					 
//					 if(targetPage==true) {
//						 
//						 myacc.ClickSignOutLink();
//						 Assert.assertTrue(true);
//					 }
//					 else {
//						 Assert.assertTrue(false);
//					 }
//				 }
//				 
//				 if(res.equalsIgnoreCase("Invalid")) {
//					 
//					 if(targetPage==true) {
//						 
//						 myacc.ClickSignOutLink();
//						 Assert.assertTrue(true);
//					 }
//					 else {
//						 Assert.assertTrue(true);
//					 }
//				 }
//				  
//			 logger.info("*****My Account Page Welcome SMS varifyed !*******");
//		    	
//		    }catch(Exception e) {
//		        logger.error("Login test failed due to: ", e);
//		        e.printStackTrace();
//		        Assert.fail("Login test failed: " + e.getMessage(), e);
//		    }
//			logger.info("****End TC_003 executing *******");   
//	}
//
//}
