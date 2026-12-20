package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompositeNode_hashCode_Test {

    private CompositeNode nodeA;

    private CompositeNode nodeB;

    private CompositeNode nodeC;

    @Mock
    private Node // used in the child‑node related test
    mockChildNode;

    @BeforeEach
    void setupBeforeEach() {
        // Instances with the same keyword – they should be equal according to SimpleKeywordNode.equals()
        nodeA = new CompositeNode("keyword");
        // same keyword as nodeA
        nodeB = new CompositeNode("keyword");
        // different keyword
        nodeC = new CompositeNode("differentKeyword");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        nodeA = null;
        nodeB = null;
        nodeC = null;
    }

    @Test
    @DisplayName("hashCode should be consistent for the same instance")
    void hashCode_isConsistent() {
        int first = nodeA.hashCode();
        int second = nodeA.hashCode();
        assertEquals(first, second, "hashCode must return the same value on repeated calls");
    }

    @Test
    @DisplayName("Two CompositeNode objects with identical construction parameters should have equal hashCodes")
    void hashCode_equalObjects_haveSameHashCode() {
        assertEquals(nodeA, nodeB, "Objects constructed with the same keyword should be equal");
        assertEquals(nodeA.hashCode(), nodeB.hashCode(), "Equal objects must return the same hashCode");
    }

    @Test
    @DisplayName("CompositeNode objects with different keywords should (most likely) have different hashCodes")
    void hashCode_differentObjects_haveDifferentHashCode() {
        // Equality is not required, but different state usually yields different hash codes.
        // The test guards against the unlikely event of a hash collision.
        assertNotEquals(nodeA, nodeC, "Objects with different keywords should not be equal");
        assertNotEquals(nodeA.hashCode(), nodeC.hashCode(), "Objects with different internal state should produce different hashCodes");
    }

    @Test
    @DisplayName("hashCode remains unchanged after setting a child node")
    void testHashCodeUnaffectedByChildNode() {
        // Record the hash code before mutating the childNode field
        int hashBefore = nodeA.hashCode();
        // Assign a (mocked) child node – the childNode field is *not* part of hash calculation
        nodeA.setChildNode(mockChildNode);
        // Hash code must stay the same
        int hashAfter = nodeA.hashCode();
        assertEquals(hashBefore, hashAfter, "hashCode should not be affected by changes to childNode");
    }

    @Test
    @DisplayName("hashCode works correctly when childNode is null")
    void testHashCodeWithNullChildNode() {
        // By default childNode is null; ensure hashCode does not throw and returns a deterministic value
        assertDoesNotThrow(() -> {
            int hash = nodeA.hashCode();
            // Call again to verify determinism
            int hash2 = nodeA.hashCode();
            assertEquals(hash, hash2, "hashCode must be deterministic even when childNode is null");
        }, "hashCode should not throw when childNode is null");
    }
}
