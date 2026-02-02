package documents.core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import documents.core.data.dto.response.ApprovalResponse;
import documents.core.data.entity.data.Document;
import documents.core.data.enums.ApprovalStatuses;
import documents.core.data.enums.DocumentStatuses;
import documents.core.data.repository.DocumentRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class DocumentControllerTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().port(8081))
            .build();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DocumentRepository documentRepository;


    @Container
    static final PostgreSQLContainer<?> postgreSQLContainer =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:latest"))
                    .withDatabaseName("integration_test")
                    .withUsername("postgresContainer")
                    .withPassword("postgresContainer");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) throws IOException {
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);
       }


    @Test
    void createShouldCreateDocumentAndReturnCorrectResponse() throws Exception {


        RequestBuilder request = MockMvcRequestBuilders.post("/document/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "name": "testName",
                          "author": "testAuthor"
                        }
                        """);

        mockMvc.perform(request)
                .andExpectAll(
                        status().isCreated(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        jsonPath("$.id").exists(),
                        jsonPath("$.status").value(DocumentStatuses.DRAFT.name()),
                        jsonPath("$.name").value("testName"),
                        jsonPath("$.author").value("testAuthor")
                );

    }

    @Test
    void findOneShouldFetchCorrectDocument() throws Exception{

        Document test1 = createTestDocument("author1", "name1", UUID.randomUUID(), DocumentStatuses.SUBMITTED);
        documentRepository.save(test1);

        RequestBuilder request = MockMvcRequestBuilders.get("/document/findOne")
                .contentType(MediaType.APPLICATION_JSON)
                .param("id", String.valueOf(test1.getId()));

        mockMvc.perform(request)
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        jsonPath("$.id").value(String.valueOf(test1.getId())),
                        jsonPath("$.status").value(test1.getStatus().name()),
                        jsonPath("$.name").value(test1.getName()),
                        jsonPath("$.author").value(test1.getAuthor())
                );
    }

    @Test
    void submitShouldChangeStatusIfDocumentsAreInDraftStatus() throws Exception {

        Document test1 = createTestDocument("author1", "name1", UUID.randomUUID(), DocumentStatuses.DRAFT);
        Document test2 = createTestDocument("author2", "name2", UUID.randomUUID(), DocumentStatuses.DRAFT);
        Document test3 = createTestDocument("author3", "name3", UUID.randomUUID(), DocumentStatuses.APPROVED);
        Document test4 = createTestDocument("author4", "name4", UUID.randomUUID(), DocumentStatuses.SUBMITTED);
        documentRepository.saveAll(List.of(test1, test2, test3, test4));

        String ids = objectMapper.writeValueAsString(List.of(test1.getId(), test2.getId(), test3.getId(), test4.getId()));

        RequestBuilder request = MockMvcRequestBuilders.put("/document/submit")
                .contentType(MediaType.APPLICATION_JSON)
                .param("initiator", "testInitiator")
                .content(ids);

        mockMvc.perform(request)
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON)
                );

        Assertions.assertEquals(DocumentStatuses.SUBMITTED.name(), documentRepository.findById(test1.getId()).get().getStatus().name());
        Assertions.assertEquals(DocumentStatuses.SUBMITTED.name(), documentRepository.findById(test2.getId()).get().getStatus().name());
        Assertions.assertEquals(DocumentStatuses.APPROVED.name(), documentRepository.findById(test3.getId()).get().getStatus().name());
        Assertions.assertEquals(DocumentStatuses.SUBMITTED.name(), documentRepository.findById(test4.getId()).get().getStatus().name());


    }

    @Test
    void approveShouldChangeStatusIfDocumentsAreInSubmittedStatus() throws Exception {

        Document test1 = createTestDocument("author1", "name1", UUID.randomUUID(), DocumentStatuses.DRAFT);
        Document test2 = createTestDocument("author2", "name2", UUID.randomUUID(), DocumentStatuses.DRAFT);
        Document test3 = createTestDocument("author3", "name3", UUID.randomUUID(), DocumentStatuses.APPROVED);
        Document test4 = createTestDocument("author4", "name4", UUID.randomUUID(), DocumentStatuses.SUBMITTED);
        documentRepository.saveAll(List.of(test1, test2, test3, test4));

        String ids = objectMapper.writeValueAsString(List.of(test1.getId(), test2.getId(), test3.getId(), test4.getId()));
        String response = objectMapper.writeValueAsString(new ApprovalResponse(UUID.randomUUID(), ApprovalStatuses.APPROVED));

        wireMock.stubFor(post(urlEqualTo("/approval/approve"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(response)));


        RequestBuilder request = MockMvcRequestBuilders.put("/document/approve")
                .contentType(MediaType.APPLICATION_JSON)
                .param("initiator", "testInitiator")
                .content(ids);

        mockMvc.perform(request)
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON)
                );

        Assertions.assertEquals(DocumentStatuses.DRAFT.name(), documentRepository.findById(test1.getId()).get().getStatus().name());
        Assertions.assertEquals(DocumentStatuses.DRAFT.name(), documentRepository.findById(test2.getId()).get().getStatus().name());
        Assertions.assertEquals(DocumentStatuses.APPROVED.name(), documentRepository.findById(test3.getId()).get().getStatus().name());
        Assertions.assertEquals(DocumentStatuses.APPROVED.name(), documentRepository.findById(test4.getId()).get().getStatus().name());


    }

    @Test
    void approveShouldNotChangeStatusIfRegistryRespondsWithRejection() throws Exception {

        Document test1 = createTestDocument("author1", "name1", UUID.randomUUID(), DocumentStatuses.SUBMITTED);
        Document test2 = createTestDocument("author2", "name2", UUID.randomUUID(), DocumentStatuses.SUBMITTED);
        Document test3 = createTestDocument("author3", "name3", UUID.randomUUID(), DocumentStatuses.SUBMITTED);

        documentRepository.saveAll(List.of(test1, test2, test3));

        String ids = objectMapper.writeValueAsString(List.of(test1.getId(), test2.getId(), test3.getId() ));
        String response = objectMapper.writeValueAsString(new ApprovalResponse(UUID.randomUUID(), ApprovalStatuses.REJECTED));

        wireMock.stubFor(post(urlEqualTo("/approval/approve"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(response)));




        RequestBuilder request = MockMvcRequestBuilders.put("/document/approve")
                .contentType(MediaType.APPLICATION_JSON)
                .param("initiator", "testInitiator")
                .content(ids);

        mockMvc.perform(request)
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON)
                );

        Assertions.assertEquals(DocumentStatuses.SUBMITTED.name(), documentRepository.findById(test1.getId()).get().getStatus().name());
        Assertions.assertEquals(DocumentStatuses.SUBMITTED.name(), documentRepository.findById(test2.getId()).get().getStatus().name());
        Assertions.assertEquals(DocumentStatuses.SUBMITTED.name(), documentRepository.findById(test3.getId()).get().getStatus().name());



    }


    private Document createTestDocument(String author, String name, UUID externalId, DocumentStatuses status) {
        return new Document(externalId, author, name, status, Collections.emptyList());
    }


}