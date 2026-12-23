package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.exception.GlobalExceptionHandler;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {
    @RestController
    static class TestController {
        @GetMapping("/test/unexpected")
        void unexpected() { throw new IllegalStateException("test exception"); }

        @GetMapping("/test/invalid")
        void invalid() { throw new InvalidRequestException("Invalid value"); }
    }

    @Test
    void unexpectedErrorsHaveTheRequiredResponse() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/test/unexpected")).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Internal server error"))
                .andExpect(jsonPath("$.path").value("/test/unexpected"))
                .andExpect(jsonPath("$.errors", anEmptyMap()))
                .andExpect(jsonPath("$.*", hasSize(4)));
        mvc.perform(get("/test/invalid")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value"))
                .andExpect(jsonPath("$.errors", anEmptyMap()));
    }
}
