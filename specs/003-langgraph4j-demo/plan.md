LangGraph4J Integration Plan
Date: 2026-01-21

Objective
- Integrate LangGraph4J Core (latest 1.7.8) into the project and deliver a simple demonstration endpoint in the web module that returns a minimal graph representation.

Scope
- Target module: ai-enn-memory-gateway-web
- Dependency: LangGraph4J Core (1.7.8)
- Demo endpoint: GET /demo/langgraph returning a JSON graph with nodes and edges.

Approach
- Add Maven dependency for LangGraph4J Core to web module.
- Implement a lightweight LangGraph4J demo service and REST controller exposing /demo/langgraph.
- Keep demo implementation self-contained and independent from production graph logic for clarity.
- Generate spec artifacts via speckit.specify flow in subsequent steps.

Milestones
- M1: Dependency added and basic endpoint scaffold created.
- M2: Demo service implemented to return a simple graph (A->B).
- M3: Build, run, and validate endpoint response; documentation drafted in specs dir.

Acceptance Criteria
- Project compiles with LangGraph4J Core 1.7.8 without conflicts.
- /demo/langgraph returns a valid JSON with at least two nodes and one edge.
- No regressions in existing web module functionality.

Risks & Assumptions
- Assuming LangGraph4J 1.7.8 compatible with project Java/Spring version.
- If additional submodules are needed later, versions will be aligned.

Notes
- This plan serves as input to the /speckit.specify workflow and is a precursor to plan.md generation.
