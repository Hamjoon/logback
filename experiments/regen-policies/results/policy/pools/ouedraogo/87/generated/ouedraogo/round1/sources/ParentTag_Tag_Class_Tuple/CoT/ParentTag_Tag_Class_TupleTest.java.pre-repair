package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParentTag_Tag_Class_TupleTest {

    /** 
     * Verify that the constructor correctly assigns the three fields.
     */
    @Test
    public void testConstructorAssignsFields() {
        String parent = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.AppenderBase";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        assertEquals("parentTag should be set by constructor", parent, tuple.parentTag);
        assertEquals("tag should be set by constructor", tag, tuple.tag);
        assertEquals("className should be set by constructor", className, tuple.className);
    }

    /**
     * Verify the {@code toString()} output for a typical, non‑null instance.
     */
    @Test
    public void testToStringTypicalValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("p", "t", "c");
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=p, tag=t, className=c]";
        assertEquals("toString should match the defined format", expected, tuple.toString());
    }

    /**
     * Edge case: all constructor arguments are {@code null}.
     * The class does not guard against nulls, so the fields should contain null
     * and {@code toString()} should render the literal string “null”.
     */
    @Test
    public void testNullArguments() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";
        assertEquals("toString must handle null fields gracefully", expected, tuple.toString());
    }

    /**
     * Edge case: empty strings for all fields.
     */
    @Test
    public void testEmptyStrings() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("", "", "");

        assertEquals("parentTag should be empty string", "", tuple.parentTag);
        assertEquals("tag should be empty string", "", tuple.tag);
        assertEquals("className should be empty string", "", tuple.className);

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=, tag=, className=]";
        assertEquals("toString should correctly display empty strings", expected, tuple.toString());
    }

    /**
     * Edge case: very long strings (greater than typical line length).
     */
    @Test
    public void testLongStrings() {
        String longParent = new String(new char[200]).replace('\0', 'p');
        String longTag = new String(new char[200]).replace('\0', 't');
        String longClass = new String(new char[200]).replace('\0', 'c');

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(longParent, longTag, longClass);

        assertEquals(longParent, tuple.parentTag);
        assertEquals(longTag, tuple.tag);
        assertEquals(longClass, tuple.className);

        String toString = tuple.toString();
        // Verify that the toString contains the prefixes and the long values
        assertThat(toString, startsWith("ParentTag_Tag_Class_Tuple [parentTag="));
        assertThat(toString, containsString(", tag="));
        assertThat(toString, containsString(", className="));
        assertThat(toString, endsWith("]"));
        // Spot‑check a fragment of each long value to ensure they are present
        assertThat(toString, containsString(longParent.substring(0, 10)));
        assertThat(toString, containsString(longTag.substring(0, 10)));
        assertThat(toString, containsString(longClass.substring(0, 10)));
    }

    /**
     * Verify that two distinct instances with identical field values produce
     * identical {@code toString()} output but are not the same object.
     */
    @Test
    public void testEqualityOfToStringForDifferentInstances() {
        ParentTag_Tag_Class_Tuple tuple1 = new ParentTag_Tag_Class_Tuple("a", "b", "c");
        ParentTag_Tag_Class_Tuple tuple2 = new ParentTag_Tag_Class_Tuple("a", "b", "c");

        assertNotSame("Instances must be different objects", tuple1, tuple2);
        assertEquals("toString should be identical for equal content", tuple1.toString(), tuple2.toString());
    }

    /**
     * Verify that the fields are immutable (final) by attempting to reassign
     * through reflection – this should fail with an IllegalAccessException
     * or IllegalArgumentException, confirming the design intent.
     */
    @Test
    public void testFieldsAreFinal() throws Exception {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("x", "y", "z");
        java.lang.reflect.Field field = ParentTag_Tag_Class_Tuple.class.getDeclaredField("parentTag");
        field.setAccessible(true);
        try {
            field.set(tuple, "newParent");
            fail("Attempting to modify a final field should throw IllegalAccessException or IllegalArgumentException");
        } catch (IllegalAccessException | IllegalArgumentException e) {
            // Expected – the field is final
        }
    }
}
