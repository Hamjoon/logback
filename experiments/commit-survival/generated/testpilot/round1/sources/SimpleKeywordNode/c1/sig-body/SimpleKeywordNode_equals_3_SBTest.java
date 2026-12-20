package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class SimpleKeywordNode_equals_3_SBTest {

    @Test
    public void testEquals() {
        // option lists that are equal
        List<String> optsA = Arrays.asList("opt1", "opt2");
        List<String> optsB = Arrays.asList("opt1", "opt2");
        // option list that differs
        List<String> optsC = Arrays.asList("opt1", "different");

        // nodes with identical type, keyword and option list
        SimpleKeywordNode node1 = new SimpleKeywordNode(1, "keyword", optsA);
        SimpleKeywordNode node2 = new SimpleKeywordNode(1, "keyword", optsB);
        // node with a different option list
        SimpleKeywordNode node3 = new SimpleKeywordNode(1, "keyword", optsC);
        // node with a different token type (super.equals should fail)
        SimpleKeywordNode node4 = new SimpleKeywordNode(2, "keyword", optsA);

        // equal when all relevant fields match
        assertTrue(node1.equals(node2));

        // not equal when option lists differ
        assertFalse(node1.equals(node3));

        // not equal when the superclass fields differ (different type)
        assertFalse(node1.equals(node4));

        // not equal to null
        assertFalse(node1.equals(null));

        // not equal to an object of a different class
        assertFalse(node1.equals("some string"));
    }
}
