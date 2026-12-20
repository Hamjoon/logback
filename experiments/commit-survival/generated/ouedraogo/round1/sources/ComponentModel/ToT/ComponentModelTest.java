package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ComponentModelTest {

    /**
     * Verify that {@link ComponentModel#setClassName(String)} stores the value
     * and {@link ComponentModel#getClassName()} retrieves it, including the
     * handling of {@code null}.
     */
    @Test
    public void testGetSetClassName() {
        ComponentModel cm = new ComponentModel();

        // normal value
        cm.setClassName("com.example.MyClass");
        assertEquals("com.example.MyClass", cm.getClassName());

        // null value should be accepted and returned as null
        cm.setClassName(null);
        assertNull(cm.getClassName());
    }

    /**
     * The {@code makeNewInstance()} method is {@code protected}; because the test
     * class resides in the same package it can be invoked directly. The method
     * must return a fresh {@link ComponentModel} whose fields are independent of
     * the source instance.
     */
    @Test
    public void testMakeNewInstance() {
        ComponentModel source = new ComponentModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body");

        ComponentModel copy = source.makeNewInstance();
        assertNotSame(source, copy);
        // newly created instance should have default (null/0) state
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertNull(copy.getBodyText());
    }

    /**
     * {@link ComponentModel#mirror(Model)} must copy all mutable state from the
     * supplied model (including the fields defined in {@link Model}) into the
     * current instance.
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        ComponentModel source = new ComponentModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.addText("body text");

        ComponentModel target = new ComponentModel();
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(99);
        target.addText("old body");

        // perform the mirroring
        target.mirror(source);

        // fields defined in ComponentModel
        assertEquals("source.Class", target.getClassName());

        // fields defined in the superclass Model
        assertEquals("sourceTag", target.getTag());
        assertEquals(7, target.getLineNumber());
        assertEquals("body text", target.getBodyText());
    }

    /**
     * The {@code toString()} implementation must contain the simple class name
     * and the values of {@code tag}, {@code className} and {@code bodyText}.
     */
    @Test
    public void testToStringContainsAllRelevantData() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("myTag");
        cm.setClassName("my.Class");
        cm.addText("some body");

        String str = cm.toString();

        // verify simple class name
        assertThat(str, startsWith("ComponentModel ["));

        // verify each field appears with its label
        assertThat(str, containsString("tag=myTag"));
        assertThat(str, containsString("className=my.Class"));
        assertThat(str, containsString("bodyText=some body"));
        // closing bracket
        assertThat(str, endsWith("]"));
    }

    /**
     * Equality must be reflexive, symmetric, transitive and must consider both
     * the superclass state and the {@code className} field. The hash code must
     * be consistent with {@code equals}.
     */
    @Test
    public void testEqualsAndHashCode() {
        ComponentModel a = new ComponentModel();
        a.setTag("tag");
        a.setClassName("com.example.Foo");
        a.setLineNumber(1);
        a.addText("body");

        ComponentModel b = new ComponentModel();
        b.setTag("tag");
        b.setClassName("com.example.Foo");
        b.setLineNumber(1);
        b.addText("body");

        ComponentModel c = new ComponentModel();
        c.setTag("differentTag");
        c.setClassName("com.example.Foo");
        c.setLineNumber(1);
        c.addText("body");

        ComponentModel d = new ComponentModel();
        d.setTag("tag");
        d.setClassName("com.example.Bar"); // different className
        d.setLineNumber(1);
        d.addText("body");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        ComponentModel bClone = new ComponentModel();
        bClone.setTag("tag");
        bClone.setClassName("com.example.Foo");
        bClone.setLineNumber(1);
        bClone.addText("body");
        assertTrue(a.equals(b));
        assertTrue(b.equals(bClone));
        assertTrue(a.equals(bClone));

        // inequality due to different superclass field (tag)
        assertFalse(a.equals(c));

        // inequality due to different ComponentModel field (className)
        assertFalse(a.equals(d));

        // inequality with null and different class
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));

        // hashCode consistency
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a.hashCode(), c.hashCode());
        assertNotEquals(a.hashCode(), d.hashCode());
    }

    /**
     * Verify that two distinct {@link ComponentModel} instances with identical
     * state are considered equal even after they have been added to a collection
     * that relies on {@code equals} and {@code hashCode}.
     */
    @Test
    public void testEqualityInCollections() {
        ComponentModel first = new ComponentModel();
        first.setTag("t");
        first.setClassName("c");
        first.setLineNumber(10);
        first.addText("txt");

        ComponentModel second = new ComponentModel();
        second.setTag("t");
        second.setClassName("c");
        second.setLineNumber(10);
        second.addText("txt");

        java.util.Set<ComponentModel> set = new java.util.HashSet<>();
        set.add(first);
        // second should be considered duplicate and not increase set size
        set.add(second);
        assertEquals(1, set.size());
        assertTrue(set.contains(second));
    }
}
