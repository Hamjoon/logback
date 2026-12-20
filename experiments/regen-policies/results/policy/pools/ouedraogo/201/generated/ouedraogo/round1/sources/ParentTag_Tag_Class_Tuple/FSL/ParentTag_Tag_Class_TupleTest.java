package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParentTag_Tag_Class_TupleTest {

    @Test
    public void testConstructorAssignsFields() {
        String parent = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.ConsoleAppender";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        assertEquals("Parent tag should be assigned correctly", parent, tuple.parentTag);
        assertEquals("Tag should be assigned correctly", tag, tuple.tag);
        assertEquals("Class name should be assigned correctly", className, tuple.className);
    }

    @Test
    public void testConstructorHandlesNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);
    }

    @Test
    public void testToStringWithNonNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "configuration",
                "appender",
                "ch.qos.logback.core.ConsoleAppender"
        );

        String result = tuple.toString();

        // Expected format: ParentTag_Tag_Class_Tuple [parentTag=..., tag=..., className=...]
        assertThat(result, startsWith("ParentTag_Tag_Class_Tuple ["));
        assertThat(result, containsString("parentTag=configuration"));
        assertThat(result, containsString("tag=appender"));
        assertThat(result, containsString("className=ch.qos.logback.core.ConsoleAppender"));
        assertThat(result, endsWith("]"));
    }

    @Test
    public void testToStringWithNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, "tagOnly", null);

        String result = tuple.toString();

        assertThat(result, startsWith("ParentTag_Tag_Class_Tuple ["));
        assertThat(result, containsString("parentTag=null"));
        assertThat(result, containsString("tag=tagOnly"));
        assertThat(result, containsString("className=null"));
        assertThat(result, endsWith("]"));
    }

    @Test
    public void testToStringWithEmptyStrings() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("", "", "");

        String result = tuple.toString();

        assertThat(result, containsString("parentTag="));
        assertThat(result, containsString("tag="));
        assertThat(result, containsString("className="));
        // Ensure that the string does not contain the literal "null"
        assertThat(result, not(containsString("null")));
    }

    @Test
    public void testEqualityIsReferenceBased() {
        ParentTag_Tag_Class_Tuple tuple1 = new ParentTag_Tag_Class_Tuple("a", "b", "c");
        ParentTag_Tag_Class_Tuple tuple2 = new ParentTag_Tag_Class_Tuple("a", "b", "c");

        // The class does not override equals(), so reference equality is expected
        assertNotEquals("Different instances should not be equal by default", tuple1, tuple2);
        assertTrue("Same reference should be equal", tuple1 == tuple1);
    }
}
