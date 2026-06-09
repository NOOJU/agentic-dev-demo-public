package kr.elice.buddy;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BuddyBuddyE2ETest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    // ── 헬퍼 ──────────────────────────────────────────────────────────

    private String registerUser(String nickname) throws Exception {
        MvcResult r = mvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("nickname", nickname))))
                .andExpect(status().isCreated())
                .andReturn();
        return (String) om.readValue(r.getResponse().getContentAsString(), Map.class).get("id");
    }

    private String startConversation(String userAId, String userBId) throws Exception {
        MvcResult r = mvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("userAId", userAId, "userBId", userBId))))
                .andExpect(status().isCreated())
                .andReturn();
        return (String) om.readValue(r.getResponse().getContentAsString(), Map.class).get("id");
    }

    private String sendMessage(String convId, String senderId, String content) throws Exception {
        MvcResult r = mvc.perform(post("/api/conversations/" + convId + "/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("senderId", senderId, "content", content))))
                .andExpect(status().isCreated())
                .andReturn();
        return (String) om.readValue(r.getResponse().getContentAsString(), Map.class).get("id");
    }

    // ── E2E-1: 등록→대화시작→전송→수신 전체 흐름 ─────────────────────────

    @Test
    void e2e1_fullFlow() throws Exception {
        String hyunjuId = registerUser("현주");
        String minsuId  = registerUser("민수");

        String convId = startConversation(hyunjuId, minsuId);

        sendMessage(convId, hyunjuId, "오늘 저녁에 시간 돼?");
        sendMessage(convId, minsuId,  "응 좋아 ㅋㅋ 몇 시?");

        mvc.perform(get("/api/conversations/" + convId + "/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].content").value("오늘 저녁에 시간 돼?"))
                .andExpect(jsonPath("$[1].content").value("응 좋아 ㅋㅋ 몇 시?"));
    }

    // ── E2E-2: 닉네임 멱등 (AC-U3) ───────────────────────────────────

    @Test
    void e2e2_userIdempotent() throws Exception {
        String id1 = registerUser("현주");
        String id2 = registerUser("현주");
        org.assertj.core.api.Assertions.assertThat(id1).isEqualTo(id2);
    }

    // ── E2E-3: 대화방 멱등 (AC-V2) ───────────────────────────────────

    @Test
    void e2e3_conversationIdempotent() throws Exception {
        String hyunjuId = registerUser("현주");
        String minsuId  = registerUser("민수");
        String id1 = startConversation(hyunjuId, minsuId);
        String id2 = startConversation(hyunjuId, minsuId);
        org.assertj.core.api.Assertions.assertThat(id1).isEqualTo(id2);
    }

    // ── E2E-4: 폴링 since 파라미터 (AC-M3) ───────────────────────────

    @Test
    void e2e4_pollingSince() throws Exception {
        String hyunjuId = registerUser("현주");
        String minsuId  = registerUser("민수");
        String convId = startConversation(hyunjuId, minsuId);

        String firstId = sendMessage(convId, hyunjuId, "첫 번째");
        sendMessage(convId, minsuId, "두 번째");
        sendMessage(convId, hyunjuId, "세 번째");

        mvc.perform(get("/api/conversations/" + convId + "/messages?since=" + firstId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].content").value("두 번째"))
                .andExpect(jsonPath("$[1].content").value("세 번째"));
    }

    // ── E2E-5: 미존재 사용자 대화 거부 (AC-V3) ───────────────────────

    @Test
    void e2e5_unknownUserConversationRejected() throws Exception {
        String hyunjuId = registerUser("현주");
        mvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("userAId", hyunjuId, "userBId", "ghost-id"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    // ── E2E-6: 비참여자 메시지 거부 (AC-M4) ──────────────────────────

    @Test
    void e2e6_nonParticipantMessageRejected() throws Exception {
        String hyunjuId = registerUser("현주");
        String minsuId  = registerUser("민수");
        String outsiderId = registerUser("지훈");
        String convId = startConversation(hyunjuId, minsuId);

        mvc.perform(post("/api/conversations/" + convId + "/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("senderId", outsiderId, "content", "침입!"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_PARTICIPANT"));
    }
}
