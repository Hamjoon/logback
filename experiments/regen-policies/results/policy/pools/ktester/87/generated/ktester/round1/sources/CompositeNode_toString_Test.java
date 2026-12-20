package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompositeNode_toString_Test {

    /**
     * Spy of the class under test – created once per test method.
     */
    private CompositeNode spyNode;

    /**
     * Mocked child node used when we need a non‑null child.
     */
    private Node mockChild;

    /**
     * Constant string that {@code printNext()} will return in every test.
     */
    private static final String PRINT_NEXT_STUB = "NEXT";

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance (the constructor expects a keyword – the actual value is irrelevant for toString()).
        CompositeNode realNode = new CompositeNode("dummyKeyword");
        // Spy it so we can stub the protected method when required.
        spyNode = spy(realNode);
        // Mock child node; its toString() will be configured per test.
        mockChild = mock(Node.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks/spies to avoid cross‑test contamination.
        clearInvocations(spyNode, mockChild);
    }

    @Test
    @DisplayName("toString() without a child node")
    void toString_withoutChild() {
        // GIVEN: spyNode has no child and printNext() is stubbed to a deterministic value.
        doReturn(PRINT_NEXT_STUB).when(spyNode).printNext();
        // WHEN
        String result = spyNode.toString();
        // THEN
        assertEquals("CompositeNode(no child)" + PRINT_NEXT_STUB, result, "toString() should indicate the absence of a child and append printNext()");
    }

    @Test
    @DisplayName("toString() with a non‑null child node")
    void toString_withChild() {
        // GIVEN
        when(mockChild.toString()).thenReturn("child");
        spyNode.setChildNode(mockChild);
        // Stub printNext() for this test as well.
        doReturn(PRINT_NEXT_STUB).when(spyNode).printNext();
        // WHEN
        String result = spyNode.toString();
        // THEN
        assertEquals("CompositeNode(child)" + PRINT_NEXT_STUB, result, "toString() should include the child's string representation and append printNext()");
    }

    @Test
    @DisplayName("toString() propagates RuntimeException thrown by childNode.toString()")
    void test_toString_childNodeToStringThrows() {
        // GIVEN: child node whose toString() throws a RuntimeException.
        when(mockChild.toString()).thenThrow(new RuntimeException("child failure"));
        spyNode.setChildNode(mockChild);
        // No need to stub printNext() – it will never be reached because the child throws.
        // WHEN / THEN: the exception should bubble up unchanged.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyNode.toString(), "CompositeNode.toString() must propagate RuntimeException from childNode.toString()");
        assertEquals("child failure", thrown.getMessage());
    }

    @Test
    @DisplayName("toString() propagates IllegalStateException thrown by printNext()")
    void test_toString_printNextThrows() {
        // GIVEN: stub printNext() to throw an IllegalStateException.
        doThrow(new IllegalStateException("printNext failure")).when(spyNode).printNext();
        // WHEN / THEN: the exception should propagate.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spyNode.toString(), "CompositeNode.toString() must propagate IllegalStateException from printNext()");
        assertEquals("printNext failure", thrown.getMessage());
    }
}
