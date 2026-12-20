package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit 4 test suite for {@link SequenceNumberGeneratorModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>Basic functional checks (getter / setter, collection handling, flag handling)</li>
 *   <li>Edge‑case and exception scenarios (null arguments, equality contracts, duplicate with null, etc.)</li>
 *   <li>The protected {@code makeNewInstance()} method via a test‑specific subclass.</li>
 * </ul>
 */
public class SequenceNumberGeneratorModelTest {

    /* --------------------------------------------------------------------- */
    /* Helper subclass to expose the protected makeNewInstance() method     */
    /* --------------------------------------------------------------------- */
    private static class TestableSequenceNumberGeneratorModel extends SequenceNumberGeneratorModel {
        @Override
        protected SequenceNumberGeneratorModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Basic tests for getters / setters inherited from ComponentModel    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testClassNameGetterSetter() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNull("Initial class name should be null", model.getClassName());

        String className = "ch.qos.logback.core.SequenceNumberGenerator";
        model.setClassName(className);
        assertEquals(className, model.getClassName());

        // Edge case: set to null again
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Basic tests for tag handling (Model)                             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTagGetterSetter() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNull(model.getTag());

        String tag = "seq-gen";
        model.setTag(tag);
        assertEquals(tag, model.getTag());

        // Edge case: null tag
        model.setTag(null);
        assertNull(model.getTag());
    }

    /* --------------------------------------------------------------------- */
    /* 3. Line number getter / setter                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testLineNumberGetterSetter() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // default is 0 (as defined in Model, but we just check that set/get works)
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // Edge case: negative line number (Model does not forbid it)
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /* 4. Body text handling (addText / getBodyText)                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testBodyTextAddAndRetrieve() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        assertNull(model.getBodyText());

        String part1 = "first part";
        String part2 = "second part";

        model.addText(part1);
        assertEquals(part1, model.getBodyText());

        model.addText(part2);
        // According to Model implementation, addText appends; we just verify concatenation
        assertEquals(part1 + part2, model.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testAddTextNullThrowsException() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.addText(null); // Expected NPE as Model.addText does not accept null
    }

    /* --------------------------------------------------------------------- */
    /* 5. Sub‑model collection handling (addSubModel / getSubModels)        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSubModelAddAndRetrieve() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();
        Model child = new Model() {}; // anonymous concrete Model

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelNullThrowsException() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.addSubModel(null); // Expected NPE
    }

    /* --------------------------------------------------------------------- */
    /* 6. Flag handling (skipped / handled)                                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSkippedAndHandledFlags() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        assertFalse(model.isSkipped());
        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set the flag (and any sub‑models if present)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // Handled flags
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());

        // After marking as handled, isUnhandled should stay false
        model.markAsSkipped(); // marking as skipped does not affect handled flag
        assertTrue(model.isSkipped());
        assertTrue(model.isHandled());
    }

    /* --------------------------------------------------------------------- */
    /* 7. Duplicate utility (static)                                          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("Original");
        original.setTag("tag");
        original.setLineNumber(10);
        original.addText("body");

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel copyCast = (SequenceNumberGeneratorModel) copy;

        // Verify that the visible state has been duplicated
        assertEquals(original.getClassName(), copyCast.getClassName());
        assertEquals(original.getTag(), copyCast.getTag());
        assertEquals(original.getLineNumber(), copyCast.getLineNumber());
        assertEquals(original.getBodyText(), copyCast.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsException() {
        Model.duplicate(null); // Expected NPE
    }

    /* --------------------------------------------------------------------- */
    /* 8. toString, hashCode and equals contract                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringNotNull() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNotNull("toString() must never return null", model.toString());
    }

    @Test
    public void testHashCodeConsistency() {
        SequenceNumberGeneratorModel model1 = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel model2 = new SequenceNumberGeneratorModel();

        // Default state: hashCodes may be equal or not, but after making them equal they must match
        model1.setClassName("A");
        model2.setClassName("A");

        assertEquals(model1.hashCode(), model2.hashCode());
    }

    @Test
    public void testEqualsContract() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertTrue("Object must be equal to itself", model.equals(model));
        assertFalse("Object must not be equal to null", model.equals(null));
        assertFalse("Object must not be equal to unrelated type", model.equals("some string"));

        SequenceNumberGeneratorModel same = new SequenceNumberGeneratorModel();
        assertTrue("Two default instances should be equal", model.equals(same));
        assertTrue("Equality must be symmetric", same.equals(model));

        // Change a property and verify inequality
        same.setClassName("different");
        assertFalse("Instances with different state must not be equal", model.equals(same));
    }

    /* --------------------------------------------------------------------- */
    /* 9. Protected makeNewInstance() – exercised via subclass                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableSequenceNumberGeneratorModel testable = new TestableSequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel newInstance = testable.makeNewInstance();

        assertNotNull(newInstance);
        assertNotSame(testable, newInstance);
        assertTrue(newInstance instanceof SequenceNumberGeneratorModel);
    }

    /* --------------------------------------------------------------------- */
    /* 10. idString() – basic sanity check (inherited from Model)           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIdStringIsNonNullAndContainsClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        String id = model.idString();
        assertNotNull(id);
        // The default implementation includes the simple class name; we verify that
        assertThat(id, containsString("SequenceNumberGeneratorModel"));
    }
}
