package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Node_setNext_2_Test {

    /**
     * Helper to read the package‑private {@code next} field via reflection.
     */
    private Node getNextField(Node node) throws Exception {
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        return (Node) nextField.get(node);
    }

    /**
     * Supplies the arguments for {@link #setNext_variousScenarios}.
     *
     * @return a stream of arguments: target node, argument to setNext, expected next node, description
     */
    private static Stream<Arguments> provideSetNextScenarios() {
        // 1) Self‑reference
        Node selfNode = new Node(null, "selfPayload");
        // expected next is the same instance
        Arguments selfRef = Arguments.of(// target
        selfNode, // argument (same instance)
        selfNode, // expected next
        selfNode, "Self‑reference: setNext(node) where node == target");
        // 2) Overwrite existing link
        Node first = new Node(null, "firstPayload");
        Node oldNext = new Node(null, "oldNextPayload");
        Node newNext = new Node(null, "newNextPayload");
        // Establish initial link
        first.setNext(oldNext);
        // Expected after overwrite is newNext
        Arguments overwrite = Arguments.of(// target
        first, // argument (new node)
        newNext, // expected next
        newNext, "Overwrite: setNext replaces previous link with a new node");
        return Stream.of(selfRef, overwrite);
    }

    @Test
    void setNext_assignsGivenNode() throws Exception {
        // given
        Node first = new Node(null, "firstPayload");
        Node second = new Node(null, "secondPayload");
        // when
        first.setNext(second);
        // then
        Node actualNext = getNextField(first);
        assertSame(second, actualNext, "The 'next' field should reference the node passed to setNext");
    }

    @Test
    void setNext_withNull_clearsNextField() throws Exception {
        // given
        Node first = new Node(null, "firstPayload");
        Node second = new Node(null, "secondPayload");
        // establish a non‑null link first
        first.setNext(second);
        // when
        first.setNext(null);
        // then
        Node actualNext = getNextField(first);
        assertNull(actualNext, "The 'next' field should be null after setNext(null) is called");
    }

    /**
     * Parameterized test covering:
     * <ul>
     *   <li>self‑reference (node.setNext(node))</li>
     *   <li>overwriting an existing link</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => {1}")
    @MethodSource("provideSetNextScenarios")
    void setNext_variousScenarios(Node target, Node argument, Node expectedNext, String description) throws Exception {
        // when
        target.setNext(argument);
        // then
        Node actualNext = getNextField(target);
        assertSame(expectedNext, actualNext, () -> "Scenario failed: " + description);
    }
}
