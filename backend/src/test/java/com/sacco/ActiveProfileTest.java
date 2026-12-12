package com.sacco;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

import com.sacco.support.IntegrationTestSupport;

// Guards against tests silently picking up the dev profile
// (and with it the developer's .env file).
class ActiveProfileTest extends IntegrationTestSupport {

    @Autowired
    private Environment environment;

    @Test
    void integrationTestsRunWithTheTestProfileOnly() {
        assertThat(environment.getActiveProfiles()).containsExactly("test");
    }
}