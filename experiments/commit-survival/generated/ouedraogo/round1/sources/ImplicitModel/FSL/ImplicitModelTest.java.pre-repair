package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive tests for {@link ImplicitModel}.
 * The tests cover the behavior inherited from {@link ComponentModel} and {@link Model},
 * as well as the overridden {@code makeNewInstance} method.
 */
public class ImplicitModelTest {

    /**
     * Verify that the protected {@code makeNewInstance} method returns a fresh
     * {@link ImplicitModel} instance.
     */
    @Test
    public void testMakeNewInstanceCreatesImplicitModel() throws Exception {
        ImplicitModel model = new ImplicitModel();
        Method makeNewInstance = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        Object newInstance = makeNewInstance.invoke(model);
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("makeNewInstance must return an ImplicitModel", newInstance instanceof ImplicitModel);
        assertNotSame("The new instance must be a different object", model, newInstance);
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a deep copy that is
     * equal (but not identical) to the original.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        ImplicitModel original = new ImplicitModel();
        original.setClassName("com.example.Foo");
        original.setTag("myTag");
        original.setLineNumber(42);
        original.addText("some body text");

        // add a child model to test deep copy of sub‑models
        ImplicitModel child = new ImplicitModel();
        child.setClassName("com.example.Bar");
        original.addSubModel(child);

        Model copy = Model.duplicate(original);

        assertNotSame("duplicate should return a different instance", original, copy);
        assertTrue("copy should be an ImplicitModel", copy instanceof ImplicitModel);
        assertEquals("copy should be equal to original", original, copy);
        // ensure sub‑model was also copied
        List<Model> originalSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertEquals("sub‑model list size must match", originalSubs.size(), copySubs.size());
        assertEquals("sub‑model element must be equal", originalSubs.get(0), copySubs.get(0));
        assertNotSame("sub‑model element must be a different instance", originalSubs.get(0), copySubs.get(0));
    }

    /**
     * Test that the protected {@code mirror} method copies all mutable state
     * from one model to another.
     */
    @Test
    public void testMirrorCopiesState() throws Exception {
        ImplicitModel source = new ImplicitModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.addText("source body");

        ImplicitModel target = new ImplicitModel();
        // invoke protected mirror via reflection
        Method mirror = ComponentModel.class.getDeclaredMethod("mirror", Model.class);
        mirror.setAccessible(true);
        mirror.invoke(target, source);

        assertEquals("className must be mirrored", source.getClassName(), target.getClassName());
        assertEquals("tag must be mirrored", source.getTag(), target.getTag());
        assertEquals("lineNumber must be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("body text must be mirrored", source.getBodyText(), target.getBodyText());
        // sub‑models list should also be mirrored (empty in this case)
        assertEquals("sub‑model list must be mirrored", source.getSubModels().size(), target.getSubModels().size());
    }

    /**
     * Verify equals / hashCode contract for identical and different models.
     */
    @Test
    public void testEqualsAndHashCode() {
        ImplicitModel a = new ImplicitModel();
        a.setClassName("A");
        a.setTag("tag");
        a.setLineNumber(1);
        a.addText("text");

        ImplicitModel b = new ImplicitModel();
        b.setClassName("A");
        b.setTag("tag");
        b.setLineNumber(1);
        b.addText("text");

        ImplicitModel c = new ImplicitModel();
        c.setClassName("C"); // different

        assertEquals("Objects with same state must be equal", a, b);
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());

        assertNotEquals("Objects with different state must not be equal", a, c);
        // hash code may collide by chance, but we assert inequality is allowed
    }

    /**
     * Test the skip / handle flags and their interactions.
     */
    @Test
    public void testSkipAndHandleFlags() {
        ImplicitModel model = new ImplicitModel();

        // Initially everything is false
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        // Mark as handled
        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled must be true", model.isHandled());
        assertFalse("After markAsHandled, isUnhandled must be false", model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped must be true", model.isSkipped());
    }

    /**
     * Verify that {@code deepMarkAsSkipped} propagates the skipped state to all
     * descendant models.
     */
    @Test
    public void testDeepMarkAsSkippedPropagates() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child1 = new ImplicitModel();
        ImplicitModel child2 = new ImplicitModel();

        parent.addSubModel(child1);
        child1.addSubModel(child2);

        // none are skipped yet
        assertFalse(parent.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue("Parent must be skipped", parent.isSkipped());
        assertTrue("First level child must be skipped", child1.isSkipped());
        assertTrue("Second level child must be skipped", child2.isSkipped());
    }

    /**
     * Test tag and line number getters / setters.
     */
    @Test
    public void testTagAndLineNumber() {
        ImplicitModel model = new ImplicitModel();

        model.setTag("myTag");
        assertEquals("Tag getter must return the value set", "myTag", model.getTag());

        model.setLineNumber(123);
        assertEquals("Line number getter must return the value set", 123, model.getLineNumber());
    }

    /**
     * Verify sub‑model handling.
     */
    @Test
    public void testSubModelManagement() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child = new ImplicitModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertEquals("Sub‑model list size must be 1 after addition", 1, subs.size());
        assertSame("Stored sub‑model must be the same instance added", child, subs.get(0));
    }

    /**
     * Test body text handling.
     */
    @Test
    public void testBodyText() {
        ImplicitModel model = new ImplicitModel();
        model.addText("first");
        model.addText(" second");

        assertEquals("Body text must be concatenated in order", "first second", model.getBodyText());
    }

    /**
     * Verify that {@code idString()} returns a non‑null, non‑empty string that
     * contains the class name (implementation detail of Model).
     */
    @Test
    public void testIdString() {
        ImplicitModel model = new ImplicitModel();
        String id = model.idString();
        assertNotNull("idString must not be null", id);
        assertFalse("idString must not be empty", id.isEmpty());
        assertTrue("idString should contain the simple class name",
                id.contains(ImplicitModel.class.getSimpleName()));
    }

    /**
     * Ensure {@code toString()} never returns {@code null} and provides a
     * readable representation.
     */
    @Test
    public void testToStringNotNull() {
        ImplicitModel model = new ImplicitModel();
        String s = model.toString();
        assertNotNull("toString must not return null", s);
        assertFalse("toString must not be empty", s.trim().isEmpty());
    }
}
