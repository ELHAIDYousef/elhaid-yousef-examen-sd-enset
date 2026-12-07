package net.elhaidyousef.chatbotservice.controllers;

import lombok.AllArgsConstructor;
import net.elhaidyousef.chatbotservice.agent.EbankAIAgent;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 *
 * @author Yousef ELHAID
 */
@RestController
@AllArgsConstructor
public class AIAgentController {
    private final EbankAIAgent agent;

    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String askAgent(@RequestParam String query) {
        return agent.askAgent(query);
    }

    @GetMapping(value = "/chatStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> askAgentStream(@RequestParam String query) {
        return agent.askAgentStream(query);
    }
}
