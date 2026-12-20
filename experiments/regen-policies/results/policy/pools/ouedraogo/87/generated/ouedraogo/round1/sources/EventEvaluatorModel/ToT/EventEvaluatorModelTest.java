package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Object creation via {@code makeNewInstance()}</li>
 *   <li>Inherited name handling ({@code getName}/{@code setName})</li>
 *   <li>Property mirroring (protected {@code mirror(...)})</li>
 *   <li>Deep duplication via {@code Model.duplicate(...)} </li>
 *   <li>Skip/handle flag behaviour</li>
 *   <li>Equality, hash‑code and {@code toString()}</li>
 *   <li>Sub‑model handling and body‑text manipulation</li>
 * </ul>
 *
 * All tests use only the public/protected API that is declared in the supplied
 * source snippets – no additional library classes or mocking frameworks are
 * employed.
 */
public class EventEvaluatorModelTest {

    /** Helper creates a fully populated {@link EventEvaluatorModel} instance. */
    private EventEvaluatorModel createPopulatedModel() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // NamedComponentModel fields
        model.setName("evaluator");
        model.setClassName("com.example.Evaluator");

        // Model fields
        model.setTag("event");
        model.setLineNumber(42);
        model.addText("body text");

        // Sub‑model
        EventEvaluatorModel child = new EventEvaluatorModel();
        child.setName("child");
        model.addSubModel(child);

        return model;
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        EventEvaluatorModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertTrue("Returned instance must be of type EventEvaluatorModel",
                copy instanceof EventEvaluatorModel);
        assertNotSame("Returned instance must be a different object", original, copy);
    }

    @Test
    public void testNamePropertyInheritance() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myEvaluator");
        assertEquals("Getter should return the name set via setter", "myEvaluator", model.getName());

        // Duplicate should preserve the name
        EventEvaluatorModel dup = (EventEvaluatorModel) Model.duplicate(model);
        assertEquals("Duplicate must preserve name", "myEvaluator", dup.getName());
    }

    @Test
    public void testMirrorCopiesAllRelevantProperties() {
        EventEvaluatorModel source = createPopulatedModel();
        EventEvaluatorModel target = new EventEvaluatorModel();

        // Mirror is protected but accessible because the test resides in the same package
        target.mirror(source);

        // Verify simple properties
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Verify sub‑model list deep‑mirrored (same size, same content but distinct objects)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertEquals("Sub‑model count must be equal", sourceSubs.size(), targetSubs.size());
        assertNotSame("Sub‑model list objects must be distinct", sourceSubs, targetSubs);
        // Check the first sub‑model
        Model sourceChild = sourceSubs.get(0);
        Model targetChild = targetSubs.get(0);
        assertTrue("Mirrored child must be an EventEvaluatorModel", targetChild instanceof EventEvaluatorModel);
        assertEquals(((EventEvaluatorModel) sourceChild).getName(),
                     ((EventEvaluatorModel) targetChild).getName());
        assertNotSame("Child objects must be distinct", sourceChild, targetChild);
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        EventEvaluatorModel original = createPopulatedModel();

        // Duplicate via static method
        Model duplicate = Model.duplicate(original);
        assertTrue("Duplicate must be an EventEvaluatorModel", duplicate instanceof EventEvaluatorModel);
        EventEvaluatorModel copy = (EventEvaluatorModel) duplicate;

        // Objects must be different
        assertNotSame(original, copy);

        // Equality should hold because all fields are equal
        assertEquals("Duplicate should be equal to original", original, copy);
        assertEquals("Hash codes must match for equal objects", original.hashCode(), copy.hashCode());

        // Mutating the original must NOT affect the copy (deep copy verification)
        original.setName("modified");
        original.getSubModels().clear();
        assertNotEquals("After modification, names must differ", original.getName(), copy.getName());
        assertNotEquals("Sub‑model list size must differ after original is cleared",
                original.getSubModels().size(), copy.getSubModels().size());
    }

    @Test
    public void testSkipAndHandleFlagsBehaviour() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // Initial state
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped must be true", model.isSkipped());

        // Deep mark as skipped (no sub‑models yet, just ensure no exception)
        model.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped should keep isSkipped true", model.isSkipped());

        // Mark as handled
        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled must be true", model.isHandled());

        // Verify that isUnhandled reflects the inverse of handled when not skipped
        assertFalse("When handled, isUnhandled must be false", model.isUnhandled());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        EventEvaluatorModel a = createPopulatedModel();
        EventEvaluatorModel b = createPopulatedModel();

        // Both have identical state => equal
        assertEquals("Objects with same state must be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change a property => not equal
        a.setName("different");
        assertNotEquals("Objects with different state must not be equal", a, b);
    }

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("sample");
        String str = model.toString();

        assertNotNull("toString must not return null", str);
        assertThat("toString should contain class name", str, containsString(EventEvaluatorModel.class.getSimpleName()));
        assertThat("toString should contain the model's name", str, containsString("sample"));
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsNPE() {
        // According to the contract of Model.duplicate, passing null should result in NPE
        Model.duplicate(null);
    }
}
