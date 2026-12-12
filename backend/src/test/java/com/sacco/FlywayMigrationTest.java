package com.sacco;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.sacco.support.IntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

// Checks that the database schema is built from our migration files.
// The database is a brand-new container, so if version 1 is recorded here,
// Flyway really did run it from scratch.
class FlywayMigrationTest extends IntegrationTestSupport {
    @Autowired private JdbcTemplate jdbcTemplate;

    @Test
    void baselineMigrationIsAppliedOnACleanDatabase() {
        // Flyway keeps a table listing every migration it has run.
        // We count the rows for version 1 that finished successfully.
        Integer applied =
                jdbcTemplate.queryForObject(
                        "select count(*) from flyway_schema_history where version = '1' and success = true",
                        Integer.class);

        assertThat(applied).isEqualTo(1);
    }
}
