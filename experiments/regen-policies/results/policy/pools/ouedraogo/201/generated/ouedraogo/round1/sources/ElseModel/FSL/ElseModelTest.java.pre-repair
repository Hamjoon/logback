package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ElseModelTest {

    /**
     * Verify that the protected {@code makeNewInstance} method creates a fresh {@link ElseModel}
     * instance that is not the same as the caller.
     */
    @Test
    public void testMakeNewInstanceViaReflection() throws Exception {
        ElseModel original = new ElseModel();

        // Use reflection to access the protected method
        Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object newInstance = makeNewInstanceMethod.invoke(original);

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("Returned instance must be an ElseModel", newInstance instanceof ElseModel);
        assertNotSame("Returned instance must be a different object", original, newInstance);
    }

    /**
     * The {@code duplicate} static method of {@link Model} should create a deep copy of an
     * {@link ElseModel}, preserving all mutable state (tag, line number, body text, sub‑models)
     * while producing a distinct object.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        // Prepare original ElseModel with a variety of state
        ElseModel original = new ElseModel();
        original.setTag("else-tag");
        original.setLineNumber(42);
        original.addText("some body text");
        original.addText(" more text");

        // Add a sub‑model (plain Model instance) to verify deep copy of the list
        Model subModel = new Model();
        subModel.setTag("sub");
        subModel.setLineNumber(7);
        original.addSubModel(subModel);

        // Perform duplication
        Model duplicated = Model.duplicate(original);
        assertTrue("Duplicated model must be an ElseModel", duplicated instanceof ElseModel);
        ElseModel copy = (ElseModel) duplicated;

        // Verify that the copy has the same logical state
        assertEquals("Tag should be copied", original.getTag(), copy.getTag());
        assertEquals("Line number should be copied", original.getLineNumber(), copy.getLineNumber());
        assertEquals("Body text should be copied", original.getBodyText(), copy.getBodyText());

        // Verify sub‑model list is copied (same size, same content, but different list instance)
        List<Model> originalSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertNotSame("Sub‑model list should be a new list instance", originalSubs, copySubs);
        assertEquals("Sub‑model list size should be equal", originalSubs.size(), copySubs.size());
        assertEquals("Sub‑model element should be equal", originalSubs.get(0), copySubs.get(0));

        // Mutating the original after duplication must NOT affect the copy
        original.setTag("changed-tag");
        original.setLineNumber(99);
        original.addText(" appended");
        original.getSubModels().clear();

        assertNotEquals("Tag change should not affect copy", original.getTag(), copy.getTag());
        assertNotEquals("Line number change should not affect copy", original.getLineNumber(), copy.getLineNumber());
        assertNotEquals("Body text change should not affect copy", original.getBodyText(), copy.getBodyText());
        assertEquals("Copy should still retain its sub‑model", 1, copy.getSubModels().size());
    }

    /**
     * Verify the skip/handle state transition methods work as defined in {@link Model}.
     */
    @Test
    public void testSkipAndHandleFlags() {
        ElseModel model = new ElseModel();

        // Initial state: neither skipped nor handled
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue("Should be marked as skipped", model.isSkipped());
        assertFalse("Skipping does not imply handled", model.isHandled());
        assertFalse("Skipping makes it not unhandled", model.isUnhandled());

        // Reset and mark as handled
        model = new ElseModel(); // fresh instance
        model.markAsHandled();
        assertTrue("Should be marked as handled", model.isHandled());
        assertFalse("Handled model is not skipped", model.isSkipped());
        assertFalse("Handled model is not unhandled", model.isUnhandled());

        // Deep mark as skipped should cascade to sub‑models
        ElseModel parent = new ElseModel();
        Model child = new Model();
        parent.addSubModel(child);
        parent.deepMarkAsSkipped();

        assertTrue("Parent should be skipped after deepMarkAsSkipped", parent.isSkipped());
        assertTrue("Child should also be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    /**
     * Verify tag and line‑number getters/setters work correctly.
     */
    @Test
    public void testTagAndLineNumber() {
        ElseModel model = new ElseModel();

        model.setTag("myTag");
        assertEquals("Tag getter should return the value set", "myTag", model.getTag());

        model.setLineNumber(123);
        assertEquals("Line number getter should return the value set", 123, model.getLineNumber());
    }

    /**
     * Verify body‑text handling (addText / getBodyText).
     */
    @Test
    public void testBodyTextManipulation() {
        ElseModel model = new ElseModel();

        model.addText("first");
        model.addText(" second");
        assertEquals("Body text should be concatenated in order of addition",
                "first second", model.getBodyText());
    }

    /**
     * Verify sub‑model collection management.
     */
    @Test
    public void testSubModelManagement() {
        ElseModel parent = new ElseModel();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals("Should contain two sub‑models", 2, subs.size());
        assertSame("First sub‑model should be child1", child1, subs.get(0));
        assertSame("Second sub‑model should be child2", child2, subs.get(1));
    }

    /**
     * Verify {@code equals}, {@code hashCode} and {@code toString} behave consistently.
     * Basic sanity checks are performed – full contract verification is delegated to Model's own tests.
     */
    @Test
    public void testEqualsHashCodeToString() {
        ElseModel a = new ElseModel();
        ElseModel b = new ElseModel();

        // Both empty and of same type => should be equal
        assertEquals("Two fresh ElseModel instances should be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change state in one instance
        a.setTag("different");
        assertNotEquals("Instances with different state should not be equal", a, b);

        // toString should contain class name (basic sanity)
        assertTrue("toString should contain class name", a.toString().contains("ElseModel"));
    }

    /**
     * Verify {@code idString} returns a non‑null, non‑empty identifier.
     */
    @Test
    public void testIdString() {
        ElseModel model = new ElseModel();
        String id = model.idString();
        assertNotNull("idString must not be null", id);
        assertFalse("idString must not be empty", id.trim().isEmpty());
    }
}
