package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link SiftModel}.
 * The tests exercise all public and protected behaviours inherited from {@link Model},
 * as well as the overridden {@code makeNewInstance()} method.
 */
public class SiftModelTest {

    /**
     * Helper to create a pre‑populated model used by several tests.
     */
    private SiftModel createPopulatedModel() {
        SiftModel model = new SiftModel();
        model.setTag("sift-tag");
        model.setLineNumber(42);
        model.addText("some body text");
        // add a child model
        SiftModel child = new SiftModel();
        child.setTag("child-tag");
        child.setLineNumber(100);
        child.addText("child body");
        model.addSubModel(child);
        return model;
    }

    @Test
    public void testMakeNewInstanceReturnsSiftModel() {
        SiftModel original = new SiftModel();
        Model newInstance = original.makeNewInstance();
        assertNotNull(newInstance);
        assertTrue(newInstance instanceof SiftModel);
        assertNotSame(original, newInstance);
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        SiftModel original = createPopulatedModel();
        Model copy = Model.duplicate(original);

        // Verify copy is a different instance
        assertNotSame(original, copy);
        assertTrue(copy instanceof SiftModel);

        // Verify shallow fields are duplicated
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // Verify sub‑model list is duplicated (deep copy)
        List<Model> originalSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertNotSame(originalSubs, copySubs);
        assertEquals(originalSubs.size(), copySubs.size());

        Model originalChild = originalSubs.get(0);
        Model copyChild = copySubs.get(0);
        assertNotSame(originalChild, copyChild);
        assertEquals(originalChild.getTag(), copyChild.getTag());
        assertEquals(originalChild.getLineNumber(), copyChild.getLineNumber());
        assertEquals(originalChild.getBodyText(), copyChild.getBodyText());
    }

    @Test
    public void testMirrorCopiesState() {
        SiftModel source = createPopulatedModel();
        SiftModel target = new SiftModel();

        // Ensure target starts empty
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertTrue(target.getBodyText().isEmpty());
        assertTrue(target.getSubModels().isEmpty());

        // Mirror source into target
        target.mirror(source);

        // Verify that all mutable state has been copied
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Sub‑models should also be mirrored
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        Model srcChild = source.getSubModels().get(0);
        Model tgtChild = target.getSubModels().get(0);
        assertEquals(srcChild.getTag(), tgtChild.getTag());
        assertEquals(srcChild.getLineNumber(), tgtChild.getLineNumber());
        assertEquals(srcChild.getBodyText(), tgtChild.getBodyText());
    }

    @Test
    public void testSkipAndHandledFlags() {
        SiftModel model = new SiftModel();

        // Initially not skipped/handled
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());

        // Reset and mark as handled
        model = new SiftModel(); // fresh instance
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToChildren() {
        SiftModel parent = new SiftModel();
        SiftModel child1 = new SiftModel();
        SiftModel child2 = new SiftModel();
        parent.addSubModel(child1);
        parent.addSubModel(child2);

        // Before deep skip, none are skipped
        assertFalse(parent.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        // Apply deep skip
        parent.deepMarkAsSkipped();

        // All models in the hierarchy should be marked as skipped
        assertTrue(parent.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    @Test
    public void testTagAndLineNumberAccessors() {
        SiftModel model = new SiftModel();

        model.setTag("my-tag");
        assertEquals("my-tag", model.getTag());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void testBodyTextHandling() {
        SiftModel model = new SiftModel();

        // Initially empty
        assertTrue(model.getBodyText().isEmpty());

        model.addText("first");
        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        SiftModel parent = new SiftModel();
        SiftModel child = new SiftModel();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test
    public void testIdStringContainsClassNameAndHash() {
        SiftModel model = new SiftModel();
        String id = model.idString();

        assertNotNull(id);
        // The exact format is not specified, but we expect the class name to appear
        assertThat(id, containsString("SiftModel"));
        // And the hash code (as hex) should be present; a simple sanity check:
        assertThat(id, matchesPattern(".*\\b[0-9a-fA-F]+\\b.*"));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        SiftModel a = createPopulatedModel();
        SiftModel b = createPopulatedModel(); // identical content but distinct instances

        // They should be equal according to Model's equals implementation
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property and verify inequality
        a.setTag("different-tag");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // Equality is reflexive
        assertEquals(a, a);
        // Equality with null and different type must be false
        assertNotEquals(a, null);
        assertNotEquals(a, "some string");
    }

    @Test
    public void testToStringProvidesNonEmptyRepresentation() {
        SiftModel model = new SiftModel();
        model.setTag("t");
        model.setLineNumber(7);
        model.addText("txt");

        String str = model.toString();
        assertNotNull(str);
        assertFalse(str.isEmpty());
        // Basic sanity: should contain tag or line number
        assertThat(str, anyOf(containsString("t"), containsString("7")));
    }
}
