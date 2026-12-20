package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SimpleKeywordNode#getOptions()}.
 */
public class SimpleKeywordNode_getOptions_1_SBTest {

    @Test
    public void testGetOptions() {
        // Prepare a mutable list of options
        List<String> originalOptions = new ArrayList<>(Arrays.asList("first", "second"));

        // Create the node with the list
        SimpleKeywordNode node = new SimpleKeywordNode("keyword", originalOptions);

        // The returned list should be the same instance (not a copy)
        List<String> returnedOptions = node.getOptions();
        assertSame("getOptions should return the original list instance", originalOptions, returnedOptions);

        // Verify the content of the list
        assertEquals("List size should match the number of supplied options", 2, returnedOptions.size());
        assertEquals("First option should be 'first'", "first", returnedOptions.get(0));
        assertEquals("Second option should be 'second'", "second", returnedOptions.get(1));

        // Modifying the returned list should affect the node's internal state
        returnedOptions.add("third");
        assertEquals("After adding an element, size should be 3", 3, node.getOptions().size());
        assertEquals("Third option should be 'third'", "third", node.getOptions().get(2));
    }
}
