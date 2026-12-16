package com.wm.wm.service;

public record WaterMasterToolRequest(
        String toolName,
        String argumentsJson
) {
}