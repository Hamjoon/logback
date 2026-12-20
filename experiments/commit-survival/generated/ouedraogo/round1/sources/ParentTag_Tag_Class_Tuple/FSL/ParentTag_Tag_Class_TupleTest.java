package ch.qos.logback.core.joran.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.util.ParentTag_Tag_Class_Tuple;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParentTag_Tag_Class_TupleTest {

    /**
     * Verify that the constructor correctly assigns the three fields
     * when all arguments are non‑null.
     */
    @Test
    public void testConstructorAssignsValues() {
        String parent = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.ConsoleAppender";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        assertEquals("parentTag field should match constructor argument", parent, tuple.parentTag);
        assertEquals("tag field should match constructor argument", tag, tuple.tag);
        assertEquals("className field should match constructor argument", className, tuple.className);
    }

    /**
     * The class does not perform null‑checks, so null values must be
     * stored unchanged. This test confirms that behaviour.
     */
    @Test
    public void testConstructorWithNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);
    }

    /**
     * The {@code toString()} implementation must contain the class name
     * and the three field values in the exact order defined in the source.
     */
    @Test
    public void testToStringWithNonNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "parent", "child", "com.example.MyClass");

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=child, className=com.example.MyClass]";
        assertEquals("toString() should match the expected format", expected, tuple.toString());
    }

    /**
     * When any field is {@code null}, {@code toString()} should embed the
     * literal string {@code "null"} for that placeholder.
     */
    @Test
    public void testToStringWithNullFields() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                null, "tagOnly", null);

        String result = tuple.toString();

        // Verify the overall structure and the presence of the word "null"
        assertThat(result, startsWith("ParentTag_Tag_Class_Tuple [parentTag=null"));
        assertThat(result, containsString("tag=tagOnly"));
        assertThat(result, endsWith("className=null]"));
    }

    /**
     * Two distinct instances that contain the same data are *not* equal
     * because {@code ParentTag_Tag_Class_Tuple} does not override {@code equals}.
     */
    @Test
    public void testObjectEqualityIsDefault() {
        ParentTag_Tag_Class_Tuple first = new ParentTag_Tag_Class_Tuple("p", "t", "c");
        ParentTag_Tag_Class_Tuple second = new ParentTag_Tag_Class_Tuple("p", "t", "c");

        // Identity check – they are different objects
        assertNotSame("Different instances should not be the same object", first, second);
        // Default Object.equals -> should be false
        assertFalse("Default equals should return false for different instances", first.equals(second));
    }

    /**
     * The default {@code hashCode()} is inherited from {@code Object};
     * therefore two objects with identical content will most likely have
     * different hash codes. This test asserts that behaviour.
     */
    @Test
    public void testHashCodeIsObjectIdentityBased() {
        ParentTag_Tag_Class_Tuple a = new ParentTag_Tag_Class_Tuple("a", "b", "c");
        ParentTag_Tag_Class_Tuple b = new ParentTag_Tag_Class_Tuple("a", "b", "c");

        // It's possible (though extremely unlikely) for two distinct objects to have the same hash code.
        // The test guards against the common case where they differ.
        assertNotEquals("Hash codes should differ for distinct instances with same content", a.hashCode(), b.hashCode());
    }

    /**
     * Edge case: empty strings should be preserved and appear correctly
     * in the {@code toString()} output.
     */
    @Test
    public void testEmptyStringFields() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("", "", "");

        assertEquals("Empty parentTag should be stored as empty string", "", tuple.parentTag);
        assertEquals("Empty tag should be stored as empty string", "", tuple.tag);
        assertEquals("Empty className should be stored as empty string", "", tuple.className);

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=, tag=, className=]";
        assertEquals("toString() must reflect empty strings correctly", expected, tuple.toString());
    }
}
