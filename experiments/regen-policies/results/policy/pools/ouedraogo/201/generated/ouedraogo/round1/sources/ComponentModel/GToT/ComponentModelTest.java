package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ComponentModelTest {

    /* ----------------------------------------------------------------------
     *  Public API of ComponentModel (extracted)
     * ----------------------------------------------------------------------
     * String getClassName()
     * void setClassName(String className)
     * String toString()
     * int hashCode()
     * boolean equals(Object obj)
     * ---------------------------------------------------------------------- */

    /**
     * Basic getter / setter test.
     */
    @Test
    public void testGetSetClassName_basic() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("com.example.MyClass");
        assertEquals("com.example.MyClass", cm.getClassName());
    }

    /**
     * Edge‑case: setting a {@code null} class name.
     */
    @Test
    public void testGetSetClassName_null() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName(null);
        assertNull(cm.getClassName());
    }

    /**
     * Edge‑case: empty string as class name.
     */
    @Test
    public void testGetSetClassName_emptyString() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("");
        assertEquals("", cm.getClassName());
    }

    /**
     * Verify that {@code toString()} contains the simple class name,
     * the tag, the className and the body text.
     */
    @Test
    public void testToString_contents() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("myTag");
        cm.addText("some body");
        cm.setClassName("com.example.Foo");

        String result = cm.toString();

        // The class name of the instance (ComponentModel)
        assertThat(result, startsWith("ComponentModel ["));
        // tag
        assertThat(result, containsString("tag=myTag"));
        // className
        assertThat(result, containsString("className=com.example.Foo"));
        // bodyText
        assertThat(result, containsString("bodyText=some body"));
    }

    /**
     * {@code equals} – same reference should be true.
     */
    @Test
    public void testEquals_sameReference() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("A");
        assertTrue(cm.equals(cm));
    }

    /**
     * {@code equals} – two independent objects with same state are equal.
     */
    @Test
    public void testEquals_equalObjects() {
        ComponentModel a = new ComponentModel();
        ComponentModel b = new ComponentModel();

        a.setClassName("com.example.Bar");
        b.setClassName("com.example.Bar");

        a.setTag("t");
        b.setTag("t");

        a.addText("txt");
        b.addText("txt");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        // hashCodes must also be equal for equal objects
        assertEquals(a.hashCode(), b.hashCode());
    }

    /**
     * {@code equals} – different className values make the objects unequal.
     */
    @Test
    public void testEquals_differentClassName() {
        ComponentModel a = new ComponentModel();
        ComponentModel b = new ComponentModel();

        a.setClassName("A");
        b.setClassName("B");

        assertFalse(a.equals(b));
    }

    /**
     * {@code equals} – null argument must return false.
     */
    @Test
    public void testEquals_nullArgument() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("X");
        assertFalse(cm.equals(null));
    }

    /**
     * {@code equals} – object of another type must return false.
     */
    @Test
    public void testEquals_otherClass() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("X");
        Model other = new Model(); // plain Model instance
        assertFalse(cm.equals(other));
    }

    /**
     * {@code hashCode} – consistency: repeated calls return same value.
     */
    @Test
    public void testHashCode_consistency() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("Consistent");
        int first = cm.hashCode();
        int second = cm.hashCode();
        assertEquals(first, second);
    }

    /**
     * {@code hashCode} – equal objects must have identical hash codes.
     */
    @Test
    public void testHashCode_equalObjects() {
        ComponentModel a = new ComponentModel();
        ComponentModel b = new ComponentModel();

        a.setClassName("Same");
        b.setClassName("Same");

        a.setTag("tag");
        b.setTag("tag");

        a.addText("text");
        b.addText("text");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    /**
     * Edge case: very long class name (stress test for toString / hashCode).
     */
    @Test
    public void testLongClassName() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();

        ComponentModel cm = new ComponentModel();
        cm.setClassName(longName);
        // ensure getter works
        assertEquals(longName, cm.getClassName());
        // toString should contain the long name (truncated check)
        assertThat(cm.toString(), containsString(longName));
        // hashCode should compute without throwing
        int hash = cm.hashCode();
        // no exception – just assert that we got an int
        assertTrue(hash != 0 || longName.isEmpty());
    }
}
