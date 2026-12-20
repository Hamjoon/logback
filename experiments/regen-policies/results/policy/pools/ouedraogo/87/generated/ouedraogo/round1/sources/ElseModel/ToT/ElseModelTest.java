package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElseModel}.
 *
 * The tests focus on the behaviour inherited from {@link Model} as well as the
 * overridden {@code makeNewInstance()} method.  No mocking is used – real
 * {@code Model} objects are created and exercised.
 */
public class ElseModelTest {

    /**
     * Verify that {@code makeNewInstance()} returns a fresh {@link ElseModel}
     * instance and not the same object.
     */
    @Test
    public void testMakeNewInstanceReturnsElseModel() {
        ElseModel original = new ElseModel();
        Model newInstance = original.makeNewInstance();

        assertNotNull(newInstance);
        assertTrue(newInstance instanceof ElseModel);
        assertNotSame(original, newInstance);
    }

    /**
     * The {@code duplicate} static method should produce a deep copy of the
     * supplied model, preserving all mutable state (tag, line number, body text,
     * sub‑models, and skip/handled flags).
     */
    @Test
    public void testDuplicateCopiesAllState() {
        ElseModel source = new ElseModel();
        source.setTag("else-tag");
        source.setLineNumber(42);
        source.addText("some body text");
        source.markAsHandled();

        Model sub = new Model();
        sub.setTag("sub-tag");
        source.addSubModel(sub);

        Model copy = Model.duplicate(source);

        // basic identity checks
        assertNotSame(source, copy);
        assertTrue(copy instanceof ElseModel);

        // state checks
        assertEquals("else-tag", copy.getTag());
        assertEquals(42, copy.getLineNumber());
        assertEquals("some body text", copy.getBodyText());
        assertTrue(copy.isHandled());
        assertFalse(copy.isSkipped());

        // sub‑model list should contain a copy, not the original reference
        List<Model> copySubs = copy.getSubModels();
        assertThat(copySubs, hasSize(1));
        Model copiedSub = copySubs.get(0);
        assertNotSame(sub, copiedSub);
        assertEquals("sub-tag", copiedSub.getTag());
    }

    /**
     * The {@code mirror} method copies the mutable state from another model
     * into the current instance.  After mirroring, the target should reflect
     * the source's state while remaining a distinct object.
     */
    @Test
    public void testMirrorCopiesState() {
        ElseModel source = new ElseModel();
        source.setTag("source-tag");
        source.setLineNumber(7);
        source.addText("source body");
        source.markAsSkipped();

        Model sub = new Model();
        sub.setTag("sub-source");
        source.addSubModel(sub);

        ElseModel target = new ElseModel();
        target.mirror(source);

        // target must have the same logical state
        assertEquals("source-tag", target.getTag());
        assertEquals(7, target.getLineNumber());
        assertEquals("source body", target.getBodyText());
        assertTrue(target.isSkipped());

        // sub‑model list must be a copy, not the same reference
        List<Model> targetSubs = target.getSubModels();
        assertThat(targetSubs, hasSize(1));
        Model targetSub = targetSubs.get(0);
        assertNotSame(sub, targetSub);
        assertEquals("sub-source", targetSub.getTag());
    }

    /**
     * Verify the skip‑related API: {@code markAsSkipped()}, {@code isSkipped()}
     * and {@code deepMarkAsSkipped()} (which should propagate to sub‑models).
     */
    @Test
    public void testSkipFlagsAndDeepPropagation() {
        ElseModel root = new ElseModel();
        Model child1 = new Model();
        Model child2 = new Model();
        root.addSubModel(child1);
        root.addSubModel(child2);

        // initially none are skipped
        assertFalse(root.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        // shallow mark
        root.markAsSkipped();
        assertTrue(root.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        // deep mark should affect children as well
        root.deepMarkAsSkipped();
        assertTrue(root.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    /**
     * Verify the handled‑related API: {@code markAsHandled()}, {@code isHandled()}
     * and that a model is not considered handled by default.
     */
    @Test
    public void testHandledFlags() {
        ElseModel model = new ElseModel();

        assertFalse(model.isHandled());

        model.markAsHandled();

        assertTrue(model.isHandled());
    }

    /**
     * Check that tag and line number setters/getters work as expected,
     * including the handling of edge values (empty string, zero, negative).
     */
    @Test
    public void testTagAndLineNumberEdgeValues() {
        ElseModel model = new ElseModel();

        model.setTag("");
        assertEquals("", model.getTag());

        model.setTag("   "); // whitespace tag is allowed
        assertEquals("   ", model.getTag());

        model.setLineNumber(0);
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    /**
     * Validate body‑text handling: adding multiple fragments should concatenate
     * them in order.
     */
    @Test
    public void testBodyTextAccumulation() {
        ElseModel model = new ElseModel();

        model.addText("first");
        model.addText(" second");
        model.addText(" third");

        assertEquals("first second third", model.getBodyText());
    }

    /**
     * Confirm that {@code Model.duplicate(null)} throws a {@link NullPointerException}.
     * This is the documented behaviour for the library (null argument is illegal).
     */
    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsNPE() {
        Model.duplicate(null);
    }

    /**
     * Ensure that {@code idString()} returns a non‑null string that contains the
     * class name, providing a minimal sanity check for the identifier generation.
     */
    @Test
    public void testIdStringNonNullAndContainsClassName() {
        ElseModel model = new ElseModel();
        String id = model.idString();

        assertNotNull(id);
        assertThat(id, containsString("ElseModel"));
    }

    /**
     * Verify that {@code hashCode()} and {@code equals(Object)} are consistent:
     * two duplicated models should be equal and have the same hash code.
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        ElseModel original = new ElseModel();
        original.setTag("eq-tag");
        original.setLineNumber(123);
        original.addText("eq body");
        original.markAsHandled();

        Model duplicate = Model.duplicate(original);

        assertEquals(original, duplicate);
        assertEquals(original.hashCode(), duplicate.hashCode());

        // Changing a field breaks equality
        duplicate.setTag("different");
        assertNotEquals(original, duplicate);
    }

    /**
     * The {@code toString()} implementation should not be null and should contain
     * the tag (if set) to aid debugging.
     */
    @Test
    public void testToStringContainsTag() {
        ElseModel model = new ElseModel();
        model.setTag("debug-tag");
        String str = model.toString();

        assertNotNull(str);
        assertThat(str, containsString("debug-tag"));
    }
}
