package com.sacco.shared.error;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// Checks that every kind of failed request produces the error JSON we promised.
// Only the web layer starts here: no database, no Docker, so it runs in a few seconds.
// Scanning skips classes nested inside a test, so the fake endpoints are added explicitly.
@WebMvcTest(controllers = GlobalExceptionHandlerTest.TestEndpoints.class)
@Import(GlobalExceptionHandlerTest.TestEndpoints.class)
class GlobalExceptionHandlerTest {

    @Autowired private MockMvc mockMvc;

    // Fake endpoints that exist only for this test and never ship with the app.
    @RestController
    static class TestEndpoints {

        // Simulates a bug by throwing an exception that contains an internal detail.
        @GetMapping("/test/boom")
        String boom() {
            throw new IllegalStateException("secret internal detail");
        }

        // @Valid makes Spring check the request body against its rules before this runs.
        @PostMapping("/test/validate")
        String validate(@Valid @RequestBody NameRequest request) {
            return "ok";
        }
    }

    // A tiny request with one rule: the name cannot be empty.
    record NameRequest(@NotBlank String name) {}

    @Test
    void unexpectedExceptionBecomesAGenericProblemDetail() throws Exception {
        MvcResult result =
                mockMvc.perform(get("/test/boom"))
                        .andExpect(status().isInternalServerError())
                        .andExpect(
                                content()
                                        .contentTypeCompatibleWith(
                                                MediaType.APPLICATION_PROBLEM_JSON))
                        .andExpect(jsonPath("$.status").value(500))
                        .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                        .andExpect(
                                jsonPath("$.detail")
                                        .value(
                                                "An unexpected error occurred. Please try again later."))
                        .andReturn();

        // The whole point of the catch-all: the client must never see the real cause.
        assertThat(result.getResponse().getContentAsString())
                .doesNotContain("secret internal detail");
    }

    @Test
    void invalidRequestBodyListsTheFieldsThatFailed() throws Exception {
        mockMvc.perform(
                        post("/test/validate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("name"))
                // We only check that a message exists, because its wording depends on the language
                // setting.
                .andExpect(jsonPath("$.fieldErrors[0].message").isNotEmpty());
    }

    // Our catch-all must not swallow Spring's own errors. A missing page is the client's
    // mistake (404), and turning it into a server error (500) would hide real problems.
    @Test
    void unknownUrlIsStillANotFoundAndNotAServerError() throws Exception {
        mockMvc.perform(get("/test/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
