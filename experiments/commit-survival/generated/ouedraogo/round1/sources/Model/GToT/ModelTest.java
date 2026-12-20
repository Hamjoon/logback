package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ModelTest {

    /* ----------------------------------------------------------------------
     *  Helper methods
     * ---------------------------------------------------------------------- */

    private Model createSimpleModel(String tag, String body, int line) {
        Model m = new Model();
        m.setTag(tag);
        m.addText(body);
        m.setLineNumber(line);
        return m;
    }

    /* ----------------------------------------------------------------------
     *  Tests for static duplicate(Model)
     * ---------------------------------------------------------------------- */

    @Test
    public void duplicate_shouldCreateDeepCopy() {
        Model parent = createSimpleModel("parent", "pBody", 1);
        Model child1 = createSimpleModel("child1", "c1Body", 2);
        Model child2 = createSimpleModel("child2", null, 3);
        parent.addSubModel(child1);
        parent.addSubModel(child2);

        Model copy = Model.duplicate(parent);

        // Verify top‑level fields are equal but not the same instance
        assertEquals(parent.getTag(), copy.getTag());
        assertEquals(parent.getBodyText(), copy.getBodyText());
        assertEquals(parent.getLineNumber(), copy.getLineNumber());
        assertNotSame(parent, copy);

        // Verify sub‑models are deep‑copied
        assertEquals(2, copy.getSubModels().size());
        Model copyChild1 = copy.getSubModels().get(0);
        Model copyChild2 = copy.getSubModels().get(1);
        assertEquals(child1.getTag(), copyChild1.getTag());
        assertEquals(child1.getBodyText(), copyChild1.getBodyText());
        assertEquals(child1.getLineNumber(), copyChild1.getLineNumber());
        assertNotSame(child1, copyChild1);

        assertEquals(child2.getTag(), copyChild2.getTag());
        assertEquals(child2.getBodyText(), copyChild2.getBodyText());
        assertEquals(child2.getLineNumber(), copyChild2.getLineNumber());
        assertNotSame(child2, copyChild2);
    }

    @Test(expected = NullPointerException.class)
    public void duplicate_nullArgumentShouldThrowNPE() {
        Model.duplicate(null);
    }

    /* ----------------------------------------------------------------------
     *  Tests for markAsSkipped() / isSkipped()
     * ---------------------------------------------------------------------- */

    @Test
    public void markAsSkipped_shouldSetSkippedFlag() {
        Model m = new Model();
        assertFalse(m.isSkipped());
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    /* ----------------------------------------------------------------------
     *  Tests for deepMarkAsSkipped()
     * ---------------------------------------------------------------------- */

    @Test
    public void deepMarkAsSkipped_shouldMarkSelfAndAllDescendants() {
        Model root = new Model();
        Model child = new Model();
        Model grandChild = new Model();
        child.addSubModel(grandChild);
        root.addSubModel(child);

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    /* ----------------------------------------------------------------------
     *  Tests for handled flags: isHandled(), isUnhandled(), markAsHandled()
     * ---------------------------------------------------------------------- */

    @Test
    public void handledFlags_behaveAsDocumented() {
        Model m = new Model();
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());

        m.markAsHandled();

        assertFalse(m.isUnhandled());
        assertTrue(m.isHandled());
    }

    /* ----------------------------------------------------------------------
     *  Tests for resetForReuse()
     * ---------------------------------------------------------------------- */

    @Test
    public void resetForReuse_shouldClearHandledAndSkippedRecursively() {
        Model root = new Model();
        Model child = new Model();
        root.addSubModel(child);

        root.markAsHandled();
        root.deepMarkAsSkipped(); // sets both flags on root and child

        // Ensure flags are set before reset
        assertTrue(root.isHandled());
        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());

        root.resetForReuse();

        // After reset all flags must be false
        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
    }

    /* ----------------------------------------------------------------------
     *  Tests for tag getters / setters
     * ---------------------------------------------------------------------- */

    @Test
    public void setTag_and_getTag_shouldRoundTrip() {
        Model m = new Model();
        m.setTag("myTag");
        assertEquals("myTag", m.getTag());
    }

    /* ----------------------------------------------------------------------
     *  Tests for lineNumber getters / setters
     * ---------------------------------------------------------------------- */

    @Test
    public void setLineNumber_and_getLineNumber_shouldRoundTrip() {
        Model m = new Model();
        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());
    }

    /* ----------------------------------------------------------------------
     *  Tests for sub‑model handling
     * ---------------------------------------------------------------------- */

    @Test
    public void addSubModel_and_getSubModels_shouldMaintainReference() {
        Model parent = new Model();
        Model child = new Model();
        parent.addSubModel(child);

        assertEquals(1, parent.getSubModels().size());
        assertSame(child, parent.getSubModels().get(0));
    }

    /* ----------------------------------------------------------------------
     *  Tests for bodyText handling (addText)
     * ---------------------------------------------------------------------- */

    @Test
    public void addText_whenBodyTextIsNull_shouldInitialize() {
        Model m = new Model();
        assertNull(m.getBodyText());
        m.addText("first");
        assertEquals("first", m.getBodyText());
    }

    @Test
    public void addText_whenBodyTextExists_shouldAppend() {
        Model m = new Model();
        m.addText("first");
        m.addText("second");
        assertEquals("firstsecond", m.getBodyText());
    }

    /* ----------------------------------------------------------------------
     *  Tests for idString()
     * ---------------------------------------------------------------------- */

    @Test
    public void idString_shouldCombineTagAndLineNumber() {
        Model m = new Model();
        m.setTag("testTag");
        m.setLineNumber(99);
        assertEquals("<testTag> at line 99", m.idString());
    }

    /* ----------------------------------------------------------------------
     *  Tests for equals() and hashCode()
     * ---------------------------------------------------------------------- */

    @Test
    public void equals_and_hashCode_consistency() {
        Model a = createSimpleModel("aTag", "aBody", 10);
        Model b = createSimpleModel("aTag", "aBody", 10);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field – equality must break
        b.setTag("differentTag");
        assertNotEquals(a, b);
        // hashCodes may differ – not required to be equal when objects differ
    }

    @Test
    public void equals_shouldReturnFalseForNullOrDifferentClass() {
        Model m = new Model();
        assertFalse(m.equals(null));
        assertFalse(m.equals("some string"));
    }

    @Test
    public void equals_selfEquality() {
        Model m = new Model();
        assertTrue(m.equals(m));
    }

    /* ----------------------------------------------------------------------
     *  Tests for toString()
     * ---------------------------------------------------------------------- */

    @Test
    public void toString_containsClassNameTagAndBodyText() {
        Model m = new Model();
        m.setTag("myTag");
        m.addText("myBody");
        String str = m.toString();

        assertThat(str, startsWith("Model [tag=myTag, bodyText=myBody, id="));
        // id part should be the hashCode value
        assertTrue(str.endsWith("]"));
    }

    /* ----------------------------------------------------------------------
     *  Additional edge cases for duplicate (deep copy of empty sub‑model list)
     * ---------------------------------------------------------------------- */

    @Test
    public void duplicate_ofModelWithoutSubModels_returnsEqualButSeparateInstance() {
        Model original = createSimpleModel("solo", "soloBody", 5);
        Model copy = Model.duplicate(original);

        assertEquals(original, copy);
        assertNotSame(original, copy);
        assertTrue(copy.getSubModels().isEmpty());
    }
}
