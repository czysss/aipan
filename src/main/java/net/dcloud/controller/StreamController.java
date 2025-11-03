package net.dcloud.controller;

import lombok.RequiredArgsConstructor;
import net.dcloud.service.StreamService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;


@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class StreamController {

    private final StreamService streamService;


    @RequestMapping(value = "/stream",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestHeader("token") String token, @RequestBody String message){
        return streamService.handleChatStream(token,message);
    }


}