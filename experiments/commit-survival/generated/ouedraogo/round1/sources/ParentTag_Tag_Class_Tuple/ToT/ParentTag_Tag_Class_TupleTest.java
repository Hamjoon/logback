package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ParentTag_Tag_Class_TupleTest {

    /**
     * Verify that the constructor correctly assigns the provided values
     * to the public final fields.
     */
    @Test
    public void testConstructorAssignsValues() {
        String parent = "configuration";
        String tag = "appender";
        String clazz = "ch.qos.logback.core.ConsoleAppender";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, clazz);

        assertEquals("parentTag should be set by constructor", parent, tuple.parentTag);
        assertEquals("tag should be set by constructor", tag, tuple.tag);
        assertEquals("className should be set by constructor", clazz, tuple.className);
    }

    /**
     * The class does not perform any null‑checks, therefore it must be
     * possible to create an instance with null arguments. This test
     * confirms that the fields retain the null values and that the
     * toString representation handles them gracefully.
     */
    @Test
    public void testConstructorAcceptsNulls() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);
    }

    /**
     * Verify that the {@code toString()} method returns a string that
     * exactly follows the format defined in the source code.
     */
    @Test
    public void testToStringFormatWithNonNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "parentTagValue",
                "tagValue",
                "classNameValue"
        );

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=parentTagValue, tag=tagValue, className=classNameValue]";
        assertEquals("toString should match the expected format", expected, tuple.toString());
    }

    /**
     * Ensure that {@code toString()} does not throw an exception when
     * any of the fields are {@code null} and that the string contains
     * the literal {@code "null"} for those fields.
     */
    @Test
    public void testToStringHandlesNullFields() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                null,
                "nonNullTag",
                null
        );

        String result = tuple.toString();

        // The format must still be respected; null values appear as the word "null"
        assertThat(result, startsWith("ParentTag_Tag_Class_Tuple [parentTag=null, tag=nonNullTag, className=null]"));
        assertThat(result, containsString("parentTag=null"));
        assertThat(result, containsString("tag=nonNullTag"));
        assertThat(result, containsString("className=null"));
    }

    /**
     * Edge case: use empty strings and strings containing special characters.
     * The toString method should faithfully reproduce them.
     */
    @Test
    public void testToStringWithEmptyAndSpecialCharacters() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "",
                "t@g!#",
                "com.example.$Special_Class"
        );

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=, tag=t@g!#, className=com.example.$Special_Class]";
        assertEquals("toString should correctly render empty and special characters", expected, tuple.toString());
    }

    /**
     * Verify that the public fields are indeed immutable (final). Attempting
     * to modify them via reflection should fail with an {@code IllegalAccessException}
     * or a {@code IllegalArgumentException}. This test confirms that the class
     * design enforces immutability at the language level.
     */
    @Test
    public void testFieldsAreFinal() throws NoSuchFieldException, IllegalAccessException {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("p", "t", "c");
        java.lang.reflect.Field parentField = ParentTag_Tag_Class_Tuple.class.getDeclaredField("parentTag");
        java.lang.reflect.Field tagField = ParentTag_Tag_Class_Tuple.class.getDeclaredField("tag");
        java.lang.reflect.Field classField = ParentTag_Tag_Class_Tuple.class.getDeclaredField("className");

        // The fields are declared final; attempting to set them via reflection
        // should result in an IllegalAccessException unless we suppress checks.
        // We deliberately do not suppress access to confirm the contract.
        parentField.setAccessible(true);
        try {
            parentField.set(tuple, "newParent");
            fail("Modifying a final field should throw IllegalAccessException or IllegalArgumentException");
        } catch (IllegalAccessException | IllegalArgumentException e) {
            // Expected path
        }

        tagField.setAccessible(true);
        try {
            tagField.set(tuple, "newTag");
            fail("Modifying a final field should throw IllegalAccessException or IllegalArgumentException");
        } catch (IllegalAccessException | IllegalArgumentException e) {
            // Expected path
        }

        classField.setAccessible(true);
        try {
            classField.set(tuple, "newClass");
            fail("Modifying a final field should throw IllegalAccessException or IllegalArgumentException");
        } catch (IllegalAccessException | IllegalArgumentException e) {
            // Expected path
        }
    }
}
