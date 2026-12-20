package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Node_setNext_2_Test {

    /**
     * A mock of the inner {@code Node.Type} enum/class used for construction.
     */
    private static Node.Type mockType;

    /**
     * A node that will be the subject of the {@code setNext} call.
     */
    private Node subject;

    /**
     * A second node used as the argument to {@code setNext}.
     */
    private Node nextNode;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock for the Type dependency – the concrete value is irrelevant
        // for the behaviour of {@code setNext}.
        mockType = mock(Node.Type.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh instances before each test to avoid cross‑test interference.
        subject = new Node(mockType, "payload");
        nextNode = new Node(mockType, "nextPayload");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references – helpful when the test suite grows.
        subject = null;
        nextNode = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear the static mock.
        mockType = null;
    }

    /**
     * Provides a distinct node for the “single assignment” case.
     */
    private static Stream<Arguments> singleAssignmentProvider() {
        return Stream.of(Arguments.of(new Node(mockType, "first")), Arguments.of(null));
    }

    @Test
    @DisplayName("setNext should accept a non‑null Node without throwing")
    void setNext_WithNonNullNode_DoesNotThrow() {
        // given – subject and nextNode are already created in @BeforeEach
        // when
        assertDoesNotThrow(() -> subject.setNext(nextNode));
        // then – no exception means the contract is honoured.
        // (We deliberately do not inspect the private 'next' field.)
    }

    @Test
    @DisplayName("setNext should accept a null argument without throwing")
    void setNext_WithNullNode_DoesNotThrow() {
        // given – subject is already created
        // when
        assertDoesNotThrow(() -> subject.setNext(null));
        // then – method tolerates null; no exception is expected.
    }

    @ParameterizedTest(name = "setNext with argument {0}")
    @MethodSource("singleAssignmentProvider")
    @DisplayName("setNext stores the supplied reference (including null)")
    void setNext_StoresReference(Node argument) {
        subject.setNext(argument);
        assertSame(argument, subject.next, "The internal 'next' field should reference the argument passed to setNext");
    }

    @Test
    @DisplayName("setNext overwrites a previous reference")
    void setNext_OverwritesPreviousReference() {
        Node first = new Node(mockType, "first");
        Node second = new Node(mockType, "second");
        subject.setNext(first);
        assertSame(first, subject.next, "First assignment should be stored");
        subject.setNext(second);
        assertSame(second, subject.next, "Second assignment should overwrite the first");
    }

    @Test
    @DisplayName("setNext can store a self‑reference")
    void setNext_SelfReference() {
        subject.setNext(subject);
        assertSame(subject, subject.next, "Node should be able to reference itself");
    }

    @Test
    @DisplayName("setNext does not disturb an existing chain")
    void setNext_WithExistingChain() {
        Node firstNode = new Node(mockType, "first");
        Node secondNode = new Node(mockType, "second");
        Node thirdNode = new Node(mockType, "third");
        // Build the chain second -> third
        secondNode.setNext(thirdNode);
        // Link first -> second
        firstNode.setNext(secondNode);
        assertSame(secondNode, firstNode.next, "firstNode.next should be secondNode");
        assertSame(thirdNode, secondNode.next, "secondNode.next should remain thirdNode");
    }

    @Test
    @DisplayName("setNext can create a two‑node cycle")
    void setNext_CreatesTwoNodeCycle() {
        Node nodeA = new Node(mockType, "A");
        Node nodeB = new Node(mockType, "B");
        nodeA.setNext(nodeB);
        nodeB.setNext(nodeA);
        assertSame(nodeB, nodeA.next, "nodeA.next should be nodeB");
        assertSame(nodeA, nodeB.next, "nodeB.next should be nodeA, forming a cycle");
    }

    @Test
    @DisplayName("setNext idempotent self‑reference")
    void setNext_IdempotentSelfReference() {
        subject.setNext(subject);
        assertSame(subject, subject.next, "First self‑reference should be stored");
        // Second call – should remain the same and not throw
        assertDoesNotThrow(() -> subject.setNext(subject));
        assertSame(subject, subject.next, "Second self‑reference should leave the field unchanged");
    }

    @Test
    @DisplayName("different nodes can share the same target node")
    void setNext_SharedTargetNode() {
        Node nodeA = new Node(mockType, "A");
        Node nodeB = new Node(mockType, "B");
        Node nodeC = new Node(mockType, "C");
        nodeA.setNext(nodeB);
        nodeC.setNext(nodeB);
        assertSame(nodeB, nodeA.next, "nodeA.next should be nodeB");
        assertSame(nodeB, nodeC.next, "nodeC.next should also be nodeB");
        assertSame(nodeA.next, nodeC.next, "Both next references should point to the same instance");
    }

    @Test
    @DisplayName("setNext does not alter other fields")
    void setNext_DoesNotAlterOtherFields() throws Exception {
        // Construct a node with explicit values for type, payload and defaultPart.
        Node node = new Node(mockType, "payload");
        // defaultPart is package‑private; set it via reflection.
        Field defaultPartField = Node.class.getDeclaredField("defaultPart");
        defaultPartField.setAccessible(true);
        defaultPartField.set(node, "default");
        // Verify initial state.
        assertEquals(mockType, node.type, "type should be the mocked value");
        assertEquals("payload", node.payload, "payload should be as supplied");
        assertEquals("default", node.defaultPart, "defaultPart should be set via reflection");
        // Perform the operation.
        node.setNext(nextNode);
        // Verify that only 'next' changed.
        assertSame(nextNode, node.next, "next should reference the node passed to setNext");
        assertEquals(mockType, node.type, "type must remain unchanged");
        assertEquals("payload", node.payload, "payload must remain unchanged");
        assertEquals("default", node.defaultPart, "defaultPart must remain unchanged");
    }
}