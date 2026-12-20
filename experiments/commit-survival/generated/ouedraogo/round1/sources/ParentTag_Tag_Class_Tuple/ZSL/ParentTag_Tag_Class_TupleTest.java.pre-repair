package ch.qos.logback.core.joran.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.util.ParentTag_Tag_Class_Tuple;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ParentTag_Tag_Class_Tuple}.
 *
 * <p>These tests verify that:
 * <ul>
 *   <li>the constructor correctly assigns the public final fields,</li>
 *   <li>the {@code toString()} method returns the exact expected format,</li>
 *   <li>edge‑cases such as empty strings and {@code null} arguments are handled
 *       gracefully (i.e. they are represented as the literal {@code "null"} in the
 *       string output).</li>
 * </ul>
 *
 * <p>All tests are written using JUnit 4.</p>
 */
public class ParentTag_Tag_Class_TupleTest {

    @Test
    public void testConstructorAssignsFields() {
        String parent = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.ConsoleAppender";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        assertEquals("parentTag field should match constructor argument", parent, tuple.parentTag);
        assertEquals("tag field should match constructor argument", tag, tuple.tag);
        assertEquals("className field should match constructor argument", className, tuple.className);
    }

    @Test
    public void testToStringWithNormalValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "configuration",
                "appender",
                "ch.qos.logback.core.ConsoleAppender"
        );

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=configuration, tag=appender, className=ch.qos.logback.core.ConsoleAppender]";
        assertEquals("toString should produce the exact expected format", expected, tuple.toString());
    }

    @Test
    public void testToStringWithEmptyStrings() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("", "", "");

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=, tag=, className=]";
        assertEquals("toString should correctly represent empty strings", expected, tuple.toString());
    }

    @Test
    public void testToStringWithNullValues() {
        // Passing null is allowed because the constructor does not guard against it.
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        // String concatenation with null yields the literal "null"
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";
        assertEquals("toString should render null arguments as the literal \"null\"", expected, tuple.toString());

        // Also verify that the fields themselves are null
        assertNull("parentTag field should be null", tuple.parentTag);
        assertNull("tag field should be null", tuple.tag);
        assertNull("className field should be null", tuple.className);
    }

    @Test
    public void testToStringContainsClassNameAndFieldLabels() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", "tag", "class");

        String result = tuple.toString();

        // Using Hamcrest matchers for a more expressive assertion
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("ParentTag_Tag_Class_Tuple ["),
                Matchers.containsString("parentTag=parent"),
                Matchers.containsString("tag=tag"),
                Matchers.containsString("className=class"),
                Matchers.endsWith("]")
        ));
    }
}
