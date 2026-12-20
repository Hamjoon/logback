package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelTest {

    /* ---------- Helper methods ---------- */
    private Model createSimpleModel() {
        Model m = new Model();
        m.setTag("testTag");
        m.setLineNumber(42);
        m.addText("initial");
        return m;
    }

    private Model createNestedModel() {
        Model root = createSimpleModel();
        Model child = new Model();
        child.setTag("childTag");
        child.setLineNumber(99);
        child.addText("childBody");
        root.addSubModel(child);
        return root;
    }

    /* ---------- 1. duplicate ---------- */
    @Test
    public void duplicateCreatesDeepCopy() {
        Model original = createNestedModel();

        Model copy = Model.duplicate(original);

        // different instances
        assertNotSame(original, copy);
        assertNotSame(original.getSubModels().get(0), copy.getSubModels().get(0));

        // equal content
        assertEquals(original, copy);
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // sub‑model equality
        Model originalChild = original.getSubModels().get(0);
        Model copyChild = copy.getSubModels().get(0);
        assertEquals(originalChild, copyChild);
        assertEquals(originalChild.getTag(), copyChild.getTag());

        // mutating original does NOT affect copy
        original.setTag("modifiedTag");
        original.getSubModels().get(0).setTag("modifiedChild");
        assertNotEquals(original.getTag(), copy.getTag());
        assertNotEquals(original.getSubModels().get(0).getTag(),
                        copy.getSubModels().get(0).getTag());
    }

    @Test(expected = NullPointerException.class)
    public void duplicateNullThrowsNPE() {
        Model.duplicate(null);
    }

    /* ---------- 2. markAsSkipped & 3. deepMarkAsSkipped ---------- */
    @Test
    public void markAsSkippedSetsFlag() {
        Model m = new Model();
        assertFalse(m.isSkipped());
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void deepMarkAsSkippedRecursivelyMarksAll() {
        Model root = createNestedModel();
        Model child = root.getSubModels().get(0);

        assertFalse(root.isSkipped());
        assertFalse(child.isSkipped());

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void deepMarkAsSkippedOnLeafOnlyMarksSelf() {
        Model leaf = new Model();
        leaf.markAsSkipped(); // ensure flag is false before call
        leaf.deepMarkAsSkipped();
        assertTrue(leaf.isSkipped());
    }

    /* ---------- 4. isSkipped (already covered) ---------- */

    /* ---------- 5‑7. handled flags ---------- */
    @Test
    public void handledFlagsDefaultAndTransition() {
        Model m = new Model();
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());

        m.markAsHandled();

        assertFalse(m.isUnhandled());
        assertTrue(m.isHandled());
    }

    /* ---------- 8‑9. getTag / setTag ---------- */
    @Test
    public void tagGetterSetterWork() {
        Model m = new Model();
        m.setTag("myTag");
        assertEquals("myTag", m.getTag());
    }

    /* ---------- 10‑11. lineNumber getter/setter ---------- */
    @Test
    public void lineNumberGetterSetterWork() {
        Model m = new Model();
        m.setLineNumber(123);
        assertEquals(123, m.getLineNumber());
    }

    /* ---------- 12‑13. sub‑model handling ---------- */
    @Test
    public void addSubModelAndRetrieve() {
        Model parent = new Model();
        Model child = new Model();
        parent.addSubModel(child);

        assertEquals(1, parent.getSubModels().size());
        assertSame(child, parent.getSubModels().get(0));
    }

    /* ---------- 14‑15. bodyText handling ---------- */
    @Test
    public void addTextInitialisesBodyText() {
        Model m = new Model();
        assertNull(m.getBodyText());

        m.addText("hello");
        assertEquals("hello", m.getBodyText());
    }

    @Test
    public void addTextAppendsWhenAlreadyPresent() {
        Model m = new Model();
        m.addText("first");
        m.addText("second");
        assertEquals("firstsecond", m.getBodyText());
    }

    @Test
    public void addTextWithNullArgumentSetsBodyTextToNull() {
        Model m = new Model();
        m.addText(null);
        assertNull(m.getBodyText());
    }

    /* ---------- 16. idString ---------- */
    @Test
    public void idStringFormatsCorrectly() {
        Model m = new Model();
        m.setTag("myTag");
        m.setLineNumber(77);
        assertEquals("<myTag> at line 77", m.idString());
    }

    @Test
    public void idStringHandlesNullTagGracefully() {
        Model m = new Model();
        m.setTag(null);
        m.setLineNumber(5);
        assertEquals("<null> at line 5", m.idString());
    }

    /* ---------- 17. hashCode & 18. equals ---------- */
    @Test
    public void equalsAndHashCodeContract() {
        Model a = createNestedModel();
        Model b = Model.duplicate(a); // deep copy, guaranteed equal

        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        // change a field -> not equal
        a.setTag("different");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equalsHandlesNullAndDifferentClass() {
        Model m = new Model();
        assertFalse(m.equals(null));
        assertFalse(m.equals("a string"));
        assertTrue(m.equals(m)); // reflexive
    }

    @Test
    public void equalsConsidersSubModelListOrder() {
        Model parent1 = new Model();
        Model childA = new Model(); childA.setTag("A");
        Model childB = new Model(); childB.setTag("B");
        parent1.addSubModel(childA);
        parent1.addSubModel(childB);

        Model parent2 = new Model();
        parent2.addSubModel(childB);
        parent2.addSubModel(childA);

        // order differs, should not be equal
        assertNotEquals(parent1, parent2);
    }

    /* ---------- 19. toString ---------- */
    @Test
    public void toStringContainsClassAndFields() {
        Model m = new Model();
        m.setTag("tagX");
        m.addText("bodyX");
        String s = m.toString();

        assertThat(s, startsWith("Model ["));
        assertThat(s, containsString("tag=tagX"));
        assertThat(s, containsString("bodyText=bodyX"));
        // hash code part is dynamic but must be present
        assertThat(s, containsString("id="));
    }

}
