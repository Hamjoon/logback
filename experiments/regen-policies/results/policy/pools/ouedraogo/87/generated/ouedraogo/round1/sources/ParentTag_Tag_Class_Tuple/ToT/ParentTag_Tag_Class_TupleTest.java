package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParentTag_Tag_Class_TupleTest {

    /**
     * Verify that the constructor correctly assigns the provided values
     * to the public final fields.
     */
    @Test
    public void constructorAssignsFieldsCorrectly() {
        String parent = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.AppenderBase";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        assertEquals("parentTag should be set by constructor", parent, tuple.parentTag);
        assertEquals("tag should be set by constructor", tag, tuple.tag);
        assertEquals("className should be set by constructor", className, tuple.className);
    }

    /**
     * The class does not perform any null‑checking, so null values must be accepted.
     * This test ensures that null arguments are stored unchanged and that
     * {@code toString()} reflects the nulls appropriately.
     */
    @Test
    public void constructorAcceptsNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";
        assertEquals("toString should include literal \"null\" for null fields", expected, tuple.toString());
    }

    /**
     * Verify the exact format of {@code toString()} for a typical (non‑null) instance.
     * The format is part of the public contract because it is used in log messages.
     */
    @Test
    public void toStringProducesExpectedFormat() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", "child", "com.example.Foo");

        String result = tuple.toString();

        // Basic structure check using Hamcrest for readability
        assertThat("toString should start with class name", result, startsWith("ParentTag_Tag_Class_Tuple ["));
        assertThat(result, containsString("parentTag=parent"));
        assertThat(result, containsString("tag=child"));
        assertThat(result, containsString("className=com.example.Foo"));
        assertThat(result, endsWith("]"));

        // Full exact match for confidence
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=child, className=com.example.Foo]";
        assertEquals("Exact toString representation should match expected format", expected, result);
    }

    /**
     * Because the class does not override {@code equals()} or {@code hashCode()},
     * two distinct objects with identical field values must not be considered equal.
     * This test confirms the default {@code Object.equals()} behaviour.
     */
    @Test
    public void equalsIsObjectIdentity() {
        ParentTag_Tag_Class_Tuple a = new ParentTag_Tag_Class_Tuple("p", "t", "c");
        ParentTag_Tag_Class_Tuple b = new ParentTag_Tag_Class_Tuple("p", "t", "c");

        assertNotSame("Instances should be different objects", a, b);
        assertFalse("Default equals should be based on identity, not field values", a.equals(b));
        assertTrue("An object must be equal to itself", a.equals(a));
    }

    /**
     * The fields are declared {@code public final}. Attempting to modify them via reflection
     * should fail with an {@code IllegalAccessException} or {@code IllegalArgumentException},
     * confirming the immutability contract.
     */
    @Test
    public void fieldsAreImmutable() throws Exception {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("origParent", "origTag", "origClass");

        try {
            java.lang.reflect.Field f = ParentTag_Tag_Class_Tuple.class.getField("parentTag");
            f.setAccessible(true);
            f.set(tuple, "newParent");
            fail("Modifying a final field should throw an exception");
        } catch (IllegalAccessException | IllegalArgumentException expected) {
            // Expected path – the field is immutable
        }
    }
}
