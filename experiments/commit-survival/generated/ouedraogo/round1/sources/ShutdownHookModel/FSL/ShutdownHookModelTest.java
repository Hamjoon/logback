package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link ShutdownHookModel}.
 *
 * The tests exercise:
 * <ul>
 *   <li>Object creation via the protected {@code makeNewInstance()}</li>
 *   <li>Copying behaviour via {@code mirror(Model)} and {@code Model.duplicate(Model)}</li>
 *   <li>State handling methods inherited from {@link Model}</li>
 *   <li>Standard {@code Object} contracts: {@code equals}, {@code hashCode} and {@code toString}</li>
 *   <li>Component specific getters/setters ({@code getClassName}/{@code setClassName})</li>
 * </ul>
 *
 * All tests are written in the same package as the class under test, allowing direct
 * access to protected members without reflection.
 */
public class ShutdownHookModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link ShutdownHookModel}
     * that is not the same instance as the caller and that the created instance
     * is of the expected type.
     */
    @Test
    public void testMakeNewInstanceCreatesNewObject() {
        ShutdownHookModel original = new ShutdownHookModel();
        ShutdownHookModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("Returned instance must be a ShutdownHookModel", copy instanceof ShutdownHookModel);
    }

    /**
     * Ensure that {@code setClassName}/{@code getClassName} work and that the
     * values survive a {@code mirror} operation.
     */
    @Test
    public void testClassNameAndMirror() {
        ShutdownHookModel source = new ShutdownHookModel();
        source.setClassName("com.example.ShutdownHook");
        source.setTag("shutdown");
        source.setLineNumber(42);
        source.addText("some body text");

        ShutdownHookModel target = new ShutdownHookModel();
        target.mirror(source);

        assertEquals("Class name should be mirrored", "com.example.ShutdownHook", target.getClassName());
        assertEquals("Tag should be mirrored", "shutdown", target.getTag());
        assertEquals("Line number should be mirrored", 42, target.getLineNumber());
        assertEquals("Body text should be mirrored", "some body text", target.getBodyText());

        // Sub‑models list should also be mirrored (even if empty)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertEquals("Sub‑model list size should be equal after mirroring", sourceSubs.size(), targetSubs.size());
    }

    /**
     * Test that {@link Model#duplicate(Model)} creates a deep copy that is
     * equal (by {@code equals}) but not the same instance.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctObject() {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("com.example.ShutdownHook");
        original.setTag("duplicate-test");
        original.setLineNumber(100);
        original.addText("duplicate body");

        Model dup = Model.duplicate(original);

        assertNotNull("duplicate must not return null", dup);
        assertTrue("duplicate must be a ShutdownHookModel", dup instanceof ShutdownHookModel);
        assertNotSame("duplicate must be a different instance", original, dup);

        ShutdownHookModel dupHook = (ShutdownHookModel) dup;

        // All visible properties should match
        assertEquals(original.getClassName(), dupHook.getClassName());
        assertEquals(original.getTag(), dupHook.getTag());
        assertEquals(original.getLineNumber(), dupHook.getLineNumber());
        assertEquals(original.getBodyText(), dupHook.getBodyText());

        // Equality contract
        assertEquals("Objects with same state must be equal", original, dupHook);
        assertEquals("Hash codes must be equal for equal objects", original.hashCode(), dupHook.hashCode());
    }

    /**
     * Verify the state‑handling flags inherited from {@link Model}.
     */
    @Test
    public void testSkipAndHandledFlags() {
        ShutdownHookModel model = new ShutdownHookModel();

        // Default state
        assertFalse("Model should not be skipped by default", model.isSkipped());
        assertFalse("Model should not be handled by default", model.isHandled());
        assertFalse("Model should not be unhandled by default", model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue("Model should be marked as skipped", model.isSkipped());

        // Mark as handled (should also clear unhandled flag)
        model.markAsHandled();
        assertTrue("Model should be marked as handled", model.isHandled());
        assertFalse("Model should not be unhandled after being handled", model.isUnhandled());

        // deepMarkAsSkipped should also set the flag (same effect for leaf nodes)
        model.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped must keep the skipped flag true", model.isSkipped());
    }

    /**
     * Equality and hash‑code contract verification.
     */
    @Test
    public void testEqualsAndHashCode() {
        ShutdownHookModel a = new ShutdownHookModel();
        a.setClassName("A");
        a.setTag("tagA");
        a.setLineNumber(1);
        a.addText("textA");

        ShutdownHookModel b = new ShutdownHookModel();
        b.setClassName("A");
        b.setTag("tagA");
        b.setLineNumber(1);
        b.addText("textA");

        ShutdownHookModel c = new ShutdownHookModel();
        c.setClassName("C");
        c.setTag("tagC");
        c.setLineNumber(2);
        c.addText("textC");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Inequality
        assertFalse(a.equals(c));
        assertFalse(b.equals(c));

        // Comparison with null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    /**
     * Simple sanity check for {@code toString()} – it must return a non‑null,
     * non‑empty string that at least contains the simple class name.
     */
    @Test
    public void testToStringContainsClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        String s = model.toString();

        assertNotNull("toString must not return null", s);
        assertThat("toString should contain class name", s, containsString(ShutdownHookModel.class.getSimpleName()));
        assertFalse("toString should not be empty", s.trim().isEmpty());
    }

    /**
     * Verify that {@code getSubModels()} returns a mutable list that can be
     * used to add child models, and that those children are preserved through
     * {@code mirror} and {@code duplicate}.
     */
    @Test
    public void testSubModelHandling() {
        ShutdownHookModel parent = new ShutdownHookModel();
        ShutdownHookModel child = new ShutdownHookModel();
        child.setClassName("child");

        parent.addSubModel(child);

        // Ensure the sub‑model is present
        List<Model> subs = parent.getSubModels();
        assertEquals("Parent should have exactly one sub‑model", 1, subs.size());
        assertSame("Stored sub‑model must be the same instance added", child, subs.get(0));

        // Mirror to a new parent and verify the child is also mirrored (same reference semantics as the original library)
        ShutdownHookModel mirroredParent = new ShutdownHookModel();
        mirroredParent.mirror(parent);
        List<Model> mirroredSubs = mirroredParent.getSubModels();
        assertEquals("Mirrored parent should have the same number of sub‑models", 1, mirroredSubs.size());
        assertEquals("Mirrored child should have the same class name", "child", ((ShutdownHookModel) mirroredSubs.get(0)).getClassName());

        // Duplicate and verify sub‑model count
        ShutdownHookModel duplicatedParent = (ShutdownHookModel) Model.duplicate(parent);
        List<Model> dupSubs = duplicatedParent.getSubModels();
        assertEquals("Duplicated parent should retain sub‑model count", 1, dupSubs.size());
        assertEquals("Duplicated child class name must match original", "child", ((ShutdownHookModel) dupSubs.get(0)).getClassName());
    }
}
