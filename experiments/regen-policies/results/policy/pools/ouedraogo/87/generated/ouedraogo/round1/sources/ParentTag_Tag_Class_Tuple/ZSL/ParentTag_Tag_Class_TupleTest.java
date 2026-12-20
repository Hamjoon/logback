package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Unit tests for {@link ParentTag_Tag_Class_Tuple}.
 *
 * The class under test is deliberately tiny – it only stores three
 * {@code String} values and provides a {@code toString()} implementation.
 * The tests therefore focus on:
 *
 * <ul>
 *   <li>Correct assignment of constructor arguments to the public final fields.</li>
 *   <li>Behaviour when {@code null} values are supplied.</li>
 *   <li>Exact format of the {@code toString()} output.</li>
 *   <li>Immutability of the fields (they must be {@code final}).</li>
 *   <li>Object identity semantics (no custom {@code equals()} is defined).</li>
 * </ul>
 */
public class ParentTag_Tag_Class_TupleTest {

    @Test
    public void constructorAssignsAllFields_correctly() {
        String parent = "parentTag";
        String tag = "childTag";
        String className = "com.example.MyClass";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, className);

        assertEquals("parentTag field should be set by constructor", parent, tuple.parentTag);
        assertEquals("tag field should be set by constructor", tag, tuple.tag);
        assertEquals("className field should be set by constructor", className, tuple.className);
    }

    @Test
    public void constructorAllowsNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);
    }

    @Test
    public void toStringProducesExpectedFormatWithNonNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("p", "t", "c");

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=p, tag=t, className=c]";
        assertEquals("toString() should match the expected format", expected, tuple.toString());
    }

    @Test
    public void toStringHandlesNullValuesGracefully() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, "t", null);

        // The String "null" is produced by string concatenation of a null reference.
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=t, className=null]";
        assertEquals("toString() should include literal 'null' for null fields", expected, tuple.toString());
    }

    @Test
    public void fieldsAreDeclaredFinal_usingReflection() throws NoSuchFieldException {
        Field parentField = ParentTag_Tag_Class_Tuple.class.getDeclaredField("parentTag");
        Field tagField = ParentTag_Tag_Class_Tuple.class.getDeclaredField("tag");
        Field classNameField = ParentTag_Tag_Class_Tuple.class.getDeclaredField("className");

        assertTrue("parentTag field must be final", Modifier.isFinal(parentField.getModifiers()));
        assertTrue("tag field must be final", Modifier.isFinal(tagField.getModifiers()));
        assertTrue("className field must be final", Modifier.isFinal(classNameField.getModifiers()));
    }

    @Test
    public void equalsIsIdentityBased() {
        ParentTag_Tag_Class_Tuple a = new ParentTag_Tag_Class_Tuple("p", "t", "c");
        ParentTag_Tag_Class_Tuple b = new ParentTag_Tag_Class_Tuple("p", "t", "c");
        ParentTag_Tag_Class_Tuple c = a; // same reference

        // Default Object.equals() checks reference equality
        assertFalse("Different instances with same data should not be equal", a.equals(b));
        assertTrue("Same reference should be equal", a.equals(c));

        // Also verify that the hashCode follows Object's contract (different objects may have different hash codes)
        assertNotEquals("Hash codes of distinct instances are expected to differ (though not guaranteed)", a.hashCode(), b.hashCode());
    }

    @Test
    public void toStringMatchesHamcrestPattern() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("parent", "child", "my.Class");

        // Using a Hamcrest matcher to illustrate alternative assertion style
        assertThat(tuple.toString(),
                matchesPattern("^ParentTag_Tag_Class_Tuple \\[parentTag=parent, tag=child, className=my\\.Class\\]$"));
    }
}
