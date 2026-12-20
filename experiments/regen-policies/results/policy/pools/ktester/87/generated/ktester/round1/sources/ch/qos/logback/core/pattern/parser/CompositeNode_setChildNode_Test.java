package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CompositeNode_setChildNode_Test {

    private static final String KEYWORD = "testKeyword";

    private CompositeNode compositeNode;

    /* -------------------------------------------------------------
     *  Helper class used only in tests – a lightweight concrete Node.
     * ------------------------------------------------------------- */
    private static class DummyNode extends Node {

        private final String identifier;

        DummyNode(String identifier) {
            super(Node.COMPOSITE_KEYWORD, identifier);
            this.identifier = identifier;
        }

        @Override
        public String toString() {
            return "DummyNode{id='" + identifier + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh CompositeNode instance for each test.
        compositeNode = new CompositeNode(KEYWORD);
        // No special handling is required here; the placeholder replacement
        // for self‑reference tests is performed inside the adjusted test method.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        compositeNode = null;
    }

    private static Stream<Arguments> basicAssignmentsProvider() {
        Node first = new DummyNode("A");
        Node second = new DummyNode("B");
        // same reference used twice
        Node sameAsFirst = first;
        return Stream.of(// Assign a non‑null child node and verify the exact instance is stored.
        Arguments.of(new DummyNode("A"), new DummyNode("A"), "Assign a non‑null DummyNode(\"A\") and expect the same instance."), // Assign null and expect the internal reference to be cleared.
        Arguments.of(null, null, "Assign null and expect getChildNode() to return null."), // Set the same instance twice – the reference should stay unchanged.
        Arguments.of(sameAsFirst, sameAsFirst, "Set the same DummyNode instance twice; final reference unchanged."), // Replace an existing child with a different instance.
        Arguments.of(second, second, "Replace previous child with a new DummyNode(\"B\")."));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        // Mock node created once for reuse in the argument list.
        Node mockNode = mock(Node.class);
        return Stream.of(// Empty identifier
        Arguments.of(new Node[] { new DummyNode("") }, new DummyNode(""), "Assign DummyNode with empty identifier and expect the same instance."), // Null identifier
        Arguments.of(new Node[] { new DummyNode(null) }, new DummyNode(null), "Assign DummyNode with null identifier and expect the same instance."), // Mockito mock
        Arguments.of(new Node[] { mockNode }, mockNode, "Assign a Mockito mock Node and expect the same mock to be returned."), // Self‑reference (placeholder – will be replaced in the adjusted test)
        Arguments.of(new Node[] { null }, null, "Set the child node to the CompositeNode itself (self‑reference)."), // Non‑null then null
        Arguments.of(new Node[] { new DummyNode("X"), null }, null, "Assign DummyNode(\"X\") then null; final state should be null."), // Y -> Z -> null sequence
        Arguments.of(new Node[] { new DummyNode("Y"), new DummyNode("Z"), null }, null, "Assign DummyNode(\"Y\"), replace with \"Z\", then null; final state null."));
    }

    @Test
    void setChildNode_assignsGivenNode() {
        // given
        Node expectedChild = new Node(Node.COMPOSITE_KEYWORD, "childValue");
        // when
        compositeNode.setChildNode(expectedChild);
        // then
        assertSame(expectedChild, compositeNode.getChildNode(), "The child node should be the same instance that was set");
    }

    @Test
    void setChildNode_allowsNull() {
        // given
        Node nullChild = null;
        // when
        compositeNode.setChildNode(nullChild);
        // then
        assertNull(compositeNode.getChildNode(), "Setting a null child node should result in a null childNode field");
    }

    @Test
    void setChildNode_overwritesPreviousValue() {
        // given
        Node firstChild = new Node(Node.COMPOSITE_KEYWORD, "first");
        Node secondChild = new Node(Node.COMPOSITE_KEYWORD, "second");
        compositeNode.setChildNode(firstChild);
        assertSame(firstChild, compositeNode.getChildNode(), "Pre‑condition: first child should be set");
        // when
        compositeNode.setChildNode(secondChild);
        // then
        assertSame(secondChild, compositeNode.getChildNode(), "The child node should be replaced by the second instance");
    }

    /* -------------------------------------------------------------
     *  Group 1 – basic setChildNode behaviour
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicAssignmentsProvider")
    void setChildNode_basicAssignments(Node inputNode, Node expectedNode, String description) {
        // when
        compositeNode.setChildNode(inputNode);
        // then
        assertSame(expectedNode, compositeNode.getChildNode(), () -> "Failed: " + description);
    }

    /* -------------------------------------------------------------
     *  Group 2 – edge cases and sequential assignments
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCasesProvider")
    void setChildNode_edgeCases(Node[] inputs, Node expectedFinal, String description) {
        // Apply each input in order, mimicking the sequential calls described in the test case.
        for (Node n : inputs) {
            compositeNode.setChildNode(n);
        }
        // Verify the final state matches the expectation.
        assertSame(expectedFinal, compositeNode.getChildNode(), () -> "Failed edge case: " + description);
    }

    // Adjust the edge‑case test to handle the self‑reference placeholder.
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCasesProvider")
    void setChildNode_edgeCasesAdjusted(Node[] inputs, Node expectedFinal, String description) {
        // Detect and replace the placeholder for the self‑reference case.
        if (description.contains("self‑reference")) {
            // Both the input array and the expected final node should point to the CompositeNode itself.
            inputs = new Node[] { compositeNode };
            expectedFinal = compositeNode;
        }
        for (Node n : inputs) {
            compositeNode.setChildNode(n);
        }
        assertSame(expectedFinal, compositeNode.getChildNode(), () -> "Failed edge case: " + description);
    }
}
