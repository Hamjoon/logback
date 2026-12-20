package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ParentTag_Tag_Class_TupleTest {

    /**
     * Verify that the constructor correctly assigns the values to the public final fields.
     */
    @Test
    public void testConstructorAssignsFields() {
        String parent = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.ConsoleAppender";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        assertEquals("parentTag should be assigned", parent, tuple.parentTag);
        assertEquals("tag should be assigned", tag, tuple.tag);
        assertEquals("className should be assigned", className, tuple.className);
    }

    /**
     * Verify that the {@code toString()} method returns the expected format when all fields are non‑null.
     */
    @Test
    public void testToStringWithAllValuesPresent() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "configuration", "appender", "ch.qos.logback.core.ConsoleAppender");

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=configuration, tag=appender, className=ch.qos.logback.core.ConsoleAppender]";
        assertEquals("toString should match the exact format", expected, tuple.toString());
    }

    /**
     * Verify that {@code toString()} gracefully handles {@code null} values.
     * The expected format should contain the literal string {@code "null"} for any null field.
     */
    @Test
    public void testToStringWithNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";
        assertEquals("toString should represent null fields as the string \"null\"", expected, tuple.toString());
    }

    /**
     * Ensure that two different instances with identical data produce identical {@code toString()}
     * outputs, even though they are distinct objects (no overridden {@code equals()}).
     */
    @Test
    public void testToStringConsistencyBetweenInstances() {
        ParentTag_Tag_Class_Tuple first = new ParentTag_Tag_Class_Tuple("parent", "tag", "class");
        ParentTag_Tag_Class_Tuple second = new ParentTag_Tag_Class_Tuple("parent", "tag", "class");

        assertThat(first.toString(), is(equalTo(second.toString())));
        assertNotSame("Instances should be different objects", first, second);
    }

    /**
     * Confirm that the fields are indeed {@code final} by attempting to reflectively modify them.
     * The test expects an {@code IllegalAccessException} or {@code IllegalArgumentException}
     * because final fields cannot be changed after construction.
     */
    @Test(expected = IllegalAccessException.class)
    public void testFieldsAreFinal() throws Exception {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("p", "t", "c");
        java.lang.reflect.Field field = ParentTag_Tag_Class_Tuple.class.getField("parentTag");
        field.setAccessible(true);
        field.set(tuple, "newParent"); // should fail because the field is final
    }
}
