package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorModelTest {

    /**
     * Verify that the protected makeNewInstance() method creates a new,
     * distinct instance of the concrete class.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();

        // The method is protected, but the test resides in the same package,
        // so it is accessible.
        SequenceNumberGeneratorModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance() must not return null", copy);
        assertNotSame("makeNewInstance() must return a different instance", original, copy);
        assertTrue("Returned instance must be of type SequenceNumberGeneratorModel",
                copy instanceof SequenceNumberGeneratorModel);
    }

    /**
     * Two freshly created models should be equal (all default fields are identical)
     * and must have the same hashCode.
     */
    @Test
    public void testEqualsAndHashCodeOnDefaultInstances() {
        SequenceNumberGeneratorModel a = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel b = new SequenceNumberGeneratorModel();

        assertEquals("Two default instances should be equal", a, b);
        assertEquals("Hash codes of equal objects must match", a.hashCode(), b.hashCode());
    }

    /**
     * Setting and retrieving the class name via ComponentModel API.
     */
    @Test
    public void testSetAndGetClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        String className = "com.example.MyGenerator";

        model.setClassName(className);
        assertEquals("Getter must return the value set by setter", className, model.getClassName());
    }

    /**
     * toString() should contain the class name when it is set.
     */
    @Test
    public void testToStringContainsClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        String className = "org.sample.Generator";

        model.setClassName(className);
        String representation = model.toString();

        assertThat("toString() should contain the class name", representation, containsString(className));
    }

    /**
     * Verify that mirror() copies all mutable properties from one Model to another.
     */
    @Test
    public void testMirrorCopiesProperties() {
        SequenceNumberGeneratorModel source = new SequenceNumberGeneratorModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");
        source.addSubModel(new ComponentModel()); // a simple sub‑model

        SequenceNumberGeneratorModel target = new SequenceNumberGeneratorModel();
        // Ensure target starts with different values
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(0);
        target.addText("different text");

        // Perform the mirroring
        target.mirror(source);

        // Verify copied values
        assertEquals("Class name must be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Tag must be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number must be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text must be mirrored", source.getBodyText(), target.getBodyText());

        // Sub‑models list must be equal (deep copy semantics are not required,
        // only that the list contents are the same references as in source)
        assertEquals("Sub‑model list size must match", source.getSubModels().size(),
                target.getSubModels().size());
        assertThat("Sub‑models must contain the same elements",
                target.getSubModels(), containsInAnyOrder(source.getSubModels().toArray()));
    }

    /**
     * Duplicate should produce a new instance that is equal to the original
     * but not the same reference.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(99);
        original.addText("duplicate body");

        Model duplicate = Model.duplicate(original);

        assertNotNull("duplicate() must not return null", duplicate);
        assertTrue("duplicate must be instance of SequenceNumberGeneratorModel",
                duplicate instanceof SequenceNumberGeneratorModel);
        assertNotSame("duplicate must be a different object", original, duplicate);
        assertEquals("duplicate must be equal to original", original, duplicate);
    }

    /**
     * Edge case: setting a null class name should be handled gracefully.
     */
    @Test
    public void testSetNullClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClassName(null);
        assertNull("Getter must return null after setting null", model.getClassName());
    }

    /**
     * Verify that marking a model as skipped propagates correctly.
     */
    @Test
    public void testSkipFlagsPropagation() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertFalse("Initially not skipped", model.isSkipped());

        model.markAsSkipped();
        assertTrue("After markAsSkipped() it must be skipped", model.isSkipped());

        // deepMarkAsSkipped should also set the flag (same effect for leaf nodes)
        SequenceNumberGeneratorModel child = new SequenceNumberGeneratorModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();

        assertTrue("Parent must still be skipped", model.isSkipped());
        assertTrue("Child must be skipped after deepMarkAsSkipped()", child.isSkipped());
    }
}
