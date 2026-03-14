package com.irrationalways.springmigrate.inspections;

import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase;
import com.irrationalways.springmigrate.TestStubs;

public class BatchBuilderFactoryInspectionTest extends LightJavaCodeInsightFixtureTestCase {

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        TestStubs.addBatchStubs(myFixture);
        myFixture.enableInspections(new BatchBuilderFactoryInspection());
    }

    public void testJobBuilderFactoryFieldDetected() {
        myFixture.configureByText("BatchConfig.java", """
                import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;

                public class BatchConfig {
                    private <error descr="JobBuilderFactory is removed in Spring Batch 5.2 / Boot 4. Use new JobBuilder(name, jobRepository) instead.">JobBuilderFactory</error> jobBuilderFactory;
                }
                """);
        myFixture.checkHighlighting(true, false, false, true);
    }

    public void testStepBuilderFactoryParameterDetected() {
        myFixture.configureByText("BatchConfig.java", """
                import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;

                public class BatchConfig {
                    void configureStep(<error descr="StepBuilderFactory is removed in Spring Batch 5.2 / Boot 4. Use new StepBuilder(name, jobRepository) instead.">StepBuilderFactory</error> stepBuilderFactory) {}
                }
                """);
        myFixture.checkHighlighting(true, false, false, true);
    }

    public void testNonFactoryTypeNoWarning() {
        myFixture.configureByText("BatchConfig.java", """
                public class BatchConfig {
                    private String name;
                }
                """);
        myFixture.checkHighlighting(true, false, false, true);
    }
}
