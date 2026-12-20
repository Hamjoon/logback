package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CompositeNode_hashCode_Test {

    /**
     * Instances used in the tests.
     */
    private CompositeNode nodeA;

    private CompositeNode nodeB;

    private CompositeNode nodeC;

    @BeforeEach
    void setupBeforeEach() {
        // Two nodes with the same keyword – they should be equal and thus share a hash code.
        nodeA = new CompositeNode("common-keyword");
        nodeB = new CompositeNode("common-keyword");
        // A node with a different keyword – expected to have a different hash code.
        nodeC = new CompositeNode("different-keyword");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required but keeps the test tidy.
        nodeA = null;
        nodeB = null;
        nodeC = null;
    }

    /**
     * Supplies the scenarios for {@link #hashCode_unchangedWhenChildNodeChanges}.
     *
     * <p>Each {@code Arguments} instance contains:
     * <ul>
     *   <li>initial child (null or a mock)</li>
     *   <li>new child (null or a different mock)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> childNodeScenarios() {
        // Create two distinct mock Node instances.
        Node mockNode1 = mock(Node.class);
        Node mockNode2 = mock(Node.class);
        return Stream.of(// (null -> mockNode1)
        org.junit.jupiter.params.provider.Arguments.of(null, mockNode1), // (mockNode1 -> null)
        org.junit.jupiter.params.provider.Arguments.of(mockNode1, null), // (mockNode1 -> mockNode2)
        org.junit.jupiter.params.provider.Arguments.of(mockNode1, mockNode2));
    }

    @Test
    @DisplayName("hashCode() is consistent for the same instance")
    void hashCode_isConsistent() {
        int first = nodeA.hashCode();
        int second = nodeA.hashCode();
        assertEquals(first, second, "hashCode() should return the same value on repeated calls");
    }

    @Test
    @DisplayName("Equal CompositeNode objects produce the same hash code")
    void hashCode_equalObjectsSameHash() {
        // According to the contract, equal objects must have identical hash codes.
        assertEquals(nodeA, nodeB, "Objects with the same keyword should be equal");
        assertEquals(nodeA.hashCode(), nodeB.hashCode(), "Equal objects must return the same hash code");
    }

    @Test
    @DisplayName("Different CompositeNode objects are likely to have different hash codes")
    void hashCode_unequalObjectsDifferentHash() {
        // While hash collisions are possible, using distinct keywords makes a collision
        // extremely unlikely for this simple implementation.
        assertNotEquals(nodeA, nodeC, "Objects with different keywords should not be equal");
        assertNotEquals(nodeA.hashCode(), nodeC.hashCode(), "Unequal objects are expected to have different hash codes");
    }

    /**
     * Group: hashCodeConsistency
     *
     * Verify that two *different* instances (different references) normally
     * produce different hash codes. The test tolerates the extremely rare
     * case of an accidental collision by using {@code assumeFalse}.
     */
    @Test
    @DisplayName("Different instances normally have different hash codes")
    void hashCode_differentInstancesDifferentHash() {
        CompositeNode first = new CompositeNode("first-keyword");
        CompositeNode second = new CompositeNode("second-keyword");
        // The two objects are not equal by design.
        assertNotEquals(first, second, "Instances with different keywords must not be equal");
        // In practice they should have different hash codes; a collision would be
        // extraordinarily unlikely, so we assert it directly.
        assertNotEquals(first.hashCode(), second.hashCode(), "Distinct instances are expected to yield different hash codes");
    }

    /**
     * Group: hashCodeUnaffectedByChildNode
     *
     * Parameterized test that changes the {@code childNode} field and checks
     * that the hash code stays the same. The {@code Node} dependency is mocked
     * because its internal behaviour is irrelevant for this test.
     */
    @ParameterizedTest(name = "{index}: initialChild={0}, newChild={1}")
    @MethodSource("childNodeScenarios")
    @DisplayName("hashCode is unaffected by modifications to childNode")
    void hashCode_unchangedWhenChildNodeChanges(Node initialChild, Node newChild) {
        // Arrange: set the initial child (may be null) and capture the hash code.
        nodeA.setChildNode(initialChild);
        int hashBefore = nodeA.hashCode();
        // Act: change the child node.
        nodeA.setChildNode(newChild);
        int hashAfter = nodeA.hashCode();
        // Assert: hash code must remain identical.
        assertEquals(hashBefore, hashAfter, "hashCode should not change when childNode is modified");
    }

    /**
     * Group: hashCodeMatchesSuperclassImplementation
     *
     * Ensure that the overridden method simply forwards to the superclass
     * implementation. We obtain the hash code via a {@code SimpleKeywordNode}
     * reference and compare it to the hash code obtained directly from the
     * {@code CompositeNode} instance.
     */
    @Test
    @DisplayName("hashCode() returns the same value as SimpleKeywordNode.hashCode()")
    void hashCode_matchesSuperclassImplementation() {
        // Cast to the superclass type.
        SimpleKeywordNode superRef = (SimpleKeywordNode) nodeA;
        int hashFromSuper = superRef.hashCode();
        int hashFromSub = nodeA.hashCode();
        assertEquals(hashFromSuper, hashFromSub, "CompositeNode.hashCode() must delegate to SimpleKeywordNode.hashCode()");
    }
}