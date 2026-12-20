package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit4 test suite for {@link ThenModel}.
 *
 * The tests exercise the behavior inherited from {@link Model} and the
 * overridden {@code makeNewInstance()} method that creates a fresh
 * {@code ThenModel} instance.
 *
 * The test class deliberately avoids any external libraries beyond the
 * ones listed in the prompt (JUnit, Hamcrest and the Logback model API).
 */
public class ThenModelTest {

    /**
     * Helper method that creates a fully‑populated {@code ThenModel}
     * instance used by several test cases.
     */
    private ThenModel createPopulatedModel() {
        ThenModel model = new ThenModel();
        model.setTag("myTag");
        model.setLineNumber(123);
        model.addText("first part ");
        model.addText("second part");
        // add a child sub‑model
        ThenModel child = new ThenModel();
        child.setTag("childTag");
        child.setLineNumber(456);
        child.addText("child text");
        model.addSubModel(child);
        return model;
    }

    /**
     * Verify that the protected {@code makeNewInstance()} method is correctly
     * overridden to produce a {@code ThenModel} instance.  The easiest way
     * to exercise it is via {@link Model#duplicate(Model)} which internally
     * calls {@code makeNewInstance()}.
     */
    @Test
    public void testDuplicateCreatesThenModelInstance() {
        ThenModel original = createPopulatedModel();

        // Duplicate the model – this should invoke the overridden makeNewInstance()
        Model duplicate = Model.duplicate(original);

        // The duplicate must be a distinct object of the same concrete type
        assertNotSame("Duplicate should be a different object", original, duplicate);
        assertTrue("Duplicate should be an instance of ThenModel",
                duplicate instanceof ThenModel);

        ThenModel copy = (ThenModel) duplicate;

        // Verify that all mutable state has been copied
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // Sub‑model list should be copied (deep copy semantics are not defined,
        // but we expect at least the same size and same content types)
        assertEquals(original.getSubModels().size(), copy.getSubModels().size());
        assertThat(copy.getSubModels(), Matchers.containsInAnyOrder(
                Matchers.instanceOf(ThenModel.class)));

        // Verify that the child's properties were also copied
        Model originalChild = original.getSubModels().get(0);
        Model copyChild = copy.getSubModels().get(0);
        assertEquals(originalChild.getTag(), copyChild.getTag());
        assertEquals(originalChild.getLineNumber(), copyChild.getLineNumber());
        assertEquals(originalChild.getBodyText(), copyChild.getBodyText());
    }

    /**
     * Test the {@code markAsSkipped()} and {@code deepMarkAsSkipped()}
     * semantics.
     */
    @Test
    public void testSkipFlags() {
        ThenModel parent = new ThenModel();
        ThenModel child = new ThenModel();
        parent.addSubModel(child);

        // markAsSkipped affects only the instance on which it is called
        parent.markAsSkipped();
        assertTrue("Parent should be marked as skipped", parent.isSkipped());
        assertFalse("Child should NOT be marked as skipped by markAsSkipped()", child.isSkipped());

        // deepMarkAsSkipped propagates the flag to sub‑models
        parent.deepMarkAsSkipped();
        assertTrue("Child should be marked as skipped after deepMarkAsSkipped()", child.isSkipped());
    }

    /**
     * Verify handling flags: {@code markAsHandled()}, {@code isHandled()}
     * and {@code isUnhandled()}.
     */
    @Test
    public void testHandledFlags() {
        ThenModel model = new ThenModel();

        // Initially a model is unhandled
        assertFalse("Model should not be handled initially", model.isHandled());
        assertTrue("Model should be unhandled initially", model.isUnhandled());

        // After marking as handled
        model.markAsHandled();
        assertTrue("Model should be handled after markAsHandled()", model.isHandled());
        assertFalse("Model should not be unhandled after markAsHandled()", model.isUnhandled());
    }

    /**
     * Simple getters/setters for tag and line number.
     */
    @Test
    public void testTagAndLineNumber() {
        ThenModel model = new ThenModel();
        String tag = "sampleTag";
        int line = 77;

        model.setTag(tag);
        model.setLineNumber(line);

        assertEquals(tag, model.getTag());
        assertEquals(line, model.getLineNumber());
    }

    /**
     * Verify that body text handling works as expected.
     */
    @Test
    public void testBodyText() {
        ThenModel model = new ThenModel();
        model.addText("Hello");
        model.addText(", ");
        model.addText("world!");

        String expected = "Hello, world!";
        assertEquals("Aggregated body text should match", expected, model.getBodyText());
    }

    /**
     * Ensure sub‑model management via {@code addSubModel()} and
     * {@code getSubModels()} behaves correctly.
     */
    @Test
    public void testSubModelManagement() {
        ThenModel parent = new ThenModel();
        ThenModel child1 = new ThenModel();
        ThenModel child2 = new ThenModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertEquals("Parent should contain two sub‑models", 2, parent.getSubModels().size());
        assertThat(parent.getSubModels(), Matchers.contains(child1, child2));
    }

    /**
     * Verify that {@code equals()} and {@code hashCode()} are consistent.
     * Two models with identical state should be equal and have the same hash code.
     */
    @Test
    public void testEqualsAndHashCode() {
        ThenModel modelA = createPopulatedModel();
        ThenModel modelB = createPopulatedModel();

        // They should be equal in content
        assertEquals("Models with identical state should be equal", modelA, modelB);
        // And their hash codes must match
        assertEquals("Equal models must have identical hash codes", modelA.hashCode(), modelB.hashCode());

        // Reflexivity
        assertEquals("Model must be equal to itself", modelA, modelA);

        // Non‑nullity
        assertNotEquals("Model must not be equal to null", modelA, null);

        // Different class
        assertNotEquals("Model must not be equal to an object of another class",
                modelA, new Object());
    }

    /**
     * The {@code idString()} method should return a non‑null identifier.
     */
    @Test
    public void testIdStringNotNull() {
        ThenModel model = new ThenModel();
        assertNotNull("idString() should never return null", model.idString());
    }
}
