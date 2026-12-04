package com.api.tests;

import static com.api.utils.SpecUtil.requestSpecWithAuth;
import static com.api.utils.SpecUtil.responseSpec_OK;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.startsWith;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.api.constant.Role;
import com.api.request.model.CreateJobPayload;
import com.api.request.model.Customer;
import com.api.request.model.CustomerAddress;
import com.api.request.model.CustomerProduct;
import com.api.request.model.Problems;
import com.api.utils.DateTimeUtil;
import com.api.utils.FakerDataGenerator;
import com.database.dao.CustomerAddressDao;
import com.database.dao.CustomerDao;
import com.database.dao.JobHeadDao;
import com.database.model.CustomerAddressDBModel;
import com.database.model.CustomerDBModel;
import com.database.model.JobHeadModel;
import com.github.javafaker.Faker;

public class CreateJobAPITestwithFakeData {
	private CreateJobPayload createJobPayload;
	private final static String COUNTRY = "India";

	@BeforeMethod(description = "Creating createjob api request payload")
	public void setup() {
		Faker faker = new Faker(new Locale("en-IND")); // Help me create India specific fake data

		String fname = faker.name().firstName();
		String lname = faker.name().lastName();
		String mobileNumber = faker.numerify("70########");
		String alternateMobileNumber = faker.numerify("70########");
		String customerEmailAddress = faker.internet().emailAddress();
		String altCustomerEmailAddress = faker.internet().emailAddress();

		Customer customer = new Customer(fname, lname, mobileNumber, alternateMobileNumber, customerEmailAddress,
				altCustomerEmailAddress);

		System.out.println(customer);

		String flatNumber = faker.numerify("###");
		String apartmentName = faker.address().streetName();
		String streetName = faker.address().streetName();
		String landMark = faker.address().streetName();
		String area = faker.address().streetName();
		String pinCode = faker.numerify("#####");

		String state = faker.address().state();

		CustomerAddress customerAddress = new CustomerAddress(flatNumber, apartmentName, streetName, landMark, area,
				pinCode, COUNTRY, state);

		System.out.println(customerAddress);

		// CustomerProduct Fake Object

		String dop = DateTimeUtil.getTimeWithDaysAgo(10);
		String imeiSerialNumber = faker.numerify("###############");
		String popUrl = faker.internet().url();

		CustomerProduct customerProduct = new CustomerProduct(dop, imeiSerialNumber, imeiSerialNumber, imeiSerialNumber,
				popUrl, 1, 1);
		System.out.println(customerProduct);

		System.out.println();
		String fakeRemark = faker.lorem().sentence(5);

		// I want to generate a random number between 1 to 27
		Random random = new Random();
		int problemId = random.nextInt(3) + 1;

		Problems problem = new Problems(problemId, fakeRemark);
		System.out.println(problem);

		List<Problems> problemList = new ArrayList<Problems>();
		problemList.add(problem);

		createJobPayload = FakerDataGenerator.generateFakeCreateJobData();

	}

	@Test(description = "Verifying if create job api is able to create Inwrranty job", groups = { "api", "regression",
			"smoke" })

	public void createJobAPITest() {

	int customerId=	given().spec(requestSpecWithAuth(Role.FD, createJobPayload)).when().post("/job/create").then()
				.spec(responseSpec_OK())
				.body(matchesJsonSchemaInClasspath("response-schema/CreateJobAPIResponseSchema.json"))
				.body("message", equalTo("Job created successfully. ")).body("data.mst_service_location_id", equalTo(1))
				.body("data.job_number", startsWith("JOB_"))
				.extract().body().jsonPath().getInt("data.tr_customer_id");
		
		
		Customer expectedCustomerData = createJobPayload.customer();
	CustomerDBModel actualCustomerDataInDB=	CustomerDao.getCustomerInfo(customerId);
	Assert.assertEquals(expectedCustomerData.first_name(),actualCustomerDataInDB.getFirst_name());
	Assert.assertEquals(expectedCustomerData.last_name(),actualCustomerDataInDB.getLast_name());
	Assert.assertEquals(expectedCustomerData.mobile_number(),actualCustomerDataInDB.getMobile_number());
	Assert.assertEquals(expectedCustomerData.mobile_number_alt(),actualCustomerDataInDB.getMobile_number_alt());
	Assert.assertEquals(expectedCustomerData.email_id(),actualCustomerDataInDB.getEmail_id());
	Assert.assertEquals(expectedCustomerData.email_id_alt(),actualCustomerDataInDB.getEmail_id_alt());
	
CustomerAddressDBModel customerAddressFromDB=CustomerAddressDao.getCustomerAddressData(actualCustomerDataInDB.getTr_customer_address_id());
	
	Assert.assertEquals(customerAddressFromDB.getFlat_number(), createJobPayload.customer_address().flat_number());
	
	Assert.assertEquals(customerAddressFromDB.getApartment_name(), createJobPayload.customer_address().apartment_name());
	Assert.assertEquals(customerAddressFromDB.getArea(), createJobPayload.customer_address().area());
	Assert.assertEquals(customerAddressFromDB.getLandmark(), createJobPayload.customer_address().landmark());
	Assert.assertEquals(customerAddressFromDB.getState(), createJobPayload.customer_address().state());
	Assert.assertEquals(customerAddressFromDB.getStreet_name(), createJobPayload.customer_address().street_name());
	Assert.assertEquals(customerAddressFromDB.getCountry(), createJobPayload.customer_address().country());
	Assert.assertEquals(customerAddressFromDB.getPincode(), createJobPayload.customer_address().pincode());
	
	JobHeadModel jobHeadDataFromDB= JobHeadDao.getDataFromJobHead(customerId);
	Assert.assertEquals(jobHeadDataFromDB.getMst_oem_id(),createJobPayload.mst_oem_id());
	Assert.assertEquals(jobHeadDataFromDB.getMst_service_location_id(),createJobPayload.mst_service_location_id());
	Assert.assertEquals(jobHeadDataFromDB.getMst_warrenty_status_id(),createJobPayload.mst_warrenty_status_id());
	Assert.assertEquals(jobHeadDataFromDB.getMst_platform_id(),createJobPayload.mst_platform_id());
	

	}

}