package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElseModelTest {

    /** Helper to create a fresh ElseModel instance */
    private ElseModel newElseModel() {
        return new ElseModel();
    }

    /* -------------------------------------------------
     *  Tests for the protected makeNewInstance() method
     * ------------------------------------------------- */
    @Test
    public void testMakeNewInstance_returnsElseModel() {
        ElseModel original = newElseModel();
        Model copy = original.makeNewInstance(); // accessible because test is in same package
        assertNotNull(copy);
        assertTrue(copy instanceof ElseModel);
        // the new instance should be distinct from the original
        assertNotSame(original, copy);
    }

    /* -------------------------------------------------
     *  Tests for Model.duplicate(Model)
     * ------------------------------------------------- */
    @Test
    public void testDuplicate_createsEqualButDistinctInstance() {
        ElseModel original = newElseModel();
        original.setTag("myTag");
        original.setLineNumber(42);
        original.addText("hello");
        Model dup = Model.duplicate(original);

        assertNotNull(dup);
        assertTrue(dup instanceof ElseModel);
        // distinct object
        assertNotSame(original, dup);
        // fields that are copied should be equal
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());
        // the duplicate should be equal according to equals()
        assertEquals(original, dup);
        assertEquals(original.hashCode(), dup.hashCode());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicate_nullArgument_throwsException() {
        Model.duplicate(null);
    }

    /* -------------------------------------------------
     *  Tests for skip/handle flags
     * ------------------------------------------------- */
    @Test
    public void testMarkAsSkipped_setsSkippedFlag() {
        ElseModel m = newElseModel();
        assertFalse(m.isSkipped());
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkipped_propagatesToSubModels() {
        ElseModel parent = newElseModel();
        ElseModel child = newElseModel();
        parent.addSubModel(child);

        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        ElseModel m = newElseModel();
        // initially unhandled and not handled
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());

        m.markAsHandled();

        assertFalse(m.isUnhandled());
        assertTrue(m.isHandled());
    }

    /* -------------------------------------------------
     *  Tests for tag handling
     * ------------------------------------------------- */
    @Test
    public void testSetAndGetTag() {
        ElseModel m = newElseModel();
        assertNull(m.getTag());

        m.setTag("testTag");
        assertEquals("testTag", m.getTag());
    }

    @Test
    public void testSetTag_nullIsAllowed() {
        ElseModel m = newElseModel();
        m.setTag(null);
        assertNull(m.getTag());
    }

    /* -------------------------------------------------
     *  Tests for line number handling
     * ------------------------------------------------- */
    @Test
    public void testSetAndGetLineNumber() {
        ElseModel m = newElseModel();
        m.setLineNumber(123);
        assertEquals(123, m.getLineNumber());
    }

    @Test
    public void testSetLineNumber_negativeValue() {
        ElseModel m = newElseModel();
        m.setLineNumber(-5);
        assertEquals(-5, m.getLineNumber());
    }

    /* -------------------------------------------------
     *  Tests for sub‑model management
     * ------------------------------------------------- */
    @Test
    public void testAddAndRetrieveSubModel() {
        ElseModel parent = newElseModel();
        ElseModel child = newElseModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertNotNull(subs);
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModel_nullThrowsException() {
        ElseModel parent = newElseModel();
        parent.addSubModel(null);
    }

    /* -------------------------------------------------
     *  Tests for body text handling
     * ------------------------------------------------- */
    @Test
    public void testAddTextAndGetBodyText() {
        ElseModel m = newElseModel();
        assertEquals("", m.getBodyText());

        m.addText("first");
        assertEquals("first", m.getBodyText());

        m.addText("second");
        assertEquals("firstsecond", m.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testAddText_nullThrowsException() {
        ElseModel m = newElseModel();
        m.addText(null);
    }

    /* -------------------------------------------------
     *  Tests for idString, equals, hashCode and toString
     * ------------------------------------------------- */
    @Test
    public void testIdString_isNotNullAndContainsClassName() {
        ElseModel m = newElseModel();
        String id = m.idString();
        assertNotNull(id);
        assertThat(id, containsString("ElseModel"));
    }

    @Test
    public void testEqualsAndHashCode_consistency() {
        ElseModel a = newElseModel();
        ElseModel b = new ElseModel();
        // initially they are equal (no distinguishing state)
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        a.setTag("x");
        assertNotEquals(a, b);
        // after making b identical they become equal again
        b.setTag("x");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testToString_returnsNonEmptyString() {
        ElseModel m = newElseModel();
        String s = m.toString();
        assertNotNull(s);
        assertFalse(s.isEmpty());
    }
}
