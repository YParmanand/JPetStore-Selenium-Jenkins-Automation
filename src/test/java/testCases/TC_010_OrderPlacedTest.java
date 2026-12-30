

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

import pageObjects.AddToCartPage;
import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.OrderConfirmationPage;
import pageObjects.OrderPlacedPage;
import pageObjects.PaymentDetailsPage;
import pageObjects.SelectCategoryPage;
import pageObjects.SelectProductPage;
import pageObjects.UpdateCart_ProceedToCheckoutPage;
import pageObjects.myAccountPage;
import testBase.BaseClass;

@Epic("JPetStore Application")
@Feature("Order Placement")
public class TC_010_OrderPlacedTest extends BaseClass {

    @Test
    @Story("Verify Successful Order Placement")
    @Description("Verify that a logged-in user can complete the purchase journey, place an order, and see the successful order confirmation message and order details.")
    @Severity(SeverityLevel.BLOCKER)
    public void varifyCategory() throws InterruptedException {

        Allure.step("Start end-to-end order placement test");

        // 1. Navigate to Sign In link
        HomePage hp = new HomePage(driver);

        Allure.step("Navigate to Sign In page", () -> {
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

        Allure.step("Click Login button", () -> {
            lg.clickLogin();
        });

        logger.info("*****LoginPage clicked ********");

        // 3. Go to My Account page and verify confirmation message
        myAccountPage myacc = new myAccountPage(driver);

        String acturalsms = Allure.step("Retrieve welcome verification message", () -> {
            return myacc.getWelcomeVarificationF();
        });

        System.out.println(acturalsms);

        // Assert.assertEquals(acturalsms, "Welcome !"); //"Welcome Raj!"

        // 4. Navigate to Fish category
        SelectCategoryPage selCate = new SelectCategoryPage(driver);

        logger.info("*** Now we are selecting category from My accountPage ****");

        Thread.sleep(1000);

        Allure.step("Select Fish category", () -> {
            selCate.ClickfishCategoryLink();
        });

        logger.info("*** Now we have selected Fish category from My accountPage ****");

        // 5. Navigate to Select Product page
        SelectProductPage selAnyfish = new SelectProductPage(driver);

        logger.info("*** Now we are selecting FI-SW-01 Fish from Fish category from SelectProductPage ****");

        Thread.sleep(1000);

        Allure.step("Select specific FI-SW-01 Fish product", () -> {
            selAnyfish.ClicksepecificfishLink();
        });

        logger.info("*** Now we Have selected FI-SW-01 Fish from Fish category from SelectProductPage ****");

        // 6. Add selected fish to cart
        AddToCartPage addtocard = new AddToCartPage(driver);

        logger.info("*** Now we are adding FI-SW-01 Fish to my cart from AddTocart Page ****");

        Thread.sleep(1000);

        Allure.step("Add FI-SW-01 Fish product to shopping cart", () -> {
            addtocard.ClicksepecificfishLink();
        });

        logger.info("*** Now we have added FI-SW-01 Fish to my cart from AddTocart Page ****");

        // 7. Update cart and proceed to checkout
        UpdateCart_ProceedToCheckoutPage update_Proceed =
                new UpdateCart_ProceedToCheckoutPage(driver);

        logger.info("*** Now we are updating and checkoup page ****");

        Thread.sleep(1000);

        Allure.step("Update shopping cart", () -> {
            update_Proceed.ClickupdatecartLink();
        });

        logger.info("*** Now cart Updated successfully ****");

        Allure.step("Proceed to checkout", () -> {
            update_Proceed.ClickproceedLink();
        });

        logger.info("*** Now we have Proceeded for Update and checkout Page ****");

        // 8. Fill payment details
        PaymentDetailsPage payment = new PaymentDetailsPage(driver);

        logger.info("*** Now we are filling payment details On payment page ****");

        
        Allure.step("Select payment card type", () -> {
            payment.setCartType("MasterCard");
        });

        Allure.step("Enter payment card number", () -> {
            payment.setCartNo("8080 1234 7890");
        });

        Allure.step("Enter payment expiry date", () -> {
            payment.setexpDate("12/2028");
        });

        
        Allure.step("Click Continue to submit payment details", () -> {
            payment.clickOnContinueLink();
        });

        logger.info("*** Now we have filled payment details payment Page ****");

        // 9. Confirm the order
        OrderConfirmationPage confi = new OrderConfirmationPage(driver);

        logger.info("*** Now we are on Order confirmaion page ****");

        

        Allure.step("Confirm the order", () -> {
            confi.clickconfimLink();
        });

        logger.info("*** Now we have confirmed order successfully ****");

        // 10. Verify order placement and retrieve order details
        OrderPlacedPage orderPlaced = new OrderPlacedPage(driver);

        logger.info("*** Now we are on last page ****");

        Thread.sleep(1000);

        String actualSMS = Allure.step("Retrieve order confirmation message", () -> {
            return orderPlaced.getConfirmationSMS();
        });

        String ordno = Allure.step("Retrieve order number and date", () -> {
            return orderPlaced.getOrderNoandDate();
        });

        System.out.println(actualSMS);
        System.out.println("Your Ordered Details is :" + ordno);

        Allure.step("Verify successful order confirmation message", () -> {
            Assert.assertEquals(
                    actualSMS,
                    "Thank you, your order has been submitted."
            );
        });

        // Preserved original method call
        orderPlaced.getOrderNoandDate();

        logger.info("Your ordered Detail is :" + ordno);

        logger.info("*** Thank you !!! order successfully placed !!! ****");

        Allure.step("Order placement test completed successfully");
    }
}















































//package testCases;
//
//import org.testng.Assert;
//import org.testng.annotations.Test;
//
//import pageObjects.AddToCartPage;
//import pageObjects.HomePage;
//import pageObjects.LoginPage;
//import pageObjects.OrderConfirmationPage;
//import pageObjects.OrderPlacedPage;
//import pageObjects.PaymentDetailsPage;
//import pageObjects.SelectCategoryPage;
//import pageObjects.SelectProductPage;
//import pageObjects.UpdateCart_ProceedToCheckoutPage;
//import pageObjects.myAccountPage;
//import testBase.BaseClass;
//
//public class TC_010_OrderPlacedTest extends BaseClass {
//	
//	@Test
//	public void varifyCategory() throws InterruptedException {
//		
//		
//		//1.Go to where your sign in link is :
//				HomePage hp=new HomePage(driver);
//	   			hp.ClicklinkSign();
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
//	          //5. Go to select productPage to seletct Specific Fish page
//				 
//	            SelectProductPage selAnyfish=new SelectProductPage(driver);
//	            
//	            logger.info("*** Now we are selecting FI-SW-01 Fish from Fish category from SelectProductPage ****");
//	            
//	            Thread.sleep(1000);
//	            selAnyfish.ClicksepecificfishLink();
//	            
//	            logger.info("*** Now we Have selected FI-SW-01 Fish from Fish category from SelectProductPage ****");
//	          
//	           
//	          //6. Go to select AddTocartPage to add one Specific Fish tocart
//				 
//	            AddToCartPage addtocard=new AddToCartPage(driver);
//	            
//	            logger.info("*** Now we are adding FI-SW-01 Fish to my cart from AddTocart Page ****");
//	            
//	            Thread.sleep(1000);
//	            addtocard.ClicksepecificfishLink();
//	            
//	            logger.info("*** Now we have added FI-SW-01 Fish to my cart from AddTocart Page ****");
//	      
//	            
//	            
//	          //7. Go to Update and checkoutPage to updatecart and checkout the order
//				 
//	            UpdateCart_ProceedToCheckoutPage update_Proceed=new UpdateCart_ProceedToCheckoutPage(driver);
//	            
//	            logger.info("*** Now we are updating and checkoup page ****");
//	            
//	            Thread.sleep(1000);
//	            update_Proceed.ClickupdatecartLink();
//	            logger.info("*** Now cart Updated successfully  ****");
//
//	            update_Proceed.ClickproceedLink();
//	            
//	            logger.info("*** Now we have Proceeded for Update and checkout Page ****");
//	
//	            
//	          //8. Go to PaymentDatails Page to update payment details
//				 
//	            PaymentDetailsPage payment=new PaymentDetailsPage(driver);
//	            
//	            logger.info("*** Now we are filling payment details On payment page ****");
//	            
//	            Thread.sleep(1000);
//	            payment.setCartType("MasterCard");
//	            payment.setCartNo("8080 1234 7890");
//	            payment.setexpDate("12/2028");
//	            Thread.sleep(1000);
//	            payment.clickOnContinueLink();
//	            
//	            logger.info("*** Now we have filled payment details payment Page ****");
//	
//	            
//	          //9. Go to OrderConfirmation Page to confirm the order
//				 
//	            OrderConfirmationPage confi=new OrderConfirmationPage(driver);
//	            
//	            logger.info("*** Now we are on Order confirmaion page  ****");
//	            
//	             
//	            Thread.sleep(1000);
//	            confi.clickconfimLink();
//	            
//	            logger.info("*** Now we have confirmed order successfully ****");
//	            
//	            
//	            //10. Go to OrderPlaced Page to see the order details
//				 
//	            OrderPlacedPage orderPlaced=new OrderPlacedPage(driver);
//	            
//	            logger.info("*** Now we are on last page  ****");
//	            
//	             
//	            Thread.sleep(1000);
//	            
//	             String actualSMS=orderPlaced.getConfirmationSMS();
//	             String ordno=orderPlaced.getOrderNoandDate();
//
//	             System.out.println(actualSMS);
//	             System.out.println("Your Ordered Details is :"+ordno);
//	             Assert.assertEquals(actualSMS, "Thank you, your order has been submitted.");
//	             orderPlaced.getOrderNoandDate();
//		         logger.info("Your ordered Detail is :"+ordno);
//
//	            logger.info("*** Thank you !!! order successfully placed !!! ****");
//	
//	}
//
//}
