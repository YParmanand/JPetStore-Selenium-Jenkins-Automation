
package testCases;

import org.testng.annotations.Test;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.SelectCategoryPage;
import pageObjects.myAccountPage;
import testBase.BaseClass;

@Epic("JPetStore Application")
@Feature("Product Category Selection")
public class TC_004_SelectCategoryTest extends BaseClass {

    @Test
    @Story("Select Fish Category")
    @Description("Verify that a logged-in user can navigate to the Fish product category.")
    @Severity(SeverityLevel.NORMAL)
    public void varifyCategory() throws InterruptedException {

        Allure.step("Start Category Selection Test");

        // 1. Go to where your sign in link is
        HomePage hp = new HomePage(driver);

        Allure.step("Click on Sign In link", () -> {
            hp.ClicklinkSign();
        });

        logger.info("*****HomePage clicked ********");

        // 2. Login Page
        LoginPage lg = new LoginPage(driver);

        Allure.step("Enter login credentials", () -> {
            lg.setUserName(p.getProperty("Username"));
            lg.setPassword(p.getProperty("password"));
        });

        Thread.sleep(2000);

        Allure.step("Click on Login button", () -> {
            lg.clickLogin();
        });

        logger.info("*****LoginPage clicked ********");

        // 3. Go to my Account page and verify your confirmation SMS
        myAccountPage myacc = new myAccountPage(driver);

        String acturalsms = myacc.getWelcomeVarificationF();

        Allure.step("Retrieve account welcome confirmation message");

        System.out.println(acturalsms);

        // Assert.assertEquals(acturalsms, "Welcome !"); //"Welcome Raj!"

        // 4. Go to category page

        SelectCategoryPage selCate = new SelectCategoryPage(driver);

        logger.info("*** Now we are selecting category from My accountPage ****");

        Thread.sleep(1000);

        Allure.step("Select Fish product category", () -> {
            selCate.ClickfishCategoryLink();
        });

        logger.info("*** Now we have selected Fish category from My accountPage ****");

    }

}






















































//package testCases;
//
//import org.testng.annotations.Test;
//
//import pageObjects.HomePage;
//import pageObjects.LoginPage;
//import pageObjects.SelectCategoryPage;
//import pageObjects.myAccountPage;
//import testBase.BaseClass;
//
//public class TC_004_SelectCategoryTest extends BaseClass {
//	
//	@Test
//	public void varifyCategory() throws InterruptedException {
//		
//		
//		//1.Go to where your sign in link is :
//				HomePage hp=new HomePage(driver);
//				hp.ClicklinkSign();
//			  
//				logger.info("*****HomePage clicked ********");
//				
//				//2. Login Page 
//				 LoginPage lg=new LoginPage(driver);
//				 
//				 
//				 Thread.sleep(2000);
//				 lg.clickLogin();
//				 
//				 logger.info("*****LoginPage clicked ********");
//				 
//				 //3.Go to my Account page and varify you confiramtion sms
//				 myAccountPage myacc=new myAccountPage(driver);
//				 String acturalsms= myacc.getWelcomeVarificationF();
//				 System.out.println(acturalsms);
//				 //Assert.assertEquals(acturalsms, "Welcome !");  //"Welcome Raj!"
//
//	
//	           //4. Go to catagory page
//				 
//				 SelectCategoryPage selCate=new SelectCategoryPage(driver);
//	            logger.info("*** Now we are selecting category from My accountPage ****");
//	            
//	            Thread.sleep(1000);
//	            selCate.ClickfishCategoryLink();
//	            
//	            logger.info("*** Now we have selected Fish category from My accountPage ****");
//	
//	}
//
//}
