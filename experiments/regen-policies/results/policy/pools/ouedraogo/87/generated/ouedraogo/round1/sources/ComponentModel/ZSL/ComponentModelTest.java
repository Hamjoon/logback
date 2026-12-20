package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ComponentModelTest {

    /**
     * Verify getter and setter for {@code className}.
     */
    @Test
    public void testGetSetClassName() {
        ComponentModel cm = new ComponentModel();
        assertNull("Initially className should be null", cm.getClassName());

        String expected = "ch.qos.logback.core.SomeClass";
        cm.setClassName(expected);
        assertEquals("Getter should return the value set by setter", expected, cm.getClassName());
    }

    /**
     * Verify that {@code toString()} contains the tag, className and bodyText.
     */
    @Test
    public void testToStringContainsAllFields() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("myTag");
        cm.setClassName("com.example.Foo");
        cm.addText("some body text");

        String result = cm.toString();

        assertThat(result, allOf(
                containsString("ComponentModel"),
                containsString("tag=myTag"),
                containsString("className=com.example.Foo"),
                containsString("bodyText=some body text")
        ));
    }

    /**
     * Verify that {@code makeNewInstance()} returns a fresh {@link ComponentModel}
     * that is not the same instance as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesNewObject() {
        ComponentModel original = new ComponentModel();
        ComponentModel copy = original.makeNewInstance();

        assertNotSame("makeNewInstance should create a new instance", original, copy);
        assertTrue("Returned object must be a ComponentModel", copy instanceof ComponentModel);
    }

    /**
     * Verify that {@code mirror()} copies both the fields defined in {@link ComponentModel}
     * and those defined in the superclass {@link Model}.
     */
    @Test
    public void testMirrorCopiesAllRelevantState() {
        ComponentModel source = new ComponentModel();
        source.setTag("sourceTag");
        source.setClassName("org.example.SourceClass");
        source.addText("source body");
        source.setLineNumber(42);

        ComponentModel target = new ComponentModel();
        target.mirror(source);

        // fields from Model
        assertEquals("Tag must be mirrored", source.getTag(), target.getTag());
        assertEquals("Body text must be mirrored", source.getBodyText(), target.getBodyText());
        assertEquals("Line number must be mirrored", source.getLineNumber(), target.getLineNumber());

        // field from ComponentModel
        assertEquals("className must be mirrored", source.getClassName(), target.getClassName());
    }

    /**
     * Verify the contract of {@code equals()} and {@code hashCode()}.
     * Two instances with identical state must be equal and have the same hash code.
     * Changing any significant field must break equality.
     */
    @Test
    public void testEqualsAndHashCode() {
        ComponentModel a = new ComponentModel();
        a.setTag("tag");
        a.setClassName("com.example.ClassA");
        a.addText("body");
        a.setLineNumber(10);

        ComponentModel b = new ComponentModel();
        b.setTag("tag");
        b.setClassName("com.example.ClassA");
        b.addText("body");
        b.setLineNumber(10);

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric and consistent
        assertTrue("Objects with same state must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change className -> not equal
        b.setClassName("com.example.Different");
        assertFalse("Different className should make objects unequal", a.equals(b));
        assertNotEquals("Hash codes should differ after state change", a.hashCode(), b.hashCode());

        // Reset className, change tag (superclass field) -> not equal
        b.setClassName("com.example.ClassA");
        b.setTag("differentTag");
        assertFalse("Different tag should make objects unequal", a.equals(b));

        // Comparison with null and other type
        assertFalse("Should not be equal to null", a.equals(null));
        assertFalse("Should not be equal to an unrelated type", a.equals("some string"));
    }

    /**
     * Verify that {@code duplicate()} from the superclass correctly creates a deep copy
     * of a {@link ComponentModel}. This indirectly tests that the duplicated instance
     * preserves the {@code className} field.
     */
    @Test
    public void testDuplicateCreatesEqualComponentModel() {
        ComponentModel original = new ComponentModel();
        original.setTag("dupTag");
        original.setClassName("org.example.DupClass");
        original.addText("dup body");
        original.setLineNumber(99);

        Model duplicated = Model.duplicate(original);
        assertTrue("Duplicated model should be a ComponentModel", duplicated instanceof ComponentModel);
        ComponentModel dup = (ComponentModel) duplicated;

        // All relevant fields must match
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getBodyText(), dup.getBodyText());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original, dup);
        assertEquals(original.hashCode(), dup.hashCode());
    }
}
