package ch.qos.logback.core.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.ArrayList;

/**
 * Comprehensive JUnit‑4 test suite for {@link Model}.
 */
public class ModelTest {

    /**
     * Helper subclass exposing the protected factory/mirror methods.
     */
    private static class TestModel extends Model {
        @Override
        protected Model makeNewInstance() {
            return super.makeNewInstance();
        }

        @Override
        protected void mirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testTagAndLineNumberAccessors() {
        Model m = new Model();
        assertNull(m.getTag());

        m.setTag("configuration");
        assertEquals("configuration", m.getTag());

        assertEquals(0, m.getLineNumber());
        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());
    }

    @Test
    public void testAddTextConcatenation() {
        Model m = new Model();
        assertNull(m.getBodyText());

        m.addText("first");
        assertEquals("first", m.getBodyText());

        m.addText(",second");
        assertEquals("first,second", m.getBodyText());
    }

    @Test
    public void testIdStringFormatting() {
        Model m = new Model();
        m.setTag("appender");
        m.setLineNumber(10);
        assertEquals("<appender> at line 10", m.idString());
    }

    @Test
    public void testSubModelManagement() {
        Model parent = new Model();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertTrue(subs.contains(child1));
        assertTrue(subs.contains(child2));
    }

    @Test
    public void testMarkAsHandledAndSkippedFlags() {
        Model m = new Model();

        // initial state
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());
        assertFalse(m.isSkipped());

        // mark handled
        m.markAsHandled();
        assertFalse(m.isUnhandled());
        assertTrue(m.isHandled());

        // mark skipped
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedRecursively() {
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

    @Test
    public void testResetForReuseClearsFlagsRecursively() {
        Model root = new Model();
        Model child = new Model();

        root.addSubModel(child);

        // set flags
        root.markAsHandled();
        root.markAsSkipped();
        child.markAsHandled();
        child.markAsSkipped();

        // invoke private reset (via reflection because it's package‑private)
        try {
            java.lang.reflect.Method resetMethod = Model.class.getDeclaredMethod("resetForReuse");
            resetMethod.setAccessible(true);
            resetMethod.invoke(root);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // after reset all flags must be cleared
        assertTrue(root.isUnhandled());
        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());

        assertTrue(child.isUnhandled());
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        // Build original model tree
        Model original = new Model();
        original.setTag("root");
        original.setLineNumber(1);
        original.addText("rootText");

        Model childA = new Model();
        childA.setTag("childA");
        childA.setLineNumber(2);
        childA.addText("A");

        Model childB = new Model();
        childB.setTag("childB");
        childB.setLineNumber(3);
        childB.addText("B");

        original.addSubModel(childA);
        original.addSubModel(childB);

        // Duplicate
        Model copy = Model.duplicate(original);

        // Verify top‑level fields are equal but not the same object
        assertNotSame(original, copy);
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // Verify sub‑model list size and deep equality
        List<Model> origSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertEquals(origSubs.size(), copySubs.size());

        for (int i = 0; i < origSubs.size(); i++) {
            Model o = origSubs.get(i);
            Model c = copySubs.get(i);
            assertNotSame(o, c);
            assertEquals(o.getTag(), c.getTag());
            assertEquals(o.getLineNumber(), c.getLineNumber());
            assertEquals(o.getBodyText(), c.getBodyText());
        }

        // Ensure equals works across original and copy (deep equality)
        assertTrue(original.equals(copy));
        assertTrue(copy.equals(original));
        // hashCode must also match for equal objects
        assertEquals(original.hashCode(), copy.hashCode());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        Model m1 = new Model();
        m1.setTag("test");
        m1.setLineNumber(5);
        m1.addText("data");

        Model m2 = new Model();
        m2.setTag("test");
        m2.setLineNumber(5);
        m2.addText("data");

        // Reflexive
        assertTrue(m1.equals(m1));

        // Symmetric & Transitive via equals
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));

        // Consistent hashCode for equal objects
        assertEquals(m1.hashCode(), m2.hashCode());

        // Change a field -> not equal
        m2.setTag("different");
        assertFalse(m1.equals(m2));
        assertNotEquals(m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testToStringContainsAllRelevantInfo() {
        Model m = new Model();
        m.setTag("encoder");
        m.addText("some text");

        String str = m.toString();

        assertThat(str, Matchers.containsString("Model"));
        assertThat(str, Matchers.containsString("tag=encoder"));
        assertThat(str, Matchers.containsString("bodyText=some text"));
        // id part should be the hashCode value
        assertThat(str, Matchers.matchesPattern(".*id=\\d+\\]$"));
    }

    @Test
    public void testProtectedMirrorAndMakeNewInstanceViaSubclass() {
        TestModel source = new TestModel();
        source.setTag("sourceTag");
        source.setLineNumber(77);
        source.addText("sourceBody");

        TestModel copy = (TestModel) source.makeNewInstance();
        // before mirroring fields should be null/0
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertNull(copy.getBodyText());

        // invoke protected mirror
        copy.mirror(source);

        assertEquals(source.getTag(), copy.getTag());
        assertEquals(source.getLineNumber(), copy.getLineNumber());
        assertEquals(source.getBodyText(), copy.getBodyText());
    }

    @Test
    public void testDuplicateHandlesEmptySubModelListGracefully() {
        Model leaf = new Model();
        leaf.setTag("leaf");
        leaf.setLineNumber(9);
        leaf.addText("leafText");

        Model dup = Model.duplicate(leaf);
        assertNotSame(leaf, dup);
        assertEquals(0, dup.getSubModels().size());
        assertEquals(leaf.getTag(), dup.getTag());
        assertEquals(leaf.getLineNumber(), dup.getLineNumber());
        assertEquals(leaf.getBodyText(), dup.getBodyText());
        assertTrue(leaf.equals(dup));
    }
}
