package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link Model}.
 *
 * The tests are grouped by the method they verify and cover:
 * <ul>
 *   <li>normal behaviour</li>
 *   <li>edge cases (null values, empty collections)</li>
 *   <li>state‑changing methods and their recursive effects</li>
 *   <li>contract of {@code equals()}, {@code hashCode()} and {@code toString()}</li>
 * </ul>
 */
public class ModelTest {

    /* -------------------------------------------------------------
     *  Factory / cloning helpers
     * ------------------------------------------------------------- */

    private Model createSampleModel() {
        Model root = new Model();
        root.setTag("root");
        root.setLineNumber(10);
        root.addText("Hello");

        Model child1 = new Model();
        child1.setTag("child1");
        child1.setLineNumber(20);
        child1.addText("World");

        Model child2 = new Model();
        child2.setTag("child2");
        child2.setLineNumber(30);
        // child2 has no body text – tests null handling of addText

        root.addSubModel(child1);
        root.addSubModel(child2);
        return root;
    }

    /* -------------------------------------------------------------
     *  makeNewInstance() & duplicate()
     * ------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        Model original = new Model();
        Model copy = original.makeNewInstance();

        assertNotSame("makeNewInstance should return a new instance", original, copy);
        assertTrue("New instance should be of type Model", copy instanceof Model);
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        Model original = createSampleModel();

        Model copy = Model.duplicate(original);

        // the root objects must be different instances but equal in content
        assertNotSame(original, copy);
        assertEquals(original, copy);
        assertEquals(original.hashCode(), copy.hashCode());

        // sub‑models must also be deep‑copied
        List<Model> originalSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();

        assertEquals(originalSubs.size(), copySubs.size());
        for (int i = 0; i < originalSubs.size(); i++) {
            Model origSub = originalSubs.get(i);
            Model copySub = copySubs.get(i);
            assertNotSame("Sub‑model should be a new instance", origSub, copySub);
            assertEquals(origSub, copySub);
        }

        // mutating the original must NOT affect the copy
        original.getSubModels().get(0).setTag("modified");
        assertNotEquals("After mutation original and copy must diverge", original, copy);
    }

    @Test
    public void testMirrorCopiesOnlyShallowFields() {
        Model source = new Model();
        source.setTag("src");
        source.setLineNumber(99);
        source.addText("source");

        Model target = new Model();
        target.setTag("tgt");
        target.setLineNumber(1);
        target.addText("target");
        target.addSubModel(new Model()); // ensure subModels are NOT copied

        target.mirror(source);

        assertEquals("Tag should be mirrored", "src", target.getTag());
        assertEquals("Line number should be mirrored", 99, target.getLineNumber());
        assertEquals("Body text should be mirrored", "source", target.getBodyText());

        // subModels must stay untouched
        assertEquals("Sub‑models list size must remain unchanged", 1, target.getSubModels().size());
    }

    /* -------------------------------------------------------------
     *  Skipping / handling flags
     * ------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        Model m = new Model();
        assertFalse(m.isSkipped());

        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedRecursively() {
        Model root = createSampleModel();

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        for (Model child : root.getSubModels()) {
            assertTrue("Child model must be marked as skipped", child.isSkipped());
        }
    }

    @Test
    public void testResetForReuseClearsFlagsRecursively() {
        Model root = createSampleModel();

        // set flags to true in a mixed way
        root.markAsHandled();
        root.markAsSkipped();
        root.getSubModels().get(0).markAsHandled();
        root.getSubModels().get(1).deepMarkAsSkipped();

        // invoke reset
        root.resetForReuse();

        // root flags
        assertTrue("After reset root must be unhandled", root.isUnhandled());
        assertFalse("After reset root must not be skipped", root.isSkipped());

        // children flags
        for (Model child : root.getSubModels()) {
            assertTrue("Child must be unhandled after reset", child.isUnhandled());
            assertFalse("Child must not be skipped after reset", child.isSkipped());
        }
    }

    @Test
    public void testHandledStateTransitions() {
        Model m = new Model();

        assertTrue("Initially model is unhandled", m.isUnhandled());
        assertFalse("Initially model is not handled", m.isHandled());

        m.markAsHandled();

        assertTrue("After marking, model must be handled", m.isHandled());
        assertFalse("After marking, model must not be unhandled", m.isUnhandled());
    }

    /* -------------------------------------------------------------
     *  Accessors & mutators
     * ------------------------------------------------------------- */

    @Test
    public void testTagGetterSetter() {
        Model m = new Model();
        m.setTag("myTag");
        assertEquals("Tag getter must return the value set via setter", "myTag", m.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        Model m = new Model();
        m.setLineNumber(123);
        assertEquals(123, m.getLineNumber());
    }

    @Test
    public void testAddSubModelAndGetSubModels() {
        Model parent = new Model();
        Model child = new Model();
        parent.addSubModel(child);

        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame("The returned sub‑model must be the same instance added", child, subs.get(0));
    }

    @Test
    public void testAddTextHandlesNullBodyText() {
        Model m = new Model();

        // first call – bodyText is null
        m.addText("first");
        assertEquals("first", m.getBodyText());

        // second call – bodyText already set
        m.addText("second");
        assertEquals("firstsecond", m.getBodyText());
    }

    @Test
    public void testIdStringFormatting() {
        Model m = new Model();
        m.setTag("testTag");
        m.setLineNumber(42);
        assertEquals("<testTag> at line 42", m.idString());
    }

    /* -------------------------------------------------------------
     *  equals(), hashCode() and toString()
     * ------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeContract() {
        Model a = createSampleModel();
        Model b = Model.duplicate(a); // deep copy – must be equal

        // Equality
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Different tag
        Model c = Model.duplicate(a);
        c.setTag("different");
        assertFalse(a.equals(c));

        // Different line number
        Model d = Model.duplicate(a);
        d.setLineNumber(999);
        assertFalse(a.equals(d));

        // Different body text
        Model e = Model.duplicate(a);
        e.addText("extra");
        assertFalse(a.equals(e));

        // Different sub‑model list
        Model f = Model.duplicate(a);
        f.getSubModels().clear();
        assertFalse(a.equals(f));

        // Null and different class
        assertFalse(a.equals(null));
        assertFalse(a.equals("not a Model"));
    }

    @Test
    public void testToStringContainsAllRelevantInfo() {
        Model m = new Model();
        m.setTag("demo");
        m.addText("abc");

        String str = m.toString();

        // class name
        assertThat(str, startsWith("Model ["));

        // tag
        assertThat(str, containsString("tag=demo"));

        // body text
        assertThat(str, containsString("bodyText=abc"));

        // hash code (id) must be present and be the same as hashCode()
        String expectedIdFragment = "id=" + m.hashCode() + "]";
        assertThat(str, endsWith(expectedIdFragment));
    }

    @Test
    public void testHashCodeChangesWhenRelevantFieldsChange() {
        Model m = new Model();
        int originalHash = m.hashCode();

        m.setTag("newTag");
        assertNotEquals("Hash code must change when tag changes", originalHash, m.hashCode());

        int afterTagHash = m.hashCode();
        m.addText("text");
        assertNotEquals("Hash code must change when bodyText changes", afterTagHash, m.hashCode());

        int afterTextHash = m.hashCode();
        m.setLineNumber(7);
        assertNotEquals("Hash code must change when lineNumber changes", afterTextHash, m.hashCode());

        // Adding a sub‑model also influences hashCode
        Model sub = new Model();
        m.addSubModel(sub);
        assertNotEquals("Hash code must change when subModels list changes", m.hashCode(), afterTextHash);
    }
}
