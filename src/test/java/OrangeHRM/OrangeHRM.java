package OrangeHRM;

import java.time.Duration;
import java.util.List;

import org.apache.commons.lang3.RandomStringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class OrangeHRM {
	  WebDriver driver;
	    String url = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";
	    String generatedName;
	    String generatedEmpId;
	    @BeforeClass
	    public void setup() {
	     //   System.setProperty("webdriver.chrome.driver", "C:\\Webdriver\\chromedriver.exe");
	        driver = new ChromeDriver();
	        driver.manage().window().maximize();
	    }

	    @BeforeMethod(onlyForGroups = {"specialCase"})
	    public void openApp() {
	        // 🔥 IMPORTANT: reset session before every test
	        driver.manage().deleteAllCookies();
	        driver.get(url);
	    }

	    @Test(priority = 0, groups = "specialCase", dataProvider = "loginData")
	    public void loginTest(String username, String password, boolean isValid) {

	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

	        WebElement userField = wait.until(
	                ExpectedConditions.visibilityOfElementLocated(By.name("username")));

	        WebElement passField = driver.findElement(By.name("password"));
	        WebElement loginBtn = driver.findElement(By.xpath("//button[@type='submit']"));

	        userField.clear();
	        userField.sendKeys(username);

	        passField.clear();
	        passField.sendKeys(password);

	        loginBtn.click();

	        // 🔥 CASE 1: Empty fields
	        if (username.isEmpty() || password.isEmpty()) {

	            // "Required" validation messages
	            WebElement requiredMsg = wait.until(
	                    ExpectedConditions.visibilityOfElementLocated(
	                            By.xpath("//span[text()='Required']")));

	            Assert.assertTrue(requiredMsg.isDisplayed(),
	                    "Required message not displayed for empty fields");

	        }
	        // 🔥 CASE 2: Valid login
	        else if (isValid) {

	            wait.until(ExpectedConditions.urlContains("dashboard"));

	            Assert.assertTrue(driver.getCurrentUrl().contains("dashboard"),
	                    "Valid login failed!");
	        }
	        // 🔥 CASE 3: Invalid login
	        else {

	            WebElement errorMsg = wait.until(
	                    ExpectedConditions.visibilityOfElementLocated(
	                            By.xpath("//p[contains(@class,'alert-content-text')]")));

	            Assert.assertTrue(errorMsg.isDisplayed(),
	                    "Error message not shown for invalid login!");
	        }
	    }

	    @DataProvider(name = "loginData")
	    public Object[][] getData() {
	        return new Object[][] {
	                {"Admin", "admin123", true},      // valid
	                {"Admin", "wrong123", false},     // invalid password
	                {"Wrong", "admin123", false},     // invalid username
	                {"", "", false}                   // empty credentials
	        };
	    }
	    @Test(priority = 1)
	    public void addNewEmployee() throws InterruptedException {
	    	  WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		        WebElement userField = wait.until(
		                ExpectedConditions.visibilityOfElementLocated(By.name("username")));

		        WebElement passField = driver.findElement(By.name("password"));
		        WebElement loginBtn = driver.findElement(By.xpath("//button[@type='submit']"));
		        userField.sendKeys("Admin");
		        passField.sendKeys("admin123");

		        loginBtn.click();

	        WebElement pimButton = wait.until(
	                ExpectedConditions.visibilityOfElementLocated(By.xpath("//li[@class='oxd-main-menu-item-wrapper'][2]")));
	        pimButton.click();
	        WebElement addButton = wait.until(
	                ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[@class='oxd-button oxd-button--medium oxd-button--secondary']")));
	        addButton.click();
	        
	        WebElement firstName = wait.until(
	                ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@name='firstName']")));
	        generatedName = RandomStringUtils.randomAlphabetic(7);
	        firstName.sendKeys(generatedName);
	        String filePath = "C:\\Users\\codilar\\Pictures\\Screenshots\\vilas.png";
	        driver.findElement(By.xpath("//input[@type='file']")).sendKeys(filePath);
	        driver.findElement(By.xpath("//input[@name='middleName']")).sendKeys(generatedName);
	        driver.findElement(By.xpath("//input[@name='lastName']")).sendKeys(generatedName);
	        generatedEmpId = RandomStringUtils.randomNumeric(5);
	        WebElement inputField = driver.findElement(By.xpath("//div[@class='oxd-input-group oxd-input-field-bottom-space']//div//input[@class='oxd-input oxd-input--active']"));
	        inputField.sendKeys(Keys.CONTROL,"a", Keys.DELETE);
	        inputField.sendKeys(generatedEmpId);
	        String newempid = inputField.getText();
	        driver.findElement(By.xpath("//span[@class='oxd-switch-input oxd-switch-input--active --label-right']")).click();
	        Thread.sleep(2000);
	        driver.findElement(By.xpath("(//input[@class='oxd-input oxd-input--active'])[3]")).sendKeys(generatedName);
	        driver.findElement(By.xpath("(//input[@type='password'])[1]")).sendKeys(generatedName+1);
	        driver.findElement(By.xpath("(//input[@type='password'])[2]")).sendKeys(generatedName+1);
	        driver.findElement(By.xpath("//button[@class='oxd-button oxd-button--medium oxd-button--secondary orangehrm-left-space']")).click();
	        WebElement successToast = wait.until(
	                ExpectedConditions.visibilityOfElementLocated(
	                    By.xpath("//div[@id='oxd-toaster_1']")));
	        
	        String Success =  successToast.getText();
	       Assert.assertTrue(Success.contains("Successfully Saved"),"EMPLOYEE Is Created");
	    }
	    @Test(priority = 2, dependsOnMethods = "addNewEmployee")
	    public void searchEmployee() throws InterruptedException
	    {
	    	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	      WebElement employeeList = wait.until(
	                ExpectedConditions.visibilityOfElementLocated(By.xpath("//a[contains(text(),'Employee List')]")));
	        employeeList.click();
	        WebElement employeeID = wait.until(
	                ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@class='oxd-input-group oxd-input-field-bottom-space']//div//input[@class='oxd-input oxd-input--active']")));
	        employeeID.sendKeys(generatedEmpId);
	        driver.findElement(By.xpath("//button[@class='oxd-button oxd-button--medium oxd-button--secondary orangehrm-left-space']")).click();
	        Thread.sleep(2000);
		      WebElement employeename = wait.until(
		                ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@class='oxd-table-cell oxd-padding-cell'][3]")));
	       String Name = employeename.getText();
	       Assert.assertTrue(Name.contains(generatedName),
                 "Employee ID is Matching With Employee");
	    }
	    @Test(priority = 3)
	    public void applyLeave() throws InterruptedException
	    {
	    	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		      WebElement LeaveButton = wait.until(
		                ExpectedConditions.visibilityOfElementLocated(By.xpath("//li[@class='oxd-main-menu-item-wrapper'][3]")));
		      LeaveButton.click();
		      WebElement entitleButton = wait.until(
		                ExpectedConditions.visibilityOfElementLocated(By.xpath("//li[@class='oxd-topbar-body-nav-tab --parent'][1]")));
		      entitleButton.click();
		    
	    	driver.findElement(By.xpath("//li[@class='oxd-topbar-body-nav-tab --parent'][1]")).click();
	    	driver.findElement(By.xpath("//a[contains(text(),'Add Entitlements')]")).click();
	    	 WebElement searchBox = wait.until(
		                ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@placeholder='Type for hints...']")));
	    String user = 	driver.findElement(By.xpath("//p[@class='oxd-userdropdown-name']")).getText();
	    searchBox.sendKeys(user);
	    wait.until(ExpectedConditions.visibilityOfElementLocated(
  	        By.xpath("//div[contains(@class,'oxd-autocomplete-dropdown')]//span")));
	    Actions actions = new Actions(driver);
  	actions.sendKeys(Keys.ARROW_DOWN)
  	       .sendKeys(Keys.ENTER)
  	       .build()
  	       .perform();
  	WebElement dropdown = driver.findElement(By.xpath("//div[@class='oxd-select-text-input']"));
  	dropdown.click();
 	String desiredOption = "CAN - Personal";
  	int maxTries = 20;

  	for (int i = 0; i < maxTries; i++) {
  	    actions.sendKeys(Keys.ARROW_DOWN).perform();
  	    Thread.sleep(300);

  	    WebElement highlightedOption = driver.findElement(
  	        By.xpath("//div[@role='listbox']//div[contains(@class,'focused')]"));
  	    String highlightedText = highlightedOption.getText().trim();
  	    if (highlightedText.equalsIgnoreCase(desiredOption)) {
  	        actions.sendKeys(Keys.ENTER).perform();  // select it
  	        break;
  	    }
  	}
  	driver.findElement(By.xpath("(//input[@class='oxd-input oxd-input--active'])[2]")).sendKeys("20");
  	driver.findElement(By.xpath("//button[normalize-space()='Save']")).click();
  	WebElement confirmButton = wait.until(
              ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Confirm']")));
  	confirmButton.click();
  	WebElement applyeButton = wait.until(
              ExpectedConditions.visibilityOfElementLocated(By.xpath("//li[@class='oxd-topbar-body-nav-tab'][1]")));
  	applyeButton.click();
  	WebElement leaveType = wait.until(
              ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@class='oxd-select-text-input']")));
  	leaveType.click();
   	String desiredLeave = "CAN - Personal";
  	int maxTries1 = 20;

  	for (int i = 0; i < maxTries1; i++) {
  	    actions.sendKeys(Keys.ARROW_DOWN).perform();
  	    Thread.sleep(300);

  	    WebElement highlightedOption = driver.findElement(
  	        By.xpath("//div[@role='listbox']//div[contains(@class,'focused')]"));
  	    String highlightedText = highlightedOption.getText().trim();

  	    if (highlightedText.equalsIgnoreCase(desiredLeave)) {
  	        actions.sendKeys(Keys.ENTER).perform();  // select it
  	        break;
  	    }
  	}
  	 List<WebElement>   date =    driver.findElements(By.xpath("//input[@placeholder='yyyy-dd-mm']"));
  	 date.get(0).click();
  	 date.get(0).sendKeys("2026-11-06");
  	driver.findElement(By.xpath("//textarea[@class='oxd-textarea oxd-textarea--active oxd-textarea--resize-vertical']")).sendKeys("Going To Native");
  	driver.findElement(By.xpath("//button[normalize-space()='Apply']")).click();
  	WebElement successToast = wait.until(
              ExpectedConditions.visibilityOfElementLocated(
                  By.xpath("//div[@id='oxd-toaster_1']")));
      
      String Success =  successToast.getText();
     Assert.assertTrue(Success.contains("Successfully Saved"),"Leave Is Applied Successfully");
	    }
	    @Test(priority=4)
	    public void createBuzzPost() throws InterruptedException
	    {
	    	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		      WebElement buzzButton = wait.until(
		                ExpectedConditions.visibilityOfElementLocated(By.xpath("//li[@class='oxd-main-menu-item-wrapper'][12]")));
		      buzzButton.click();
		     WebElement contentSection = wait.until(
		                ExpectedConditions.visibilityOfElementLocated(By.xpath("//textarea[@placeholder=\"What's on your mind?\"]")));
		      contentSection.click();
		      String text = "Test Post";
		      contentSection.sendKeys(text);
		/*      WebElement shareSection = wait.until(
		                ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Share Photos']")));
		      shareSection.click();
		     String filePath = "C:\\Users\\codilar\\Pictures\\Screenshots\\vilas.png";
		       driver.findElement(By.xpath("//input[@type='file']")).sendKeys(filePath);
		       WebElement contentSection = wait.until(
		  		              ExpectedConditions.visibilityOfElementLocated(By.xpath("(//textarea[@placeholder=\"What's on your mind?\"])[2]")));
		  		      contentSection.click();
		  		      String text = "Test Post";
		  		      contentSection.sendKeys(text);
		  		      Thread.sleep(1000);
		  		    driver.findElement(By.xpath("//button[@class='oxd-button oxd-button--medium oxd-button--main']")).click();
		  		   List<WebElement> share = driver.findElements(By.xpath("//button[@class='oxd-button oxd-button--medium oxd-button--main']"));
		  		   share.get(1).click();
		          
		  		      driver.findElement(By.xpath("//div[@class='oxd-form-actions orangehrm-buzz-post-modal-actions']//button[1]")).click();*/
		      driver.findElement(By.xpath("//button[@class='oxd-button oxd-button--medium oxd-button--main']")).click();
		      Thread.sleep(2000);
		      driver.navigate().refresh();
		     WebElement buzzPostSection = wait.until(
		             ExpectedConditions.visibilityOfElementLocated(By.xpath("//p[normalize-space()='"+text+"']")));
		     String post =  buzzPostSection.getText();
		      Assert.assertTrue(post.contains(text),"Post Created Successfully And Displaying in Feed");
	    }
	   @AfterClass
	    public void tearDown() {
	        driver.close();
	    }

}
