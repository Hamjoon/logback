package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_hashCode_Test {

    private SimpleKeywordNode nodeA;

    private SimpleKeywordNode nodeB;

    @BeforeEach
    void setupBeforeEach() {
        // Both nodes receive the same underlying value and the same (empty) option list.
        String value = "sampleKeyword";
        nodeA = new SimpleKeywordNode(value);
        nodeB = new SimpleKeywordNode(value);
        // The option list is optional; we initialise it to an empty list for clarity.
        List<String> emptyOptions = new ArrayList<>();
        nodeA.setOptions(emptyOptions);
        nodeB.setOptions(emptyOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but mirrors typical practice.
        nodeA = null;
        nodeB = null;
    }

    @Test
    void hashCode_isConsistentAcrossMultipleInvocations() {
        int first = nodeA.hashCode();
        int second = nodeA.hashCode();
        int third = nodeA.hashCode();
        assertEquals(first, second, "hashCode should be consistent across calls");
        assertEquals(first, third, "hashCode should be consistent across calls");
    }

    @Test
    void equalObjectsProduceSameHashCode() {
        // Verify that the two nodes are considered equal according to the overridden equals().
        assertTrue(nodeA.equals(nodeB), "Nodes with identical state should be equal");
        // According to the hashCode contract, equal objects must have identical hash codes.
        assertEquals(nodeA.hashCode(), nodeB.hashCode(), "Equal nodes must return the same hashCode");
    }

    @Test
    void differentObjectsLikelyProduceDifferentHashCodes() {
        SimpleKeywordNode differentNode = new SimpleKeywordNode("differentKeyword");
        differentNode.setOptions(new ArrayList<>());
        // They are not equal.
        assertFalse(nodeA.equals(differentNode), "Nodes with different values should not be equal");
        // While hash collisions are possible, it is highly unlikely for such simple data.
        // The test asserts that the hash codes differ to catch obvious implementation errors.
        assertNotEquals(nodeA.hashCode(), differentNode.hashCode(), "Different nodes should normally have different hashCodes");
    }

    /**
     * Ensure that {@code hashCode()} simply delegates to {@link FormattingNode}'s
     * implementation. We obtain the superclass implementation via reflection and
     * compare the returned values.
     */
    @Test
    void hashCode_delegatesToSuperImplementation() throws Exception {
        // Obtain the hashCode method declared in the direct superclass (FormattingNode)
        Method superHashCodeMethod = SimpleKeywordNode.class.getSuperclass().getDeclaredMethod("hashCode");
        superHashCodeMethod.setAccessible(true);
        int superHash = (int) superHashCodeMethod.invoke(nodeA);
        int ownHash = nodeA.hashCode();
        assertEquals(superHash, ownHash, "SimpleKeywordNode#hashCode should delegate to FormattingNode#hashCode");
    }
}
