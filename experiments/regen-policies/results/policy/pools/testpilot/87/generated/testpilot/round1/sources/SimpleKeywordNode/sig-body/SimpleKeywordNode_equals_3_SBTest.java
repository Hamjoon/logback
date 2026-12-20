package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;
import java.lang.reflect.Field;

public class SimpleKeywordNode_equals_3_SBTest {

    @Test
    public void testEquals() throws Exception {
        // create nodes with the same keyword; optionList is null by default
        SimpleKeywordNode n1 = new SimpleKeywordNode("keyword");
        SimpleKeywordNode n2 = new SimpleKeywordNode("keyword");
        SimpleKeywordNode n3 = new SimpleKeywordNode("keyword");
        SimpleKeywordNode n4 = new SimpleKeywordNode("keyword");

        // use reflection to set the private optionList field
        Field optionListField = SimpleKeywordNode.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);

        // n3 gets a non‑null option list
        List<String> opts = Collections.singletonList("opt");
        optionListField.set(n3, opts);
        // n4 gets an identical option list (different List instance but equal content)
        optionListField.set(n4, Collections.singletonList("opt"));

        // reflexive equality
        assertTrue("Object should be equal to itself", n1.equals(n1));

        // both have null optionList → equal
        assertTrue("Nodes with null optionList should be equal", n1.equals(n2));

        // different optionList → not equal
        assertFalse("Nodes with different optionList should not be equal", n1.equals(n3));

        // same (equal) optionList content → equal
        assertTrue("Nodes with equal optionList content should be equal", n3.equals(n4));

        // comparison with an unrelated type → not equal
        assertFalse("Node should not be equal to an object of another class", n1.equals("some string"));
    }
}
