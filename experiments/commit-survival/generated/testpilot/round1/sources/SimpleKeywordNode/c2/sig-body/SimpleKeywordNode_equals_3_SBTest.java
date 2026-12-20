package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

public class SimpleKeywordNode_equals_3_SBTest {

    @Test
    public void testEquals() throws Exception {
        // create two nodes with the same keyword; optionList is initially null
        SimpleKeywordNode node1 = new SimpleKeywordNode("keyword");
        SimpleKeywordNode node2 = new SimpleKeywordNode("keyword");

        // both have null optionList → should be equal (super.equals also true)
        assertTrue("Nodes with null optionList should be equal", node1.equals(node2));

        // set identical option lists via reflection (to avoid relying on a public setter)
        List<String> opts = Arrays.asList("opt1", "opt2");
        setOptionList(node1, opts);
        setOptionList(node2, new ArrayList<>(opts)); // a different list instance but same contents

        // now optionList contents are equal → nodes should be equal
        assertTrue("Nodes with equal optionList contents should be equal", node1.equals(node2));

        // change node2's option list to something different
        setOptionList(node2, Collections.singletonList("different"));

        // optionList differs → nodes must not be equal
        assertFalse("Nodes with different optionList should not be equal", node1.equals(node2));

        // compare with an object of another type
        assertFalse("Node should not be equal to an object of a different class", node1.equals("some string"));

        // compare with null
        assertFalse("Node should not be equal to null", node1.equals(null));
    }

    /**
     * Helper that uses reflection to set the private {@code optionList} field of
     * {@link SimpleKeywordNode}. This works even if the class does not expose a
     * public setter.
     */
    private static void setOptionList(SimpleKeywordNode node, List<String> optionList) throws Exception {
        Field field = SimpleKeywordNode.class.getDeclaredField("optionList");
        field.setAccessible(true);
        field.set(node, optionList);
    }
}
