package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SimpleKeywordNode#setOptions(java.util.List)}.
 */
public class SimpleKeywordNode_setOptions_2_SBTest {

    @Test
    public void testSetOptions() throws Exception {
        // Arrange: create a node and a mutable option list
        // SimpleKeywordNode does not have a no‑arg constructor; use the constructor that
        // accepts a token (any Object) – a simple String works for the test.
        SimpleKeywordNode node = new SimpleKeywordNode("dummy-token");
        List<String> originalList = new ArrayList<>(Arrays.asList("first", "second"));

        // Act: set the options on the node
        node.setOptions(originalList);

        // Use reflection to obtain the private field that stores the options
        Field optionField = SimpleKeywordNode.class.getDeclaredField("optionList");
        optionField.setAccessible(true);
        Object fieldValue = optionField.get(node);

        // Assert: the internal field should reference the same list instance
        assertSame(
                "The option list stored in the node should be the same instance passed to setOptions",
                originalList, fieldValue);

        // Further assert: mutating the original list should be reflected inside the node
        originalList.add("third");
        @SuppressWarnings("unchecked")
        List<String> retrievedList = (List<String>) optionField.get(node);
        assertEquals(
                "The internal list should reflect changes made to the original list",
                Arrays.asList("first", "second", "third"), retrievedList);
    }
}
