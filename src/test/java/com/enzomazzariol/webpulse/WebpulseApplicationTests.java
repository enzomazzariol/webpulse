package com.enzomazzariol.webpulse;

import com.enzomazzariol.webpulse.services.WebsiteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertSame;

@SpringBootTest
@Testcontainers
class WebpulseApplicationTests {

	@Container
	@ServiceConnection

	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");


	@Autowired
	private WebsiteService websiteService;

	@Autowired
	private WebsiteService websiteService2;

	@Test
	void contextLoads() {
	}

	@Test
	void websiteServiceObjects_sonLosMismos(){
		assertSame(websiteService, websiteService2);
	}

}
