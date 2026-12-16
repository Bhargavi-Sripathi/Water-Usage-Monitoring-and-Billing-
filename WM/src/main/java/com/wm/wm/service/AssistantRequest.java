
package com.wm.wm.service;

public record AssistantRequest(
        String operation,
        String scope,
        String timeType,
        Integer month,
        Integer year
) {
}

