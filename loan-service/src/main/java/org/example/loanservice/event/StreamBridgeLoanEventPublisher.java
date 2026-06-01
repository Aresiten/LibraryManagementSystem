package org.example.loanservice.event;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StreamBridgeLoanEventPublisher implements LoanEventPublisher {

    private final StreamBridge streamBridge;

    @Override
    public boolean publish(Object event) {
        return streamBridge.send("loanEvents-out-0", event);
    }
}
