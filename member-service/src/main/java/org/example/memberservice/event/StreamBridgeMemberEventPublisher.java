package org.example.memberservice.event;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StreamBridgeMemberEventPublisher implements MemberEventPublisher {

    private final StreamBridge streamBridge;

    @Override
    public boolean publish(Object event) {
        return streamBridge.send("memberEvents-out-0", event);
    }
}
