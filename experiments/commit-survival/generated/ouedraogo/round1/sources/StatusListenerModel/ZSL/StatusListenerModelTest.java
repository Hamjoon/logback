package ch.qos.logback.core.model;

import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusListenerModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link StatusListenerModel}
     * that is not the same instance as the caller and is of the correct type.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        StatusListenerModel original = new StatusListenerModel();
        ComponentModel newInstance = original.makeNewInstance();

        assertNotSame("makeNewInstance should return a new object", original, newInstance);
        assertTrue("Returned object must be a StatusListenerModel",
                newInstance instanceof StatusListenerModel);
    }

    /**
     * Test the basic getter/setter for the class name inherited from {@link ComponentModel}.
     */
    @Test
    public void testClassNameGetterSetter() {
        StatusListenerModel model = new StatusListenerModel();
        String className = "ch.qos.logback.core.status.OnConsoleStatusListener";
        model.setClassName(className);
        assertEquals(className, model.getClassName());
    }

    /**
     * Verify that tag and line number handling works as defined in {@link Model}.
     */
    @Test
    public void testTagAndLineNumber() {
        StatusListenerModel model = new StatusListenerModel();
        String tag = "statusListener";
        int line = 42;

        model.setTag(tag);
        model.setLineNumber(line);

        assertEquals(tag, model.getTag());
        assertEquals(line, model.getLineNumber());
    }

    /**
     * Ensure that sub‑model handling works: added sub‑models are stored and retrievable.
     */
    @Test
    public void testSubModelManagement() {
        StatusListenerModel parent = new StatusListenerModel();
        StatusListenerModel child = new StatusListenerModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertThat(subs, hasSize(1));
        assertSame(child, subs.get(0));
    }

    /**
     * Test body text accumulation using {@code addText()} and {@code getBodyText()}.
     */
    @Test
    public void testBodyTextAccumulation() {
        StatusListenerModel model = new StatusListenerModel();
        model.addText("first");
        model.addText(" second");
        model.addText(" third");

        assertEquals("first second third", model.getBodyText());
    }

    /**
     * Verify that {@code duplicate()} creates a new instance with the same state
     * (class name, tag, line number, body text) but a different object identity.
     */
    @Test
    public void testDuplicateCopiesState() {
        StatusListenerModel original = new StatusListenerModel();
        original.setClassName("org.example.Listener");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("hello");

        Model copy = Model.duplicate(original);
        assertNotSame("duplicate should produce a different object", original, copy);
        assertTrue("copy should be a StatusListenerModel", copy instanceof StatusListenerModel);

        StatusListenerModel copyCast = (StatusListenerModel) copy;
        assertEquals(original.getClassName(), copyCast.getClassName());
        assertEquals(original.getTag(), copyCast.getTag());
        assertEquals(original.getLineNumber(), copyCast.getLineNumber());
        assertEquals(original.getBodyText(), copyCast.getBodyText());
    }

    /**
     * Test the protected {@code mirror()} method by copying state from a source
     * model to a target model and verifying that all mutable fields match.
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        StatusListenerModel source = new StatusListenerModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("source text");

        StatusListenerModel target = new StatusListenerModel();
        // Ensure target starts with different values
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("target text");

        // mirror is protected; accessible because we are in the same package
        target.mirror(source);

        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
    }

    /**
     * Verify the skip/handled flags defined in {@link Model}.
     */
    @Test
    public void testSkipAndHandledFlags() {
        StatusListenerModel model = new StatusListenerModel();

        // Initially none of the flags are set
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // Mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());

        // deepMarkAsSkipped should also set the flag (same effect for leaf nodes)
        model = new StatusListenerModel(); // reset
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
    }

    /**
     * Equality contract: two models with identical mutable state should be equal
     * and have the same hash code, while differing state should make them unequal.
     */
    @Test
    public void testEqualsAndHashCode() {
        StatusListenerModel a = new StatusListenerModel();
        a.setClassName("A");
        a.setTag("tag");
        a.setLineNumber(10);
        a.addText("text");

        StatusListenerModel b = new StatusListenerModel();
        b.setClassName("A");
        b.setTag("tag");
        b.setLineNumber(10);
        b.addText("text");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change one field and verify inequality
        b.setLineNumber(11);
        assertNotEquals(a, b);
    }

    /**
     * Ensure that {@code toString()} returns a non‑null, informative representation.
     */
    @Test
    public void testToStringIsNonNull() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName("MyListener");
        String str = model.toString();
        assertNotNull(str);
        assertThat(str, containsString("MyListener"));
    }
}
