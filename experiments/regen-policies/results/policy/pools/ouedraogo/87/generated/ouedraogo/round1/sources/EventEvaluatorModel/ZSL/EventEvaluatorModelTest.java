package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModelTest {

    /**
     * Verify that {@link EventEvaluatorModel#makeNewInstance()} returns a fresh
     * instance of the same concrete type and that the new instance is independent
     * from the original.
     */
    @Test
    public void testMakeNewInstanceCreatesCorrectType() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("original");
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.setLineNumber(42);

        EventEvaluatorModel copy = original.makeNewInstance();

        // The copy must be a distinct object of the same concrete class
        assertNotSame("makeNewInstance should produce a new object", original, copy);
        assertEquals("The new instance must be of type EventEvaluatorModel",
                EventEvaluatorModel.class, copy.getClass());

        // The freshly created instance should have default (null/0) values,
        // i.e. it must not inherit the state of the original.
        assertNull("Name should be null on a fresh instance", copy.getName());
        assertNull("Class name should be null on a fresh instance", copy.getClassName());
        assertNull("Tag should be null on a fresh instance", copy.getTag());
        assertEquals("Line number should be 0 on a fresh instance", 0, copy.getLineNumber());
    }

    /**
     * NamedComponentModel provides {@code getName}/{@code setName}. Verify the
     * getter/setter work and that the value participates in {@code equals} and
     * {@code hashCode}.
     */
    @Test
    public void testNameProperty() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myEvaluator");
        assertEquals("myEvaluator", model.getName());

        // Equality based on name (and other inherited fields)
        EventEvaluatorModel same = new EventEvaluatorModel();
        same.setName("myEvaluator");
        assertEquals("Objects with same name should be equal", model, same);
        assertEquals("Hash codes must match for equal objects", model.hashCode(), same.hashCode());

        // Changing the name breaks equality
        same.setName("different");
        assertNotEquals("Objects with different name should not be equal", model, same);
    }

    /**
     * ComponentModel provides {@code getClassName}/{@code setClassName}. Test
     * that the value is stored correctly and appears in {@code toString()}.
     */
    @Test
    public void testClassNameProperty() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClassName("com.example.MyEvaluator");
        assertEquals("com.example.MyEvaluator", model.getClassName());

        String toString = model.toString();
        assertThat(toString, containsString("com.example.MyEvaluator"));
    }

    /**
     * Model offers generic metadata handling (tag, line number). Verify that
     * these fields can be set and retrieved and that the {@code isSkipped},
     * {@code isHandled} flags behave as documented.
     */
    @Test
    public void testModelMetadataAndFlags() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // Tag & line number
        model.setTag("evaluatorTag");
        model.setLineNumber(123);
        assertEquals("evaluatorTag", model.getTag());
        assertEquals(123, model.getLineNumber());

        // Skipped flag
        assertFalse("Initially not skipped", model.isSkipped());
        model.markAsSkipped();
        assertTrue("After markAsSkipped() should be skipped", model.isSkipped());

        // Handled flag
        assertFalse("Initially not handled", model.isHandled());
        model.markAsHandled();
        assertTrue("After markAsHandled() should be handled", model.isHandled());
    }

    /**
     * Verify that sub‑model handling works: we can add a child model and
     * retrieve it via {@code getSubModels()}.
     */
    @Test
    public void testSubModelManagement() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        Model child = new Model() {}; // anonymous concrete Model

        parent.addSubModel(child);
        assertEquals(1, parent.getSubModels().size());
        assertSame("The stored sub‑model must be the same instance added",
                child, parent.getSubModels().get(0));
    }

    /**
     * {@code Model.duplicate(Model)} should produce an equal but distinct copy.
     * The copy must not be the same reference and modifications to the copy must
     * not affect the original.
     */
    @Test
    public void testDuplicateCreatesEqualButSeparateInstance() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("dupTest");
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.markAsHandled();

        Model duplicate = Model.duplicate(original);

        // The duplicate should be an instance of EventEvaluatorModel
        assertTrue("Duplicate should be an EventEvaluatorModel",
                duplicate instanceof EventEvaluatorModel);
        EventEvaluatorModel dup = (EventEvaluatorModel) duplicate;

        // Equality and hash code
        assertEquals("Duplicate must be equal to original", original, dup);
        assertEquals(original.hashCode(), dup.hashCode());

        // Distinct object
        assertNotSame("Duplicate must be a different object", original, dup);

        // Changing duplicate must not affect original
        dup.setName("changed");
        assertNotEquals("After changing duplicate, objects should no longer be equal",
                original, dup);
        assertEquals("Original name must stay unchanged", "dupTest", original.getName());
    }

    /**
     * Ensure that {@code toString()} never returns {@code null} and includes
     * class‑specific information (the simple class name at least).
     */
    @Test
    public void testToStringNeverNullAndContainsClassName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        String s = model.toString();
        assertNotNull("toString() must never return null", s);
        assertThat(s, containsString(EventEvaluatorModel.class.getSimpleName()));
    }

    /**
     * Verify that {@code mirror(Model)} copies the relevant state from another
     * model. This test uses two distinct instances, mirrors one into the other,
     * and checks that the target now equals the source.
     */
    @Test
    public void testMirrorCopiesState() {
        EventEvaluatorModel source = new EventEvaluatorModel();
        source.setName("source");
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.markAsHandled();

        EventEvaluatorModel target = new EventEvaluatorModel();
        target.setName("target");
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.markAsSkipped(); // different flag state

        // Mirror source into target
        target.mirror(source);

        // After mirroring, target should be equal to source
        assertEquals("Target should be equal to source after mirror", source, target);
        assertEquals("Handled flag should be copied", source.isHandled(), target.isHandled());
        assertEquals("Skipped flag should be copied", source.isSkipped(), target.isSkipped());
    }
}
