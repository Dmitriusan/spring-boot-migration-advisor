package com.irrationalways.springmigrate.inspections;

import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase;
import com.irrationalways.springmigrate.TestStubs;

public class DeprecatedRestTemplateInspectionTest extends LightJavaCodeInsightFixtureTestCase {

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        TestStubs.addRestTemplateStub(myFixture);
        myFixture.enableInspections(new DeprecatedRestTemplateInspection());
    }

    public void testExchangeDetected() {
        myFixture.configureByText("MyService.java", """
                import org.springframework.web.client.RestTemplate;

                public class MyService {
                    private RestTemplate restTemplate = new RestTemplate();

                    void call() {
                        restTemplate.<warning descr="RestTemplate.exchange() is deprecated in Spring Boot 4. Consider migrating to RestClient (synchronous) or WebClient (reactive).">exchange</warning>("http://example.com", null, null, String.class);
                    }
                }
                """);
        myFixture.checkHighlighting(false, true, false, true);
    }

    public void testGetForObjectDetected() {
        myFixture.configureByText("MyService.java", """
                import org.springframework.web.client.RestTemplate;

                public class MyService {
                    private RestTemplate restTemplate = new RestTemplate();

                    void call() {
                        restTemplate.<warning descr="RestTemplate.getForObject() is deprecated in Spring Boot 4. Consider migrating to RestClient (synchronous) or WebClient (reactive).">getForObject</warning>("http://example.com", String.class);
                    }
                }
                """);
        myFixture.checkHighlighting(false, true, false, true);
    }

    public void testNonRestTemplateMethodNoWarning() {
        myFixture.configureByText("MyService.java", """
                public class MyService {
                    void exchange() {}

                    void call() {
                        exchange();
                    }
                }
                """);
        myFixture.checkHighlighting(false, true, false, true);
    }
}
