package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SimpleKeywordNode#toString()}.
 */
public class SimpleKeywordNode_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // -----------------------------------------------------------------
        // Prepare common collaborators
        // -----------------------------------------------------------------
        // Mock a next node – its toString() will be used by SimpleKeywordNode.
        SimpleKeywordNode mockNext = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(mockNext.toString()).thenReturn("NEXT");

        // -----------------------------------------------------------------
        // 1) optionList == null, formatInfo == null
        // -----------------------------------------------------------------
        SimpleKeywordNode nodeNoOptions = new SimpleKeywordNode("myValue");

        // Inject the mocked next node (the 'next' field is declared in the
        // abstract superclass of SimpleKeywordNode).
        Field nextField = SimpleKeywordNode.class.getSuperclass().getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(nodeNoOptions, mockNext);

        // Verify the string representation when there are no formatInfo and
        // no optionList.
        String expectedNoOptions = "KeyWord(myValue)NEXT";
        assertEquals(expectedNoOptions, nodeNoOptions.toString());

        // -----------------------------------------------------------------
        // 2) optionList != null, formatInfo == null
        // -----------------------------------------------------------------
        SimpleKeywordNode nodeWithOptions = new SimpleKeywordNode("myValue");

        // Set a non‑null option list.
        List<String> options = Arrays.asList("opt1", "opt2");
        Field optField = SimpleKeywordNode.class.getDeclaredField("optionList");
        optField.setAccessible(true);
        optField.set(nodeWithOptions, options);

        // Inject the mocked next node again.
        nextField.set(nodeWithOptions, mockNext);

        // Expected format: "KeyWord(value, [opt1, opt2])NEXT"
        // The exact commas and spaces follow the implementation of
        // SimpleKeywordNode#toString().
        String expectedWithOptions = "KeyWord(myValue, [opt1, opt2])NEXT";
        assertEquals(expectedWithOptions, nodeWithOptions.toString());
    }
}
