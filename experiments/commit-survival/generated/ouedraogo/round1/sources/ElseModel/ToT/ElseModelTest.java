package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElseModelTest {

    /**
     * Verify that the overridden {@code makeNewInstance} creates a fresh {@link ElseModel}
     * instance that is not the same object as the caller and is of the correct type.
     */
    @Test
    public void testMakeNewInstanceReturnsElseModel() {
        ElseModel original = new ElseModel();
        Model copy = original.makeNewInstance();

        assertNotNull(copy);
        assertTrue(copy instanceof ElseModel);
        assertNotSame(original, copy);
    }

    /**
     * The static {@code Model.duplicate} should produce a deep copy that is equal
     * (according to {@code equals}) to the source model and has the same tag,
     * line number and body text but is a distinct object.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        ElseModel source = new ElseModel();
        source.setTag("else-tag");
        source.setLineNumber(42);
        source.addText("some body");

        Model dup = Model.duplicate(source);

        assertNotNull(dup);
        assertTrue(dup instanceof ElseModel);
        assertNotSame(source, dup);
        // field‑by‑field equality
        assertEquals(source.getTag(), dup.getTag());
        assertEquals(source.getLineNumber(), dup.getLineNumber());
        assertEquals(source.getBodyText(), dup.getBodyText());
        // overall equals() contract (Model implements it)
        assertEquals(source, dup);
        assertEquals(source.hashCode(), dup.hashCode());
    }

    /**
     * {@code mirror} should copy all mutable state from the source model to the
     * target model. After mirroring, both models must be equal.
     */
    @Test
    public void testMirrorCopiesAllProperties() {
        ElseModel source = new ElseModel();
        source.setTag("source-tag");
        source.setLineNumber(7);
        source.addText("source body");
        source.markAsHandled();

        ElseModel target = new ElseModel(); // empty target
        target.mirror(source);

        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertTrue(target.isHandled());
        // after mirroring, the two objects should be equal according to Model.equals()
        assertEquals(source, target);
    }

    /**
     * Test the handling/skipping state transitions.
     */
    @Test
    public void testMarkAsSkippedAndHandledFlags() {
        ElseModel model = new ElseModel();

        // initially untouched
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        // mark as handled (should clear skipped flag)
        model.markAsHandled();
        assertFalse(model.isSkipped());
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    /**
     * Verify {@code deepMarkAsSkipped} propagates the skipped flag to sub‑models.
     */
    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        ElseModel parent = new ElseModel();
        ElseModel child1 = new ElseModel();
        ElseModel child2 = new ElseModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        // before deep mark, none are skipped
        assertFalse(parent.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    /**
     * Simple getter/setter verification for {@code tag} and {@code lineNumber}.
     */
    @Test
    public void testTagAndLineNumber() {
        ElseModel model = new ElseModel();

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    /**
     * Sub‑model handling – adding, retrieving and ensuring list integrity.
     */
    @Test
    public void testSubModelManagement() {
        ElseModel parent = new ElseModel();
        ElseModel child = new ElseModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertNotNull(subs);
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    /**
     * Body‑text handling – {@code addText} appends to the existing body.
     */
    @Test
    public void testBodyTextHandling() {
        ElseModel model = new ElseModel();

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    /**
     * Verify that {@code equals} and {@code hashCode} are consistent across
     * distinct but equivalent instances (including after mutation of mutable fields).
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        ElseModel a = new ElseModel();
        a.setTag("tag");
        a.setLineNumber(1);
        a.addText("text");

        ElseModel b = new ElseModel();
        b.setTag("tag");
        b.setLineNumber(1);
        b.addText("text");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // modify one field – they should no longer be equal
        b.setLineNumber(2);
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /**
     * Edge case: adding a {@code null} sub‑model should throw a {@code NullPointerException}
     * (the contract of {@code List.add} in the underlying implementation).
     */
    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrows() {
        ElseModel model = new ElseModel();
        model.addSubModel(null); // expected NPE
    }

    /**
     * Ensure that {@code idString()} never returns {@code null} and contains the class name.
     * (Exact format is implementation‑specific, we only assert non‑null and presence of “ElseModel”.)
     */
    @Test
    public void testIdStringNonNullAndContainsClassName() {
        ElseModel model = new ElseModel();
        String id = model.idString();

        assertNotNull(id);
        assertThat(id, containsString("ElseModel"));
    }

    /**
     * Verify {@code toString()} produces a non‑empty representation that includes the tag if set.
     */
    @Test
    public void testToStringContainsTagWhenSet() {
        ElseModel model = new ElseModel();
        model.setTag("myTag");

        String str = model.toString();
        assertNotNull(str);
        assertThat(str, not(isEmptyOrNullString()));
        assertThat(str, containsString("myTag"));
    }
}
