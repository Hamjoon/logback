package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SimpleKeywordNode#setOptions(java.util.List)}.
 *
 * The original test used a non‑existent {@code getOptionList()} method.
 * This version accesses the internal {@code optionList} field via reflection,
 * which is the only way to observe the effect of {@code setOptions} without
 * changing the production code.
 */
public class SimpleKeywordNode_setOptions_2_STest {

    /**
     * Retrieves the {@code optionList} field from a {@link SimpleKeywordNode}
     * instance using reflection.
     *
     * @param node the node whose option list should be read
     * @return the list stored inside the node, or {@code null} if the field is {@code null}
     * @throws RuntimeException if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static List<String> getOptionListViaReflection(SimpleKeywordNode node) {
        try {
            Field field = SimpleKeywordNode.class.getDeclaredField("optionList");
            field.setAccessible(true);
            return (List<String>) field.get(node);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access optionList field", e);
        }
    }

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
        List<String> storedOptions = getOptionListViaReflection(node);
        assertSame("The options list should be stored by reference", originalOptions, storedOptions);

        // mutating the original list must be reflected in the node's view
        originalOptions.add("opt3");
        storedOptions = getOptionListViaReflection(node);
        assertEquals("The node should see the added option", 3, storedOptions.size());
        assertEquals("The third option should be 'opt3'", "opt3", storedOptions.get(2));

        // setting a null list should clear the stored options
        node.setOptions(null);
        storedOptions = getOptionListViaReflection(node);
        assertNull("Options should be null after setting null", storedOptions);
    }
}
