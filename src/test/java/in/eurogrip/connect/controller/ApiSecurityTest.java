package in.eurogrip.connect.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import in.eurogrip.connect.config.SecurityConfig;
import in.eurogrip.connect.security.PhoneOtpAuthenticationProvider;
import in.eurogrip.connect.service.PhoneOtpService;
import in.eurogrip.connect.service.ShopProfileService;
import in.eurogrip.connect.service.ShopReferralService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {AuthApiController.class, ShopProfileApiController.class})
@Import(SecurityConfig.class)
class ApiSecurityTest {

    private static final String SIGN_IN = "{\"phoneNumber\":\"9876543210\",\"role\":\"MECHANIC\"}";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private PhoneOtpService phoneOtpService;

    @MockBean
    private PhoneOtpAuthenticationProvider authenticationProvider;

    @MockBean
    private ShopReferralService referralService;

    @MockBean
    private ShopProfileService shopProfileService;

    @Test
    void signedOutVisitorsCanGetACsrfTokenAndRequestACode() throws Exception {
        mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andExpect(jsonPath("$.token").exists());
        mvc.perform(post("/api/auth/request-otp").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(SIGN_IN))
                .andExpect(status().isNoContent());
    }

    @Test
    void postingWithoutACsrfTokenIsRefused() throws Exception {
        mvc.perform(post("/api/auth/request-otp").contentType(MediaType.APPLICATION_JSON).content(SIGN_IN))
                .andExpect(status().is4xxClientError());
        mvc.perform(put("/api/shop-profile").with(user("shop").roles("MECHANIC"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Shop\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void signedOutVisitorsGetUnauthorizedRatherThanARedirect() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/shop-profile")).andExpect(status().isUnauthorized());
    }

    @Test
    void mechanicsCannotReachAdminEndpointsAndAdminsCannotReachTheVault() throws Exception {
        mvc.perform(get("/api/admin/tyres").with(user("shop").roles("MECHANIC")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/vault/documents").with(user("boss").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void validationFailuresNameTheTranslationKeys() throws Exception {
        mvc.perform(put("/api/shop-profile").with(user("shop").roles("MECHANIC")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value("NotBlank.name"));
    }
}
