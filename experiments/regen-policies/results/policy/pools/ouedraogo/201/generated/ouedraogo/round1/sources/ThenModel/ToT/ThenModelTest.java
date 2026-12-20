package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ThenModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link ThenModel}
     * that is not the same object as the source and that its fields are in the
     * default state.
     */
    @Test
    public void testMakeNewInstanceCreatesNewThenModel() {
        ThenModel original = new ThenModel();
        original.setTag("original");
        original.setLineNumber(42);
        original.addText("some text");

        ThenModel copy = original.makeNewInstance();

        // The copy must be a distinct object
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        // The concrete type must be ThenModel
        assertTrue("Returned instance must be a ThenModel", copy instanceof ThenModel);
        // Default state – fields are not copied
        assertNull("Tag should be null in a fresh instance", copy.getTag());
        assertEquals("Line number should be 0 in a fresh instance", 0, copy.getLineNumber());
        assertTrue("Body text should be empty in a fresh instance", copy.getBodyText().isEmpty());
        assertTrue("Sub‑model list should be empty in a fresh instance", copy.getSubModels().isEmpty());
        assertFalse("Skipped flag must be false in a fresh instance", copy.isSkipped());
        assertFalse("Handled flag must be false in a fresh instance", copy.isHandled());
    }

    /**
     * {@link Model#duplicate(Model)} must produce an equal but distinct object.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ThenModel source = new ThenModel();
        source.setTag("dupTag");
        source.setLineNumber(7);
        source.addText("dup body");
        ThenModel child = new ThenModel();
        child.setTag("child");
        source.addSubModel(child);

        Model duplicate = Model.duplicate(source);

        // The duplicate must be a ThenModel (the concrete type is preserved)
        assertTrue(duplicate instanceof ThenModel);
        ThenModel dupThen = (ThenModel) duplicate;

        // Distinct objects
        assertNotSame("duplicate must not be the same instance", source, dupThen);
        // Equality according to Model.equals()
        assertEquals("duplicate should be equal to the source", source, dupThen);
        // Changing the duplicate must not affect the original (deep copy)
        dupThen.setTag("changed");
        assertEquals("original tag must stay unchanged", "dupTag", source.getTag());
        // Sub‑model list must also be deep‑copied
        dupThen.getSubModels().clear();
        assertEquals("original should still have one sub‑model", 1, source.getSubModels().size());
    }

    /**
     * The {@code mirror} method copies the state of the source model into the
     * target model.  After mirroring, both models should be equal but remain
     * distinct objects.
     */
    @Test
    public void testMirrorCopiesState() {
        ThenModel source = new ThenModel();
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("source body");
        ThenModel child = new ThenModel();
        child.setTag("childMirror");
        source.addSubModel(child);

        ThenModel target = new ThenModel(); // empty target
        source.mirror(target);

        // Target must now be equal to source
        assertEquals("target should be equal to source after mirroring", source, target);
        // But they must be different instances
        assertNotSame("target must be a different instance", source, target);
        // Verify deep copy of sub‑models
        assertEquals("sub‑model count must match", source.getSubModels().size(), target.getSubModels().size());
        assertNotSame("sub‑model objects must be distinct",
                source.getSubModels().get(0), target.getSubModels().get(0));
    }

    /**
     * Verify the handling of the *skipped* and *handled* flags, including the
     * deep variants that affect sub‑models.
     */
    @Test
    public void testSkipAndHandledFlags() {
        ThenModel parent = new ThenModel();
        ThenModel child = new ThenModel();
        parent.addSubModel(child);

        // Initially both flags are false
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());
        assertFalse(parent.isHandled());
        assertFalse(child.isHandled());

        // Mark parent as skipped – child stays unchanged
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse(child.isSkipped());

        // Deep skip must affect the whole tree
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());

        // Handled flag
        parent.markAsHandled();
        assertTrue(parent.isHandled());
        assertFalse(child.isHandled());

        // After deep marking handled via mirror, child should stay unchanged
        // (Model does not provide deepMarkAsHandled, we only test the existing API)
    }

    /**
     * Test management of sub‑models: adding, retrieving and ensuring the list
     * is mutable but independent of other instances.
     */
    @Test
    public void testSubModelManagement() {
        ThenModel root = new ThenModel();
        ThenModel first = new ThenModel();
        ThenModel second = new ThenModel();

        root.addSubModel(first);
        root.addSubModel(second);

        List<Model> subs = root.getSubModels();
        assertEquals("Two sub‑models should be present", 2, subs.size());
        assertTrue("First sub‑model must be present", subs.contains(first));
        assertTrue("Second sub‑model must be present", subs.contains(second));

        // Removing from the returned list should affect the model (list is live)
        subs.remove(first);
        assertEquals("After removal only one sub‑model should remain", 1, root.getSubModels().size());
        assertFalse("Removed sub‑model must no longer be present", root.getSubModels().contains(first));
    }

    /**
     * Verify that body text handling works as expected.
     */
    @Test
    public void testBodyTextManagement() {
        ThenModel model = new ThenModel();
        assertTrue("Initially body text must be empty", model.getBodyText().isEmpty());

        model.addText("Hello");
        model.addText(", World!");

        assertEquals("Body text must be concatenated in order", "Hello, World!", model.getBodyText());
    }

    /**
     * Tag and line‑number setters/getters should store and retrieve values
     * correctly.
     */
    @Test
    public void testTagAndLineNumber() {
        ThenModel model = new ThenModel();

        model.setTag("myTag");
        model.setLineNumber(1234);

        assertEquals("Tag must be stored", "myTag", model.getTag());
        assertEquals("Line number must be stored", 1234, model.getLineNumber());
    }

    /**
     * Equality and hash‑code contract: equal objects must have the same hash
     * code, and inequality must be reflected.
     */
    @Test
    public void testEqualsAndHashCode() {
        ThenModel a = new ThenModel();
        a.setTag("eq");
        a.setLineNumber(1);
        a.addText("text");

        ThenModel b = new ThenModel();
        b.setTag("eq");
        b.setLineNumber(1);
        b.addText("text");

        assertEquals("Objects with same state must be equal", a, b);
        assertEquals("Equal objects must have same hash code", a.hashCode(), b.hashCode());

        // Change a property – objects must no longer be equal
        b.setTag("different");
        assertNotEquals("Objects with different state must not be equal", a, b);
    }

    /**
     * The {@code toString()} implementation should contain the class name and,
     * if present, the tag (as provided by Model).
     */
    @Test
    public void testToStringContainsClassNameAndTag() {
        ThenModel model = new ThenModel();
        model.setTag("stringTag");

        String str = model.toString();

        assertTrue("toString should contain the simple class name",
                str.contains(ThenModel.class.getSimpleName()));
        assertTrue("toString should contain the tag value", str.contains("stringTag"));
    }
}
