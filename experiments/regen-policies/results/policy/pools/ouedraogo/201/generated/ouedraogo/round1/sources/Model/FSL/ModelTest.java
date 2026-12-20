package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link Model}.
 */
public class ModelTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods to invoke protected members via reflection               */
    /* --------------------------------------------------------------------- */

    private Model invokeMakeNewInstance(Model model) throws Exception {
        Method m = Model.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (Model) m.invoke(model);
    }

    private void invokeMirror(Model target, Model source) throws Exception {
        Method m = Model.class.getDeclaredMethod("mirror", Model.class);
        m.setAccessible(true);
        m.invoke(target, source);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for basic getters / setters and simple behaviours                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTagAndLineNumberAccessors() {
        Model m = new Model();
        assertNull(m.getTag());

        m.setTag("configuration");
        assertEquals("configuration", m.getTag());

        assertEquals(0, m.getLineNumber()); // default int value

        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());
    }

    @Test
    public void testAddTextAndBodyTextConcatenation() {
        Model m = new Model();

        // First call should set the bodyText
        m.addText("first");
        assertEquals("first", m.getBodyText());

        // Subsequent calls should concatenate
        m.addText(" second");
        m.addText(" third");
        assertEquals("first second third", m.getBodyText());
    }

    @Test
    public void testIdStringFormatting() {
        Model m = new Model();
        m.setTag("appender");
        m.setLineNumber(7);
        assertEquals("<appender> at line 7", m.idString());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for flag handling (handled / skipped)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandledAndSkippedFlags() {
        Model m = new Model();

        // Initial state
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());
        assertFalse(m.isSkipped());

        // Mark as handled
        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isUnhandled());

        // Mark as skipped
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedRecursively() {
        Model root = new Model();
        Model child1 = new Model();
        Model child2 = new Model();
        Model grandChild = new Model();

        root.addSubModel(child1);
        root.addSubModel(child2);
        child1.addSubModel(grandChild);

        // None are skipped initially
        assertFalse(root.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());
        assertFalse(grandChild.isSkipped());

        // Deep mark should affect all nodes
        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    @Test
    public void testResetForReuseClearsFlagsRecursively() {
        Model root = new Model();
        Model child = new Model();
        Model grandChild = new Model();

        root.addSubModel(child);
        child.addSubModel(grandChild);

        // Set flags to true on all nodes
        root.markAsHandled();
        child.markAsHandled();
        grandChild.markAsHandled();

        root.markAsSkipped();
        child.markAsSkipped();
        grandChild.markAsSkipped();

        // Verify the flags are true before reset
        assertTrue(root.isHandled());
        assertTrue(root.isSkipped());
        assertTrue(child.isHandled());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isHandled());
        assertTrue(grandChild.isSkipped());

        // Reset
        root.resetForReuse();

        // All flags must be cleared
        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
        assertFalse(grandChild.isHandled());
        assertFalse(grandChild.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for sub‑model management                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddSubModelAndGetSubModels() {
        Model parent = new Model();
        Model childA = new Model();
        Model childB = new Model();

        parent.addSubModel(childA);
        parent.addSubModel(childB);

        List<Model> subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertSame(childA, subs.get(0));
        assertSame(childB, subs.get(1));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for duplicate (deep copy)                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesDeepCopy() {
        Model original = new Model();
        original.setTag("root");
        original.setLineNumber(1);
        original.addText("rootBody");

        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(2);
        child.addText("childBody");
        original.addSubModel(child);

        Model duplicate = Model.duplicate(original);

        // The duplicate must be equal but not the same instance
        assertNotSame(original, duplicate);
        assertEquals(original, duplicate);

        // Sub‑model must also be a different instance
        assertEquals(1, duplicate.getSubModels().size());
        Model dupChild = duplicate.getSubModels().get(0);
        assertNotSame(child, dupChild);
        assertEquals(child, dupChild);

        // Mutate original after duplication and ensure duplicate remains unchanged
        original.setTag("root-modified");
        original.addText(" extra");
        child.setTag("child-modified");
        child.addText(" extra");

        assertNotEquals(original, duplicate);
        assertEquals("root", duplicate.getTag());
        assertEquals("rootBody", duplicate.getBodyText());
        assertEquals("child", duplicate.getSubModels().get(0).getTag());
        assertEquals("childBody", duplicate.getSubModels().get(0).getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for protected makeNewInstance and mirror via reflection          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesFreshModel() throws Exception {
        Model source = new Model();
        source.setTag("source");
        source.setLineNumber(99);
        source.addText("text");

        Model fresh = invokeMakeNewInstance(source);
        assertNotNull(fresh);
        // Fresh instance should have default state (no data copied)
        assertNull(fresh.getTag());
        assertEquals(0, fresh.getLineNumber());
        assertNull(fresh.getBodyText());
        assertTrue(fresh.getSubModels().isEmpty());
    }

    @Test
    public void testMirrorCopiesRelevantFields() throws Exception {
        Model source = new Model();
        source.setTag("srcTag");
        source.setLineNumber(123);
        source.addText("srcBody");

        Model target = new Model();
        target.setTag("oldTag");
        target.setLineNumber(0);
        target.addText("oldBody");

        // Apply mirror via reflection
        invokeMirror(target, source);

        // Verify that only the expected fields have been copied
        assertEquals("srcTag", target.getTag());
        assertEquals(123, target.getLineNumber());
        assertEquals("srcBody", target.getBodyText());

        // Sub‑models are not mirrored (they stay as they were)
        assertTrue(target.getSubModels().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for equals, hashCode and toString                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeConsistency() {
        Model a = new Model();
        a.setTag("node");
        a.setLineNumber(10);
        a.addText("payload");

        Model b = new Model();
        b.setTag("node");
        b.setLineNumber(10);
        b.addText("payload");

        // Both are equal and must have same hash code
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field and verify inequality
        b.setTag("different");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // Sub‑model list influences equality
        Model child = new Model();
        child.setTag("child");
        a.addSubModel(child);
        assertNotEquals(a, b);
    }

    @Test
    public void testEqualsHandlesNullAndDifferentClass() {
        Model m = new Model();
        assertFalse(m.equals(null));
        assertFalse(m.equals("some string"));
        assertTrue(m.equals(m)); // reflexive
    }

    @Test
    public void testToStringContainsClassAndFields() {
        Model m = new Model();
        m.setTag("myTag");
        m.addText("myBody");
        m.setLineNumber(5);

        String str = m.toString();

        // Should contain simple class name
        assertThat(str, containsString("Model ["));

        // Should contain tag and bodyText
        assertThat(str, containsString("tag=myTag"));
        assertThat(str, containsString("bodyText=myBody"));

        // Should contain the hash code (id=...)
        assertThat(str, matchesPattern(".*id=\\d+.*"));
    }

    /* --------------------------------------------------------------------- */
    /* Additional edge‑case tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateWithEmptySubModelList() {
        Model empty = new Model();
        empty.setTag("empty");
        empty.setLineNumber(0);
        // No sub‑models added

        Model copy = Model.duplicate(empty);
        assertNotSame(empty, copy);
        assertEquals(empty, copy);
        assertTrue(copy.getSubModels().isEmpty());
    }

    @Test
    public void testAddTextWhenBodyTextIsNullAndWhenNotNull() {
        Model m = new Model();
        // bodyText initially null
        m.addText("alpha");
        assertEquals("alpha", m.getBodyText());

        // Append more text
        m.addText("beta");
        assertEquals("alphabeta", m.getBodyText());
    }

    @Test
    public void testDeepMarkAsSkippedDoesNotAffectUnrelatedModels() {
        Model root = new Model();
        Model child = new Model();
        Model unrelated = new Model();

        root.addSubModel(child);
        // unrelated is not part of the hierarchy

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
        assertFalse(unrelated.isSkipped());
    }
}
