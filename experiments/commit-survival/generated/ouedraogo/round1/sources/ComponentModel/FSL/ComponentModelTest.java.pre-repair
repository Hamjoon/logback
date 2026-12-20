package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ComponentModelTest {

    @Test
    public void testGetSetClassName() {
        ComponentModel cm = new ComponentModel();
        assertNull(cm.getClassName());

        cm.setClassName("com.example.MyClass");
        assertEquals("com.example.MyClass", cm.getClassName());

        cm.setClassName(null);
        assertNull(cm.getClassName());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        ComponentModel original = new ComponentModel();
        original.setClassName("original");
        original.setTag("origTag");
        original.addText("origBody");

        ComponentModel fresh = original.makeNewInstance();
        assertNotSame(original, fresh);

        // fresh instance must have default (null) values because makeNewInstance()
        // creates a brand‑new ComponentModel with no state copied.
        assertNull(fresh.getClassName());
        assertNull(fresh.getTag());
        assertNull(fresh.getBodyText());
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        ComponentModel source = new ComponentModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.addText("sourceBody");

        ComponentModel target = new ComponentModel();
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.addText("targetBody");

        // Mirror source into target
        target.mirror(source);

        // Verify that all fields defined in ComponentModel and its superclass Model are copied
        assertEquals("source.Class", target.getClassName());
        assertEquals("sourceTag", target.getTag());
        assertEquals("sourceBody", target.getBodyText());
    }

    @Test
    public void testToStringWithAllFieldsSet() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("my.pkg.MyComponent");
        cm.setTag("myTag");
        cm.addText("some body text");

        String expected = "ComponentModel [tag=myTag, className=my.pkg.MyComponent, bodyText=some body text]";
        assertEquals(expected, cm.toString());
    }

    @Test
    public void testToStringWithNullFields() {
        ComponentModel cm = new ComponentModel(); // all fields remain null
        String expected = "ComponentModel [tag=null, className=null, bodyText=null]";
        assertEquals(expected, cm.toString());
    }

    @Test
    public void testEqualsAndHashCodeReflexiveAndSymmetric() {
        ComponentModel a = new ComponentModel();
        a.setClassName("A");
        a.setTag("tagA");
        a.addText("bodyA");

        ComponentModel b = new ComponentModel();
        b.setClassName("A");
        b.setTag("tagA");
        b.addText("bodyA");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Consistent hashCode for equal objects
        assertEquals(a.hashCode(), b.hashCode());

        // Equality with null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testEqualsDetectsDifferentClassName() {
        ComponentModel a = new ComponentModel();
        a.setClassName("ClassA");
        a.setTag("sameTag");
        a.addText("sameBody");

        ComponentModel b = new ComponentModel();
        b.setClassName("ClassB"); // different class name
        b.setTag("sameTag");
        b.addText("sameBody");

        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsDetectsDifferentSuperFields() {
        ComponentModel a = new ComponentModel();
        a.setClassName("SameClass");
        a.setTag("tagA");
        a.addText("body");

        ComponentModel b = new ComponentModel();
        b.setClassName("SameClass");
        b.setTag("tagB"); // different tag
        b.addText("body");

        // Assuming Model.equals includes the tag, the two objects must not be equal
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testHashCodeChangesWhenClassNameChanges() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("First");
        int hash1 = cm.hashCode();

        cm.setClassName("Second");
        int hash2 = cm.hashCode();

        assertNotEquals(hash1, hash2);
    }
}
