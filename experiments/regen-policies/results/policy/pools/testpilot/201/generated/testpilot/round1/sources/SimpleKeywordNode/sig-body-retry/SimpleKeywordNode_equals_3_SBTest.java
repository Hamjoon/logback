package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link SimpleKeywordNode#equals(Object)}.
 */
public class SimpleKeywordNode_equals_3_SBTest {

    /**
     * Creates a {@link SimpleKeywordNode} instance and injects the given
     * {@code optionList} via reflection.
     *
     * @param optionList the list to set (may be {@code null})
     * @return a freshly created node with the supplied option list
     * @throws Exception if reflection fails
     */
    private SimpleKeywordNode createNode(List<String> optionList) throws Exception {
        // instantiate using the no‑arg constructor (may be private/protected)
        SimpleKeywordNode node = SimpleKeywordNode.class
                .getDeclaredConstructor()
                .newInstance();

        // set the private field "optionList"
        Field optionListField = SimpleKeywordNode.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);
        optionListField.set(node, optionList);
        return node;
    }

    @Test
    public void testEquals() throws Exception {
        // Two nodes with identical non‑null option lists should be equal
        SimpleKeywordNode nodeA = createNode(Arrays.asList("opt1", "opt2"));
        SimpleKeywordNode nodeB = createNode(Arrays.asList("opt1", "opt2"));
        assertTrue("Nodes with same optionList should be equal", nodeA.equals(nodeB));
        assertTrue("Equality should be symmetric", nodeB.equals(nodeA));

        // Changing the option list makes them unequal
        SimpleKeywordNode nodeC = createNode(Arrays.asList("different"));
        assertFalse("Nodes with different optionList should not be equal", nodeA.equals(nodeC));
        assertFalse("Equality should be symmetric for different optionList", nodeC.equals(nodeA));

        // Both option lists null – they should be equal
        SimpleKeywordNode nodeD = createNode(null);
        SimpleKeywordNode nodeE = createNode(null);
        assertTrue("Nodes with both optionList null should be equal", nodeD.equals(nodeE));
        assertTrue("Equality should be symmetric when both optionList are null", nodeE.equals(nodeD));

        // Equality with self and with null
        assertTrue("Node should be equal to itself", nodeA.equals(nodeA));
        assertFalse("Node should not be equal to null", nodeA.equals(null));
    }
}
