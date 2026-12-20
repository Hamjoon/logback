package ch.qos.logback.core.joran.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.util.ParentTag_Tag_Class_Tuple;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 test suite for {@link ParentTag_Tag_Class_Tuple}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct assignment of constructor arguments to public final fields.</li>
 *   <li>Standard {@code toString()} output format.</li>
 *   <li>Edge‑case handling such as {@code null} and empty string arguments.</li>
 *   <li>Verification that the class does not throw unexpected exceptions.</li>
 * </ul>
 *
 * No mocking or external dependencies are required – the class under test is a simple data holder.
 */
public class ParentTag_Tag_Class_TupleTest {

    /**
     * Helper method to build the expected {@code toString()} representation.
     */
    private String expectedToString(String parentTag, String tag, String className) {
        return "ParentTag_Tag_Class_Tuple [parentTag=" + parentTag
                + ", tag=" + tag
                + ", className=" + className + "]";
    }

    /** 
     * Test that the constructor correctly assigns the provided values
     * to the public final fields.
     */
    @Test
    public void testConstructorAssignsValues() {
        String parent = "configuration";
        String child = "appender";
        String clazz = "ch.qos.logback.core.AppenderBase";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, child, clazz);

        assertEquals("parentTag should be assigned", parent, tuple.parentTag);
        assertEquals("tag should be assigned", child, tuple.tag);
        assertEquals("className should be assigned", clazz, tuple.className);
    }

    /**
     * Verify the standard {@code toString()} output when all fields are non‑null
     * and contain typical values.
     */
    @Test
    public void testToStringNormalValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "configuration", "appender", "ch.qos.logback.core.AppenderBase");

        String expected = expectedToString("configuration", "appender",
                "ch.qos.logback.core.AppenderBase");
        assertEquals("toString should match the expected format", expected, tuple.toString());
    }

    /**
     * Edge case: all constructor arguments are {@code null}.
     * The class does not perform null‑checks, so fields will be {@code null}
     * and {@code toString()} should render the literal string "null".
     */
    @Test
    public void testConstructorWithNullsAndToString() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);

        String expected = expectedToString("null", "null", "null");
        assertEquals("toString should handle null fields gracefully", expected, tuple.toString());
    }

    /**
     * Edge case: empty strings for all fields.
     * Ensures that empty values are preserved and reflected in {@code toString()}.
     */
    @Test
    public void testEmptyStringValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("", "", "");

        assertEquals("parentTag should be empty string", "", tuple.parentTag);
        assertEquals("tag should be empty string", "", tuple.tag);
        assertEquals("className should be empty string", "", tuple.className);

        String expected = expectedToString("", "", "");
        assertEquals("toString should correctly represent empty strings", expected, tuple.toString());
    }

    /**
     * Verify that the {@code toString()} result contains the field names
     * and values in the correct order using Hamcrest matchers.
     */
    @Test
    public void testToStringContainsAllParts() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", "child", "my.Class");

        String result = tuple.toString();

        assertThat(result, Matchers.allOf(
                Matchers.containsString("parentTag=parent"),
                Matchers.containsString("tag=child"),
                Matchers.containsString("className=my.Class"),
                Matchers.startsWith("ParentTag_Tag_Class_Tuple ["),
                Matchers.endsWith("]")
        ));
    }

    /**
     * Although the fields are {@code public final}, this test confirms
     * that they are indeed immutable at runtime – attempts to modify them
     * would result in a compilation error, which we cannot test directly.
     * Instead we verify that the reference returned by the getter (the field itself)
     * is the same object we passed to the constructor.
     */
    @Test
    public void testFieldImmutabilityReferenceEquality() {
        String parent = new String("parentTag");
        String tag = new String("tag");
        String className = new String("className");

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        // The stored references should be the exact same objects (no copying)
        assertSame("parentTag reference should be unchanged", parent, tuple.parentTag);
        assertSame("tag reference should be unchanged", tag, tuple.tag);
        assertSame("className reference should be unchanged", className, tuple.className);
    }
}
