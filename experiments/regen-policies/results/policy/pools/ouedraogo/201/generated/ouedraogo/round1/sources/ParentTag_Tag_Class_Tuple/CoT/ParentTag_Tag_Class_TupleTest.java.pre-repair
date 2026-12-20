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
 * The tests cover:
 * <ul>
 *   <li>Correct initialization of public final fields via the constructor.</li>
 *   <li>Normal {@code toString()} output.</li>
 *   <li>Behaviour when {@code null} or empty strings are supplied.</li>
 *   <li>Immutability of the public fields (they must be {@code final}).</li>
 *   <li>Handling of unusually long strings.</li>
 * </ul>
 */
public class ParentTag_Tag_Class_TupleTest {

    /* --------------------------------------------------------------------- */
    /*  Public method extraction (for reference)                             */
    /* --------------------------------------------------------------------- */
    // Constructor:
    //   ParentTag_Tag_Class_Tuple(String parentTag, String tag, String className)
    // Overridden method:
    //   public String toString()

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorInitializesFields() {
        String parent = "parent";
        String tag = "tag";
        String clazz = "com.example.MyClass";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parent, tag, clazz);

        assertEquals("parentTag field not set correctly", parent, tuple.parentTag);
        assertEquals("tag field not set correctly", tag, tuple.tag);
        assertEquals("className field not set correctly", clazz, tuple.className);
    }

    @Test
    public void testToStringWithNormalValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("p", "t", "c");

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=p, tag=t, className=c]";
        assertEquals("toString output does not match expected format", expected, tuple.toString());

        // Using Hamcrest to also verify the pattern
        assertThat(tuple.toString(), matchesPattern("^ParentTag_Tag_Class_Tuple \\[parentTag=.*?, tag=.*?, className=.*?\\]$"));
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case tests (null, empty, long strings)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorWithNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        assertNull("parentTag should be null", tuple.parentTag);
        assertNull("tag should be null", tuple.tag);
        assertNull("className should be null", tuple.className);
    }

    @Test
    public void testToStringWithNullValues() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";
        assertEquals("toString should gracefully handle null fields", expected, tuple.toString());
    }

    @Test
    public void testConstructorWithEmptyStrings() {
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple("", "", "");

        assertEquals("parentTag should be empty string", "", tuple.parentTag);
        assertEquals("tag should be empty string", "", tuple.tag);
        assertEquals("className should be empty string", "", tuple.className);

        String expected = "ParentTag_Tag_Class_Tuple [parentTag=, tag=, className=]";
        assertEquals("toString should correctly represent empty strings", expected, tuple.toString());
    }

    @Test
    public void testToStringWithLongStrings() {
        String longParent = new String(new char[500]).replace('\0', 'P');
        String longTag = new String(new char[500]).replace('\0', 'T');
        String longClass = new String(new char[500]).replace('\0', 'C');

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(longParent, longTag, longClass);

        String toString = tuple.toString();

        // Verify that the long strings are indeed present in the output
        assertThat(toString, containsString(longParent));
        assertThat(toString, containsString(longTag));
        assertThat(toString, containsString(longClass));
    }

    /* --------------------------------------------------------------------- */
    /*  Immutability / reflection based checks                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFieldsAreDeclaredFinal() throws NoSuchFieldException {
        Field parentField = ParentTag_Tag_Class_Tuple.class.getDeclaredField("parentTag");
        Field tagField = ParentTag_Tag_Class_Tuple.class.getDeclaredField("tag");
        Field classNameField = ParentTag_Tag_Class_Tuple.class.getDeclaredField("className");

        assertTrue("parentTag field must be final", Modifier.isFinal(parentField.getModifiers()));
        assertTrue("tag field must be final", Modifier.isFinal(tagField.getModifiers()));
        assertTrue("className field must be final", Modifier.isFinal(classNameField.getModifiers()));
    }

    @Test
    public void testInstancesWithSameValuesAreDistinctObjects() {
        ParentTag_Tag_Class_Tuple tuple1 = new ParentTag_Tag_Class_Tuple("a", "b", "c");
        ParentTag_Tag_Class_Tuple tuple2 = new ParentTag_Tag_Class_Tuple("a", "b", "c");

        // They are different instances
        assertNotSame("Two tuples with same values should be different objects", tuple1, tuple2);

        // Their toString representations are equal
        assertEquals("toString should be identical for equal content", tuple1.toString(), tuple2.toString());

        // Equality operator (==) is false, and equals() (inherited from Object) is also false
        assertFalse("equals() should be false because it is not overridden", tuple1.equals(tuple2));
    }

    /* --------------------------------------------------------------------- */
    /*  Defensive test: constructor should not throw for any String input   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorNeverThrowsForArbitraryStrings() {
        // Create a set of diverse strings, including special characters and Unicode
        String[] testValues = {
                "simple",
                "",
                "   leading and trailing   ",
                "\n\t",
                "Ω≈ç√∫˜µ≤≥÷",
                "null", // literal "null"
                null   // actual null (already tested, but keep here for completeness)
        };

        for (String p : testValues) {
            for (String t : testValues) {
                for (String c : testValues) {
                    try {
                        new ParentTag_Tag_Class_Tuple(p, t, c);
                    } catch (Exception e) {
                        fail(String.format("Constructor threw an exception for inputs p=%s, t=%s, c=%s: %s",
                                p, t, c, e));
                    }
                }
            }
        }
    }
}
