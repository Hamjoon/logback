package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompositeNode_toString_Test {

    /**
     * The CompositeNode instance under test.
     */
    private CompositeNode compositeNode;

    /**
     * Mocked child node that will be injected into the CompositeNode.
     */
    private Node mockChildNode;

    /**
     * A deterministic string that will be returned by the protected printNext() method.
     */
    private static final String NEXT_PART = "[next]";

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock for the child Node.
        mockChildNode = mock(Node.class);
        // Create a real CompositeNode (the constructor is package‑private, so we can call it here)
        // and then spy on it so we can stub the protected printNext() method.
        compositeNode = spy(new CompositeNode("dummyKeyword"));
        // Stub the protected printNext() method to return a known constant.
        // Using doReturn because printNext() is not public.
        doReturn(NEXT_PART).when(compositeNode).printNext();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mock to avoid cross‑test interference.
        reset(compositeNode, mockChildNode);
    }

    /**
     * Provides combinations of:
     * <ul>
     *   <li>whether a child node is present</li>
     *   <li>the string returned by {@code printNext()}</li>
     *   <li>the expected result of {@code CompositeNode.toString()}</li>
     * </ul>
     */
    private static Stream<Arguments> provideToStringScenarios() {
        return Stream.of(// child present, no next
        Arguments.of(true, "", "CompositeNode(MockNode)"), // child present, with next
        Arguments.of(true, "NEXT", "CompositeNode(MockNode)NEXT"), // no child, no next
        Arguments.of(false, "", "CompositeNode(no child)"), // no child, with next
        Arguments.of(false, "NEXT", "CompositeNode(no child)NEXT"));
    }

    @Test
    void toString_whenChildIsNull_returnsNoChildString() {
        // GIVEN – the CompositeNode has no child (default state)
        compositeNode.setChildNode(null);
        // WHEN
        String actual = compositeNode.toString();
        // THEN
        assertEquals("CompositeNode(no child)" + NEXT_PART, actual);
    }

    @Test
    void toString_whenChildIsPresent_returnsChildString() {
        // GIVEN – a child node whose toString() returns a known value
        when(mockChildNode.toString()).thenReturn("MockChild");
        compositeNode.setChildNode(mockChildNode);
        // WHEN
        String actual = compositeNode.toString();
        // THEN
        assertEquals("CompositeNode(MockChild)" + NEXT_PART, actual);
    }

    @ParameterizedTest(name = "[{index}] childPresent={0}, next=\"{1}\" → expected=\"{2}\"")
    @MethodSource("provideToStringScenarios")
    void toString_variousCombinations(boolean childPresent, String nextString, String expected) {
        // GIVEN – stub printNext() to return the supplied string
        doReturn(nextString).when(compositeNode).printNext();
        // GIVEN – optionally attach a child node whose toString() returns "MockNode"
        if (childPresent) {
            when(mockChildNode.toString()).thenReturn("MockNode");
            compositeNode.setChildNode(mockChildNode);
        } else {
            compositeNode.setChildNode(null);
        }
        // WHEN
        String actual = compositeNode.toString();
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void toString_childToStringThrowsException_propagatesException() {
        // GIVEN – child node whose toString() throws IllegalStateException
        when(mockChildNode.toString()).thenThrow(new IllegalStateException("child error"));
        compositeNode.setChildNode(mockChildNode);
        // WHEN / THEN – the exception should bubble up unchanged
        assertThrows(IllegalStateException.class, compositeNode::toString);
    }

    @Test
    void toString_printNextThrowsException_noChild_propagatesException() {
        // GIVEN – a subclass that overrides printNext() to throw
        CompositeNode throwingNode = new CompositeNode("dummyKeyword") {

            @Override
            protected String printNext() {
                throw new RuntimeException("next error");
            }
        };
        // WHEN / THEN – RuntimeException must be propagated
        assertThrows(RuntimeException.class, throwingNode::toString);
    }

    @Test
    void toString_printNextThrowsException_withChild_propagatesException() {
        // GIVEN – a subclass that overrides printNext() to throw
        CompositeNode throwingNode = new CompositeNode("dummyKeyword") {

            @Override
            protected String printNext() {
                throw new RuntimeException("next error");
            }
        };
        // Attach a safe child node (its toString() does not throw)
        when(mockChildNode.toString()).thenReturn("SafeChild");
        throwingNode.setChildNode(mockChildNode);
        // WHEN / THEN – RuntimeException must be propagated even though a child exists
        assertThrows(RuntimeException.class, throwingNode::toString);
    }
}
