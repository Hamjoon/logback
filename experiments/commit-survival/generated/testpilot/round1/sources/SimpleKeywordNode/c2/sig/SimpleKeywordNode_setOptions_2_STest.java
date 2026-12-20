package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SimpleKeywordNode#setOptions(java.util.List)}.
 */
public class SimpleKeywordNode_setOptions_2_STest {

    @Test
    public void testSetOptions() {
        // create a node with an arbitrary keyword
        SimpleKeywordNode node = new SimpleKeywordNode("TEST");

        // prepare a mutable list of options
        List<String> originalOptions = new ArrayList<>();
        originalOptions.add("opt1");
        originalOptions.add("opt2");

        // set the options on the node
        node.setOptions(originalOptions);

        // the node should keep a reference to the same list (no defensive copy)
        assertSame("The options list should be stored by reference", originalOptions, node.getOptionList());

        // mutating the original list must be reflected in the node's view
        originalOptions.add("opt3");
        assertEquals("The node should see the added option", 3, node.getOptionList().size());
        assertEquals("The third option should be 'opt3'", "opt3", node.getOptionList().get(2));

        // setting a null list should clear the stored options
        node.setOptions(null);
        assertNull("Options should be null after setting null", node.getOptionList());
    }
}
