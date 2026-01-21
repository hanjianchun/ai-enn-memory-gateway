package com.enn.memory.web.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * Demo endpoint for LangGraph4j integration.
 * This endpoint demonstrates a very small graph (A -> B) returned as JSON.
 */
@RestController
@RequestMapping("/demo/langgraph")
public class LangGraphDemoController {

    private final LangGraphDemoService demoService = new LangGraphDemoService();

    @GetMapping
    public GraphDemoResponse demo() {
        return demoService.buildDemoGraph();
    }

    // Simple DTOs for demo payload
    public static class GraphDemoResponse {
        public List<GraphNode> nodes;
        public List<GraphEdge> edges;
        public GraphDemoResponse(List<GraphNode> nodes, List<GraphEdge> edges) {
            this.nodes = nodes;
            this.edges = edges;
        }
    }

    public static class GraphNode {
        public String id;
        public String label;
        public GraphNode(String id, String label){ this.id = id; this.label = label; }
    }

    public static class GraphEdge {
        public String from;
        public String to;
        public GraphEdge(String from, String to){ this.from = from; this.to = to; }
    }
}

class LangGraphDemoService {
    public LangGraphDemoController.GraphDemoResponse buildDemoGraph() {
        LangGraphDemoController.GraphNode n1 = new LangGraphDemoController.GraphNode("A","Node A");
        LangGraphDemoController.GraphNode n2 = new LangGraphDemoController.GraphNode("B","Node B");
        LangGraphDemoController.GraphEdge e = new LangGraphDemoController.GraphEdge("A","B");
        return new LangGraphDemoController.GraphDemoResponse(Arrays.asList(n1, n2), Arrays.asList(e));
    }
}
