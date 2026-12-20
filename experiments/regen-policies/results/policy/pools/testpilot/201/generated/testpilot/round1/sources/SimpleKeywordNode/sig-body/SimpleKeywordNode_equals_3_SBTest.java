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

    @Test
    public void testEquals() throws Exception {
        // Helper to create a node and optionally set its optionList via reflection
        SimpleKeywordNode createNode(List<String> optionList) throws Exception {
            SimpleKeywordNode node = (SimpleKeywordNode) SimpleKeywordNode.class
                    .getDeclaredConstructor()
                    .newInstance();
            Field optionListField = SimpleKeywordNode.class.getDeclaredField("optionList");
            optionListField.setAccessible(true);
            optionListField.set(node, optionList);
            return node;
        }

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
