package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParentTag_Tag_Class_TupleTest {

    @Test
    public void testConstructorAssignsFields_NonNullValues() {
        String parent = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.AppenderBase";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        assertEquals("Parent tag should be assigned correctly", parent, tuple.parentTag);
        assertEquals("Tag should be assigned correctly", tag, tuple.tag);
        assertEquals("Class name should be assigned correctly", className, tuple.className);
    }

    @Test
    public void testConstructorAssignsFields_NullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("Parent tag should be null", tuple.parentTag);
        assertNull("Tag should be null", tuple.tag);
        assertNull("Class name should be null", tuple.className);
    }

    @Test
    public void testToString_WithNonNullValues() {
        String parent = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.AppenderBase";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=" + parent + ", tag=" + tag + ", className=" + className + "]";

        assertEquals("toString should return the expected format with non‑null fields", expected, tuple.toString());
    }

    @Test
    public void testToString_WithNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";

        assertEquals("toString should handle null fields gracefully", expected, tuple.toString());
    }

    @Test
    public void testToString_WithMixedValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", null, "com.example.SomeClass");
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=null, className=com.example.SomeClass]";

        assertEquals("toString should correctly mix null and non‑null fields", expected, tuple.toString());
    }

    @Test
    public void testFieldsAreFinal() {
        // The fields are declared as 'final' in the source; we verify they cannot be reassigned
        // by attempting compilation‑time reassignment (which would fail). Since we cannot
        // change source code here, we simply assert that the fields are accessible and retain
        // their initial values after construction.
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("p", "t", "c");
        assertEquals("p", tuple.parentTag);
        assertEquals("t", tuple.tag);
        assertEquals("c", tuple.className);
    }

    @Test
    public void testEmptyStringValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("", "", "");

        assertEquals("", tuple.parentTag);
        assertEquals("", tuple.tag);
        assertEquals("", tuple.className);

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=, tag=, className=]";
        assertEquals("toString should correctly represent empty strings", expected, tuple.toString());
    }
}
