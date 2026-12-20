package ch.qos.logback.core.model;

// JUnit 4 imports
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link Model}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>object construction and basic getters / setters</li>
 *   <li>state‑changing methods (markAsSkipped, deepMarkAsSkipped, markAsHandled, resetForReuse)</li>
 *   <li>list handling (addSubModel, getSubModels)</li>
 *   <li>text handling (addText)</li>
 *   <li>identity helpers (idString, toString, equals, hashCode)</li>
 *   <li>deep copy logic (duplicate, makeNewInstance, mirror)</li>
 * </ul>
 */
public class ModelTest {

    /* --------------------------------------------------------------------- */
    /*  Basic getters / setters                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTagAndLineNumberAccessors() {
        Model m = new Model();
        assertNull(m.getTag());
        assertEquals(0, m.getLineNumber());

        m.setTag("configuration");
        m.setLineNumber(42);

        assertEquals("configuration", m.getTag());
        assertEquals(42, m.getLineNumber());
    }

    @Test
    public void testAddAndRetrieveSubModels() {
        Model parent = new Model();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertSame(child1, subs.get(0));
        assertSame(child2, subs.get(1));

        // modifications on the returned list affect the model (list is not defensive)
        subs.clear();
        assertTrue(parent.getSubModels().isEmpty());
    }

    @Test
    public void testAddTextConcatenation() {
        Model m = new Model();

        // first call sets bodyText
        m.addText("first");
        assertEquals("first", m.getBodyText());

        // subsequent calls concatenate
        m.addText(" second");
        m.addText(" third");
        assertEquals("first second third", m.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /*  State handling (skipped / handled)                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        Model m = new Model();
        assertFalse(m.isSkipped());

        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedRecursively() {
        Model root = new Model();
        Model child = new Model();
        Model grandChild = new Model();

        root.addSubModel(child);
        child.addSubModel(grandChild);

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        Model m = new Model();
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());

        m.markAsHandled();
        assertFalse(m.isUnhandled());
        assertTrue(m.isHandled());
    }

    @Test
    public void testResetForReuseClearsFlagsRecursively() {
        Model root = new Model();
        Model child = new Model();

        root.addSubModel(child);
        root.markAsHandled();
        root.deepMarkAsSkipped();

        // pre‑condition check
        assertTrue(root.isHandled());
        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());

        root.resetForReuse();

        // after reset
        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /*  Identity helpers                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIdStringFormatting() {
        Model m = new Model();
        m.setTag("logger");
        m.setLineNumber(101);
        assertEquals("<logger> at line 101", m.idString());

        // tag may be null – ensure no NPE
        m.setTag(null);
        assertEquals("<null> at line 101", m.idString());
    }

    @Test
    public void testToStringContainsKeyFields() {
        Model m = new Model();
        m.setTag("appender");
        m.addText("some text");

        String s = m.toString();
        assertThat(s, startsWith("Model [tag=appender, bodyText=some text, id="));
        assertThat(s, endsWith("]"));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        Model a = new Model();
        a.setTag("root");
        a.setLineNumber(1);
        a.addText("body");

        Model b = new Model();
        b.setTag("root");
        b.setLineNumber(1);
        b.addText("body");

        // same content, different instances
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a field – equality breaks
        b.setLineNumber(2);
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // compare with null and different class
        assertNotEquals(a, null);
        assertNotEquals(a, "some string");
    }

    /* --------------------------------------------------------------------- */
    /*  Deep copy logic (duplicate, makeNewInstance, mirror)                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesEmptyModel() {
        Model original = new Model();
        original.setTag("orig");
        original.setLineNumber(10);
        original.addText("text");

        Model copy = original.makeNewInstance();

        // new instance should be empty (no fields copied)
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertNull(copy.getBodyText());
        assertTrue(copy.getSubModels().isEmpty());
    }

    @Test
    public void testMirrorCopiesShallowFieldsOnly() {
        Model src = new Model();
        src.setTag("srcTag");
        src.setLineNumber(7);
        src.addText("srcBody");

        Model dst = new Model();
        dst.setTag("oldTag");
        dst.setLineNumber(99);
        dst.addText("oldBody");

        dst.mirror(src);

        // shallow fields are copied
        assertEquals("srcTag", dst.getTag());
        assertEquals(7, dst.getLineNumber());
        assertEquals("srcBody", dst.getBodyText());

        // sub‑model list is NOT touched
        assertTrue(dst.getSubModels().isEmpty());
    }

    @Test
    public void testDuplicateCreatesDeepCopyIncludingSubModels() {
        // Build a hierarchy: root -> child1 -> grandChild
        Model root = new Model();
        root.setTag("root");
        root.setLineNumber(1);
        root.addText("rootBody");

        Model child1 = new Model();
        child1.setTag("child1");
        child1.setLineNumber(2);
        child1.addText("c1Body");

        Model grandChild = new Model();
        grandChild.setTag("grand");
        grandChild.setLineNumber(3);
        grandChild.addText("gcBody");

        child1.addSubModel(grandChild);
        root.addSubModel(child1);

        // Perform deep duplicate
        Model copy = Model.duplicate(root);

        // Verify top‑level fields are equal but not same reference
        assertNotSame(root, copy);
        assertEquals(root.getTag(), copy.getTag());
        assertEquals(root.getLineNumber(), copy.getLineNumber());
        assertEquals(root.getBodyText(), copy.getBodyText());

        // Verify sub‑model hierarchy is deep‑copied
        assertEquals(1, copy.getSubModels().size());
        Model copyChild1 = copy.getSubModels().get(0);
        assertNotSame(child1, copyChild1);
        assertEquals(child1.getTag(), copyChild1.getTag());

        assertEquals(1, copyChild1.getSubModels().size());
        Model copyGrand = copyChild1.getSubModels().get(0);
        assertNotSame(grandChild, copyGrand);
        assertEquals(grandChild.getTag(), copyGrand.getTag());

        // Mutating original must NOT affect copy
        child1.setTag("modified");
        assertEquals("child1", copyChild1.getTag()); // unchanged
    }

    @Test
    public void testDuplicateHandlesEmptySubModelList() {
        Model leaf = new Model();
        leaf.setTag("leaf");
        leaf.setLineNumber(5);
        leaf.addText("leafBody");

        Model dup = Model.duplicate(leaf);
        assertNotSame(leaf, dup);
        assertTrue(dup.getSubModels().isEmpty());
    }
}
