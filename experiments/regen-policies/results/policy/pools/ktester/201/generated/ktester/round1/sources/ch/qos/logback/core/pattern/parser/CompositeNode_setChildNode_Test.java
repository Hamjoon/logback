package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CompositeNode_setChildNode_Test {

    /**
     * Supplies the test data for {@link #setChildNode_behaviour(String, List, Node)}.
     *
     * <p>Each {@link Arguments} entry corresponds to one JSON test case.</p>
     *
     * @return a stream of arguments: description, list of inputs, expected node
     */
    static Stream<Arguments> provideSetChildNodeScenarios() {
        // case 1 – single non‑null Node
        Node firstNode = new Node(0, "first");
        // case 2 – null clears the reference
        // case 3 – multiple calls, last wins
        Node secondNode = new Node(0, "second");
        // case 4 – distinct objects with identical content, last wins
        Node sameNode1 = new Node(0, "same");
        Node sameNode2 = new Node(0, "same");
        return Stream.of(Arguments.of("Verify that a non‑null Node can be stored", List.of(firstNode), firstNode), Arguments.of("Ensure that passing null clears the child reference", List.of((Node) null), null), Arguments.of("Check that the last call overwrites previous values", List.of(firstNode, secondNode), secondNode), Arguments.of("Validate that distinct but equal‑content Nodes are stored as the exact instance passed last", List.of(sameNode1, sameNode2), sameNode2));
    }

    @Test
    void setChildNode_assignsChildNodeCorrectly() {
        // given
        String keyword = "testKeyword";
        CompositeNode compositeNode = new CompositeNode(keyword);
        // type value is arbitrary for this test – use a concrete Node
        Node child = new Node(0, "child");
        // when
        compositeNode.setChildNode(child);
        // then
        assertSame(child, compositeNode.getChildNode(), "The child node set via setChildNode should be returned by getChildNode");
    }

    @Test
    void setChildNode_overwritesExistingChildNode() {
        // given
        CompositeNode compositeNode = new CompositeNode("anotherKeyword");
        Node firstChild = new Node(0, "first");
        Node secondChild = new Node(0, "second");
        compositeNode.setChildNode(firstChild);
        assertSame(firstChild, compositeNode.getChildNode(), "Initial child node should be correctly stored");
        // when
        compositeNode.setChildNode(secondChild);
        // then
        assertSame(secondChild, compositeNode.getChildNode(), "setChildNode should replace the previously stored child node");
    }

    /**
     * Executes a series of {@code setChildNode} calls and verifies that the
     * final state matches the expected {@link Node} instance.
     *
     * @param description short textual description of the scenario
     * @param inputs      ordered list of nodes to feed into {@code setChildNode}
     * @param expected    the node that should be returned by {@code getChildNode}
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSetChildNodeScenarios")
    void setChildNode_behaviour(String description, List<Node> inputs, Node expected) {
        // each test gets a fresh CompositeNode instance
        CompositeNode compositeNode = new CompositeNode("keyword");
        // apply the sequence of setter invocations
        for (Node n : inputs) {
            compositeNode.setChildNode(n);
        }
        // verify that the stored child node is exactly the expected instance
        assertSame(expected, compositeNode.getChildNode(), () -> "After scenario '" + description + "', expected child node to be " + expected);
    }
}
