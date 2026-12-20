package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit‑4 test suite for {@link SiftModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>the overridden {@code makeNewInstance} method</li>
 *   <li>behaviour inherited from {@link Model} such as {@code duplicate},
 *       {@code mirror}, flag handling and sub‑model management</li>
 *   <li>typical use cases, edge cases and simple error scenarios</li>
 * </ul>
 *
 * All tests are written using only the public/protected API that is declared
 * in {@code Model} and {@code SiftModel}; no external mocking frameworks are used.
 */
public class SiftModelTest {

    /**
     * Verify that {@code makeNewInstance} returns a brand‑new {@link SiftModel}
     * that is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctSiftModel() {
        SiftModel original = new SiftModel();
        Model newInstance = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", newInstance);
        assertTrue("Returned instance must be a SiftModel", newInstance instanceof SiftModel);
        assertNotSame("Returned instance must be a different object", original, newInstance);
    }

    /**
     * {@link Model#duplicate(Model)} should create a deep copy of the model.
     * The copy must have the same observable state but be a different instance.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        // Build a source SiftModel with a rich state
        SiftModel source = new SiftModel();
        source.setTag("sift-tag");
        source.setLineNumber(42);
        source.addText("some body text");

        // add a sub‑model (plain Model) with its own state
        Model sub = new Model();
        sub.setTag("sub-tag");
        sub.setLineNumber(99);
        sub.addText("sub body");
        source.addSubModel(sub);

        // Duplicate
        Model copy = Model.duplicate(source);

        // Basic sanity checks
        assertNotNull(copy);
        assertTrue(copy instanceof SiftModel);
        assertNotSame("duplicate must be a different object", source, copy);

        // Verify primitive / string fields are equal
        assertEquals(source.getTag(), copy.getTag());
        assertEquals(source.getLineNumber(), copy.getLineNumber());
        assertEquals(source.getBodyText(), copy.getBodyText());

        // Verify sub‑model list size
        List<Model> sourceSubs = source.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertThat(copySubs, hasSize(sourceSubs.size()));

        // The sub‑model itself must be a distinct copy
        Model sourceSub = sourceSubs.get(0);
        Model copySub = copySubs.get(0);
        assertNotSame("Sub‑model must be duplicated", sourceSub, copySub);
        assertEquals(sourceSub.getTag(), copySub.getTag());
        assertEquals(sourceSub.getLineNumber(), copySub.getLineNumber());
        assertEquals(sourceSub.getBodyText(), copySub.getBodyText());
    }

    /**
     * {@link Model#mirror(Model)} copies the observable state from another model
     * into the current instance. After mirroring, the destination should reflect
     * the source's values, but the two objects must stay distinct.
     */
    @Test
    public void testMirrorCopiesStateCorrectly() {
        // Source with data
        SiftModel source = new SiftModel();
        source.setTag("source-tag");
        source.setLineNumber(7);
        source.addText("source body");
        Model sub = new Model();
        sub.setTag("inner");
        source.addSubModel(sub);

        // Destination initially empty
        SiftModel dest = new SiftModel();

        // Perform mirroring
        dest.mirror(source);

        // Destination must now have the same primitive data
        assertEquals(source.getTag(), dest.getTag());
        assertEquals(source.getLineNumber(), dest.getLineNumber());
        assertEquals(source.getBodyText(), dest.getBodyText());

        // Sub‑model list must be copied (size check)
        assertThat(dest.getSubModels(), hasSize(source.getSubModels().size()));
        // The sub‑model objects themselves are *not* required to be deep‑copied
        // by the contract of mirror; we only assert that the list entries are present.
        assertEquals(source.getSubModels().get(0).getTag(),
                     dest.getSubModels().get(0).getTag());
    }

    /**
     * Verify the skip‑flag handling methods.
     * {@code markAsSkipped} sets the flag for the current node only,
     * whereas {@code deepMarkAsSkipped} propagates the flag to all sub‑models.
     */
    @Test
    public void testSkipFlags() {
        SiftModel root = new SiftModel();
        Model child = new Model();
        root.addSubModel(child);

        // Initially none are skipped
        assertFalse(root.isSkipped());
        assertFalse(child.isSkipped());

        // Mark only the root as skipped
        root.markAsSkipped();
        assertTrue(root.isSkipped());
        assertFalse(child.isSkipped());

        // Deep skip should affect both
        root.deepMarkAsSkipped();
        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
    }

    /**
     * Verify handling flags: {@code markAsHandled}, {@code isHandled},
     * {@code isUnhandled}.
     */
    @Test
    public void testHandledFlags() {
        SiftModel model = new SiftModel();

        // By default a model is neither handled nor skipped
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // Mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    /**
     * Test sub‑model management: adding, retrieving and ensuring the list is mutable.
     */
    @Test
    public void testSubModelManagement() {
        SiftModel parent = new SiftModel();
        Model first = new Model();
        Model second = new Model();

        parent.addSubModel(first);
        parent.addSubModel(second);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertSame(first, subs.get(0));
        assertSame(second, subs.get(1));

        // Edge case: adding a null sub‑model should throw NPE (as per typical List contract)
        try {
            parent.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    /**
     * The {@code idString()} method should never return {@code null}.
     * The exact format is implementation‑specific, but we can assert it is
     * non‑empty and contains the class name.
     */
    @Test
    public void testIdStringIsNonNullAndContainsClassName() {
        SiftModel model = new SiftModel();
        String id = model.idString();
        assertNotNull("idString must not be null", id);
        assertThat(id, not(isEmptyOrNullString()));
        assertThat(id, containsString("SiftModel"));
    }

    /**
     * Equality contract: a {@link SiftModel} should be equal to another
     * {@code SiftModel} with identical state and not equal otherwise.
     */
    @Test
    public void testEqualsAndHashCode() {
        SiftModel a = new SiftModel();
        a.setTag("tag");
        a.setLineNumber(1);
        a.addText("text");

        SiftModel b = new SiftModel();
        b.setTag("tag");
        b.setLineNumber(1);
        b.addText("text");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Consistent hashCode
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property and verify inequality
        b.setTag("different");
        assertFalse(a.equals(b));
    }

    /**
     * Verify that {@code toString()} returns a non‑null, readable representation.
     * The exact contents are not specified, but the string should contain the tag
     * if one is set.
     */
    @Test
    public void testToStringContainsTag() {
        SiftModel model = new SiftModel();
        model.setTag("myTag");
        String repr = model.toString();
        assertNotNull(repr);
        assertThat(repr, containsString("myTag"));
    }
}
