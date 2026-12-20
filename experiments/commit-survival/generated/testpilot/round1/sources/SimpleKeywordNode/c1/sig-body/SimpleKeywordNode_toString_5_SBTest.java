package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import ch.qos.logback.core.pattern.parser.FormatInfo;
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
        // Mock FormatInfo so its toString() returns a predictable value.
        FormatInfo mockFormatInfo = Mockito.mock(FormatInfo.class);
        Mockito.when(mockFormatInfo.toString()).thenReturn("FMT");

        // Mock a next node – printNext() will delegate to its toString().
        SimpleKeywordNode mockNext = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(mockNext.toString()).thenReturn("NEXT");

        // -----------------------------------------------------------------
        // 1) optionList == null
        // -----------------------------------------------------------------
        SimpleKeywordNode nodeNoOptions = new SimpleKeywordNode("myValue");

        // Inject the mocked FormatInfo.
        Field fmtField = SimpleKeywordNode.class.getDeclaredField("formatInfo");
        fmtField.setAccessible(true);
        fmtField.set(nodeNoOptions, mockFormatInfo);

        // Inject the mocked next node.
        Field nextField = SimpleKeywordNode.class.getSuperclass().getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(nodeNoOptions, mockNext);

        // Verify the string representation.
        String expectedNoOptions = "KeyWord(myValue,FMT)NEXT";
        assertEquals(expectedNoOptions, nodeNoOptions.toString());

        // -----------------------------------------------------------------
        // 2) optionList != null
        // -----------------------------------------------------------------
        SimpleKeywordNode nodeWithOptions = new SimpleKeywordNode("myValue");

        // Inject the same mocked FormatInfo.
        fmtField.set(nodeWithOptions, mockFormatInfo);

        // Set a non‑null option list.
        List<String> options = Arrays.asList("opt1", "opt2");
        Field optField = SimpleKeywordNode.class.getDeclaredField("optionList");
        optField.setAccessible(true);
        optField.set(nodeWithOptions, options);

        // Inject the mocked next node again.
        nextField.set(nodeWithOptions, mockNext);

        // Expected format: "KeyWord(value, formatInfo,optionList)NEXT"
        // Note the exact commas and spaces as defined in SimpleKeywordNode#toString().
        String expectedWithOptions = "KeyWord(myValue, FMT,[opt1, opt2])NEXT";
        assertEquals(expectedWithOptions, nodeWithOptions.toString());
    }
}
