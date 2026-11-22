package com.enzomazzariol.webpulse;

import com.enzomazzariol.webpulse.services.WebsiteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertSame;

@SpringBootTest
class WebpulseApplicationTests {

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
