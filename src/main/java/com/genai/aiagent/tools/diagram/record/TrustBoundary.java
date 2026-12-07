package com.genai.aiagent.tools.diagram.record;

import java.util.List;

public record TrustBoundary(
        String name,
        List<String> includes // node IDs within the boundary
) {}
