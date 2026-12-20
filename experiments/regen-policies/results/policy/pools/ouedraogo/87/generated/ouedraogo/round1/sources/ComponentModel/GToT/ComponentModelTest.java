package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ComponentModelTest {

    /** 
     * Verify basic getter and setter for {@code className}.
     */
    @Test
    public void testGetSetClassName() {
        ComponentModel cm = new ComponentModel();

        // default should be null
        assertNull(cm.getClassName());

        // set a normal value
        cm.setClassName("com.example.MyComponent");
        assertEquals("com.example.MyComponent", cm.getClassName());

        // set to empty string
        cm.setClassName("");
        assertEquals("", cm.getClassName());

        // set to null again
        cm.setClassName(null);
        assertNull(cm.getClassName());
    }

    /**
     * {@code toString()} should contain the simple class name and the values
     * of {@code tag}, {@code className} and {@code bodyText} (inherited from Model).
     */
    @Test
    public void testToStringIncludesFields() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("myTag");
        cm.addText("some body");
        cm.setClassName("com.example.Component");

        String s = cm.toString();

        // basic structure check
        assertThat(s, startsWith("ComponentModel [tag=myTag, className=com.example.Component, bodyText=some body]"));

        // ensure each part appears (even if values are null)
        cm.setTag(null);
        cm.setClassName(null);
        cm.addText(null); // Model.addText handles null by converting to "null" string internally
        s = cm.toString();
        assertThat(s, containsString("tag=null"));
        assertThat(s, containsString("className=null"));
        assertThat(s, containsString("bodyText=null"));
    }

    /**
     * Equality contract: reflexive, symmetric, transitive and consistent with {@code hashCode}.
     */
    @Test
    public void testEqualsAndHashCode() {
        ComponentModel a = new ComponentModel();
        a.setClassName("A");
        a.setTag("tag");
        a.addText("body");

        ComponentModel b = new ComponentModel();
        b.setClassName("A");
        b.setTag("tag");
        b.addText("body");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        ComponentModel c = new ComponentModel();
        c.setClassName("A");
        c.setTag("tag");
        c.addText("body");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // hashCode consistency
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());

        // change a mutable field and verify inequality
        b.setClassName("B");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /**
     * Verify {@code equals} handles null, different class, and different {@code className}.
     */
    @Test
    public void testEqualsEdgeCases() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("X");

        // compare with null
        assertFalse(cm.equals(null));

        // compare with different type
        assertFalse(cm.equals("some string"));

        // same class but different className
        ComponentModel other = new ComponentModel();
        other.setClassName("Y");
        assertFalse(cm.equals(other));

        // both classNames null should be equal (if other inherited fields are also equal)
        ComponentModel nullA = new ComponentModel();
        ComponentModel nullB = new ComponentModel();
        assertTrue(nullA.equals(nullB));
        assertEquals(nullA.hashCode(), nullB.hashCode());
    }

    /**
     * The protected {@code mirror} method is exercised via {@code Model.duplicate}.
     * It should copy the {@code className} (and the fields from {@code Model}).
     */
    @Test
    public void testMirrorCopiesAllFields() {
        ComponentModel original = new ComponentModel();
        original.setTag("origTag");
        original.addText("origBody");
        original.setClassName("orig.Class");

        // duplicate creates a new instance and calls mirror internally
        Model copyModel = Model.duplicate(original);
        assertTrue(copyModel instanceof ComponentModel);
        ComponentModel copy = (ComponentModel) copyModel;

        // verify fields are equal but not the same instance
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertEquals(original.getClassName(), copy.getClassName());
        assertNotSame(original, copy);
    }

    /**
     * The protected {@code makeNewInstance} should create a fresh {@code ComponentModel}.
     */
    @Test
    public void testMakeNewInstanceCreatesSeparateInstance() throws Exception {
        ComponentModel prototype = new ComponentModel();
        // Use reflection to invoke the protected method
        java.lang.reflect.Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        ComponentModel newInstance = (ComponentModel) m.invoke(prototype);

        assertNotNull(newInstance);
        assertNotSame(prototype, newInstance);
        // new instance should have default (null) values
        assertNull(newInstance.getClassName());
        assertNull(newInstance.getTag());
        assertNull(newInstance.getBodyText());
    }
}
