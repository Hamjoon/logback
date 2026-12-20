package ch.qos.logback.core.model;

// JUnit 4 imports
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

// Java imports
import java.util.List;

/**
 * Comprehensive tests for {@link StatusListenerModel}.
 * The tests cover:
 * <ul>
 *   <li>Object creation via the protected {@code makeNewInstance} method.</li>
 *   <li>Inherited {@link Model} and {@link ComponentModel} behaviours:
 *       <ul>
 *         <li>class name handling</li>
 *         <li>tag handling</li>
 *         <li>line number handling</li>
 *         <li>body text handling</li>
 *         <li>sub‑model handling</li>
 *         <li>skip / handled flags</li>
 *         <li>duplicate and mirror utilities</li>
 *         <li>equals / hashCode contracts</li>
 *       </ul>
 *   </li>
 * </ul>
 */
public class StatusListenerModelTest {

    /**
     * Verify that the protected {@code makeNewInstance} method creates a fresh
     * {@link StatusListenerModel} instance of the correct type and that the
     * returned instance is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        StatusListenerModel original = new StatusListenerModel();
        // call protected method from same package
        StatusListenerModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof StatusListenerModel);
    }

    /**
     * Test the basic getters and setters inherited from {@link ComponentModel}
     * and {@link Model}.
     */
    @Test
    public void testBasicProperties() {
        StatusListenerModel model = new StatusListenerModel();

        // class name
        model.setClassName("ch.qos.logback.core.model.StatusListenerModel");
        assertEquals("ch.qos.logback.core.model.StatusListenerModel", model.getClassName());

        // tag
        model.setTag("statusListener");
        assertEquals("statusListener", model.getTag());

        // line number
        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // body text
        model.addText("some body text");
        assertEquals("some body text", model.getBodyText());
    }

    /**
     * Verify that sub‑model handling works correctly and that {@code deepMarkAsSkipped}
     * propagates the skip flag to sub‑models.
     */
    @Test
    public void testSubModelAndDeepSkip() {
        StatusListenerModel parent = new StatusListenerModel();
        ComponentModel child1 = new ComponentModel();
        ComponentModel child2 = new ComponentModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subModels = parent.getSubModels();
        assertThat(subModels, containsInAnyOrder(child1, child2));

        // Initially none are skipped
        assertFalse(parent.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        // deepMarkAsSkipped should affect both parent and children
        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    /**
     * Test the handled / unhandled flags.
     */
    @Test
    public void testHandledFlags() {
        StatusListenerModel model = new StatusListenerModel();

        // By default a model is unhandled
        assertTrue(model.isUnhandled());
        assertFalse(model.isHandled());

        // Mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a deep copy with the same
     * property values but a distinct object graph.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        StatusListenerModel original = new StatusListenerModel();
        original.setClassName("OriginalClass");
        original.setTag("origTag");
        original.setLineNumber(7);
        original.addText("original text");

        ComponentModel sub = new ComponentModel();
        sub.setClassName("SubClass");
        sub.addText("sub text");
        original.addSubModel(sub);

        // Perform duplication
        Model duplicateModel = Model.duplicate(original);
        assertNotNull(duplicateModel);
        assertTrue(duplicateModel instanceof StatusListenerModel);
        StatusListenerModel duplicate = (StatusListenerModel) duplicateModel;

        // Verify primitive properties are equal
        assertEquals(original.getClassName(), duplicate.getClassName());
        assertEquals(original.getTag(), duplicate.getTag());
        assertEquals(original.getLineNumber(), duplicate.getLineNumber());
        assertEquals(original.getBodyText(), duplicate.getBodyText());

        // Verify sub‑model list equality but distinct instances
        List<Model> originalSubs = original.getSubModels();
        List<Model> duplicateSubs = duplicate.getSubModels();

        assertEquals(originalSubs.size(), duplicateSubs.size());
        assertNotSame(originalSubs.get(0), duplicateSubs.get(0));

        ComponentModel duplicateSub = (ComponentModel) duplicateSubs.get(0);
        assertEquals(sub.getClassName(), duplicateSub.getClassName());
        assertEquals(sub.getBodyText(), duplicateSub.getBodyText());
    }

    /**
     * Test the {@code mirror} method copies all mutable state from one model to another.
     */
    @Test
    public void testMirrorCopiesState() {
        StatusListenerModel source = new StatusListenerModel();
        source.setClassName("SourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("source body");
        ComponentModel child = new ComponentModel();
        child.setClassName("ChildClass");
        source.addSubModel(child);

        StatusListenerModel target = new StatusListenerModel();
        // Ensure target starts with different values
        target.setClassName("TargetClass");
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("target body");

        // Mirror source onto target
        target.mirror(source);

        // All mutable fields should now match the source
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Sub‑models should be mirrored (the list should contain a copy of the child)
        List<Model> targetSubs = target.getSubModels();
        assertEquals(1, targetSubs.size());
        Model mirroredChild = targetSubs.get(0);
        assertTrue(mirroredChild instanceof ComponentModel);
        assertEquals(child.getClassName(), ((ComponentModel) mirroredChild).getClassName());
    }

    /**
     * Verify the {@code equals} and {@code hashCode} contracts.
     */
    @Test
    public void testEqualsAndHashCode() {
        StatusListenerModel a = new StatusListenerModel();
        a.setClassName("AClass");
        a.setTag("aTag");
        a.setLineNumber(10);
        a.addText("text");

        StatusListenerModel b = new StatusListenerModel();
        b.setClassName("AClass");
        b.setTag("aTag");
        b.setLineNumber(10);
        b.addText("text");

        // Initially equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property on b – they should no longer be equal
        b.setLineNumber(11);
        assertNotEquals(a, b);
        // hashCode may differ; we just ensure it's not equal in this case
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /**
     * Ensure {@code toString} returns a non‑null, non‑empty representation.
     */
    @Test
    public void testToStringNotEmpty() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName("SomeClass");
        String s = model.toString();
        assertNotNull(s);
        assertFalse(s.trim().isEmpty());
    }

    /**
     * Verify that {@code idString} produces a string that contains the class name
     * and a unique identifier (implementation detail of Model).
     */
    @Test
    public void testIdStringContainsClassName() {
        StatusListenerModel model = new StatusListenerModel();
        String id = model.idString();
        assertNotNull(id);
        // The idString is expected to start with the simple class name
        assertThat(id, startsWith(StatusListenerModel.class.getSimpleName()));
    }
}
