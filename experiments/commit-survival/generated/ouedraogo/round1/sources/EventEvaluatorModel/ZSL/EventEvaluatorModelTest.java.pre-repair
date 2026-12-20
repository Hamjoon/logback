package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a brand‑new {@link EventEvaluatorModel}
     * whose state is independent from the original instance.
     */
    @Test
    public void testMakeNewInstanceCreatesSeparateInstance() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("original");
        original.setClassName("com.example.Original");
        original.setTag("origTag");
        original.setLineNumber(100);
        original.addText("original body text");
        original.addSubModel(new Model());

        EventEvaluatorModel copy = original.makeNewInstance();

        // The copy must be a different object and must not inherit any of the original's state.
        assertNotSame("makeNewInstance should return a new object", original, copy);
        assertNull("Name should be null in a fresh instance", copy.getName());
        assertNull("Class name should be null in a fresh instance", copy.getClassName());
        assertNull("Tag should be null in a fresh instance", copy.getTag());
        assertEquals("Line number should default to 0", 0, copy.getLineNumber());
        assertTrue("Body text should be empty in a fresh instance",
                copy.getBodyText() == null || copy.getBodyText().isEmpty());
        assertTrue("Sub‑model list should be empty in a fresh instance",
                copy.getSubModels().isEmpty());
    }

    /**
     * {@link Model#duplicate(Model)} should produce an equal but distinct instance.
     * The duplicated object must retain all property values of the source.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctObject() {
        EventEvaluatorModel source = new EventEvaluatorModel();
        source.setName("duplicateMe");
        source.setClassName("com.example.Dup");
        source.setTag("dupTag");
        source.setLineNumber(55);
        source.addText("duplicate body");
        Model sub = new Model();
        source.addSubModel(sub);

        Model dupModel = Model.duplicate(source);
        assertNotSame("duplicate should return a new instance", source, dupModel);
        assertTrue("duplicate should be an EventEvaluatorModel", dupModel instanceof EventEvaluatorModel);

        EventEvaluatorModel dup = (EventEvaluatorModel) dupModel;

        // Verify that every public getter returns the same value as the source.
        assertEquals(source.getName(), dup.getName());
        assertEquals(source.getClassName(), dup.getClassName());
        assertEquals(source.getTag(), dup.getTag());
        assertEquals(source.getLineNumber(), dup.getLineNumber());
        assertEquals(source.getBodyText(), dup.getBodyText());
        assertEquals("Sub‑model list size must be preserved",
                source.getSubModels().size(), dup.getSubModels().size());
    }

    /**
     * Equality and hash‑code must be consistent. Two models with identical
     * logical state should be equal and have the same hash code; a difference
     * in any property must break equality.
     */
    @Test
    public void testEqualsAndHashCodeContract() {
        EventEvaluatorModel a = new EventEvaluatorModel();
        a.setName("same");
        a.setClassName("same.Class");
        a.setTag("sameTag");
        a.setLineNumber(1);
        a.addText("same body");

        EventEvaluatorModel b = new EventEvaluatorModel();
        b.setName("same");
        b.setClassName("same.Class");
        b.setTag("sameTag");
        b.setLineNumber(1);
        b.addText("same body");

        // Objects with identical state must be equal.
        assertEquals("Objects with same state should be equal", a, b);
        assertEquals("Equal objects must have identical hash codes", a.hashCode(), b.hashCode());

        // Changing a single field must break equality.
        b.setLineNumber(2);
        assertNotEquals("Objects differing by one field must not be equal", a, b);
    }

    /**
     * Verify the handling of the skip/handle flags defined in {@link Model}.
     */
    @Test
    public void testSkipAndHandleFlags() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // Default state.
        assertFalse("Model should not be skipped initially", model.isSkipped());
        assertFalse("Model should not be handled initially", model.isHandled());
        assertTrue("Model should be unhandled initially", model.isUnhandled());

        // Mark as skipped.
        model.markAsSkipped();
        assertTrue("markAsSkipped should set the skipped flag", model.isSkipped());

        // deepMarkAsSkipped should also leave the skipped flag true.
        model.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped should keep the skipped flag true", model.isSkipped());

        // Mark as handled.
        model.markAsHandled();
        assertTrue("markAsHandled should set the handled flag", model.isHandled());
        assertFalse("After handling, isUnhandled must be false", model.isUnhandled());
    }

    /**
     * The {@code toString()} implementation should contain the most relevant
     * identifying information (name and class name) to aid debugging.
     */
    @Test
    public void testToStringContainsRelevantInfo() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myEvaluator");
        model.setClassName("com.example.Evaluator");

        String representation = model.toString();
        assertNotNull("toString must not return null", representation);
        assertThat("toString should contain the model name", representation, containsString("myEvaluator"));
        assertThat("toString should contain the class name", representation, containsString("com.example.Evaluator"));
    }
}
