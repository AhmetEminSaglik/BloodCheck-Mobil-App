package com.ahmeteminsaglik.ws.security;

import com.ahmeteminsaglik.ws.business.concretes.firebase.notification.FcmNotificationManager;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Uygulamanin tamami (H2 + InitialDataLoader'in olusturdugu demo verisi) ile yetki testleri.
 * Demo veri: admin "AES", doctor1..5, patient1..20; patient1-4 doctor1'e, patient5-8 doctor2'ye bagli.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SecurityIntegrationTest {
    private static final String DEMO_PASSWORD = "pass";
    private static final String ADMIN_PASSWORD = "test-admin-password";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    // Sadece Firebase'e giden gonderim taklit edilir; mesaj olusturma gercek kodla calisir.
    @MockBean
    private FcmNotificationManager fcmNotificationManager;
    @Autowired
    private com.ahmeteminsaglik.ws.business.concretes.database.DatabaseResetState resetState;

    private String adminToken;
    private String doctor1Token;
    private String patient1Token;
    private long doctor1Id;
    private long doctor2Id;
    private long patient1Id;
    private long patient2Id;
    private long patient5Id;

    @BeforeAll
    void loginDemoUsers() throws Exception {
        JsonNode admin = login("AES", ADMIN_PASSWORD);
        adminToken = admin.at("/data/accessToken").asText();

        JsonNode doctor1 = login("doctor1", DEMO_PASSWORD);
        doctor1Token = doctor1.at("/data/accessToken").asText();
        doctor1Id = doctor1.at("/data/userDto/id").asLong();
        doctor2Id = login("doctor2", DEMO_PASSWORD).at("/data/userDto/id").asLong();

        JsonNode patient1 = login("patient1", DEMO_PASSWORD);
        patient1Token = patient1.at("/data/accessToken").asText();
        patient1Id = patient1.at("/data/userDto/id").asLong();
        patient2Id = login("patient2", DEMO_PASSWORD).at("/data/userDto/id").asLong();
        patient5Id = login("patient5", DEMO_PASSWORD).at("/data/userDto/id").asLong();
    }

    // ---------- 401: kimlik yok / gecersiz ----------

    @Test
    void protectedEndpointWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/patients/" + patient1Id)).andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointWithInvalidTokenReturns401() throws Exception {
        mockMvc.perform(get("/patients/" + patient1Id).header("Authorization", "Bearer not-a-valid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unknownEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/some/unknown/endpoint")).andExpect(status().isUnauthorized());
    }

    // ---------- Login: genel hata mesaji + rate limit ----------

    @Test
    void wrongPasswordReturnsGenericMessage() throws Exception {
        mockMvc.perform(loginRequest("patient3", "wrong-password"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid username or password."));
    }

    @Test
    void unknownUserGetsSameMessageAsWrongPassword() throws Exception {
        mockMvc.perform(loginRequest("no-such-user", "whatever"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid username or password."));
    }

    @Test
    void tooManyFailedLoginsAreBlockedWith429() throws Exception {
        // application-test.properties: app.login.max-attempts=3
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(loginRequest("patient19", "wrong-password")).andExpect(status().isBadRequest());
        }
        mockMvc.perform(loginRequest("patient19", "wrong-password")).andExpect(status().isTooManyRequests());
        // Engel suresince dogru sifre de reddedilir
        mockMvc.perform(loginRequest("patient19", DEMO_PASSWORD)).andExpect(status().isTooManyRequests());
        // Baska kullanici etkilenmez
        mockMvc.perform(loginRequest("patient18", DEMO_PASSWORD)).andExpect(status().isOk());
    }

    @Test
    void loginResponseDoesNotContainPasswordHash() throws Exception {
        mockMvc.perform(loginRequest("patient4", DEMO_PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userDto.password").doesNotExist())
                .andExpect(content().string(not(containsString("{bcrypt}"))));
    }

    // ---------- /db sadece admin ----------

    @Test
    void dbResetIsForbiddenForPatientAndDoctor() throws Exception {
        mockMvc.perform(withToken(get("/db"), patient1Token)).andExpect(status().isForbidden());
        mockMvc.perform(withToken(get("/db"), doctor1Token)).andExpect(status().isForbidden());
    }

    @Test
    void dbResetRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/db")).andExpect(status().isUnauthorized());
    }

    // ---------- Liste endpoint'leri sadece admin ----------

    @Test
    void listEndpointsAreAdminOnly() throws Exception {
        for (String url : new String[]{"/patients", "/users", "/timers", "/bloodresults", "/users/time/minutes/60"}) {
            mockMvc.perform(withToken(get(url), patient1Token)).andExpect(status().isForbidden());
            mockMvc.perform(withToken(get(url), doctor1Token)).andExpect(status().isForbidden());
        }
        mockMvc.perform(withToken(get("/patients"), adminToken)).andExpect(status().isOk());
    }

    // ---------- IDOR: hasta sadece kendi verisi ----------

    @Test
    void patientCanReadOwnDataButNotOthers() throws Exception {
        mockMvc.perform(withToken(get("/patients/" + patient1Id), patient1Token)).andExpect(status().isOk());
        mockMvc.perform(withToken(get("/patients/" + patient2Id), patient1Token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(withToken(get("/bloodresults/patient/" + patient1Id + "/daily"), patient1Token)).andExpect(status().isOk());
        for (String suffix : new String[]{"", "/daily", "/weekly", "/monthly", "/sixmonth", "/minutes/60"}) {
            mockMvc.perform(withToken(get("/bloodresults/patient/" + patient2Id + suffix), patient1Token))
                    .andExpect(status().isForbidden());
        }

        mockMvc.perform(withToken(get("/timers/patients/" + patient1Id), patient1Token)).andExpect(status().isOk());
        mockMvc.perform(withToken(get("/timers/patients/" + patient2Id), patient1Token)).andExpect(status().isForbidden());

        mockMvc.perform(withToken(get("/patients/" + patient1Id + "/doctors"), patient1Token)).andExpect(status().isOk());
        mockMvc.perform(withToken(get("/patients/" + patient2Id + "/doctors"), patient1Token)).andExpect(status().isForbidden());

        mockMvc.perform(withToken(get("/users/" + patient1Id), patient1Token)).andExpect(status().isOk());
        mockMvc.perform(withToken(get("/users/" + patient2Id), patient1Token)).andExpect(status().isForbidden());

        mockMvc.perform(withToken(get("/firebase/token/user/" + patient2Id), patient1Token)).andExpect(status().isForbidden());
    }

    @Test
    void patientCanSeeOnlyOwnDoctor() throws Exception {
        mockMvc.perform(withToken(get("/doctors/" + doctor1Id), patient1Token)).andExpect(status().isOk());
        mockMvc.perform(withToken(get("/doctors/" + doctor2Id), patient1Token)).andExpect(status().isForbidden());
    }

    @Test
    void patientCannotWriteForAnotherPatient() throws Exception {
        String otherPatientUpdate = "{\"id\":" + patient2Id + ",\"name\":\"Hacked\"}";
        mockMvc.perform(withToken(put("/patients"), patient1Token).contentType(MediaType.APPLICATION_JSON).content(otherPatientUpdate))
                .andExpect(status().isForbidden());

        String bloodResult = "{\"patientId\":" + patient2Id + ",\"bloodSugar\":90,\"bloodPressure\":90,\"calcium\":90,\"magnesium\":90}";
        mockMvc.perform(withToken(post("/bloodresults"), patient1Token).contentType(MediaType.APPLICATION_JSON).content(bloodResult))
                .andExpect(status().isForbidden());

        String timer = "{\"patientId\":" + patient2Id + ",\"hours\":1,\"minutes\":5}";
        mockMvc.perform(withToken(put("/timers"), patient1Token).contentType(MediaType.APPLICATION_JSON).content(timer))
                .andExpect(status().isForbidden());

        mockMvc.perform(withToken(delete("/users"), patient1Token).contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"patient2\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void patientCanAddOwnBloodResult() throws Exception {
        String bloodResult = "{\"patientId\":" + patient1Id + ",\"bloodSugar\":90,\"bloodPressure\":90,\"calcium\":90,\"magnesium\":90}";
        mockMvc.perform(withToken(post("/bloodresults"), patient1Token).contentType(MediaType.APPLICATION_JSON).content(bloodResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    // ---------- Doktor: sadece kendi hastalari ----------

    @Test
    void doctorCanReadOwnPatientsOnly() throws Exception {
        mockMvc.perform(withToken(get("/bloodresults/patient/" + patient1Id + "/daily"), doctor1Token)).andExpect(status().isOk());
        mockMvc.perform(withToken(get("/patients/" + patient1Id), doctor1Token)).andExpect(status().isOk());

        mockMvc.perform(withToken(get("/bloodresults/patient/" + patient5Id + "/daily"), doctor1Token)).andExpect(status().isForbidden());
        mockMvc.perform(withToken(get("/patients/" + patient5Id), doctor1Token)).andExpect(status().isForbidden());

        mockMvc.perform(withToken(get("/doctors/" + doctor1Id + "/patients"), doctor1Token)).andExpect(status().isOk());
        mockMvc.perform(withToken(get("/doctors/" + doctor2Id + "/patients"), doctor1Token)).andExpect(status().isForbidden());
    }

    // ---------- Admin: her seye erisir ----------

    @Test
    void adminCanAccessAnyPatient() throws Exception {
        mockMvc.perform(withToken(get("/patients/" + patient5Id), adminToken)).andExpect(status().isOk());
        mockMvc.perform(withToken(get("/bloodresults/patient/" + patient5Id + "/weekly"), adminToken)).andExpect(status().isOk());
        mockMvc.perform(withToken(get("/doctors/" + doctor2Id + "/patients"), adminToken)).andExpect(status().isOk());
    }

    // ---------- Herkese acik uclar: ozet ve hesap silme ----------

    @Test
    void publicSummaryIsOpenWithoutToken() throws Exception {
        mockMvc.perform(get("/public/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.doctorCount").value(5))
                .andExpect(jsonPath("$.data.retentionMonths").value(3));
    }

    @Test
    void publicAccountDeleteWithWrongPasswordIsRejected() throws Exception {
        mockMvc.perform(post("/public/account/delete").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"patient19\",\"password\":\"wrong\"}"))
                .andExpect(status().isBadRequest());
        login("patient19", DEMO_PASSWORD);
    }

    @Test
    void publicAccountDeleteRemovesAccount() throws Exception {
        mockMvc.perform(post("/public/account/delete").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"patient20\",\"password\":\"" + DEMO_PASSWORD + "\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(loginRequest("patient20", DEMO_PASSWORD)).andExpect(status().isBadRequest());
    }

    @Test
    void adminAccountCanNotBeDeleted() throws Exception {
        mockMvc.perform(post("/public/account/delete").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"AES\",\"password\":\"" + ADMIN_PASSWORD + "\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void doctorWithPatientsCanNotBeDeleted() throws Exception {
        mockMvc.perform(post("/public/account/delete").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"doctor1\",\"password\":\"" + DEMO_PASSWORD + "\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(withToken(delete("/users"), doctor1Token).contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"doctor1\"}"))
                .andExpect(status().isConflict());
        login("doctor1", DEMO_PASSWORD);
    }

    @Test
    void patientStatsAreLimitedByRole() throws Exception {
        mockMvc.perform(withToken(get("/patients/stats"), patient1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].patientId").value(patient1Id))
                .andExpect(jsonPath("$.data[0].nextMeasurementAt").exists());
        mockMvc.perform(withToken(get("/patients/stats"), doctor1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(4));
        mockMvc.perform(withToken(get("/patients/stats"), adminToken)).andExpect(status().isOk());
        mockMvc.perform(get("/patients/stats")).andExpect(status().isUnauthorized());
    }

    @Test
    void dbResetPostIsForbiddenForPatient() throws Exception {
        mockMvc.perform(withToken(post("/db"), patient1Token)).andExpect(status().isForbidden());
    }

    // ---------- yardimcilar ----------

    @Test
    void requestsAreRejectedImmediatelyWhileDatabaseResets() throws Exception {
        resetState.tryStart();
        try {
            mockMvc.perform(loginRequest("doctor1", DEMO_PASSWORD)).andExpect(status().isServiceUnavailable());
            mockMvc.perform(withToken(post("/db"), adminToken)).andExpect(status().isServiceUnavailable());
            mockMvc.perform(get("/public/db-reset-status"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.inProgress").value(true));
        } finally {
            resetState.finish();
        }
        mockMvc.perform(get("/public/db-reset-status")).andExpect(jsonPath("$.data.inProgress").value(false));
    }

    private JsonNode login(String username, String password) throws Exception {
        String body = mockMvc.perform(loginRequest(username, password))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body);
    }

    private MockHttpServletRequestBuilder loginRequest(String username, String password) throws Exception {
        String json = objectMapper.writeValueAsString(new java.util.LinkedHashMap<>(java.util.Map.of("username", username, "password", password)));
        return post("/login").contentType(MediaType.APPLICATION_JSON).content(json);
    }

    private MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token);
    }
}
