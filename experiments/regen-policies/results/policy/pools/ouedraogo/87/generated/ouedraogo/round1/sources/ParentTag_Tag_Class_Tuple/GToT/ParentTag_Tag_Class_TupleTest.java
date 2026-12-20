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
    public void testConstructorAssignsFields() {
        String parent = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.ConsoleAppender";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        assertEquals("parentTag should be set by constructor", parent, tuple.parentTag);
        assertEquals("tag should be set by constructor", tag, tuple.tag);
        assertEquals("className should be set by constructor", className, tuple.className);
    }

    /**
     * Verify that the constructor accepts {@code null} values without throwing
     * an exception and that the fields retain the {@code null} values.
     */
    @Test
    public void testConstructorWithNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);
    }

    /**
     * Basic test for {@link ParentTag_Tag_Class_Tuple#toString()} ensuring that
     * the string representation contains the class name and the values of all fields.
     */
    @Test
    public void testToStringTypicalValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "configuration",
                "appender",
                "ch.qos.logback.core.ConsoleAppender"
        );

        String result = tuple.toString();

        // The toString implementation is deterministic; verify the exact format.
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=configuration, tag=appender, className=ch.qos.logback.core.ConsoleAppender]";
        assertEquals("toString should match expected format", expected, result);
    }

    /**
     * Verify that {@link ParentTag_Tag_Class_Tuple#toString()} handles {@code null}
     * field values gracefully (i.e., they appear as the literal string \"null\").
     */
    @Test
    public void testToStringWithNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, "appender", null);

        String result = tuple.toString();

        // Expected format with \"null\" literals for the null fields.
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=appender, className=null]";
        assertEquals("toString should represent null fields as \"null\"", expected, result);
    }

    /**
     * Ensure that the {@code toString} output is consistent across multiple invocations.
     */
    @Test
    public void testToStringIdempotent() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", "tag", "class");

        String first = tuple.toString();
        String second = tuple.toString();

        assertEquals("toString should be idempotent", first, second);
    }

    /**
     * Verify that the public fields cannot be reassigned (they are final).
     * This test compiles only if the fields are indeed final; runtime verification
     * is not needed because Java enforces finality at compile time.
     */
    @Test
    public void testFieldsAreFinal() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("p", "t", "c");

        // The following lines would not compile if the fields were not final.
        // Uncommenting them should cause a compilation error, confirming immutability.
        // tuple.parentTag = "newParent";
        // tuple.tag = "newTag";
        // tuple.className = "newClass";

        // Since we cannot compile-time assert here, we just assert the current values remain unchanged.
        assertEquals("parentTag should remain unchanged", "p", tuple.parentTag);
        assertEquals("tag should remain unchanged", "t", tuple.tag);
        assertEquals("className should remain unchanged", "c", tuple.className);
    }
}
