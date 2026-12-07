package com.genai.aiagent.tools.diagram.record;

import java.util.List;

public record DiagramExtractResult(
        List<Node> nodes,
        List<Edge> edges,
        List<DataStore> dataStores,
        List<TrustBoundary> trustBoundaries
) {}