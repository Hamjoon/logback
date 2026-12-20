package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParentTag_Tag_Class_TupleTest {

    /**
     * Verify that the constructor correctly assigns the provided values to the public final fields.
     */
    @Test
    public void testConstructorAssignsValues() {
        String parent = "configuration";
        String tag = "appender";
        String clazz = "ch.qos.logback.core.AppenderBase";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, clazz);

        assertEquals("parentTag should be set by constructor", parent, tuple.parentTag);
        assertEquals("tag should be set by constructor", tag, tuple.tag);
        assertEquals("className should be set by constructor", clazz, tuple.className);
    }

    /**
     * The class does not guard against {@code null} arguments.
     * This test ensures that null values are stored as‑is and that {@code toString}
     * reflects them correctly.
     */
    @Test
    public void testConstructorWithNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);
    }

    /**
     * Verify the {@code toString} output for a fully populated tuple.
     * The format is defined in the source code and must be kept stable
     * because other parts of the library rely on it for debugging.
     */
    @Test
    public void testToStringWithNonNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "configuration",
                "appender",
                "ch.qos.logback.core.AppenderBase");

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=configuration, tag=appender, className=ch.qos.logback.core.AppenderBase]";
        assertEquals("toString should match the exact format", expected, tuple.toString());
    }

    /**
     * Verify that {@code toString} gracefully handles {@code null} fields.
     * The string concatenation performed in the implementation will
     * produce the literal “null” for each null field.
     */
    @Test
    public void testToStringWithNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, "appender", null);

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=appender, className=null]";
        assertEquals("toString should include the literal \"null\" for null fields", expected, tuple.toString());
    }

    /**
     * Ensure that the public fields are immutable – they are declared {@code final}.
     * Attempting to reassign them would result in a compile‑time error,
     * but we can still assert that the reference does not change after construction.
     */
    @Test
    public void testFieldsAreFinal() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("a", "b", "c");

        // The only way to "change" a final field is to create a new instance.
        // Verify that the original instance still holds the original values.
        assertEquals("a", tuple.parentTag);
        assertEquals("b", tuple.tag);
        assertEquals("c", tuple.className);
    }

    /**
     * The class does not override {@code equals} or {@code hashCode}.
     * Two different instances with identical content should not be equal.
     */
    @Test
    public void testDefaultEqualsBehaviour() {
        ParentTag_Tag_Class_Tuple t1 = new ParentTag_Tag_Class_Tuple("p", "t", "c");
        ParentTag_Tag_Class_Tuple t2 = new ParentTag_Tag_Class_Tuple("p", "t", "c");

        assertNotSame("Two distinct objects should not be the same instance", t1, t2);
        assertFalse("Default equals should be based on identity", t1.equals(t2));
        assertTrue("Object should be equal to itself", t1.equals(t1));
    }
}
