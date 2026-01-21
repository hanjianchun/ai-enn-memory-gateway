# LangGraph4J Demo Spec (003-langgraph4j-demo)

Overview
- Lightweight demo to illustrate LangGraph4J Core integration and an HTTP endpoint returning a graph structure.

Context
- Project: ai-enn-memory-gateway
- Module: ai-enn-memory-gateway-web
- LangGraph4J Core version: 1.7.8

Functional Requirements
- FR1: The web module must depend on LangGraph4J Core 1.7.8.
- FR2: Expose a REST endpoint GET /demo/langgraph.
- FR3: Endpoint returns a JSON payload with at least two nodes and one edge representing a simple graph (A -> B).

Non-Functional Requirements
- NF1: Build succeeds with no compilation errors.
- NF2: Endpoint responds within acceptable latency (e.g., sub-1000ms in typical env).
- NF3: JSON structure is stable and documented in the response schema.

Design
- A minimal Graph DTO: GraphDemoResponse containing List<GraphNode> nodes and List<GraphEdge> edges.
- Simple demo service builds two nodes (A, B) and one edge (A -> B).

Testing & Validation
- Manual: Start app and curl /demo/langgraph; verify JSON structure matches GraphDemoResponse schema.
- Optional: Add a small integration test to assert non-null fields for the demo payload.

Risks & Mitigations
- Risk: Dependency conflicts with existing Spring version.
- Mitigation: Keep LangGraph4J Core isolated to demo only for now; adjust if conflicts arise.

Appendix
- Reference: LangGraph4J Core 1.7.8 docs for Graph primitives (to be extended in future iterations).
