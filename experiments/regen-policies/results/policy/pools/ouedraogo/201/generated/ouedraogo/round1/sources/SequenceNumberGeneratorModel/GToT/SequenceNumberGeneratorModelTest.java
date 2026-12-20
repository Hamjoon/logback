package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorModelTest {

    /**
     * Verify that the protected {@code makeNewInstance()} method creates a
     * new, distinct instance of {@link SequenceNumberGeneratorModel}.
     */
    @Test
    public void testMakeNewInstanceCreatesNewObject() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", copy);
        assertNotSame("makeNewInstance should return a different object", original, copy);
        assertTrue("Returned object must be an instance of SequenceNumberGeneratorModel",
                copy instanceof SequenceNumberGeneratorModel);
    }

    /**
     * Basic getter / setter test for {@code className}.
     */
    @Test
    public void testClassNameGetterSetter() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        String expected = "com.example.MyClass";

        model.setClassName(expected);
        assertEquals("Getter should return the value set by setter", expected, model.getClassName());
    }

    /**
     * Edge case: setting {@code className} to {@code null}.
     */
    @Test
    public void testClassNameSetterWithNull() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        model.setClassName(null);
        assertNull("className should be null after setting null", model.getClassName());
    }

    /**
     * Verify {@code equals(Object)} and {@code hashCode()} contract.
     */
    @Test
    public void testEqualsAndHashCode() {
        SequenceNumberGeneratorModel m1 = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel m2 = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel m3 = new SequenceNumberGeneratorModel();

        // All objects start with the same (null) state → they are equal
        assertEquals("Objects with identical state must be equal", m1, m2);
        assertEquals("Hash codes must be equal for equal objects", m1.hashCode(), m2.hashCode());

        // Change state of m2
        m2.setClassName("AClass");
        assertNotEquals("Objects with different state must not be equal", m1, m2);
        assertNotEquals("Hash codes should differ after state change", m1.hashCode(), m2.hashCode());

        // Make m3 match m2
        m3.setClassName("AClass");
        assertEquals("Objects with same state must be equal", m2, m3);
        assertEquals("Hash codes must be equal for equal objects", m2.hashCode(), m3.hashCode());

        // Equality must be reflexive, symmetric and transitive
        assertTrue("Reflexive", m1.equals(m1));
        assertTrue("Symmetric", m2.equals(m3) && m3.equals(m2));
        assertTrue("Transitive", m2.equals(m3) && m3.equals(m1) ? m2.equals(m1) : true);
    }

    /**
     * Equality with an object of a different type must return {@code false}.
     */
    @Test
    public void testEqualsWithDifferentType() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        ComponentModel other = new ComponentModel();

        assertFalse("Equals should return false for different classes", model.equals(other));
    }

    /**
     * Verify that {@code toString()} never returns {@code null} and contains the
     * class name if it has been set.
     */
    @Test
    public void testToStringContainsClassNameWhenSet() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNotNull("toString must never return null", model.toString());

        String className = "org.sample.SomeClass";
        model.setClassName(className);
        String result = model.toString();

        assertNotNull("toString must still not be null after setting className", result);
        assertThat("toString should contain the class name when it is set", result, containsString(className));
    }

    /**
     * Edge case for {@code mirror(Model)}: after mirroring, all mutable
     * properties of the source should be reflected in the target.
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        SequenceNumberGeneratorModel source = new SequenceNumberGeneratorModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");

        SequenceNumberGeneratorModel target = new SequenceNumberGeneratorModel();
        // invoke protected mirror via same‑package access
        target.mirror(source);

        assertEquals("className should be copied by mirror()", source.getClassName(), target.getClassName());
        assertEquals("tag should be copied by mirror()", source.getTag(), target.getTag());
        assertEquals("lineNumber should be copied by mirror()", source.getLineNumber(), target.getLineNumber());
        assertEquals("body text should be copied by mirror()", source.getBodyText(), target.getBodyText());
    }

    /**
     * Verify that {@code duplicate(Model)} creates an equal but distinct copy.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("duplicate text");

        Model duplicate = Model.duplicate(original);

        assertNotNull("duplicate should not be null", duplicate);
        assertTrue("duplicate should be instance of SequenceNumberGeneratorModel",
                duplicate instanceof SequenceNumberGeneratorModel);

        SequenceNumberGeneratorModel dupCast = (SequenceNumberGeneratorModel) duplicate;
        assertEquals("className must be duplicated", original.getClassName(), dupCast.getClassName());
        assertEquals("tag must be duplicated", original.getTag(), dupCast.getTag());
        assertEquals("lineNumber must be duplicated", original.getLineNumber(), dupCast.getLineNumber());
        assertEquals("body text must be duplicated", original.getBodyText(), dupCast.getBodyText());
        assertNotSame("duplicate must be a different object", original, dupCast);
    }
}
