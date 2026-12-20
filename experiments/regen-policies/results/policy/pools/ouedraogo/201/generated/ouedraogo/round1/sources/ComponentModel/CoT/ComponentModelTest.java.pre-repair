package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ComponentModelTest {

    /* -------------------------------------------------------------
     * Helper to create a ComponentModel with given tag and className
     * ------------------------------------------------------------- */
    private ComponentModel createComponent(String tag, String className) {
        ComponentModel cm = new ComponentModel();
        cm.setTag(tag);
        cm.setClassName(className);
        // bodyText is managed via addText in the superclass
        cm.addText("dummy body");
        return cm;
    }

    /* ------------------- Basic functionality tests ------------------- */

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
    public void testToStringBasic() {
        ComponentModel cm = createComponent("myTag", "com.example.Bar");
        String s = cm.toString();

        // The string must start with the simple class name
        assertTrue(s.startsWith("ComponentModel ["));

        // Must contain the tag, className and bodyText values we set
        assertThat(s, containsString("tag=myTag"));
        assertThat(s, containsString("className=com.example.Bar"));
        assertThat(s, containsString("bodyText=dummy body"));
    }

    @Test
    public void testEqualsBasic() {
        ComponentModel a = createComponent("tag1", "org.Foo");
        ComponentModel b = createComponent("tag1", "org.Foo");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric & consistent
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // not equal to null
        assertFalse(a.equals(null));
    }

    @Test
    public void testHashCodeBasic() {
        ComponentModel a = createComponent("sameTag", "org.Bar");
        ComponentModel b = createComponent("sameTag", "org.Bar");

        assertEquals(a.hashCode(), b.hashCode());
    }

    /* ------------------- Edge‑case tests ------------------- */

    @Test
    public void testClassNameNull() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName(null);
        assertNull(cm.getClassName());

        String s = cm.toString();
        assertThat(s, containsString("className=null"));
    }

    @Test
    public void testClassNameEmpty() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("");
        assertEquals("", cm.getClassName());

        String s = cm.toString();
        // there should be "className=" followed by nothing before the next comma
        assertThat(s, containsString("className="));
        // ensure we didn't get the literal "null"
        assertFalse(s.contains("className=null"));
    }

    @Test
    public void testToStringWithAllNulls() {
        ComponentModel cm = new ComponentModel(); // no tag, className, bodyText set
        String s = cm.toString();

        assertThat(s, containsString("tag=null"));
        assertThat(s, containsString("className=null"));
        assertThat(s, containsString("bodyText=null"));
    }

    @Test
    public void testEqualsWithNull() {
        ComponentModel cm = new ComponentModel();
        assertFalse(cm.equals(null));
    }

    @Test
    public void testEqualsWithDifferentClass() {
        ComponentModel cm = new ComponentModel();
        Object other = new Object();
        assertFalse(cm.equals(other));
    }

    @Test
    public void testEqualsDifferentClassName() {
        ComponentModel a = createComponent("sameTag", "com.example.A");
        ComponentModel b = createComponent("sameTag", "com.example.B");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentTag() {
        ComponentModel a = createComponent("tagA", "com.example.C");
        ComponentModel b = createComponent("tagB", "com.example.C");
        assertFalse(a.equals(b));
    }

    @Test
    public void testHashCodeChangesWhenClassNameChanges() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("first");
        int firstHash = cm.hashCode();

        cm.setClassName("second");
        int secondHash = cm.hashCode();

        assertNotEquals(firstHash, secondHash);
    }
}
