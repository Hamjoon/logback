package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ComponentModelTest {

    /** Helper to create a ComponentModel with given properties */
    private ComponentModel createComponent(String tag, String className, String bodyText) {
        ComponentModel cm = new ComponentModel();
        cm.setTag(tag);
        cm.setClassName(className);
        if (bodyText != null) {
            cm.addText(bodyText);
        }
        return cm;
    }

    @Test
    public void testGetSetClassName() {
        ComponentModel cm = new ComponentModel();
        assertNull(cm.getClassName());

        cm.setClassName("com.example.Foo");
        assertEquals("com.example.Foo", cm.getClassName());

        cm.setClassName(null);
        assertNull(cm.getClassName());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshComponentModel() {
        ComponentModel original = new ComponentModel();
        original.setTag("originalTag");
        original.setClassName("OriginalClass");
        original.addText("original body");

        ComponentModel copy = original.makeNewInstance();
        assertNotSame(original, copy);
        assertTrue(copy instanceof ComponentModel);

        // New instance should have default (null/empty) values, not the values of the original
        assertNull(copy.getTag());
        assertNull(copy.getClassName());
        assertNull(copy.getBodyText());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        ComponentModel source = createComponent("sourceTag", "SourceClass", "source body");
        ComponentModel target = createComponent("targetTag", "TargetClass", "target body");

        // Perform the mirror operation (protected, but accessible in same package)
        target.mirror(source);

        // Verify that fields defined in ComponentModel are copied
        assertEquals("SourceClass", target.getClassName());

        // Verify that fields defined in the superclass Model are also copied
        assertEquals("sourceTag", target.getTag());
        assertEquals("source body", target.getBodyText());
    }

    @Test
    public void testToStringContainsAllRelevantData() {
        ComponentModel cm = createComponent("myTag", "MyClass", "some body");
        String str = cm.toString();

        // The toString implementation uses the simple class name and the three fields
        assertThat(str, startsWith("ComponentModel"));
        assertThat(str, containsString("tag=myTag"));
        assertThat(str, containsString("className=MyClass"));
        assertThat(str, containsString("bodyText=some body"));
        assertThat(str, endsWith("]"));
    }

    @Test
    public void testEqualsAndHashCodeReflexiveSymmetricAndConsistent() {
        ComponentModel a = createComponent("tagA", "ClassA", "bodyA");
        ComponentModel b = createComponent("tagA", "ClassA", "bodyA");
        ComponentModel c = createComponent("tagA", "ClassA", "bodyA");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // Consistent hashCode for equal objects
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());

        // Change className -> not equal
        ComponentModel differentClassName = createComponent("tagA", "DifferentClass", "bodyA");
        assertFalse(a.equals(differentClassName));

        // Change tag (field from Model) -> not equal
        ComponentModel differentTag = createComponent("differentTag", "ClassA", "bodyA");
        assertFalse(a.equals(differentTag));

        // Change bodyText (field from Model) -> not equal
        ComponentModel differentBody = createComponent("tagA", "ClassA", "differentBody");
        assertFalse(a.equals(differentBody));

        // Comparison with null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testEqualsHandlesNullClassNameGracefully() {
        ComponentModel withNull = createComponent("tag", null, "body");
        ComponentModel withNullCopy = createComponent("tag", null, "body");
        ComponentModel withNonNull = createComponent("tag", "NonNullClass", "body");

        assertTrue(withNull.equals(withNullCopy));
        assertFalse(withNull.equals(withNonNull));
    }
}
