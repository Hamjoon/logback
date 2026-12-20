package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive unit tests for {@link ComponentModel}.
 */
public class ComponentModelTest {

    /** Helper subclass to expose protected methods for testing. */
    private static class TestableComponentModel extends ComponentModel {
        public ComponentModel newInstance() {
            return super.makeNewInstance();
        }

        public void mirrorFrom(ComponentModel other) {
            super.mirror(other);
        }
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
    public void testToStringContainsAllRelevantData() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("myTag");
        cm.setClassName("org.sample.Bar");
        cm.addText("some body text");

        String str = cm.toString();

        // Expected pattern: ComponentModel [tag=myTag, className=org.sample.Bar, bodyText=some body text]
        assertThat(str, Matchers.startsWith("ComponentModel ["));
        assertThat(str, Matchers.containsString("tag=myTag"));
        assertThat(str, Matchers.containsString("className=org.sample.Bar"));
        assertThat(str, Matchers.containsString("bodyText=some body text"));
        assertThat(str, Matchers.endsWith("]"));
    }

    @Test
    public void testHashCodeAndEqualsConsistency() {
        ComponentModel a = new ComponentModel();
        a.setTag("tag1");
        a.setClassName("com.example.A");
        a.addText("text");

        ComponentModel b = new ComponentModel();
        b.setTag("tag1");
        b.setClassName("com.example.A");
        b.addText("text");

        // Equality should be true and hash codes must match
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        // Change className -> not equal
        b.setClassName("com.example.B");
        assertNotEquals(a, b);
        // hashCodes may differ (not required by contract but likely)
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithDifferentObjectTypesAndNull() {
        ComponentModel cm = new ComponentModel();
        cm.setClassName("X");
        cm.setTag("t");

        Model genericModel = new Model(); // plain Model instance
        assertFalse(cm.equals(null));
        assertFalse(cm.equals(genericModel));
        assertFalse(cm.equals("some string"));
    }

    @Test
    public void testMakeNewInstanceCreatesSeparateComponentModel() {
        TestableComponentModel original = new TestableComponentModel();
        original.setTag("origTag");
        original.setClassName("orig.Class");
        original.addText("orig body");

        ComponentModel newInst = original.newInstance();

        // New instance must be a ComponentModel but not the same reference
        assertNotSame(original, newInst);
        assertTrue(newInst instanceof ComponentModel);

        // New instance should have default (null) values, i.e., not a copy of the original
        assertNull(newInst.getTag());
        assertNull(newInst.getClassName());
        assertNull(newInst.getBodyText());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // Source model with data
        ComponentModel source = new ComponentModel();
        source.setTag("sourceTag");
        source.setClassName("source.Class");
        source.addText("source body");

        // Target model created via makeNewInstance
        TestableComponentModel target = new TestableComponentModel();
        target.mirrorFrom(source);

        // Verify that all fields defined in ComponentModel and its super class are copied
        assertEquals("sourceTag", target.getTag());
        assertEquals("source.Class", target.getClassName());
        assertEquals("source body", target.getBodyText());
    }

    @Test
    public void testEqualsReflexiveAndSymmetric() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("t");
        cm.setClassName("c");
        cm.addText("b");

        // Reflexive
        assertTrue(cm.equals(cm));

        // Symmetric
        ComponentModel same = new ComponentModel();
        same.setTag("t");
        same.setClassName("c");
        same.addText("b");
        assertTrue(cm.equals(same));
        assertTrue(same.equals(cm));
    }

    @Test
    public void testEqualsHandlesSuperclassFieldsProperly() {
        ComponentModel a = new ComponentModel();
        a.setTag("tag");
        a.setClassName("cls");
        a.addText("body");

        ComponentModel b = new ComponentModel();
        b.setTag("differentTag"); // different tag
        b.setClassName("cls");
        b.addText("body");

        // Since Model.equals also checks its own fields (like tag and bodyText),
        // changing a superclass field must affect equality.
        assertFalse(a.equals(b));
    }
}
