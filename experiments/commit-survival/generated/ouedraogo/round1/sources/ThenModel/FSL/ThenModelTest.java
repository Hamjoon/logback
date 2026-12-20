package ch.qos.logback.core.model.conditional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Comprehensive tests for {@link ThenModel}.
 *
 * The tests focus on the behaviour inherited from {@link Model} as well as the
 * {@code makeNewInstance()} implementation that is overridden in {@code ThenModel}.
 *
 * All tests use only the public API exposed by {@code Model} and {@code ThenModel}
 * – no mocking or external library calls are performed.
 */
public class ThenModelTest {

    /**
     * Verify that {@code makeNewInstance()} returns a fresh {@link ThenModel}
     * instance that is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesNewThenModel() {
        ThenModel original = new ThenModel();
        ThenModel copy = original.makeNewInstance();

        // The returned object must be a ThenModel
        assertTrue(copy instanceof ThenModel);

        // It must be a different instance
        assertNotSame(original, copy);
    }

    /**
     * Verify that {@code Model.duplicate()} creates a new instance of the same concrete type
     * and copies over mutable state (tag, line number, body text, sub‑models and flags).
     */
    @Test
    public void testDuplicateCopiesState() {
        ThenModel original = new ThenModel();
        original.setTag("testTag");
        original.setLineNumber(42);
        original.addText("sample body");
        original.markAsSkipped();          // set skipped flag
        original.markAsHandled();          // set handled flag

        // add a simple sub‑model (another ThenModel) to exercise the sub‑model list
        ThenModel sub = new ThenModel();
        sub.setTag("subTag");
        original.addSubModel(sub);

        // duplicate the model
        Model duplicated = Model.duplicate(original);
        assertNotNull(duplicated);
        assertTrue(duplicated instanceof ThenModel);
        ThenModel dupThen = (ThenModel) duplicated;

        // The duplicated instance must be a different object
        assertNotSame(original, dupThen);

        // Verify that scalar properties were copied
        assertEquals(original.getTag(), dupThen.getTag());
        assertEquals(original.getLineNumber(), dupThen.getLineNumber());
        assertEquals(original.getBodyText(), dupThen.getBodyText());

        // Verify that the flag states were copied
        assertEquals(original.isSkipped(), dupThen.isSkipped());
        assertEquals(original.isHandled(), dupThen.isHandled());

        // Verify that sub‑models were duplicated (shallow copy of the list, but each element is duplicated)
        List<Model> originalSubs = original.getSubModels();
        List<Model> dupSubs = dupThen.getSubModels();

        assertNotNull(originalSubs);
        assertNotNull(dupSubs);
        assertEquals(originalSubs.size(), dupSubs.size());

        // The sub‑model inside the duplicate should also be a ThenModel with the same state,
        // but it must be a distinct instance.
        Model originalSub = originalSubs.get(0);
        Model duplicatedSub = dupSubs.get(0);
        assertTrue(duplicatedSub instanceof ThenModel);
        assertNotSame(originalSub, duplicatedSub);
        assertEquals(originalSub.getTag(), duplicatedSub.getTag());
    }

    /**
     * Test the flag manipulation methods inherited from {@link Model}.
     * The contract is:
     * <ul>
     *   <li>{@code markAsSkipped()} sets {@code isSkipped()} to true.</li>
     *   <li>{@code deepMarkAsSkipped()} sets the flag on the model and all its descendants.</li>
     *   <li>{@code markAsHandled()} sets {@code isHandled()} to true.</li>
     * </ul>
     */
    @Test
    public void testFlagBehaviour() {
        ThenModel root = new ThenModel();
        ThenModel child1 = new ThenModel();
        ThenModel child2 = new ThenModel();

        root.addSubModel(child1);
        root.addSubModel(child2);

        // initially none of the flags are set
        assertFalse(root.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        // mark only the root as skipped – children remain unchanged
        root.markAsSkipped();
        assertTrue(root.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        // deep mark as skipped – both children become skipped as well
        root.deepMarkAsSkipped();
        assertTrue(root.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());

        // test handled flag
        assertFalse(root.isHandled());
        root.markAsHandled();
        assertTrue(root.isHandled());
    }

    /**
     * Verify that {@code addText} and {@code getBodyText} work as expected.
     */
    @Test
    public void testBodyTextHandling() {
        ThenModel model = new ThenModel();
        assertNull(model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText(" second");
        // The contract of Model is to concatenate added text; we assert the concatenated result.
        assertEquals("first second", model.getBodyText());
    }

    /**
     * Verify that sub‑model handling (add / retrieve) behaves correctly.
     */
    @Test
    public void testSubModelManagement() {
        ThenModel parent = new ThenModel();
        ThenModel childA = new ThenModel();
        ThenModel childB = new ThenModel();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(childA);
        parent.addSubModel(childB);

        List<Model> subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertSame(childA, subs.get(0));
        assertSame(childB, subs.get(1));
    }

    /**
     * Verify that {@code idString()} returns a non‑null, non‑empty identifier that contains
     * the simple class name. This is a lightweight sanity check; the exact format is
     * implementation‑specific.
     */
    @Test
    public void testIdStringContainsClassName() {
        ThenModel model = new ThenModel();
        String id = model.idString();
        assertNotNull(id);
        assertThat(id, Matchers.not(Matchers.isEmptyOrNullString()));
        assertThat(id, Matchers.containsString("ThenModel"));
    }

    /**
     * Verify that {@code equals()} and {@code hashCode()} are consistent.
     * Two distinct instances with the same state should be equal and have the same hash code.
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        ThenModel a = new ThenModel();
        ThenModel b = new ThenModel();

        // make both have identical state
        a.setTag("tag");
        b.setTag("tag");
        a.setLineNumber(10);
        b.setLineNumber(10);
        a.addText("text");
        b.addText("text");

        // They should be equal and have the same hash code
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Changing a property on one side breaks equality
        b.setTag("different");
        assertNotEquals(a, b);
    }

    /**
     * Verify that {@code toString()} returns a string that is not null and contains the tag if set.
     */
    @Test
    public void testToStringContainsTag() {
        ThenModel model = new ThenModel();
        assertNotNull(model.toString());

        model.setTag("myTag");
        String str = model.toString();
        assertNotNull(str);
        assertThat(str, Matchers.containsString("myTag"));
    }
}
