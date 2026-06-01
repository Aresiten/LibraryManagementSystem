package org.example.bookservice.event;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StreamBridgeBookEventPublisher implements BookEventPublisher {

    private final StreamBridge streamBridge;

    @Override
    public boolean publish(Object event) {
        return streamBridge.send("bookEvents-out-0", event);
    }
}
