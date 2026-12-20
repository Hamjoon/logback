package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftModel}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>instance creation via the protected {@code makeNewInstance}</li>
 *   <li>the static {@code Model.duplicate} method</li>
 *   <li>the protected {@code mirror} method</li>
 *   <li>skip/handle state management (including deep skip)</li>
 *   <li>tag and line‑number handling</li>
 *   <li>sub‑model management</li>
 *   <li>body‑text handling</li>
 *   <li>id string, {@code toString}, {@code equals} and {@code hashCode}</li>
 *   <li>error scenarios (e.g. {@code duplicate(null)})</li>
 * </ul>
 *
 * <p>All tests use only the public/protected API exposed by {@link Model}
 * and {@link SiftModel}; no mocking or external libraries are employed.
 */
public class SiftModelTest {

    /**
     * Verify that {@code makeNewInstance} creates a fresh {@link SiftModel}
     * that is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctInstance() {
        SiftModel original = new SiftModel();
        Model newInstance = original.makeNewInstance();

        assertNotNull(newInstance);
        assertTrue(newInstance instanceof SiftModel);
        assertNotSame(original, newInstance);
    }

    /**
     * Verify that {@code Model.duplicate} creates a deep copy of the supplied model.
     * All mutable fields (tag, line number, body text, sub‑models) must be copied.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        // Build a source model with a variety of state.
        SiftModel source = new SiftModel();
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");

        SiftModel child = new SiftModel();
        child.setTag("childTag");
        child.setLineNumber(7);
        source.addSubModel(child);

        // Duplicate the source.
        Model duplicate = Model.duplicate(source);
        assertNotNull(duplicate);
        assertTrue(duplicate instanceof SiftModel);
        SiftModel dup = (SiftModel) duplicate;

        // Verify shallow fields.
        assertEquals(source.getTag(), dup.getTag());
        assertEquals(source.getLineNumber(), dup.getLineNumber());
        assertEquals(source.getBodyText(), dup.getBodyText());

        // Verify sub‑model list is a new list with a duplicated child.
        List<Model> dupChildren = dup.getSubModels();
        List<Model> srcChildren = source.getSubModels();

        assertNotSame(srcChildren, dupChildren);
        assertEquals(srcChildren.size(), dupChildren.size());

        Model dupChild = dupChildren.get(0);
        Model srcChild = srcChildren.get(0);
        assertNotSame(srcChild, dupChild);
        assertEquals(srcChild.getTag(), dupChild.getTag());
        assertEquals(srcChild.getLineNumber(), dupChild.getLineNumber());
    }

    /**
     * Verify that calling {@code duplicate(null)} throws a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsException() {
        Model.duplicate(null);
    }

    /**
     * Verify that {@code mirror} copies the state of one model into another.
     */
    @Test
    public void testMirrorCopiesState() {
        // Source model populated with data.
        SiftModel source = new SiftModel();
        source.setTag("mirrorTag");
        source.setLineNumber(99);
        source.addText("mirror body");
        SiftModel srcChild = new SiftModel();
        srcChild.setTag("childMirror");
        source.addSubModel(srcChild);

        // Target model initially empty.
        SiftModel target = new SiftModel();

        // Perform the mirror operation.
        target.mirror(source);

        // Verify that all fields have been copied.
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Sub‑models must be mirrored as well (deep copy).
        List<Model> tgtChildren = target.getSubModels();
        List<Model> srcChildren = source.getSubModels();
        assertEquals(srcChildren.size(), tgtChildren.size());

        Model tgtChild = tgtChildren.get(0);
        Model srcChild = srcChildren.get(0);
        assertNotSame(srcChild, tgtChild);
        assertEquals(srcChild.getTag(), tgtChild.getTag());
    }

    /**
     * Verify skip/handle flag behavior, including deep skip.
     */
    @Test
    public void testSkipAndHandleFlags() {
        SiftModel parent = new SiftModel();
        SiftModel child = new SiftModel();
        parent.addSubModel(child);

        // Initially, nothing is skipped or handled.
        assertFalse(parent.isSkipped());
        assertFalse(parent.isHandled());
        assertTrue(parent.isUnhandled());

        // Mark as skipped.
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse(parent.isHandled());
        assertTrue(parent.isUnhandled());

        // Deep skip should affect the child as well.
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());

        // Mark as handled and verify state changes.
        parent.markAsHandled();
        assertTrue(parent.isHandled());
        assertFalse(parent.isUnhandled());
    }

    /**
     * Verify tag and line‑number getters/setters.
     */
    @Test
    public void testTagAndLineNumberAccessors() {
        SiftModel model = new SiftModel();
        model.setTag("testTag");
        model.setLineNumber(1234);

        assertEquals("testTag", model.getTag());
        assertEquals(1234, model.getLineNumber());
    }

    /**
     * Verify sub‑model management (add and retrieve).
     */
    @Test
    public void testSubModelManagement() {
        SiftModel parent = new SiftModel();
        SiftModel child1 = new SiftModel();
        SiftModel child2 = new SiftModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> children = parent.getSubModels();
        assertEquals(2, children.size());
        assertThat(children, contains((Model) child1, (Model) child2));
    }

    /**
     * Verify body‑text handling.
     */
    @Test
    public void testBodyTextHandling() {
        SiftModel model = new SiftModel();
        model.addText("first part ");
        model.addText("second part");

        assertEquals("first part second part", model.getBodyText());
    }

    /**
     * Verify that {@code idString} returns a non‑null, non‑empty string.
     */
    @Test
    public void testIdStringIsNonEmpty() {
        SiftModel model = new SiftModel();
        String id = model.idString();

        assertNotNull(id);
        assertFalse(id.trim().isEmpty());
    }

    /**
     * Verify {@code toString} returns a non‑null representation.
     */
    @Test
    public void testToStringNotNull() {
        SiftModel model = new SiftModel();
        assertNotNull(model.toString());
    }

    /**
     * Basic contract tests for {@code equals} and {@code hashCode}.
     */
    @Test
    public void testEqualsAndHashCodeContract() {
        SiftModel a = new SiftModel();
        SiftModel b = new SiftModel();
        SiftModel c = new SiftModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & transitive for equal objects (we make them equal by mirroring state)
        b.mirror(a);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Hash codes must be equal if objects are equal
        assertEquals(a.hashCode(), b.hashCode());

        // Different objects (no mirroring) should not be equal
        assertFalse(a.equals(c));
        // Hash codes may differ; not required to be distinct, but we check they are not forced equal.
        // No assertion here because hash collisions are allowed.
    }
}
