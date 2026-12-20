package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;

/**
 * Unit tests for {@link SequenceNumberGeneratorModel}.
 * The tests cover all public methods inherited from {@link ComponentModel}
 * and {@link Model} as well as the protected {@code makeNewInstance} behaviour
 * via the public API.
 */
public class SequenceNumberGeneratorModelTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Creates a fresh instance of {@link SequenceNumberGeneratorModel}.
     */
    private SequenceNumberGeneratorModel createInstance() {
        return new SequenceNumberGeneratorModel();
    }

    /* --------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testClassNameGetterSetter() {
        SequenceNumberGeneratorModel model = createInstance();
        assertNull("Initial className should be null", model.getClassName());

        String className = "ch.qos.logback.core.model.SequenceNumberGeneratorModel";
        model.setClassName(className);
        assertEquals(className, model.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        SequenceNumberGeneratorModel model = createInstance();
        assertNull("Initial tag should be null", model.getTag());

        String tag = "myTag";
        model.setTag(tag);
        assertEquals(tag, model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        SequenceNumberGeneratorModel model = createInstance();
        assertEquals("Default line number should be 0", 0, model.getLineNumber());

        int line = 123;
        model.setLineNumber(line);
        assertEquals(line, model.getLineNumber());
    }

    @Test
    public void testAddAndGetSubModels() {
        SequenceNumberGeneratorModel parent = createInstance();
        SequenceNumberGeneratorModel child = createInstance();

        List<Model> subModels = parent.getSubModels();
        assertNotNull("Sub models list must never be null", subModels);
        assertTrue("Initially sub models list should be empty", subModels.isEmpty());

        parent.addSubModel(child);
        assertEquals("Sub models list size after add", 1, parent.getSubModels().size());
        assertSame("The stored sub model should be the one that was added", child, parent.getSubModels().get(0));
    }

    @Test
    public void testAddTextAndGetBodyText() {
        SequenceNumberGeneratorModel model = createInstance();
        assertEquals("Initial body text should be empty string", "", model.getBodyText());

        String part1 = "Hello ";
        String part2 = "World!";
        model.addText(part1);
        model.addText(part2);

        assertEquals("Body text should be concatenation of added parts", part1 + part2, model.getBodyText());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        SequenceNumberGeneratorModel model = createInstance();
        assertFalse("Model should not be skipped initially", model.isSkipped());

        model.markAsSkipped();
        assertTrue("Model should be marked as skipped", model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagates() {
        SequenceNumberGeneratorModel parent = createInstance();
        SequenceNumberGeneratorModel child = createInstance();
        parent.addSubModel(child);

        assertFalse("Parent should not be skipped initially", parent.isSkipped());
        assertFalse("Child should not be skipped initially", child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue("Parent should be skipped after deepMarkAsSkipped", parent.isSkipped());
        assertTrue("Child should be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        SequenceNumberGeneratorModel model = createInstance();

        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        model.markAsHandled();

        assertTrue("After markAsHandled, isHandled should be true", model.isHandled());
        assertFalse("After markAsHandled, isUnhandled should be false", model.isUnhandled());
    }

    @Test
    public void testIdStringIsNotNull() {
        SequenceNumberGeneratorModel model = createInstance();
        String id = model.idString();
        assertNotNull("idString should never be null", id);
    }

    @Test
    public void testDuplicateCreatesNewInstance() {
        SequenceNumberGeneratorModel original = createInstance();
        original.setClassName("original");
        original.setTag("tag");
        original.setLineNumber(42);
        original.addText("text");

        Model copy = Model.duplicate(original);
        assertNotNull("Duplicate should not be null", copy);
        assertNotSame("Duplicate should be a different instance", original, copy);
        assertTrue("Duplicate should be instance of SequenceNumberGeneratorModel",
                copy instanceof SequenceNumberGeneratorModel);

        SequenceNumberGeneratorModel copyCasted = (SequenceNumberGeneratorModel) copy;
        // The duplicated model should preserve the values that were set.
        assertEquals(original.getClassName(), copyCasted.getClassName());
        assertEquals(original.getTag(), copyCasted.getTag());
        assertEquals(original.getLineNumber(), copyCasted.getLineNumber());
        assertEquals(original.getBodyText(), copyCasted.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsException() {
        Model.duplicate(null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelNullThrowsException() {
        SequenceNumberGeneratorModel model = createInstance();
        model.addSubModel(null);
    }

    /* --------------------------------------------------------------------- */
    /* Equality & hashCode tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeConsistency() {
        SequenceNumberGeneratorModel a = createInstance();
        SequenceNumberGeneratorModel b = createInstance();

        // Both are newly created and have identical default state
        assertEquals("Objects with same state should be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change state of one object
        a.setClassName("different");
        assertNotEquals("Objects with different state must not be equal", a, b);
        // hashCodes may differ; we only assert they are not required to be equal.
    }

    @Test
    public void testEqualsWithDifferentTypesAndNull() {
        SequenceNumberGeneratorModel model = createInstance();
        assertFalse("Model should not be equal to null", model.equals(null));
        assertFalse("Model should not be equal to object of different class", model.equals("some string"));
    }

    @Test
    public void testToStringContainsClassName() {
        SequenceNumberGeneratorModel model = createInstance();
        String str = model.toString();
        assertNotNull("toString should never return null", str);
        assertThat(str, containsString(SequenceNumberGeneratorModel.class.getSimpleName()));
    }

    /* --------------------------------------------------------------------- */
    /* Protected makeNewInstance behaviour (indirectly via duplicate)       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesCorrectType() {
        // The protected makeNewInstance is exercised through Model.duplicate()
        SequenceNumberGeneratorModel original = createInstance();
        Model copy = Model.duplicate(original);
        assertTrue("makeNewInstance should create a SequenceNumberGeneratorModel",
                copy instanceof SequenceNumberGeneratorModel);
    }
}
