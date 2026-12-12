package com.sacco.support;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

//Base class for every integration test in this project.
// Tests that start the application the same way share one running
// application and one database container, which keeps the tests running fast.
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
public abstract class  IntegrationTestSupport {
}
