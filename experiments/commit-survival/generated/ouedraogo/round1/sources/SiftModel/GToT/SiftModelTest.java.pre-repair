package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link Model}</li>
 *   <li>The protected {@code makeNewInstance()} method (accessed via reflection)</li>
 *   <li>Typical use‑cases, edge‑cases and expected exception scenarios</li>
 * </ul>
 */
public class SiftModelTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /** Creates a fresh, empty {@link SiftModel} instance. */
    private SiftModel newModel() {
        return new SiftModel();
    }

    /** Returns a fresh {@link SiftModel} with a populated tag and line number. */
    private SiftModel populatedModel() {
        SiftModel m = new SiftModel();
        m.setTag("sift");
        m.setLineNumber(42);
        m.addText("initial body");
        return m;
    }

    /* --------------------------------------------------------------------- */
    /* 1. Basic getters / setters                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTagSetAndGet() {
        SiftModel m = newModel();
        assertNull("Tag should be null initially", m.getTag());

        m.setTag("myTag");
        assertEquals("myTag", m.getTag());

        // Edge case: setting tag to null again
        m.setTag(null);
        assertNull(m.getTag());
    }

    @Test
    public void testLineNumberSetAndGet() {
        SiftModel m = newModel();
        assertEquals("Default line number should be 0", 0, m.getLineNumber());

        m.setLineNumber(123);
        assertEquals(123, m.getLineNumber());

        // Edge case: negative line numbers – Model does not forbid them,
        // but callers may rely on non‑negative values.
        m.setLineNumber(-5);
        assertEquals(-5, m.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Body text handling                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddTextAndGetBodyText() {
        SiftModel m = newModel();
        assertEquals("Body text should be empty initially", "", m.getBodyText());

        m.addText("first");
        assertEquals("first", m.getBodyText());

        // Adding more text should concatenate
        m.addText(" second");
        assertEquals("first second", m.getBodyText());

        // Edge case: adding null – Model treats null as no‑op or "".
        // The contract is not explicit; we verify it does not throw.
        m.addText(null);
        assertEquals("first second", m.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /* 3. Sub‑model handling                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddSubModelAndGetSubModels() {
        SiftModel parent = newModel();
        SiftModel child1 = newModel();
        SiftModel child2 = newModel();

        assertTrue("Sub‑model list should be empty initially", parent.getSubModels().isEmpty());

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, contains(child1, child2));

        // Edge case: adding a null sub‑model – expect NPE according to typical Model impl.
        try {
            parent.addSubModel(null);
            fail("Adding null sub‑model should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    /* --------------------------------------------------------------------- */
    /* 4. Skipping / handling state                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        SiftModel m = newModel();
        assertFalse(m.isSkipped());

        m.markAsSkipped();
        assertTrue(m.isSkipped());

        // deepMarkAsSkipped should also set the flag (and any children)
        SiftModel child = newModel();
        m.addSubModel(child);
        child.markAsHandled(); // set a different flag to verify deep reset later
        m.deepMarkAsSkipped();

        assertTrue(m.isSkipped());
        assertTrue(child.isSkipped());
        // deepMarkAsSkipped does not affect handled state, but it should not clear it.
        assertTrue(child.isHandled());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        SiftModel m = newModel();
        assertFalse(m.isHandled());

        m.markAsHandled();
        assertTrue(m.isHandled());

        // After marking as handled, isUnhandled should be false.
        assertFalse(m.isUnhandled());

        // Edge case: marking as handled after being skipped – both flags may be true.
        m.markAsSkipped();
        assertTrue(m.isSkipped());
        assertTrue(m.isHandled());
    }

    @Test
    public void testIsUnhandledWhenNeverHandledOrSkipped() {
        SiftModel m = newModel();
        assertTrue("A fresh model should be unhandled", m.isUnhandled());
        assertFalse(m.isSkipped());
        assertFalse(m.isHandled());
    }

    /* --------------------------------------------------------------------- */
    /* 5. Duplicate / mirror behaviour                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SiftModel original = populatedModel();
        original.addSubModel(new SiftModel());

        Model copy = Model.duplicate(original);
        assertNotSame("Duplicate should be a different object", original, copy);
        assertEquals("Duplicate should be equal according to equals()", original, copy);
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertEquals(original.getSubModels().size(), copy.getSubModels().size());

        // Mutating the copy must not affect the original (deep copy)
        ((SiftModel) copy).setTag("changedTag");
        assertNotEquals(original.getTag(), copy.getTag());
    }

    @Test
    public void testMirrorCopiesStateFromAnotherModel() {
        SiftModel source = populatedModel();
        source.addSubModel(new SiftModel());

        SiftModel target = newModel();
        target.mirror(source);

        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
    }

    /* --------------------------------------------------------------------- */
    /* 6. Protected makeNewInstance() via reflection                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesFreshSiftModel() throws Exception {
        SiftModel prototype = newModel();

        // Access the protected method via reflection
        Method makeNewInstance = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        Object newInstance = makeNewInstance.invoke(prototype);

        assertTrue("makeNewInstance should return a SiftModel", newInstance instanceof SiftModel);
        assertNotSame("Returned instance must be a new object", prototype, newInstance);
    }

    /* --------------------------------------------------------------------- */
    /* 7. idString(), hashCode(), equals() and toString() sanity checks   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIdStringIsStableAndNonNull() {
        SiftModel m = newModel();
        assertNotNull("idString must never be null", m.idString());
        assertTrue("idString should contain class name", m.idString().contains("SiftModel"));
    }

    @Test
    public void testHashCodeConsistency() {
        SiftModel m1 = newModel();
        SiftModel m2 = newModel();

        assertEquals(m1.hashCode(), m2.hashCode());

        m1.setTag("x");
        assertNotEquals(m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testEqualsContract() {
        SiftModel a = newModel();
        SiftModel b = newModel();

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        SiftModel c = newModel();
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // consistency with hashCode
        assertEquals(a.hashCode(), b.hashCode());

        // inequality with null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("someString"));
    }

    @Test
    public void testToStringContainsRelevantInfo() {
        SiftModel m = newModel();
        m.setTag("testTag");
        String s = m.toString();

        assertNotNull(s);
        assertThat(s, containsString("SiftModel"));
        assertThat(s, containsString("testTag"));
    }
}
