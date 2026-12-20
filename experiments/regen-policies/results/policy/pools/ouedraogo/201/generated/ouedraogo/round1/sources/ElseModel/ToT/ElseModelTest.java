package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElseModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>the protected {@code makeNewInstance} method (exposed via a test subclass)</li>
 *   <li>all public behaviours inherited from {@link Model}</li>
 *   <li>edge cases such as deep skipping and mirroring of sub‑models</li>
 *   <li>contract of {@code equals}, {@code hashCode} and {@code toString}</li>
 * </ul>
 */
public class ElseModelTest {

    /**
     * Helper subclass that makes the protected {@code makeNewInstance}
     * method public so that it can be exercised directly.
     */
    private static class TestableElseModel extends ElseModel {
        @Override
        public ElseModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstanceReturnsNewElseModel() {
        TestableElseModel original = new TestableElseModel();
        ElseModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", copy);
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        assertTrue("Returned instance must be of type ElseModel", copy instanceof ElseModel);
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ElseModel original = new ElseModel();
        original.setTag("duplicate-tag");
        original.setLineNumber(42);
        original.addText("some body");

        Model duplicate = Model.duplicate(original);

        assertNotNull(duplicate);
        assertNotSame("duplicate must be a different object", original, duplicate);
        assertTrue("duplicate should be instance of ElseModel", duplicate instanceof ElseModel);
        assertEquals("Tag should be duplicated", original.getTag(), duplicate.getTag());
        assertEquals("Line number should be duplicated", original.getLineNumber(), duplicate.getLineNumber());
        assertEquals("Body text should be duplicated", original.getBodyText(), duplicate.getBodyText());
        assertEquals("Objects should be equal according to equals()", original, duplicate);
        assertEquals("hashCode should be equal for equal objects", original.hashCode(), duplicate.hashCode());
    }

    @Test
    public void testMirrorCopiesAllProperties() {
        // source model with a full set of properties
        ElseModel source = new ElseModel();
        source.setTag("source-tag");
        source.setLineNumber(100);
        source.addText("source body");
        source.addSubModel(new ElseModel()); // add a child to verify sub‑model list copying

        // target model initially empty
        ElseModel target = new ElseModel();

        target.mirror(source);

        // verify primitive and simple properties
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());

        // verify sub‑model list is deep‑copied (same size, same content class)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertEquals("Sub‑model list size should be mirrored", sourceSubs.size(), targetSubs.size());
        assertThat("Each sub‑model should be an ElseModel", targetSubs, everyItem(instanceOf(ElseModel.class)));

        // ensure the sub‑model objects themselves are distinct copies
        for (int i = 0; i < sourceSubs.size(); i++) {
            assertNotSame("Sub‑model instance must be a new copy", sourceSubs.get(i), targetSubs.get(i));
            assertEquals("Sub‑model equality should hold after mirroring", sourceSubs.get(i), targetSubs.get(i));
        }
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ElseModel model = new ElseModel();
        assertFalse("New model should not be skipped", model.isSkipped());

        model.markAsSkipped();
        assertTrue("Model should be marked as skipped", model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        ElseModel parent = new ElseModel();
        ElseModel child = new ElseModel();
        parent.addSubModel(child);

        // before deepMarkAsSkipped both are not skipped
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue("Parent should be skipped after deepMarkAsSkipped", parent.isSkipped());
        assertTrue("Child should be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ElseModel model = new ElseModel();
        assertFalse("New model should not be handled", model.isHandled());

        model.markAsHandled();
        assertTrue("Model should be marked as handled", model.isHandled());
    }

    @Test
    public void testIsUnhandledInitially() {
        ElseModel model = new ElseModel();
        // According to Model contract a fresh instance is unhandled.
        assertTrue("New model should be unhandled", model.isUnhandled());
    }

    @Test
    public void testTagSetGet() {
        ElseModel model = new ElseModel();
        String tag = "my-tag";
        model.setTag(tag);
        assertEquals("Tag getter should return the value set by setter", tag, model.getTag());
    }

    @Test
    public void testLineNumberSetGet() {
        ElseModel model = new ElseModel();
        int line = 1234;
        model.setLineNumber(line);
        assertEquals("Line number getter should return the value set by setter", line, model.getLineNumber());
    }

    @Test
    public void testAddSubModelAndGetSubModels() {
        ElseModel parent = new ElseModel();
        ElseModel child1 = new ElseModel();
        ElseModel child2 = new ElseModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals("Two sub‑models should have been added", 2, subs.size());
        assertTrue("First sub‑model should be child1", subs.contains(child1));
        assertTrue("Second sub‑model should be child2", subs.contains(child2));
    }

    @Test
    public void testAddTextAndGetBodyText() {
        ElseModel model = new ElseModel();
        model.addText("Hello");
        model.addText(", World!");

        assertEquals("Body text should concatenate added strings", "Hello, World!", model.getBodyText());
    }

    @Test
    public void testIdStringIsNonNullAndConsistent() {
        ElseModel model = new ElseModel();
        String id1 = model.idString();
        String id2 = model.idString();

        assertNotNull("idString should never be null", id1);
        assertEquals("Repeated calls to idString should return the same value", id1, id2);
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        ElseModel a = new ElseModel();
        ElseModel b = new ElseModel();

        // make both models identical
        a.setTag("same-tag");
        a.setLineNumber(99);
        a.addText("same body");

        b.setTag("same-tag");
        b.setLineNumber(99);
        b.addText("same body");

        assertEquals("Objects with same state should be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // modify one field and verify inequality
        b.setTag("different-tag");
        assertNotEquals("Objects differing in state must not be equal", a, b);
    }

    @Test
    public void testToStringContainsClassName() {
        ElseModel model = new ElseModel();
        String str = model.toString();
        assertNotNull("toString should not return null", str);
        assertThat("toString should contain the simple class name", str, containsString("ElseModel"));
    }
}
