package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorModelTest {

    /**
     * Verify that the overridden {@code makeNewInstance} method creates a
     * fresh {@link SequenceNumberGeneratorModel} object that is not the same
     * instance as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", copy);
        assertNotSame("Returned instance must be a new object", original, copy);
        assertEquals("Returned instance must be of type SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class, copy.getClass());
    }

    /**
     * The static {@code Model.duplicate} method should produce an equal but
     * distinct copy of the model. Changing the copy must not affect the
     * original.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("my.Class");
        original.setTag("seqTag");
        original.setLineNumber(42);
        original.addText("sample body");

        Model duplicate = Model.duplicate(original);

        assertNotNull("duplicate must not be null", duplicate);
        assertTrue("duplicate must be a SequenceNumberGeneratorModel",
                duplicate instanceof SequenceNumberGeneratorModel);
        assertNotSame("duplicate must be a different instance", original, duplicate);
        assertEquals("duplicate must be equal to the original", original, duplicate);

        // Mutate the duplicate and verify the original stays unchanged
        ((SequenceNumberGeneratorModel) duplicate).setClassName("other.Class");
        assertNotEquals("Changing duplicate must not affect original",
                original.getClassName(),
                ((SequenceNumberGeneratorModel) duplicate).getClassName());
    }

    /**
     * The {@code mirror} method (inherited from {@link Model}) should copy
     * all mutable state from the source model to the target model.
     */
    @Test
    public void testMirrorCopiesRelevantProperties() {
        SequenceNumberGeneratorModel source = new SequenceNumberGeneratorModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("source body");

        SequenceNumberGeneratorModel target = new SequenceNumberGeneratorModel();
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("target body");

        // Perform the mirroring
        target.mirror(source);

        assertEquals("Class name should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
    }

    /**
     * Verify the default flag states (skipped/handled/unhandled) and that the
     * corresponding mutators affect the state as expected.
     */
    @Test
    public void testDefaultStateFlags() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // Default state – library defines these as false initially
        assertFalse("Model should not be marked as skipped by default", model.isSkipped());
        assertFalse("Model should not be marked as handled by default", model.isHandled());
        assertFalse("Model should not be marked as unhandled by default", model.isUnhandled());

        model.markAsSkipped();
        assertTrue("Model must be reported as skipped after markAsSkipped()", model.isSkipped());

        model.markAsHandled();
        assertTrue("Model must be reported as handled after markAsHandled()", model.isHandled());
    }

    /**
     * Ensure that sub‑model handling works: adding sub‑models should reflect in
     * {@code getSubModels()} in the order they were added.
     */
    @Test
    public void testSubModelManagement() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel child1 = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel child2 = new SequenceNumberGeneratorModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertThat("Parent should contain exactly two sub‑models", parent.getSubModels(), hasSize(2));
        assertThat("Sub‑models must be returned in insertion order",
                parent.getSubModels(), contains((Model) child1, (Model) child2));
    }

    /**
     * The {@code toString} and {@code idString} methods are used for debugging.
     * They must never return {@code null} and should contain at least some
     * identifying information (class name or tag).
     */
    @Test
    public void testToStringAndIdStringAreNonNull() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClassName("test.Class");
        model.setTag("testTag");

        String toString = model.toString();
        String idString = model.idString();

        assertNotNull("toString must not return null", toString);
        assertNotNull("idString must not return null", idString);
        assertThat("toString should contain class name or tag",
                toString, anyOf(containsString("test.Class"), containsString("testTag")));
    }

    /**
     * Verify that {@code equals} and {@code hashCode} obey the contract:
     * equal objects have equal hash codes, and a mutation that changes a
     * significant field makes the objects unequal.
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        SequenceNumberGeneratorModel a = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel b = new SequenceNumberGeneratorModel();

        a.setClassName("same.Class");
        b.setClassName("same.Class");

        assertEquals("Objects with same state must be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change a significant field in 'b' and verify inequality
        b.setTag("differentTag");
        assertNotEquals("Objects must not be equal after state change", a, b);
    }
}
