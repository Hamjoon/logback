package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompositeNode_toString_Test {

    // -----------------------------------------------------------------------
    @Mock
    Node // mock for the child node
    mockChildNode;

    // the instance under test (spied)
    CompositeNode compositeNode;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real CompositeNode and wrap it with a Mockito spy so that we
        // can stub the protected printNext() method without touching private
        // implementation details.
        compositeNode = spy(new CompositeNode("dummyKeyword"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mocks after each test to avoid cross‑test contamination.
        clearInvocations(compositeNode, mockChildNode);
    }

    /**
     * CompositeNode without a child – two variants (no next, next = "NEXT")
     */
    private static Stream<Arguments> withoutChildProvider() {
        return Stream.of(// no next node
        Arguments.of("CompositeNode(no child)", ""), // next node prints "NEXT"
        Arguments.of("CompositeNode(no child)NEXT", "NEXT"));
    }

    /**
     * CompositeNode with a child whose toString() returns a given value
     */
    private static Stream<Arguments> withChildProvider() {
        return Stream.of(// no next node
        Arguments.of("CompositeNode(MockNode)", "MockNode", ""), // next node prints "NEXT"
        Arguments.of("CompositeNode(MockNode)NEXT", "MockNode", "NEXT"));
    }

    /**
     * Child node returns an empty string
     */
    private static Stream<Arguments> childEmptyStringProvider() {
        return Stream.of(// no next node
        Arguments.of("CompositeNode()", "", ""), // next node prints "NEXT"
        Arguments.of("CompositeNode()NEXT", "", "NEXT"));
    }

    /**
     * Child node returns null
     */
    private static Stream<Arguments> childNullStringProvider() {
        return Stream.of(// no next node
        Arguments.of("CompositeNode(null)", null, ""), // next node prints "NEXT"
        Arguments.of("CompositeNode(null)NEXT", null, "NEXT"));
    }

    /**
     * Multiple next nodes (simulated by a concatenated string) – no child
     */
    private static Stream<Arguments> multipleNextNoChildProvider() {
        return Stream.of(Arguments.of("CompositeNode(no child)AB", "AB"), Arguments.of("CompositeNode(no child)XYZ", "XYZ"));
    }

    /**
     * Multiple next nodes with a child
     */
    private static Stream<Arguments> multipleNextWithChildProvider() {
        return Stream.of(Arguments.of("CompositeNode(MockNode)AB", "MockNode", "AB"), Arguments.of("CompositeNode(MockNode)XYZ", "MockNode", "XYZ"));
    }

    @Test
    void toString_whenChildIsNull_andNoNextNode_returnsNoChildString() {
        // GIVEN
        // childNode is left as null (default) and printNext() is stubbed to return
        // an empty string, simulating the absence of a next node.
        doReturn("").when(compositeNode).printNext();
        // WHEN
        String result = compositeNode.toString();
        // THEN
        assertEquals("CompositeNode(no child)", result);
    }

    @Test
    void toString_whenChildIsPresent_andNextNodeExists_returnsCombinedString() {
        // GIVEN
        // Mock child node's toString() representation.
        when(mockChildNode.toString()).thenReturn("MockChild");
        // Attach the mocked child to the CompositeNode.
        compositeNode.setChildNode(mockChildNode);
        // Stub printNext() to simulate a following node in the chain.
        doReturn("NEXT").when(compositeNode).printNext();
        // WHEN
        String result = compositeNode.toString();
        // THEN
        // Expected format: CompositeNode(<childNodeString>)<printNextResult>
        assertEquals("CompositeNode(MockChild)NEXT", result);
    }

    @ParameterizedTest(name = "[{index}] expected=''{0}'' when next=''{1}''")
    @MethodSource("withoutChildProvider")
    void toString_withoutChild(String expected, String next) {
        // GIVEN: no child (default null) and a stubbed printNext()
        doReturn(next).when(compositeNode).printNext();
        // WHEN
        String result = compositeNode.toString();
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] child=''{1}'' next=''{2}'' => expected=''{0}''")
    @MethodSource("withChildProvider")
    void toString_withChild(String expected, String childString, String next) {
        // GIVEN: child node returning a specific string
        when(mockChildNode.toString()).thenReturn(childString);
        compositeNode.setChildNode(mockChildNode);
        doReturn(next).when(compositeNode).printNext();
        // WHEN
        String result = compositeNode.toString();
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] child returns empty string, next=''{2}'' => expected=''{0}''")
    @MethodSource("childEmptyStringProvider")
    void toString_childEmptyString(String expected, String childString, String next) {
        // GIVEN: child node whose toString() returns an empty string
        when(mockChildNode.toString()).thenReturn(childString);
        compositeNode.setChildNode(mockChildNode);
        doReturn(next).when(compositeNode).printNext();
        // WHEN
        String result = compositeNode.toString();
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] child returns null, next=''{2}'' => expected=''{0}''")
    @MethodSource("childNullStringProvider")
    void toString_childNullString(String expected, String childString, String next) {
        // GIVEN: child node whose toString() returns null
        when(mockChildNode.toString()).thenReturn(childString);
        compositeNode.setChildNode(mockChildNode);
        doReturn(next).when(compositeNode).printNext();
        // WHEN
        String result = compositeNode.toString();
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] multiple next nodes without child => expected=''{0}''")
    @MethodSource("multipleNextNoChildProvider")
    void toString_multipleNext_noChild(String expected, String concatenatedNext) {
        // GIVEN: no child and a stubbed printNext() that returns the concatenated chain
        doReturn(concatenatedNext).when(compositeNode).printNext();
        // WHEN
        String result = compositeNode.toString();
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] child=''{1}'', multiple next nodes => expected=''{0}''")
    @MethodSource("multipleNextWithChildProvider")
    void toString_multipleNext_withChild(String expected, String childString, String concatenatedNext) {
        // GIVEN: child node and a concatenated next‑node string
        when(mockChildNode.toString()).thenReturn(childString);
        compositeNode.setChildNode(mockChildNode);
        doReturn(concatenatedNext).when(compositeNode).printNext();
        // WHEN
        String result = compositeNode.toString();
        // THEN
        assertEquals(expected, result);
    }
}
