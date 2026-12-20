package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElseModel}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link Model} when invoked on an {@code ElseModel}
 *       instance.</li>
 *   <li>Behaviour of {@link Model#duplicate(Model)} which internally uses the protected
 *       {@code makeNewInstance()} method overridden by {@code ElseModel}.</li>
 *   <li>Typical use cases, edge‑cases (null values, negative numbers, duplicate adds) and
 *       expected exception scenarios.</li>
 * </ul>
 */
public class ElseModelTest {

    /** Helper to create a fresh ElseModel for each test. */
    private ElseModel freshModel() {
        return new ElseModel();
    }

    /* --------------------------------------------------------------------- *
     *  1.  Basic object creation & type verification
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        ElseModel em = freshModel();
        assertNotNull(em);
        assertTrue(em instanceof ElseModel);
    }

    /* --------------------------------------------------------------------- *
     *  2.  duplicate(Model) – uses the protected makeNewInstance()
     * --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesNewElseModelInstance() {
        ElseModel original = freshModel();
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some body text");

        Model copy = Model.duplicate(original);

        // The copy must be a distinct object of the same concrete type.
        assertNotSame(original, copy);
        assertTrue(copy instanceof ElseModel);

        // The duplicated instance should have copied mutable state.
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());
    }

    /* --------------------------------------------------------------------- *
     *  3.  Tag handling (setTag / getTag)
     * --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetTag_normalValue() {
        ElseModel em = freshModel();
        em.setTag("myTag");
        assertEquals("myTag", em.getTag());
    }

    @Test
    public void testSetAndGetTag_nullValue() {
        ElseModel em = freshModel();
        em.setTag(null);
        assertNull(em.getTag());
    }

    /* --------------------------------------------------------------------- *
     *  4.  Line number handling (setLineNumber / getLineNumber)
     * --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetLineNumber_positive() {
        ElseModel em = freshModel();
        em.setLineNumber(123);
        assertEquals(123, em.getLineNumber());
    }

    @Test
    public void testSetAndGetLineNumber_negativeEdgeCase() {
        ElseModel em = freshModel();
        em.setLineNumber(-1);
        // Model does not enforce a range, so the value should be stored as‑is.
        assertEquals(-1, em.getLineNumber());
    }

    /* --------------------------------------------------------------------- *
     *  5.  Body text handling (addText / getBodyText)
     * --------------------------------------------------------------------- */

    @Test
    public void testAddTextAndGetBodyText_singleAppend() {
        ElseModel em = freshModel();
        em.addText("Hello");
        assertEquals("Hello", em.getBodyText());
    }

    @Test
    public void testAddText_multipleAppends() {
        ElseModel em = freshModel();
        em.addText("Hello");
        em.addText(", ");
        em.addText("World!");
        assertEquals("Hello, World!", em.getBodyText());
    }

    @Test
    public void testAddText_nullIsIgnored() {
        ElseModel em = freshModel();
        em.addText(null);
        // According to Model contract, null should result in no change.
        assertEquals("", em.getBodyText());
    }

    /* --------------------------------------------------------------------- *
     *  6.  Sub‑model handling (addSubModel / getSubModels)
     * --------------------------------------------------------------------- */

    @Test
    public void testAddSubModelAndRetrieve() {
        ElseModel parent = freshModel();
        ElseModel child = freshModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertThat(subs, hasSize(1));
        assertSame(child, subs.get(0));
    }

    @Test
    public void testAddSubModel_duplicateAdds() {
        ElseModel parent = freshModel();
        ElseModel child = freshModel();

        parent.addSubModel(child);
        parent.addSubModel(child); // adding the same instance twice

        List<Model> subs = parent.getSubModels();
        // Model allows duplicate entries; both should be present.
        assertThat(subs, hasSize(2));
        assertThat(subs, contains(child, child));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModel_nullThrowsException() {
        ElseModel parent = freshModel();
        parent.addSubModel(null); // Expected to throw NPE per Model contract
    }

    /* --------------------------------------------------------------------- *
     *  7.  Skipping handling (markAsSkipped / isSkipped / deepMarkAsSkipped)
     * --------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkipped() {
        ElseModel em = freshModel();
        em.markAsSkipped();
        assertTrue(em.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkipped_propagatesToChildren() {
        ElseModel parent = freshModel();
        ElseModel child = freshModel();
        ElseModel grandChild = freshModel();

        parent.addSubModel(child);
        child.addSubModel(grandChild);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    /* --------------------------------------------------------------------- *
     *  8.  Handled state handling (markAsHandled / isHandled / isUnhandled)
     * --------------------------------------------------------------------- */

    @Test
    public void testMarkAsHandled_andIsHandled() {
        ElseModel em = freshModel();
        assertTrue(em.isUnhandled()); // default state
        em.markAsHandled();
        assertTrue(em.isHandled());
        assertFalse(em.isUnhandled());
    }

    /* --------------------------------------------------------------------- *
     *  9.  Tag, line number and body text combined state checks
     * --------------------------------------------------------------------- */

    @Test
    public void testCombinedStatePreservedAfterDuplicate() {
        ElseModel original = freshModel();
        original.setTag("combinedTag");
        original.setLineNumber(777);
        original.addText("combined body");
        ElseModel child = freshModel();
        original.addSubModel(child);
        original.markAsHandled();

        ElseModel copy = (ElseModel) Model.duplicate(original);

        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertEquals(original.isHandled(), copy.isHandled());
        assertEquals(1, copy.getSubModels().size());
        assertSame(ElseModel.class, copy.getSubModels().get(0).getClass());
    }

    /* --------------------------------------------------------------------- *
     * 10.  Equality & hashCode sanity (inherited from Model/Object)
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode_consistency() {
        ElseModel a = freshModel();
        ElseModel b = freshModel();

        a.setTag("same");
        b.setTag("same");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        b.setTag("different");
        assertNotEquals(a, b);
    }

}
