package controller;

import com.epam.training.gym.controller.AuthenticationController;
import com.epam.training.gym.exception.GlobalExceptionHandler;
import com.epam.training.gym.interceptor.AuthenticationInterceptor;
import com.epam.training.gym.interceptor.LoggingInterceptor;
import com.epam.training.gym.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

class AuthenticationControllerTest {
    private static final String URL = "/api/v1/auth/login";
    private AuthenticationService authentication;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        authentication = mock(AuthenticationService.class);
        mvc = MockMvcBuilders.standaloneSetup(new AuthenticationController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .addInterceptors(new LoggingInterceptor(), new AuthenticationInterceptor(authentication))
                .build();
    }

    private String basicAuth(String password) {
        String credentials = "Lucas.Smith:" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {
        when(authentication.login("Lucas.Smith", "Password123")).thenReturn(true);
        var response = mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, basicAuth("Password123"))).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        assertTrue(response.getContentAsString().isEmpty());
        verify(authentication).login("Lucas.Smith", "Password123");
    }

    @Test
    void shouldRejectWrongPassword() throws Exception {
        when(authentication.login("Lucas.Smith", "WrongPassword")).thenReturn(false);
        var response = mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, basicAuth("WrongPassword"))).andReturn().getResponse();
        assertEquals(401, response.getStatus());
        assertNotNull(response.getHeader(HttpHeaders.WWW_AUTHENTICATE));
        verify(authentication).login("Lucas.Smith", "WrongPassword");
    }

    @Test
    void shouldRejectMissingCredentials() throws Exception {
        var response = mvc.perform(get(URL)).andReturn().getResponse();
        assertEquals(401, response.getStatus());
        assertNotNull(response.getHeader("X-Transaction-Id"));
        assertNull(MDC.get("transactionId"));
        verifyNoInteractions(authentication);
    }

    @Test
    void shouldRejectInvalidBase64() throws Exception {
        var response = mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, "Basic %%%")).andReturn().getResponse();
        assertEquals(401, response.getStatus());
        verifyNoInteractions(authentication);
    }

    @Test
    void shouldRejectMalformedCredentials() throws Exception {
        String encoded = Base64.getEncoder().encodeToString("Lucas.Smith".getBytes(StandardCharsets.UTF_8));
        var response = mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, "Basic " + encoded)).andReturn().getResponse();
        assertEquals(401, response.getStatus());
        verifyNoInteractions(authentication);
    }
}
