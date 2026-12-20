package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Node_getNext_Test {

    private Node nodeUnderTest;

    private Node nextNode;

    @BeforeEach
    void setupBeforeEach() {
        // Create a Node instance with a simple type (e.g., LITERAL) for each test.
        nodeUnderTest = new Node(Node.LITERAL);
        // Create a second Node that will be linked via setNext().
        nextNode = new Node(Node.SIMPLE_KEYWORD, "value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help garbage collection; not strictly required.
        nodeUnderTest = null;
        nextNode = null;
    }

    /**
     * Supplies a stream of different type/value pairs to be used by the
     * parameterized test above.
     */
    private static Stream<Arguments> provideNextNodeVariants() {
        return Stream.of(Arguments.of(Node.LITERAL, null), Arguments.of(Node.SIMPLE_KEYWORD, "simple"), Arguments.of(Node.COMPOSITE_KEYWORD, 12345), // arbitrary object
        Arguments.of(Node.SIMPLE_KEYWORD, new Object()));
    }

    @Test
    @DisplayName("getNext() should return null when no next node has been set")
    void getNextReturnsNullWhenUnset() {
        // Given: a freshly created node (set up in @BeforeEach)
        // When: we call getNext()
        Node result = nodeUnderTest.getNext();
        // Then: the result should be null
        assertNull(result, "Expected getNext() to return null when no next node is set");
    }

    @Test
    @DisplayName("getNext() should return the node that was set via setNext()")
    void getNextReturnsNodeAfterSet() {
        // Given: a node and another node to be linked as its next
        nodeUnderTest.setNext(nextNode);
        // When: we retrieve the next node
        Node result = nodeUnderTest.getNext();
        // Then: the retrieved node should be the same instance we set
        assertSame(nextNode, result, "Expected getNext() to return the node that was set via setNext()");
    }

    @Test
    @DisplayName("setNext() followed by getNext() should not modify the original node's type or value")
    void setNextDoesNotAlterOriginalNodeProperties() {
        // Given: a node with known type and value (value is null for this constructor)
        int expectedType = nodeUnderTest.getType();
        Object expectedValue = nodeUnderTest.getValue();
        // When: we link another node
        nodeUnderTest.setNext(nextNode);
        // just to exercise the method
        Node result = nodeUnderTest.getNext();
        // Then: original properties remain unchanged
        assertEquals(expectedType, nodeUnderTest.getType(), "Node type should remain unchanged after setNext()");
        assertEquals(expectedValue, nodeUnderTest.getValue(), "Node value should remain unchanged after setNext()");
        assertSame(nextNode, result, "getNext() should still return the linked node");
    }

    @Test
    @DisplayName("Next reference can be changed – new node replaces the old one")
    void nextReferenceCanBeChanged() {
        // Create an initial next node (type COMPOSITE_KEYWORD, value 123)
        Node initialNext = new Node(Node.COMPOSITE_KEYWORD, 123);
        nodeUnderTest.setNext(initialNext);
        // Verify the initial link works
        assertSame(initialNext, nodeUnderTest.getNext(), "Initial next node should be returned by getNext()");
        // Replace with a different node
        Node replacementNext = new Node(Node.SIMPLE_KEYWORD, "replacement");
        nodeUnderTest.setNext(replacementNext);
        // The new node must be returned, the old one must no longer be reachable via getNext()
        assertSame(replacementNext, nodeUnderTest.getNext(), "After replacement, getNext() must return the newly set node");
        assertNotSame(initialNext, nodeUnderTest.getNext(), "The previously set node should no longer be returned");
    }

    @Test
    @DisplayName("Multiple sequential calls to getNext() return the same reference")
    void multipleSequentialCallsReturnConsistentReference() {
        // Link a node
        nodeUnderTest.setNext(nextNode);
        // Call getNext() several times and collect the results
        List<Node> results = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            results.add(nodeUnderTest.getNext());
        }
        // All results must be the exact same instance
        Node first = results.get(0);
        for (int i = 1; i < results.size(); i++) {
            assertSame(first, results.get(i), "Each call to getNext() should return the identical Node reference");
        }
    }

    @Test
    @DisplayName("Thread‑safety (read‑only) – concurrent getNext() calls never throw")
    void concurrentGetNextReadOnlyDoesNotThrow() throws InterruptedException, ExecutionException {
        // Prepare a node with a linked next node to make the test more interesting
        nodeUnderTest.setNext(nextNode);
        // Number of concurrent threads
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            // Submit a bunch of callables that invoke getNext()
            List<Callable<Node>> tasks = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                tasks.add(() -> nodeUnderTest.getNext());
            }
            // Execute all tasks and wait for completion
            List<Future<Node>> futures = executor.invokeAll(tasks);
            // Verify that every future completed successfully and returned the same instance
            for (Future<Node> future : futures) {
                // will rethrow any exception
                Node result = future.get();
                assertSame(nextNode, result, "Concurrent getNext() should consistently return the linked node");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @ParameterizedTest(name = "{index} => type={0}, value={1}")
    @MethodSource("provideNextNodeVariants")
    @DisplayName("Parameterized: getNext() returns correctly for various node configurations")
    void getNextReturnsCorrectNodeForVariousConfigurations(int type, Object value) {
        Node variantNext = new Node(type, value);
        nodeUnderTest.setNext(variantNext);
        Node result = nodeUnderTest.getNext();
        assertSame(variantNext, result, "getNext() should return the node instance that was set, regardless of its type/value");
        assertEquals(type, result.getType(), "Returned node should preserve the configured type");
        assertEquals(value, result.getValue(), "Returned node should preserve the configured value");
    }
}