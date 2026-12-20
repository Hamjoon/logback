package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ComponentModelTest {

    /* -----------------------------------------------------------
     *  1.  Public API extraction (for reference)
     * -----------------------------------------------------------
     *
     *  public String getClassName()
     *  public void   setClassName(String className)
     *  public String toString()
     *  public int    hashCode()
     *  public boolean equals(Object obj)
     *
     *  (Inherited public methods from Model are not the primary focus,
     *   but they are used in some tests, e.g., setTag, addText, getTag,
     *   getBodyText, etc.)
     */

    /**
     * Basic getter / setter test for {@code className}.
     */
    @Test
    public void testGetSetClassName() {
        ComponentModel cm = new ComponentModel();
        assertNull("Initial className should be null", cm.getClassName());

        String name = "com.example.MyComponent";
        cm.setClassName(name);
        assertEquals("Getter should return the value set by setter", name, cm.getClassName());

        // Edge case: set to null again
        cm.setClassName(null);
        assertNull("Getter should return null after setting null", cm.getClassName());
    }

    /**
     * Verify that {@code toString()} contains all relevant fields:
     * the simple class name, tag, className and bodyText.
     */
    @Test
    public void testToStringIncludesAllFields() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("myTag");
        cm.setClassName("com.example.Component");
        cm.addText("some body text");

        String str = cm.toString();

        // The format is: ComponentModel [tag=..., className=..., bodyText=...]
        assertThat(str, startsWith("ComponentModel ["));
        assertThat(str, containsString("tag=myTag"));
        assertThat(str, containsString("className=com.example.Component"));
        assertThat(str, containsString("bodyText=some body text"));
        assertThat(str, endsWith("]"));
    }

    /**
     * Equality and hash‑code contract tests.
     */
    @Test
    public void testEqualsAndHashCode() {
        ComponentModel a = new ComponentModel();
        a.setTag("tag1");
        a.setClassName("ClassA");
        a.addText("bodyA");

        ComponentModel b = new ComponentModel();
        b.setTag("tag1");
        b.setClassName("ClassA");
        b.addText("bodyA");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric and transitive via a second equal instance
        assertTrue("Objects with same state must be equal", a.equals(b));
        assertTrue("Symmetry check", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change a field and verify inequality
        b.setClassName("ClassB");
        assertFalse("Objects with different className must not be equal", a.equals(b));
        assertNotEquals("Hash codes should differ after state change", a.hashCode(), b.hashCode());
    }

    /**
     * Equality edge cases: comparison with null, different class,
     * and with a subclass of Model that is not ComponentModel.
     */
    @Test
    public void testEqualsEdgeCases() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("Foo");

        // Comparison with null
        assertFalse("ComponentModel must not be equal to null", cm.equals(null));

        // Comparison with different class
        assertFalse("ComponentModel must not be equal to an unrelated type",
                cm.equals("some string"));

        // Comparison with a Model instance that is not a ComponentModel
        Model plainModel = new Model(); // Model is concrete in this API
        assertFalse("ComponentModel must not be equal to a plain Model instance",
                cm.equals(plainModel));
    }

    /**
     * Verify that {@code Model.duplicate()} creates a deep copy that is
     * equal but not the same reference.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        ComponentModel original = new ComponentModel();
        original.setTag("origTag");
        original.setClassName("orig.Class");
        original.addText("original body");

        Model duplicate = Model.duplicate(original);
        assertNotSame("duplicate must be a different object", original, duplicate);
        assertTrue("duplicate should be instance of ComponentModel", duplicate instanceof ComponentModel);

        ComponentModel copy = (ComponentModel) duplicate;
        // Equality check (includes inherited fields)
        assertEquals("Duplicate should be equal to original", original, copy);
        // All fields must be copied
        assertEquals("Tag must be copied", original.getTag(), copy.getTag());
        assertEquals("ClassName must be copied", original.getClassName(), copy.getClassName());
        assertEquals("Body text must be copied", original.getBodyText(), copy.getBodyText());
    }

    /**
     * Edge‑case tests for the {@code className} property:
     *   - empty string
     *   - very long string
     *   - string with special characters
     */
    @Test
    public void testClassNameEdgeCases() {
        ComponentModel cm = new ComponentModel();

        // Empty string
        cm.setClassName("");
        assertEquals("Empty string should be stored as‑is", "", cm.getClassName());

        // Very long string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        cm.setClassName(longString);
        assertEquals("Long string should be stored correctly", longString, cm.getClassName());

        // Special characters
        String special = "com.example.ÄßÇø🚀";
        cm.setClassName(special);
        assertEquals("Special characters should be stored correctly", special, cm.getClassName());

        // Ensure toString reflects the special value
        String str = cm.toString();
        assertThat(str, containsString("className=" + special));
    }

    /**
     * Verify that hashCode is consistent across multiple invocations
     * on the same object even when mutable fields are unchanged.
     */
    @Test
    public void testHashCodeConsistency() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("ConsistentClass");
        cm.setTag("tag");
        cm.addText("text");

        int first = cm.hashCode();
        int second = cm.hashCode();
        assertEquals("hashCode must be stable when object state does not change", first, second);
    }
}
