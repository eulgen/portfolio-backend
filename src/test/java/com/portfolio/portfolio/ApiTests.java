package com.portfolio.portfolio;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Demande un PostgreSQL (variables DB_*) : les données créées sont supprimées par les tests. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiTests {

    @Autowired
    MockMvc mvc;

    private MvcResult login() throws Exception {
        return mvc.perform(json(post("/api/auth/login"),
                        "{\"email\":\"admin@example.com\",\"password\":\"test-password\"}"))
                .andExpect(status().isOk()).andReturn();
    }

    private String bearer() throws Exception {
        return "Bearer " + read(login(), "$.accessToken");
    }

    private static String read(MvcResult result, String path) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(), path);
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void portfolioIsPublicAndSeeded() throws Exception {
        mvc.perform(get("/api/portfolio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.socials[0].network").value("GitHub"))
                .andExpect(jsonPath("$.skillCategories.length()").value(4))
                .andExpect(jsonPath("$.experiences[0].start").value("2026-07"))
                .andExpect(jsonPath("$.projects.length()").value(7));
    }

    @Test
    void adminRoutesAreProtected() throws Exception {
        mvc.perform(json(post("/api/admin/experiences"), "{}")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/auth/login"), "{\"email\":\"admin@example.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", bearer()))
                .andExpect(jsonPath("$.email").value("admin@example.com"));
    }

    @Test
    void refreshTokenRotatesAndReuseRevokesTheFamily() throws Exception {
        Cookie first = login().getResponse().getCookie("refresh_token");
        Cookie second = mvc.perform(post("/api/auth/refresh").cookie(first))
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly("refresh_token", true))
                .andReturn().getResponse().getCookie("refresh_token");
        mvc.perform(post("/api/auth/refresh").cookie(first)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/refresh").cookie(second)).andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevokesRefreshToken() throws Exception {
        Cookie token = login().getResponse().getCookie("refresh_token");
        mvc.perform(post("/api/auth/logout").cookie(token)).andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/refresh").cookie(token)).andExpect(status().isUnauthorized());
    }

    @Test
    void experienceAndProjectCrud() throws Exception {
        String auth = bearer();
        String experience = """
                {"position":"Dev","company":"X","url":"","logo":"","color":"#000000",
                 "start":"2025-01","end":"","current":true}""";
        String id = read(mvc.perform(json(post("/api/admin/experiences"), experience).header("Authorization", auth))
                .andExpect(status().isCreated()).andReturn(), "$.id");
        mvc.perform(delete("/api/admin/experiences/" + id).header("Authorization", auth))
                .andExpect(status().isNoContent());

        String project = """
                {"title":"T","description":"D","image":"","category":"Mobile","tags":["a","b"],
                 "github":"","demo":"","platform":"Vercel","start":"2025-02","end":""}""";
        id = read(mvc.perform(json(post("/api/admin/projects"), project).header("Authorization", auth))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.platform").value(""))
                .andReturn(), "$.id");
        mvc.perform(json(put("/api/admin/projects/" + id), project.replace("\"end\":\"\"", "\"end\":\"2024-01\""))
                .header("Authorization", auth)).andExpect(status().isBadRequest());
        mvc.perform(json(put("/api/admin/projects/" + id), project.replace("[\"a\",\"b\"]", "[\"c\"]"))
                .header("Authorization", auth)).andExpect(jsonPath("$.tags[0]").value("c"));
        mvc.perform(delete("/api/admin/projects/" + id).header("Authorization", auth))
                .andExpect(status().isNoContent());
    }

    @Test
    void skillsAndProfile() throws Exception {
        String auth = bearer();
        String category = read(mvc.perform(json(post("/api/admin/skill-categories"),
                        "{\"title\":\"T\",\"description\":\"\",\"icon\":\"i\"}").header("Authorization", auth))
                .andExpect(status().isCreated()).andReturn(), "$.id");
        String skill = read(mvc.perform(json(post("/api/admin/skill-categories/" + category + "/skills"),
                        "{\"name\":\"N\",\"icon\":\"\",\"highlight\":true}").header("Authorization", auth))
                .andExpect(status().isCreated()).andReturn(), "$.id");
        mvc.perform(json(put("/api/admin/skills/" + skill), "{\"name\":\"M\",\"icon\":\"\",\"highlight\":false}")
                .header("Authorization", auth)).andExpect(jsonPath("$.name").value("M"));
        mvc.perform(json(put("/api/admin/skill-categories/order"), "{\"ids\":[\"" + category + "\"]}")
                .header("Authorization", auth)).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/admin/skill-categories/" + category).header("Authorization", auth))
                .andExpect(status().isNoContent());

        String profile = mvc.perform(get("/api/portfolio")).andReturn().getResponse().getContentAsString();
        Object body = JsonPath.read(profile, "$.profile");
        String payload = new tools.jackson.databind.ObjectMapper().writeValueAsString(body);
        mvc.perform(json(put("/api/admin/profile"), payload).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.socials.length()").value(2));
    }

    @Test
    void uploadedFilesArePubliclyReadable() throws Exception {
        String auth = bearer();
        String url = read(mvc.perform(multipart("/api/admin/files")
                        .file(new MockMultipartFile("file", "a.png", "image/png", new byte[] {1, 2, 3}))
                        .header("Authorization", auth))
                .andExpect(status().isCreated()).andReturn(), "$.url");
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().contentType("image/png"));
        mvc.perform(multipart("/api/admin/files")
                        .file(new MockMultipartFile("file", "a.svg", "image/svg+xml", new byte[] {1}))
                        .header("Authorization", auth))
                .andExpect(status().isBadRequest());
    }

    @Test
    void errorsShareTheSameFormat() throws Exception {
        String auth = bearer();
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType("application/problem+json"))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        mvc.perform(get("/api/portfolio").header("Authorization", "Bearer invalide"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        mvc.perform(json(post("/api/admin/experiences"), "{\"current\":false}").header("Authorization", auth))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[?(@.field == 'position')]").exists());
        mvc.perform(json(post("/api/admin/experiences"), "{\"start\":\"abc\"}").header("Authorization", auth))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("start"));
        mvc.perform(delete("/api/admin/projects/pas-un-uuid").header("Authorization", auth))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("BAD_REQUEST"));
        mvc.perform(delete("/api/admin/projects/00000000-0000-0000-0000-000000000000").header("Authorization", auth))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
        mvc.perform(get("/api/inconnu").header("Authorization", auth))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
        mvc.perform(get("/api/admin/projects").header("Authorization", auth))
                .andExpect(status().isMethodNotAllowed()).andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
        mvc.perform(post("/api/admin/projects").contentType(MediaType.TEXT_PLAIN).content("x").header("Authorization", auth))
                .andExpect(status().isUnsupportedMediaType()).andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));
    }

    @Test
    void openApiDocumentsStatusCodes() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/admin/projects'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/admin/projects'].post.responses['401']").exists())
                .andExpect(jsonPath("$.paths['/api/admin/projects/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/admin/projects/{id}'].delete.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/api/auth/logout'].post.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/auth/logout'].post.responses['200']").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/admin/files'].post.responses['201']").exists())
                .andExpect(jsonPath("$.components.schemas.ApiProblem").exists());
    }
}
