package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit4 test suite for {@link ThenModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>the overridden {@code makeNewInstance()} method</li>
 *   <li>all public behaviour inherited from {@link Model}</li>
 *   <li>interaction between a {@code ThenModel} and its sub‑models</li>
 *   <li>state‑changing methods such as {@code markAsSkipped()}, {@code markAsHandled()}, etc.</li>
 * </ul>
 *
 * No mocking frameworks are used – real objects are created through the
 * public constructors and factory methods supplied by the library.
 */
public class ThenModelTest {

    /**
     * Helper that creates a fully populated {@link ThenModel} instance.
     */
    private ThenModel createPopulatedModel() {
        ThenModel model = new ThenModel();
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");

        // add a sub‑model to test deep operations
        ThenModel sub = new ThenModel();
        sub.setTag("subTag");
        sub.setLineNumber(7);
        sub.addText("sub body");
        model.addSubModel(sub);

        return model;
    }

    @Test
    public void testMakeNewInstanceReturnsNewThenModel() {
        ThenModel original = new ThenModel();
        Model newInstance = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("makeNewInstance should return a ThenModel", newInstance instanceof ThenModel);
        assertNotSame("makeNewInstance should return a different instance", original, newInstance);
    }

    @Test
    public void testTagGetterSetter() {
        ThenModel model = new ThenModel();
        assertNull("Initial tag should be null", model.getTag());

        model.setTag("myTag");
        assertEquals("Tag getter should return the value set via setter", "myTag", model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ThenModel model = new ThenModel();
        assertEquals("Default line number should be 0", 0, model.getLineNumber());

        model.setLineNumber(123);
        assertEquals("Line number getter should return the value set via setter", 123, model.getLineNumber());
    }

    @Test
    public void testBodyTextOperations() {
        ThenModel model = new ThenModel();
        assertNull("Initial body text should be null", model.getBodyText());

        model.addText("first part ");
        model.addText("second part");
        assertEquals("Body text should concatenate added fragments", "first part second part", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        ThenModel parent = new ThenModel();
        ThenModel child1 = new ThenModel();
        ThenModel child2 = new ThenModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertThat("Parent should contain exactly 2 sub‑models", parent.getSubModels(),
                Matchers.hasSize(2));
        assertTrue("Sub‑model list should contain child1", parent.getSubModels().contains(child1));
        assertTrue("Sub‑model list should contain child2", parent.getSubModels().contains(child2));
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ThenModel model = new ThenModel();
        assertFalse("New model should not be marked as skipped", model.isSkipped());

        model.markAsSkipped();
        assertTrue("Model should be marked as skipped after markAsSkipped()", model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        ThenModel parent = createPopulatedModel();
        // Ensure none are skipped initially
        assertFalse(parent.isSkipped());
        for (Model sub : parent.getSubModels()) {
            assertFalse(sub.isSkipped());
        }

        parent.deepMarkAsSkipped();

        assertTrue("Parent should be skipped after deepMarkAsSkipped()", parent.isSkipped());
        for (Model sub : parent.getSubModels()) {
            assertTrue("Sub‑model should be skipped after deepMarkAsSkipped()", sub.isSkipped());
        }
    }

    @Test
    public void testHandledStateTransitions() {
        ThenModel model = new ThenModel();
        assertFalse("Initially model should not be handled", model.isHandled());
        assertTrue("Initially model should be unhandled", model.isUnhandled());

        model.markAsHandled();
        assertTrue("Model should be handled after markAsHandled()", model.isHandled());
        assertFalse("Model should not be unhandled after being handled", model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesEqualCopy() {
        ThenModel original = createPopulatedModel();

        Model copy = Model.duplicate(original);
        assertNotNull("duplicate should return a non‑null Model", copy);
        assertTrue("duplicate should be instance of ThenModel", copy instanceof ThenModel);

        ThenModel copyThen = (ThenModel) copy;

        // Verify that simple properties are duplicated
        assertEquals("Tag should be duplicated", original.getTag(), copyThen.getTag());
        assertEquals("Line number should be duplicated", original.getLineNumber(), copyThen.getLineNumber());
        assertEquals("Body text should be duplicated", original.getBodyText(), copyThen.getBodyText());

        // Verify sub‑model count and that sub‑models themselves are duplicated (shallow check)
        assertThat("Sub‑model count should be duplicated", copyThen.getSubModels(),
                Matchers.hasSize(original.getSubModels().size()));
    }

    @Test
    public void testMirrorCopiesStateFromAnotherModel() {
        ThenModel source = createPopulatedModel();
        ThenModel target = new ThenModel();

        // target initially has default state
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertNull(target.getBodyText());
        assertTrue(target.getSubModels().isEmpty());

        target.mirror(source);

        // After mirroring, target should reflect source's simple state (sub‑models are not deep‑mirrored)
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());

        // Sub‑models are not automatically added by mirror (as per Model contract), so list stays empty
        assertTrue("Sub‑models list should remain empty after mirror", target.getSubModels().isEmpty());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        ThenModel m1 = createPopulatedModel();
        ThenModel m2 = new ThenModel();

        // Duplicate m1 to obtain an equal object
        Model dup = Model.duplicate(m1);
        assertTrue("Duplicate should be equal to original", m1.equals(dup));
        assertEquals("Hash codes of equal objects should match", m1.hashCode(), dup.hashCode());

        // Different object should not be equal
        assertFalse("Different models should not be equal", m1.equals(m2));
    }

    @Test
    public void testIdStringIsNonNullAndStable() {
        ThenModel model = new ThenModel();
        String id1 = model.idString();
        assertNotNull("idString should never return null", id1);

        // Calling again should return the same value (stable identifier)
        String id2 = model.idString();
        assertEquals("idString should be stable across calls", id1, id2);
    }

    @Test
    public void testToStringDoesNotThrow() {
        ThenModel model = createPopulatedModel();
        // The exact format is not defined; we only assert that it returns a non‑null string.
        String str = model.toString();
        assertNotNull("toString should return a non‑null value", str);
        assertThat("toString should contain the tag", str, Matchers.containsString(model.getTag()));
    }
}
