package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link SimpleKeywordNode#toString()}.
 */
public class SimpleKeywordNode_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // Mock a FormatInfo whose toString() returns a predictable value.
        FormatInfo formatInfo = Mockito.mock(FormatInfo.class);
        Mockito.when(formatInfo.toString()).thenReturn("FI");

        // -----------------------------------------------------------------
        // Case 1: optionList == null
        // -----------------------------------------------------------------
        SimpleKeywordNode nodeWithoutOptions = instantiateNode("testValue", null, formatInfo);
        String expectedWithoutOptions = "KeyWord(testValue, FI)";
        assertEquals("toString() with null optionList should match expected format",
                expectedWithoutOptions, nodeWithoutOptions.toString());

        // -----------------------------------------------------------------
        // Case 2: optionList != null
        // -----------------------------------------------------------------
        List<String> options = Arrays.asList("opt1", "opt2");
        SimpleKeywordNode nodeWithOptions = instantiateNode("testValue", options, formatInfo);
        // Note the exact spacing as defined in SimpleKeywordNode#toString()
        String expectedWithOptions = "KeyWord(testValue, FI, " + options.toString() + ")";
        assertEquals("toString() with non‑null optionList should match expected format",
                expectedWithOptions, nodeWithOptions.toString());
    }

    /**
     * Helper that creates a {@link SimpleKeywordNode} instance via reflection.
     * The constructor signature in Logback is typically
     *   SimpleKeywordNode(String value, List<String> optionList, FormatInfo formatInfo)
     * but we defensively search for any compatible constructor.
     */
    private SimpleKeywordNode instantiateNode(String value,
                                              List<String> optionList,
                                              FormatInfo formatInfo) throws Exception {
        // Try the most common three‑arg constructor.
        try {
            Constructor<SimpleKeywordNode> ctor = SimpleKeywordNode.class
                    .getDeclaredConstructor(String.class, List.class, FormatInfo.class);
            ctor.setAccessible(true);
            return ctor.newInstance(value, optionList, formatInfo);
        } catch (NoSuchMethodException e) {
            // Fallback: try a no‑arg constructor and set fields via reflection.
            Constructor<SimpleKeywordNode> noArgCtor = SimpleKeywordNode.class
                    .getDeclaredConstructor();
            noArgCtor.setAccessible(true);
            SimpleKeywordNode node = noArgCtor.newInstance();

            // Set the private fields directly.
            java.lang.reflect.Field valueField = SimpleKeywordNode.class.getDeclaredField("value");
            valueField.setAccessible(true);
            valueField.set(node, value);

            java.lang.reflect.Field optionField = SimpleKeywordNode.class.getDeclaredField("optionList");
            optionField.setAccessible(true);
            optionField.set(node, optionList);

            java.lang.reflect.Field formatField = SimpleKeywordNode.class.getDeclaredField("formatInfo");
            formatField.setAccessible(true);
            formatField.set(node, formatInfo);

            // Ensure 'next' is null so printNext() contributes nothing.
            java.lang.reflect.Field nextField = SimpleKeywordNode.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(node, null);

            return node;
        }
    }
}
