package com.arpit.agentdev.dto.response;

public record ChatStreamEvent(

        String requestId,

        String type,

        String content,

        boolean done

) {
}