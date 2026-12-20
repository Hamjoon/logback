package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class Node_setNext_2_Test {

    private Node nodeUnderTest;

    private Node firstNext;

    private Node secondNext;

    /* --------------------------------------------------------------
     *  Helper class for parameterised test arguments
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final Node node;

        final String description;

        ArgumentsHolder(Node node, String description) {
            this.node = node;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The {@code Type} enum is not required for the behaviour under test,
        // therefore we pass {@code null}. The payload can be any object.
        nodeUnderTest = new Node(null, "root");
        firstNext = new Node(null, "first");
        secondNext = new Node(null, "second");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        nodeUnderTest = null;
        firstNext = null;
        secondNext = null;
    }

//     private static Stream<ArgumentsHolder> basicScenariosProvider() {
//         return Stream.of(Arguments.of(new ArgumentsHolder(new Node(null, "newNode"), "newNode"), "newNode"), Arguments.of(new ArgumentsHolder(null, "null"), "null"), Arguments.of(new ArgumentsHolder(null, "self"), "self"));
//     }

    @Test
    void setNext_assignsProvidedNode() {
        // given
        // nodeUnderTest and firstNext are already created in @BeforeEach
        // when
        nodeUnderTest.setNext(firstNext);
        // then
        assertSame(firstNext, nodeUnderTest.next, "setNext should store the supplied node in the 'next' field");
    }

    @Test
    void setNext_overwritesExistingNextNode() {
        // given
        nodeUnderTest.setNext(firstNext);
        assertSame(firstNext, nodeUnderTest.next, "pre‑condition: first next must be set");
        // when
        nodeUnderTest.setNext(secondNext);
        // then
        assertSame(secondNext, nodeUnderTest.next, "setNext should replace the previously stored node");
    }

    @ParameterizedTest(name = "{index} => setNext with {1}")
    @MethodSource("basicScenariosProvider")
    void setNext_basicScenarios(ArgumentsHolder holder, String description) {
        // given
        Node inputNode = holder.node;
        if ("self".equals(holder.description)) {
            // self‑reference case
            inputNode = nodeUnderTest;
        }
        // when
        nodeUnderTest.setNext(inputNode);
        // then
        assertSame(inputNode, nodeUnderTest.next, () -> "setNext should store the supplied node (" + holder.description + ") in the 'next' field");
    }

    @Test
    void setNext_withChainNode_preservesSuppliedChain() {
        // given: chainNode -> leafNode
        Node leafNode = new Node(null, "leaf");
        Node chainNode = new Node(null, "chain");
        // leaf is part of the supplied chain
        chainNode.setNext(leafNode);
        // when
        nodeUnderTest.setNext(chainNode);
        // then
        assertSame(chainNode, nodeUnderTest.next, "node.next must refer to the supplied chainNode");
        assertSame(leafNode, chainNode.next, "the internal link of chainNode must stay untouched");
    }

    @Test
    void setNext_idempotentWhenSameInstanceAlreadyStored() {
        // given
        nodeUnderTest.setNext(firstNext);
        assertSame(firstNext, nodeUnderTest.next, "pre‑condition: firstNext stored");
        // when
        // same instance again
        nodeUnderTest.setNext(firstNext);
        // then
        assertSame(firstNext, nodeUnderTest.next, "setNext called with the same instance should leave the reference unchanged");
    }

    @Test
    void setNext_nullAfterNonNull_clearsReference() {
        // given
        nodeUnderTest.setNext(firstNext);
        assertNotNull(nodeUnderTest.next, "pre‑condition: next is non‑null");
        // when
        nodeUnderTest.setNext(null);
        // then
        assertNull(nodeUnderTest.next, "setNext(null) must clear the next reference");
    }

    @Test
    void setNext_doesNotMutateOtherFields() throws Exception {
        // given: assign distinct values to type, payload and defaultPart via reflection
        Field typeField = Node.class.getDeclaredField("type");
        Field payloadField = Node.class.getDeclaredField("payload");
        Field defaultPartField = Node.class.getDeclaredField("defaultPart");
        typeField.setAccessible(true);
        payloadField.setAccessible(true);
        defaultPartField.setAccessible(true);
        // --- type -------------------------------------------------
        // type is an enum; pick the first constant to have a legal value
        Class<?> typeEnum = typeField.getType();
        Object enumConstant = typeEnum.getEnumConstants()[0];
        typeField.set(nodeUnderTest, enumConstant);
        // --- payload ----------------------------------------------
        Object customPayload = "customPayload";
        payloadField.set(nodeUnderTest, customPayload);
        // --- defaultPart -------------------------------------------
        Object customDefault = "defaultPart";
        defaultPartField.set(nodeUnderTest, customDefault);
        Node newNode = new Node(null, "new");
        // when
        nodeUnderTest.setNext(newNode);
        // then
        assertSame(newNode, nodeUnderTest.next, "next must be set to the new node");
        assertSame(enumConstant, typeField.get(nodeUnderTest), "type must remain unchanged");
        assertSame(customPayload, payloadField.get(nodeUnderTest), "payload must remain unchanged");
        assertSame(customDefault, defaultPartField.get(nodeUnderTest), "defaultPart must remain unchanged");
    }

    @Test
    void setNext_allowsTwoNodeCyclicReference() {
        // given: nodeA and nodeB, link A -> B
        Node nodeA = new Node(null, "A");
        Node nodeB = new Node(null, "B");
        nodeA.setNext(nodeB);
        // when: link B -> A, creating a cycle
        nodeB.setNext(nodeA);
        // then
        assertSame(nodeB, nodeA.next, "nodeA.next should be nodeB");
        assertSame(nodeA, nodeB.next, "nodeB.next should be nodeA, forming a 2‑node cycle");
    }

    @Test
    void setNext_allowsThreeNodeCycle() {
        // given: create three nodes
        Node nodeA = new Node(null, "A");
        Node nodeB = new Node(null, "B");
        Node nodeC = new Node(null, "C");
        // Build a chain A -> B -> C
        nodeA.setNext(nodeB);
        nodeB.setNext(nodeC);
        // when: close the loop C -> A
        nodeC.setNext(nodeA);
        // then: verify the cycle
        assertSame(nodeB, nodeA.next, "A.next should be B");
        assertSame(nodeC, nodeB.next, "B.next should be C");
        assertSame(nodeA, nodeC.next, "C.next should be A, completing a 3‑node cycle");
    }
}