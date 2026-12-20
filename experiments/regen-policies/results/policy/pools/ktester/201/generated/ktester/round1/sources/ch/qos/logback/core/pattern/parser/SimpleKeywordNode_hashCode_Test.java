package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNodeHashCodeTest {

    private SimpleKeywordNode nodeA;
    private SimpleKeywordNode nodeB;
    private SimpleKeywordNode nodeC;

    @BeforeEach
    void setup() {
        // All three nodes wrap the same underlying value so that they are equal
        // according to the (inherited) equals implementation.
        Object commonValue = "keyword";
        nodeA = new SimpleKeywordNode(commonValue);
        nodeB = new SimpleKeywordNode(commonValue);
        // Different value to verify inequality of hash codes for non‑equal objects.
        nodeC = new SimpleKeywordNode("different");
    }

    @AfterEach
    void teardown() {
        // Help GC and avoid accidental reuse between tests.
        nodeA = null;
        nodeB = null;
        nodeC = null;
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
    void hashCode_isEqualForEqualObjects() {
        // According to the contract, equal objects must have the same hash code.
        assertTrue(nodeA.equals(nodeB), "Nodes with the same underlying value should be equal");
        assertEquals(nodeA.hashCode(), nodeB.hashCode(),
                "Equal objects must return the same hash code");
    }

    @Test
    void hashCode_isUsuallyDifferentForNonEqualObjects() {
        // While hash collisions are possible, in practice different values should yield
        // different hash codes. This test guards against the trivial case where the
        // implementation returns a constant.
        assertFalse(nodeA.equals(nodeC), "Nodes with different values should not be equal");
        assertNotEquals(nodeA.hashCode(), nodeC.hashCode(),
                "Non‑equal objects are expected to have different hash codes");
    }

    @Test
    void hashCode_doesNotThrowAndReturnsAnInt() {
        assertDoesNotThrow(() -> {
            int hc = nodeA.hashCode();
            // The result is an int by definition; just ensure we have a value.
            assertTrue(hc == hc, "hashCode should return a valid int");
        });
    }

    @Test
    void hashCode_defaultConstructorProducesDistinctValues() {
        // Two distinct instances created via the available constructor should
        // normally have different identity hash codes.
        SimpleKeywordNode first = new SimpleKeywordNode("first");
        SimpleKeywordNode second = new SimpleKeywordNode("second");
        assertNotSame(first, second, "Two freshly created objects must be different instances");
        assertNotEquals(first.hashCode(), second.hashCode(),
                "Distinct objects are expected to have different hash codes");
    }

    @Test
    void hashCode_unchangedAfterOptionListMutation() {
        // The hashCode should not depend on the mutable option list.
        List<String> initial = new ArrayList<>(List.of("opt1"));
        nodeA.setOptions(initial);
        int before = nodeA.hashCode();

        // Mutate the list (add another option)
        initial.add("opt2");
        nodeA.setOptions(initial);
        int after = nodeA.hashCode();

        assertEquals(before, after,
                "hashCode must remain unchanged after mutating option list");
    }

    @Test
    void hashCode_differentForSubclassInstance() {
        // Create an anonymous subclass of FormattingNode (not SimpleKeywordNode)
        FormattingNode subclassInstance = new FormattingNode(0) {
        };
        // The subclass does not override hashCode, so it inherits Object.hashCode().
        // Because the two objects are distinct, their hash codes should differ.
        assertNotEquals(nodeA.hashCode(), subclassInstance.hashCode(),
                "Subclass instance should have a different hash code from SimpleKeywordNode");
    }

    @Test
    void hashCode_matchesSystemIdentityHashCode() {
        // SimpleKeywordNode does not override hashCode, so it should be identical to
        // System.identityHashCode().
        int expected = System.identityHashCode(nodeA);
        assertEquals(expected, nodeA.hashCode(),
                "hashCode should delegate to Object.hashCode() (identity hash code)");
    }

    @Test
    void hashCode_isIndependentOfReferenceStaticType() {
        // Reference the same object via its superclass type.
        FormattingNode superRef = nodeA;
        assertEquals(nodeA.hashCode(), superRef.hashCode(),
                "hashCode must be the same regardless of the static type of the reference");
    }

    @Test
    void hashCode_stableWhenUsedAsHashMapKey() {
        Map<SimpleKeywordNode, String> map = new HashMap<>();
        map.put(nodeA, "value");
        // Retrieve using the same instance – should succeed.
        assertEquals("value", map.get(nodeA), "Map must return the value for the original key");
        // Verify that the hash code has not changed during the operation.
        int before = nodeA.hashCode();
        map.get(nodeA);
        int after = nodeA.hashCode();
        assertEquals(before, after,
                "hashCode must stay constant while the object is used as a map key");
    }

    @Test
    void hashCode_differentForObjectsWithIdenticalOptionList() {
        // Two nodes with identical logical state (same optionList) but different
        // identities should still have different hash codes.
        SimpleKeywordNode n1 = new SimpleKeywordNode("same");
        SimpleKeywordNode n2 = new SimpleKeywordNode("same");
        List<String> opts = List.of("optA", "optB");
        n1.setOptions(opts);
        n2.setOptions(opts);
        assertNotEquals(n1, n2, "Objects are not equal because equals is based on identity");
        assertNotEquals(n1.hashCode(), n2.hashCode(),
                "Hash codes should differ despite identical optionList contents");
    }

    @Test
    void hashCode_worksCorrectlyWithHashSet() {
        Set<SimpleKeywordNode> set = new HashSet<>();
        set.add(nodeA);
        assertTrue(set.contains(nodeA), "HashSet must contain the node that was added");
        // Ensure that contains works even after a second call (hashCode stability).
        assertTrue(set.contains(nodeA), "Repeated contains checks must succeed");
    }
}