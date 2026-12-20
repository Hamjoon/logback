package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParentTag_Tag_Class_TupleTest {

    /**
     * List of public methods (including constructors) in ParentTag_Tag_Class_Tuple:
     *   - ParentTag_Tag_Class_Tuple(String parentTag, String tag, String className)
     *   - String toString()
     */

    /** 
     * Basic test that the constructor correctly assigns the public final fields.
     */
    @Test
    public void testConstructorAssignsFields() {
        String parent = "configuration";
        String tag = "appender";
        String clazz = "ch.qos.logback.core.AppenderBase";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, clazz);

        assertEquals("parentTag field not set correctly", parent, tuple.parentTag);
        assertEquals("tag field not set correctly", tag, tuple.tag);
        assertEquals("className field not set correctly", clazz, tuple.className);
    }

    /**
     * Test the normal behaviour of {@code toString()} with typical non‑null values.
     */
    @Test
    public void testToStringNormal() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", "child", "my.ClassName");

        String result = tuple.toString();

        // Expected exact format
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=child, className=my.ClassName]";
        assertEquals("toString() did not produce the expected format", expected, result);

        // Also verify that each component appears in the string (redundant but illustrative)
        assertThat(result, both(containsString("parentTag=parent"))
                             .and(containsString("tag=child"))
                             .and(containsString("className=my.ClassName")));
    }

    /**
     * Edge‑case test: constructor arguments are {@code null}. The class does not
     * validate inputs, so fields should hold {@code null} and {@code toString()}
     * should gracefully handle them (Java string concatenation prints \"null\").
     */
    @Test
    public void testConstructorAndToStringWithNulls() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);

        String result = tuple.toString();

        // Expected representation when all fields are null
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";
        assertEquals("toString() with null fields did not match expected format", expected, result);
    }

    /**
     * Edge‑case test: empty strings and strings containing whitespace or special characters.
     * Confirms that the constructor stores the exact values and that {@code toString()}
     * reflects them without alteration.
     */
    @Test
    public void testEmptyAndSpecialStrings() {
        String parent = "";
        String tag = "   \t\n"; // whitespace characters
        String clazz = "com.example.Special$Inner-Class";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, clazz);

        assertEquals("Empty parentTag not stored correctly", parent, tuple.parentTag);
        assertEquals("Whitespace tag not stored correctly", tag, tuple.tag);
        assertEquals("Special className not stored correctly", clazz, tuple.className);

        String result = tuple.toString();
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=, tag=   \t\n, className=com.example.Special$Inner-Class]";
        assertEquals("toString() with empty/special strings did not match expected format", expected, result);
    }

    /**
     * Edge‑case test: very long strings (e.g., >10,000 characters) to ensure no
     * unexpected truncation or performance issues in the constructor or {@code toString()}.
     */
    @Test
    public void testVeryLongStrings() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 15000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(longString, longString, longString);

        assertEquals("Long parentTag not stored correctly", longString, tuple.parentTag);
        assertEquals("Long tag not stored correctly", longString, tuple.tag);
        assertEquals("Long className not stored correctly", longString, tuple.className);

        String result = tuple.toString();

        // Verify that the result starts and ends with the expected delimiters and contains the long content
        assertTrue("toString() should start with class name prefix", result.startsWith("ParentTag_Tag_Class_Tuple ["));
        assertTrue("toString() should contain the long parentTag", result.contains("parentTag=" + longString));
        assertTrue("toString() should contain the long tag", result.contains(", tag=" + longString));
        assertTrue("toString() should contain the long className", result.contains(", className=" + longString));
        assertTrue("toString() should end with closing bracket", result.endsWith("]"));
    }
}
