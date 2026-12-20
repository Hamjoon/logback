package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive unit tests for {@link ComponentModel}.
 */
public class ComponentModelTest {

    /**
     * Helper subclass that exposes the protected {@code makeNewInstance}
     * and {@code mirror} methods for testing.
     */
    private static class TestableComponentModel extends ComponentModel {
        @Override
        public ComponentModel makeNewInstance() {
            return super.makeNewInstance();
        }

        @Override
        public void mirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testGetSetClassName() {
        ComponentModel cm = new ComponentModel();
        assertNull("Initially className should be null", cm.getClassName());

        cm.setClassName("ch.qos.logback.core.ConsoleAppender");
        assertEquals("className should be stored correctly",
                "ch.qos.logback.core.ConsoleAppender", cm.getClassName());
    }

    @Test
    public void testToStringContainsAllRelevantFields() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("appender");
        cm.setClassName("ch.qos.logback.core.FileAppender");
        cm.addText("some body text");

        String s = cm.toString();

        assertThat(s, allOf(
                containsString("ComponentModel"),
                containsString("tag=appender"),
                containsString("className=ch.qos.logback.core.FileAppender"),
                containsString("bodyText=some body text")
        ));
    }

    @Test
    public void testHashCodeConsistencyAndEquality() {
        ComponentModel a = new ComponentModel();
        a.setTag("encoder");
        a.setClassName("ch.qos.logback.classic.encoder.PatternLayoutEncoder");
        a.addText("pattern %msg%n");

        ComponentModel b = new ComponentModel();
        b.setTag("encoder");
        b.setClassName("ch.qos.logback.classic.encoder.PatternLayoutEncoder");
        b.addText("pattern %msg%n");

        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // change className -> hashCode should change
        b.setClassName("different.ClassName");
        assertNotEquals("Different className must affect hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsVariousScenarios() {
        ComponentModel a = new ComponentModel();
        a.setTag("root");
        a.setClassName("ch.qos.logback.core.ConsoleAppender");
        a.addText("root body");

        // reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // null
        assertFalse("Object must not be equal to null", a.equals(null));

        // different class
        Model otherModel = new Model();
        otherModel.setTag("root");
        assertFalse("Different concrete class must not be equal", a.equals(otherModel));

        // same values
        ComponentModel b = new ComponentModel();
        b.setTag("root");
        b.setClassName("ch.qos.logback.core.ConsoleAppender");
        b.addText("root body");
        assertTrue("Objects with same state must be equal", a.equals(b));
        assertTrue("Symmetry check", b.equals(a));

        // different className
        ComponentModel c = new ComponentModel();
        c.setTag("root");
        c.setClassName("different.Class");
        c.addText("root body");
        assertFalse("Different className must break equality", a.equals(c));
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() throws Exception {
        ComponentModel source = new ComponentModel();
        source.setTag("sourceTag");
        source.setClassName("source.ClassName");
        source.addText("source body");

        TestableComponentModel target = new TestableComponentModel();

        // invoke the protected mirror method
        target.mirror(source);

        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("ClassName should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        ComponentModel original = new ComponentModel();
        original.setTag("originalTag");
        original.setClassName("original.Class");
        original.addText("original body");

        Model copyModel = Model.duplicate(original);
        assertNotSame("duplicate should return a different instance", original, copyModel);
        assertTrue("duplicate must be instance of ComponentModel", copyModel instanceof ComponentModel);

        ComponentModel copy = (ComponentModel) copyModel;

        // The copy should be equal in logical state
        assertEquals("Duplicated object must be equal to original", original, copy);
        assertEquals("Tag must be duplicated", original.getTag(), copy.getTag());
        assertEquals("ClassName must be duplicated", original.getClassName(), copy.getClassName());
        assertEquals("Body text must be duplicated", original.getBodyText(), copy.getBodyText());

        // Modifying the original must not affect the copy
        original.setTag("modifiedTag");
        original.setClassName("modified.Class");
        original.addText("additional text");

        assertNotEquals("After modification, tags differ", original.getTag(), copy.getTag());
        assertNotEquals("After modification, classNames differ", original.getClassName(), copy.getClassName());
        assertFalse("Body text of copy should not contain new text",
                copy.getBodyText().contains("additional"));
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyComponentModel() {
        TestableComponentModel prototype = new TestableComponentModel();
        prototype.setTag("protoTag");
        prototype.setClassName("proto.Class");
        prototype.addText("proto body");

        ComponentModel newInstance = prototype.makeNewInstance();

        // New instance should be a fresh ComponentModel with default values
        assertNotSame("makeNewInstance must return a new object", prototype, newInstance);
        assertTrue("Returned object must be a ComponentModel", newInstance instanceof ComponentModel);
        assertNull("New instance should have null tag initially", newInstance.getTag());
        assertNull("New instance should have null className initially", newInstance.getClassName());
        assertNull("New instance should have null bodyText initially", newInstance.getBodyText());
    }
}
