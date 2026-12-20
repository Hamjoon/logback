package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link Model}</li>
 *   <li>Protected {@code makeNewInstance()} implementation specific to {@code SiftModel}</li>
 *   <li>Typical use‑cases, edge‑cases and expected exception scenarios</li>
 * </ul>
 */
public class SiftModelTest {

    /** Helper to create a fresh SiftModel instance. */
    private SiftModel newModel() {
        return new SiftModel();
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the protected makeNewInstance() implementation              */
    /* --------------------------------------------------------------------- */

    @Test
    public void makeNewInstance_returnsNewSiftModel() {
        SiftModel original = newModel();
        // use reflection to call the protected method
        SiftModel copy = original.makeNewInstance();
        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof SiftModel);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for Model duplication                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void duplicate_nullArgument_returnsNull() {
        Model dup = Model.duplicate(null);
        assertNull(dup);
    }

    @Test
    public void duplicate_createsEqualButDistinctInstance() {
        SiftModel original = newModel();
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some body text");
        Model dup = Model.duplicate(original);

        assertNotNull(dup);
        assertNotSame(original, dup);
        assertEquals(original, dup);                         // logical equality
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for tag handling                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void setAndGetTag_normalValue() {
        SiftModel model = newModel();
        model.setTag("myTag");
        assertEquals("myTag", model.getTag());
    }

    @Test
    public void setTag_nullValue_allowed() {
        SiftModel model = newModel();
        model.setTag(null);
        assertNull(model.getTag());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for line number handling                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void setAndGetLineNumber_positive() {
        SiftModel model = newModel();
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void setLineNumber_negative_isAccepted() {
        SiftModel model = newModel();
        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for body text handling                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void addText_andGetBodyText_concatenates() {
        SiftModel model = newModel();
        model.addText("first");
        model.addText("second");
        assertEquals("firstsecond", model.getBodyText());
    }

    @Test
    public void addText_emptyString_noEffect() {
        SiftModel model = newModel();
        model.addText("");
        assertEquals("", model.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for sub‑model management                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void addSubModel_andGetSubModels() {
        SiftModel parent = newModel();
        SiftModel child = newModel();
        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertNotNull(subs);
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void addSubModel_null_throwsException() {
        SiftModel parent = newModel();
        parent.addSubModel(null); // contract of Model is expected to NPE on null
    }

    @Test
    public void getSubModels_returnsModifiableList() {
        SiftModel parent = newModel();
        List<Model> subs = parent.getSubModels();
        int originalSize = subs.size();
        subs.add(newModel()); // modifying the returned list should affect the model
        assertEquals(originalSize + 1, parent.getSubModels().size());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for skip/handle state flags                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void defaultState_isNotSkippedAndNotHandled() {
        SiftModel model = newModel();
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());
    }

    @Test
    public void markAsSkipped_changesState() {
        SiftModel model = newModel();
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void deepMarkAsSkipped_propagatesToSubModels() {
        SiftModel parent = newModel();
        SiftModel child = newModel();
        parent.addSubModel(child);
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void markAsHandled_changesState() {
        SiftModel model = newModel();
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
        assertFalse(model.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for idString, hashCode, equals and toString                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void idString_isNonNull() {
        SiftModel model = newModel();
        assertNotNull(model.idString());
    }

    @Test
    public void hashCode_consistency() {
        SiftModel model = newModel();
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void equals_reflexiveSymmetricTransitive() {
        SiftModel a = newModel();
        SiftModel b = newModel();
        SiftModel c = newModel();

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        a.setTag("tag");
        b.setTag("tag");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        c.setTag("tag");
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // unequal when different
        c.setTag("different");
        assertFalse(a.equals(c));
    }

    @Test
    public void toString_containsClassName() {
        SiftModel model = newModel();
        String str = model.toString();
        assertThat(str, containsString("SiftModel"));
    }
}
