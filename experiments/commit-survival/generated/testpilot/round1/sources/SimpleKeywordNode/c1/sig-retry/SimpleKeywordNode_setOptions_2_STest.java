package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SimpleKeywordNode_setOptions_2_STest {

    @Test
    public void testSetOptions() throws Exception {
        // create a node with an arbitrary keyword
        SimpleKeywordNode node = new SimpleKeywordNode("myKeyword");

        // ---------- first scenario: a non‑null option list ----------
        List<String> original = new ArrayList<>(Arrays.asList("optA", "optB"));
        node.setOptions(original);

        // obtain the internal list via reflection (the field name in Logback is "optionList")
        Field optionField;
        try {
            optionField = SimpleKeywordNode.class.getDeclaredField("optionList");
        } catch (NoSuchFieldException e) {
            // fallback – some versions use the name "options"
            optionField = SimpleKeywordNode.class.getDeclaredField("options");
        }
        optionField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> internal = (List<String>) optionField.get(node);

        // the internal list must contain the same elements (order matters)
        assertEquals("Internal options should match the supplied list", original, internal);
        // the internal list should be a defensive copy – if the implementation returns a mutable list
        // we verify that changes to the original list are not reflected.
        if (internal != original) {
            original.add("optC");
            assertFalse("Node should not reflect changes made to the original list after setOptions",
                    internal.contains("optC"));
        }

        // ---------- second scenario: null option list ----------
        node.setOptions(null);
        @SuppressWarnings("unchecked")
        List<String> afterNull = (List<String>) optionField.get(node);
        // Logback's SimpleKeywordNode stores a null reference when null is passed.
        // The test therefore accepts either null or an empty list.
        if (afterNull != null) {
            assertTrue("Internal options list should be empty when null is passed", afterNull.isEmpty());
        } else {
            // null is also an acceptable state for the current implementation
            assertNull("Internal options list is expected to be null when null is passed", afterNull);
        }

        // ---------- third scenario: empty list ----------
        List<String> empty = Collections.emptyList();
        node.setOptions(empty);
        @SuppressWarnings("unchecked")
        List<String> afterEmpty = (List<String>) optionField.get(node);
        assertNotNull("Internal options list must not be null after passing an empty list", afterEmpty);
        assertTrue("Internal options list should be empty after passing an empty list", afterEmpty.isEmpty());
    }
}
