package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModelTest {

    /** 
     * Verify that the protected {@code makeNewInstance()} method creates a fresh 
     * {@link EventEvaluatorModel} instance of the correct type.
     */
    @Test
    public void testMakeNewInstanceCreatesCorrectType() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        EventEvaluatorModel copy = original.makeNewInstance(); // protected, same package access

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof EventEvaluatorModel);
    }

    /** Test the {@code name} property inherited from {@link INamedModel}. */
    @Test
    public void testNameProperty() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertNull(model.getName());

        model.setName("myEvaluator");
        assertEquals("myEvaluator", model.getName());

        // change name and verify it updates
        model.setName("anotherName");
        assertEquals("anotherName", model.getName());
    }

    /** Test the {@code className} property from {@link ComponentModel}. */
    @Test
    public void testClassNameProperty() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertNull(model.getClassName());

        model.setClassName("ch.qos.logback.core.model.EventEvaluatorModel");
        assertEquals("ch.qos.logback.core.model.EventEvaluatorModel", model.getClassName());
    }

    /** Verify tag and line number handling from {@link Model}. */
    @Test
    public void testTagAndLineNumber() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        model.setTag("eventEvaluator");
        assertEquals("eventEvaluator", model.getTag());

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());
    }

    /** Verify body text accumulation. */
    @Test
    public void testBodyText() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        model.addText("first part ");
        model.addText("second part");
        assertEquals("first part second part", model.getBodyText());
    }

    /** Verify sub‑model handling (add / retrieve). */
    @Test
    public void testSubModels() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        EventEvaluatorModel child1 = new EventEvaluatorModel();
        EventEvaluatorModel child2 = new EventEvaluatorModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertThat(parent.getSubModels(), hasSize(2));
        assertThat(parent.getSubModels(), contains((Model) child1, (Model) child2));
    }

    /** Test the skip / handled flags defined in {@link Model}. */
    @Test
    public void testSkipAndHandledFlags() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // default state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        // reset and mark as handled
        model = new EventEvaluatorModel(); // fresh instance
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isSkipped());
        assertFalse(model.isUnhandled());

        // deepMarkAsSkipped should also set the flag
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
    }

    /** Verify that {@code mirror} copies the relevant fields from one model to another. */
    @Test
    public void testMirrorCopiesFields() {
        EventEvaluatorModel source = new EventEvaluatorModel();
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(123);
        source.addText("source body");

        EventEvaluatorModel target = new EventEvaluatorModel();
        target.mirror(source); // protected, same package access

        // fields that are known to be mirrored by the superclass implementation
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // name and className are also part of the model hierarchy; they should be mirrored
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getClassName(), target.getClassName());

        // sub‑models are duplicated as well
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
    }

    /** Verify that {@link Model#duplicate(Model)} creates a deep copy. */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("dupName");
        original.setClassName("dupClass");
        original.setTag("dupTag");
        original.setLineNumber(77);
        original.addText("dup body");

        EventEvaluatorModel child = new EventEvaluatorModel();
        child.setName("child");
        original.addSubModel(child);

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof EventEvaluatorModel);
        EventEvaluatorModel copyModel = (EventEvaluatorModel) copy;

        // shallow fields
        assertEquals(original.getName(), copyModel.getName());
        assertEquals(original.getClassName(), copyModel.getClassName());
        assertEquals(original.getTag(), copyModel.getTag());
        assertEquals(original.getLineNumber(), copyModel.getLineNumber());
        assertEquals(original.getBodyText(), copyModel.getBodyText());

        // sub‑model list should be a different list instance but contain equivalent elements
        assertNotSame(original.getSubModels(), copyModel.getSubModels());
        assertEquals(original.getSubModels().size(), copyModel.getSubModels().size());
        assertEquals(((EventEvaluatorModel) original.getSubModels().get(0)).getName(),
                     ((EventEvaluatorModel) copyModel.getSubModels().get(0)).getName());
    }

    /** Verify {@code equals} and {@code hashCode} contract for identical models. */
    @Test
    public void testEqualsAndHashCode() {
        EventEvaluatorModel a = new EventEvaluatorModel();
        a.setName("same");
        a.setClassName("class");
        a.setTag("tag");
        a.setLineNumber(1);
        a.addText("body");

        EventEvaluatorModel b = new EventEvaluatorModel();
        b.setName("same");
        b.setClassName("class");
        b.setTag("tag");
        b.setLineNumber(1);
        b.addText("body");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change one property – they should no longer be equal
        b.setLineNumber(2);
        assertNotEquals(a, b);
    }

    /** Ensure {@code toString()} does not throw and contains class name. */
    @Test
    public void testToStringNonNull() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("stringTest");
        String s = model.toString();
        assertNotNull(s);
        assertThat(s, containsString(EventEvaluatorModel.class.getSimpleName()));
        assertThat(s, containsString("stringTest"));
    }
}
