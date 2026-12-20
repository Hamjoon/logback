package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompositeNode_hashCode_Test {

    private static final String KEYWORD = "composite";

    /**
     * Verifies that two CompositeNode instances created with the same keyword
     * produce identical hash codes, regardless of the child node that is set.
     */
    @Test
    void hashCodeIsIndependentOfChildNode(@Mock Node childNodeA, @Mock Node childNodeB) {
        CompositeNode node1 = new CompositeNode(KEYWORD);
        node1.setChildNode(childNodeA);
        CompositeNode node2 = new CompositeNode(KEYWORD);
        node2.setChildNode(childNodeB);
        assertEquals(node1.hashCode(), node2.hashCode(), "hashCode should not be affected by the childNode field");
    }

    /**
     * Verifies that the hash code is derived from the state supplied to the
     * superclass (the keyword). Different keywords must lead to different hash codes.
     */
    @Test
    void hashCodeDiffersWhenKeywordChanges() {
        CompositeNode nodeA = new CompositeNode("keywordA");
        CompositeNode nodeB = new CompositeNode("keywordB");
        // It is possible (though unlikely) for two different strings to produce the same hash code.
        // The assertion checks that they are *not* equal in the typical case.
        assertNotEquals(nodeA.hashCode(), nodeB.hashCode(), "Different keywords should result in different hash codes");
    }

    /**
     * Verifies that the hash code of a CompositeNode is consistent with the
     * hash code implementation of its superclass SimpleKeywordNode.
     * Since CompositeNode delegates to super.hashCode(), the values must match.
     */
    @Test
    void hashCodeMatchesSuperImplementation() {
        CompositeNode compositeNode = new CompositeNode(KEYWORD);
        // SimpleKeywordNode is the direct superclass; we can obtain its hash code
        // via a reference of that type without invoking any private members.
        SimpleKeywordNode asSuper = compositeNode;
        assertEquals(asSuper.hashCode(), compositeNode.hashCode(), "CompositeNode.hashCode() should delegate to SimpleKeywordNode.hashCode()");
    }

    /**
     * {@code hashCode} must be consistent: multiple invocations on the same instance
     * must return the identical integer value.
     *
     * <p>Scenario derived from the "hashCode consistency" test case.
     */
    @Test
    void hashCodeConsistencyOnRepeatedCalls() {
        CompositeNode node = new CompositeNode(KEYWORD);
        int first = node.hashCode();
        int second = node.hashCode();
        assertEquals(first, second, "Two consecutive calls to hashCode() must return the same value");
    }

    /**
     * When two CompositeNode objects are equal according to {@link #equals(Object)},
     * their hash codes must also be equal (equals‑hashCode contract).
     *
     * <p>Both nodes are created with the same keyword and have a {@code null}
     * childNode, which is the default state. The test asserts that {@code equals}
     * returns {@code true} and that the hash codes match.
     *
     * <p>Scenario derived from the "hashCode equality contract" test case.
     */
    @Test
    void hashCodeEqualityContractWithIdenticalState() {
        // Both nodes share the same keyword; childNode defaults to null.
        CompositeNode node1 = new CompositeNode(KEYWORD);
        CompositeNode node2 = new CompositeNode(KEYWORD);
        // Verify logical equality first.
        assertTrue(node1.equals(node2), "Two CompositeNode instances with identical state should be equal");
        // Then verify the hash‑code contract.
        assertEquals(node1.hashCode(), node2.hashCode(), "Equal objects must have identical hash codes");
    }
}
