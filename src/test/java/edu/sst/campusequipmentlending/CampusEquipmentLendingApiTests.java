package edu.sst.campusequipmentlending;

import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class CampusEquipmentLendingApiTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private EquipmentItemRepository equipmentItemRepository;

    @Autowired
    private LendingDeskProfileRepository profileRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        equipmentItemRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void fullLab02WorkflowProfilesAndListings() throws Exception {
        // 1. Create Media Lab Lending Desk (sample walkthrough)
        String createProfileJson = """
                {
                  "deskName": "Media Lab Lending Desk",
                  "contactEmail": "media-desk@example.test",
                  "equipmentSummary": "Camera and audio equipment",
                  "supportedCategories": ["media", "audio", "Media"]
                }
                """;

        MvcResult profileResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProfileJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.deskName", is("Media Lab Lending Desk")))
                .andExpect(jsonPath("$.contactEmail", is("media-desk@example.test")))
                .andExpect(jsonPath("$.supportedCategories", hasSize(3)))
                .andReturn();

        Long profileId = extractLongField(profileResult.getResponse().getContentAsString(), "\"id\":");

        // Duplicate email (case-insensitive) -> 409 Conflict
        String duplicateEmailJson = """
                {
                  "deskName": "Another Desk",
                  "contactEmail": "MEDIA-DESK@EXAMPLE.TEST",
                  "equipmentSummary": "Duplicate email check"
                }
                """;
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateEmailJson))
                .andExpect(status().isConflict());

        // Invalid input -> 400 Bad Request
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deskName\":\"\",\"contactEmail\":\"bad-email\",\"equipmentSummary\":\"x\"}"))
                .andExpect(status().isBadRequest());

        // 2. Create Camera CAM-014 under Media Lab Lending Desk
        String createItemJson = """
                {
                  "assetName": "Camera CAM-014",
                  "description": "Mirrorless camera kit with battery and bag",
                  "equipmentCategories": ["camera", "mirrorless"],
                  "ownerId": %d
                }
                """.formatted(profileId);

        MvcResult itemResult = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createItemJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.assetName", is("Camera CAM-014")))
                .andExpect(jsonPath("$.ownerId", is(profileId.intValue())))
                .andExpect(jsonPath("$.owner.deskName", is("Media Lab Lending Desk")))
                .andReturn();

        Long itemId = extractLongField(itemResult.getResponse().getContentAsString(), "\"id\":");

        // Unknown owner on create -> 404 Not Found
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assetName\":\"Mic\",\"description\":\"USB mic\",\"ownerId\":99999}"))
                .andExpect(status().isNotFound());

        // 3. List, get by ID, and missing ID (404)
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/profiles/{id}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deskName", is("Media Lab Lending Desk")));

        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/listings/{id}", itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetName", is("Camera CAM-014")));

        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound());

        // 4. Mixed-case tag searches (distinct) & non-matching tag searches (200 [])
        mockMvc.perform(get("/api/profiles/search").param("tag", "MeDiA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(profileId.intValue())));

        mockMvc.perform(get("/api/profiles/search").param("tag", "robotics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/search").param("tag", "CaMeRa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(itemId.intValue())));

        mockMvc.perform(get("/api/listings/search").param("tag", "drone"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // 5. Retrieve listings by owner (existing + unknown owner 404)
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].assetName", is("Camera CAM-014")));

        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound());

        // 6. PUT replace profile & item
        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": "Media Lab Desk",
                                  "contactEmail": "media-desk@example.test",
                                  "equipmentSummary": "Cameras, lenses, and audio kits",
                                  "supportedCategories": ["media", "optics"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(profileId.intValue())))
                .andExpect(jsonPath("$.deskName", is("Media Lab Desk")))
                .andExpect(jsonPath("$.supportedCategories", containsInAnyOrder("media", "optics")));

        mockMvc.perform(put("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetName": "Camera CAM-014 Pro",
                                  "description": "Mirrorless camera kit with 50mm lens",
                                  "equipmentCategories": ["camera", "4k"],
                                  "ownerId": %d
                                }
                                """.formatted(profileId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(itemId.intValue())))
                .andExpect(jsonPath("$.assetName", is("Camera CAM-014 Pro")));

        // 7. PATCH one field preserves all other fields (and explicit null is ignored)
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentSummary\":\"Updated summary only\",\"deskName\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deskName", is("Media Lab Desk")))
                .andExpect(jsonPath("$.contactEmail", is("media-desk@example.test")))
                .andExpect(jsonPath("$.equipmentSummary", is("Updated summary only")))
                .andExpect(jsonPath("$.supportedCategories", containsInAnyOrder("media", "optics")));

        mockMvc.perform(patch("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Patched description only\",\"assetName\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetName", is("Camera CAM-014 Pro")))
                .andExpect(jsonPath("$.description", is("Patched description only")))
                .andExpect(jsonPath("$.equipmentCategories", containsInAnyOrder("camera", "4k")))
                .andExpect(jsonPath("$.ownerId", is(profileId.intValue())));
    }

    private Long extractLongField(String json, String fieldPrefix) {
        int idx = json.indexOf(fieldPrefix);
        int start = idx + fieldPrefix.length();
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return Long.parseLong(json.substring(start, end));
    }
}
