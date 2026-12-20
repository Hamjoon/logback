package ch.qos.logback.core.joran.util;

// required imports
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ParentTag_Tag_Class_TupleTest {

    // -----------------------------------------------------------------
    // Basic constructor test – happy path
    // -----------------------------------------------------------------
    @Test
    public void constructor_assignsAllFieldsCorrectly() {
        String parent = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.ConsoleAppender";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        assertEquals("parentTag field should match constructor argument", parent, tuple.parentTag);
        assertEquals("tag field should match constructor argument", tag, tuple.tag);
        assertEquals("className field should match constructor argument", className, tuple.className);
    }

    // -----------------------------------------------------------------
    // Basic toString test – happy path
    // -----------------------------------------------------------------
    @Test
    public void toStringProducesExpectedFormat() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", "child", "my.Class");

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=child, className=my.Class]";
        assertEquals("toString should follow the documented format", expected, tuple.toString());
    }

    // -----------------------------------------------------------------
    // Edge case: all arguments null
    // -----------------------------------------------------------------
    @Test
    public void constructorAllowsAllNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);
    }

    @Test
    public void toStringHandlesAllNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";
        assertEquals("toString must render null fields as the literal \"null\"", expected, tuple.toString());
    }

    // -----------------------------------------------------------------
    // Edge case: single null arguments
    // -----------------------------------------------------------------
    @Test
    public void constructorAllowsNullParentTag() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, "tag", "class");
        assertNull(tuple.parentTag);
        assertEquals("tag", tuple.tag);
        assertEquals("class", tuple.className);
    }

    @Test
    public void toStringHandlesNullParentTag() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, "tag", "class");
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=tag, className=class]";
        assertEquals(expected, tuple.toString());
    }

    @Test
    public void constructorAllowsNullTag() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", null, "class");
        assertEquals("parent", tuple.parentTag);
        assertNull(tuple.tag);
        assertEquals("class", tuple.className);
    }

    @Test
    public void toStringHandlesNullTag() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", null, "class");
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=null, className=class]";
        assertEquals(expected, tuple.toString());
    }

    @Test
    public void constructorAllowsNullClassName() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", "tag", null);
        assertEquals("parent", tuple.parentTag);
        assertEquals("tag", tuple.tag);
        assertNull(tuple.className);
    }

    @Test
    public void toStringHandlesNullClassName() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", "tag", null);
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=tag, className=null]";
        assertEquals(expected, tuple.toString());
    }

    // -----------------------------------------------------------------
    // Edge case: empty strings
    // -----------------------------------------------------------------
    @Test
    public void constructorAcceptsEmptyStrings() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("", "", "");
        assertEquals("", tuple.parentTag);
        assertEquals("", tuple.tag);
        assertEquals("", tuple.className);
    }

    @Test
    public void toStringHandlesEmptyStrings() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("", "", "");
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=, tag=, className=]";
        assertEquals(expected, tuple.toString());
    }

    // -----------------------------------------------------------------
    // Edge case: very long strings
    // -----------------------------------------------------------------
    @Test
    public void constructorHandlesVeryLongStrings() {
        String longStr = new String(new char[5000]).replace('\0', 'x'); // 5 000 'x'
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(longStr, longStr, longStr);
        assertEquals(longStr, tuple.parentTag);
        assertEquals(longStr, tuple.tag);
        assertEquals(longStr, tuple.className);
    }

    @Test
    public void toStringHandlesVeryLongStrings() {
        String longStr = new String(new char[2000]).replace('\0', 'y'); // 2 000 'y'
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(longStr, longStr, longStr);
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=" + longStr +
                          ", tag=" + longStr +
                          ", className=" + longStr + "]";
        assertEquals(expected, tuple.toString());
    }

}
