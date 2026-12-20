package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElseModelTest {

    /**
     * Verify that the protected {@code makeNewInstance} method creates a fresh
     * {@link ElseModel} object that is not the same instance as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctElseModel() {
        ElseModel original = new ElseModel();
        ElseModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        assertTrue("Returned instance must be of type ElseModel", copy instanceof ElseModel);
    }

    /**
     * Ensure that {@code duplicate} creates a deep copy with the same visible state
     * but a different object identity.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        ElseModel source = new ElseModel();
        source.setTag("elseTag");
        source.setLineNumber(42);
        source.addText("body text");

        Model child = new Model();
        child.setTag("childTag");
        child.addText("child body");
        source.addSubModel(child);

        // Mark source as handled to verify state copying
        source.markAsHandled();

        Model duplicate = Model.duplicate(source);

        // Basic identity checks
        assertNotNull(duplicate);
        assertNotSame("duplicate should not be the same object", source, duplicate);
        assertTrue(duplicate instanceof ElseModel);

        // Verify copied fields
        assertEquals("Tag should be copied", source.getTag(), duplicate.getTag());
        assertEquals("Line number should be copied", source.getLineNumber(), duplicate.getLineNumber());
        assertEquals("Body text should be copied", source.getBodyText(), duplicate.getBodyText());

        // Verify handling state is copied
        assertTrue("Handled flag should be copied", duplicate.isHandled());
        assertFalse("Skipped flag should be false on fresh duplicate", duplicate.isSkipped());

        // Verify sub‑model list is deep‑copied
        assertEquals("Sub‑model count should match", 1, duplicate.getSubModels().size());
        Model duplicatedChild = duplicate.getSubModels().get(0);
        assertNotSame("Child model must be a new instance", child, duplicatedChild);
        assertEquals("Child tag should be copied", child.getTag(), duplicatedChild.getTag());
        assertEquals("Child body text should be copied", child.getBodyText(), duplicatedChild.getBodyText());

        // Equality contract (Model implements equals)
        assertEquals("Duplicate should be equal to source according to equals()", source, duplicate);
        assertEquals("Hash codes should be equal for equal objects", source.hashCode(), duplicate.hashCode());
    }

    /**
     * Test that {@code mirror} copies all mutable properties from another model.
     */
    @Test
    public void testMirrorCopiesStateFromAnotherModel() {
        Model source = new Model();
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.addText("source body");
        source.markAsHandled();

        ElseModel target = new ElseModel();
        // set different initial state to ensure mirroring actually changes it
        target.setTag("oldTag");
        target.setLineNumber(0);
        target.addText("old body");

        target.mirror(source);

        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
        assertTrue("Handled flag should be mirrored", target.isHandled());
    }

    /**
     * Verify skip handling: {@code markAsSkipped} and {@code isSkipped}.
     */
    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ElseModel model = new ElseModel();
        assertFalse("Initially not skipped", model.isSkipped());

        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped should be true", model.isSkipped());

        // Reset for deep test
        model = new ElseModel();
        Model child = new Model();
        model.addSubModel(child);
        assertFalse("Child initially not skipped", child.isSkipped());

        model.deepMarkAsSkipped();
        assertTrue("Parent after deepMarkAsSkipped should be skipped", model.isSkipped());
        assertTrue("Child after deepMarkAsSkipped should also be skipped", child.isSkipped());
    }

    /**
     * Test handling flags: {@code markAsHandled}, {@code isHandled},
     * {@code isUnhandled}.
     */
    @Test
    public void testHandlingFlags() {
        ElseModel model = new ElseModel();

        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        model.markAsHandled();

        assertTrue("After markAsHandled, isHandled should be true", model.isHandled());
        assertFalse("After handling, isUnhandled should be false", model.isUnhandled());
    }

    /**
     * Verify basic getters and setters for tag, line number, body text and sub‑models.
     */
    @Test
    public void testBasicProperties() {
        ElseModel model = new ElseModel();

        // Tag
        model.setTag("testTag");
        assertEquals("Tag getter should return the set value", "testTag", model.getTag());

        // Line number
        model.setLineNumber(123);
        assertEquals("Line number getter should return the set value", 123, model.getLineNumber());

        // Body text
        model.addText("first part ");
        model.addText("second part");
        assertEquals("Body text should concatenate added parts", "first part second part", model.getBodyText());

        // Sub‑models
        Model child1 = new Model();
        Model child2 = new Model();
        model.addSubModel(child1);
        model.addSubModel(child2);
        assertThat("Sub‑model list should contain both children", model.getSubModels(),
                containsInAnyOrder(child1, child2));
    }

    /**
     * Ensure {@code idString} returns a non‑null, non‑empty identifier that contains
     * the class name.
     */
    @Test
    public void testIdStringContainsClassName() {
        ElseModel model = new ElseModel();
        String id = model.idString();

        assertNotNull("idString must not be null", id);
        assertFalse("idString must not be empty", id.isEmpty());
        assertThat("idString should contain class name", id, containsString(ElseModel.class.getSimpleName()));
    }

    /**
     * Confirm that {@code toString} includes the tag (if any) and the class name.
     */
    @Test
    public void testToStringContainsTagAndClassName() {
        ElseModel model = new ElseModel();
        model.setTag("myTag");
        String str = model.toString();

        assertNotNull(str);
        assertThat(str, allOf(containsString(ElseModel.class.getSimpleName()), containsString("myTag")));
    }
}
