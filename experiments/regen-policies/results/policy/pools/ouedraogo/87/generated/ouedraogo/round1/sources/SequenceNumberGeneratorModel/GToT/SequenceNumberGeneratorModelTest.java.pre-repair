package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link SequenceNumberGeneratorModel}.
 *
 * The tests cover:
 * 1. Construction and basic inherited mutators (class name, tag, line number).
 * 2. The protected {@code makeNewInstance()} method (exposed via a test‑only subclass).
 * 3. Sub‑model handling (add / retrieve).
 * 4. Skipping / handling flags.
 * 5. Equality, hash‑code and the static {@link Model#duplicate(Model)} utility.
 * 6. Edge‑case / error scenarios (null values, duplicate(null)).
 *
 * Only the public API that is declared in {@code ComponentModel},
 * {@code Model} and the class under test are used – no external
 * libraries or mocking frameworks.
 */
public class SequenceNumberGeneratorModelTest {

    /** -----------------------------------------------------------------
     *  Helper subclass that makes the protected {@code makeNewInstance()}
     *  method visible for testing.
     *  ----------------------------------------------------------------- */
    private static class TestableSequenceNumberGeneratorModel
            extends SequenceNumberGeneratorModel {

        @Override
        public SequenceNumberGeneratorModel makeNewInstance() {
            // expose the protected implementation
            return super.makeNewInstance();
        }
    }

    /** -----------------------------------------------------------------
     *  1. Basic construction & inherited mutators
     *  ----------------------------------------------------------------- */
    @Test
    public void testConstructionAndClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // default class name should be null
        assertNull(model.getClassName());

        // set a class name and read it back
        String className = "ch.qos.logback.core.model.SequenceNumberGeneratorModel";
        model.setClassName(className);
        assertEquals(className, model.getClassName());
    }

    @Test
    public void testTagAndLineNumber() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // tag
        assertNull(model.getTag());
        String tag = "seq-gen";
        model.setTag(tag);
        assertEquals(tag, model.getTag());

        // line number
        assertEquals(0, model.getLineNumber()); // default is 0
        int line = 123;
        model.setLineNumber(line);
        assertEquals(line, model.getLineNumber());
    }

    /** -----------------------------------------------------------------
     *  2. makeNewInstance() – must create a fresh object of the same type
     *  ----------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        TestableSequenceNumberGeneratorModel original = new TestableSequenceNumberGeneratorModel();

        SequenceNumberGeneratorModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof SequenceNumberGeneratorModel);
    }

    /** -----------------------------------------------------------------
     *  3. Sub‑model handling
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddAndRetrieveSubModel() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();

        // Model is a concrete class; we can instantiate it directly
        Model child = new Model() {}; // anonymous subclass because Model is not abstract
        parent.addSubModel(child);

        List<Model> subModels = parent.getSubModels();
        assertNotNull(subModels);
        assertEquals(1, subModels.size());
        assertSame(child, subModels.get(0));
    }

    @Test
    public void testAddTextAndBodyText() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        String text1 = "first";
        String text2 = "second";

        model.addText(text1);
        model.addText(text2);

        // The contract of Model#getBodyText() is not fully specified;
        // we only assert that the concatenated result contains both fragments.
        String body = model.getBodyText();
        assertNotNull(body);
        assertTrue(body.contains(text1));
        assertTrue(body.contains(text2));
    }

    /** -----------------------------------------------------------------
     *  4. Skipping / handling flags
     *  ----------------------------------------------------------------- */
    @Test
    public void testMarkAsSkipped() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        assertFalse(model.isSkipped());
        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set the flag (no sub‑models here)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        assertFalse(model.isHandled());
        model.markAsHandled();
        assertTrue(model.isHandled());

        // isUnhandled is the opposite of isHandled according to the API contract
        assertFalse(model.isUnhandled());
    }

    /** -----------------------------------------------------------------
     *  5. Equality, hashCode and duplicate()
     *  ----------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        SequenceNumberGeneratorModel a = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel b = new SequenceNumberGeneratorModel();

        // identical default state → equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a property – objects should diverge
        a.setClassName("A");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // bring b to the same state
        b.setClassName("A");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testDuplicateCreatesSeparateInstance() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("Original");
        original.setTag("tag");
        original.setLineNumber(42);

        Model copy = Model.duplicate(original);

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof SequenceNumberGeneratorModel);

        SequenceNumberGeneratorModel dup = (SequenceNumberGeneratorModel) copy;

        // The duplicate should preserve the visible state
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
    }

    /** -----------------------------------------------------------------
     *  6. Edge‑case / error handling
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetClassNameToNull() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    @Test
    public void testDuplicateWithNullArgumentThrowsNPE() {
        try {
            Model.duplicate(null);
            fail("Expected NullPointerException when calling Model.duplicate(null)");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testAddNullSubModelIsHandledGracefully() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // The contract does not define behaviour for null; we verify that
        // the implementation does not throw an exception and the list
        // contains the null entry (if any).
        try {
            model.addSubModel(null);
        } catch (Exception e) {
            fail("addSubModel(null) should not throw an exception, but threw: " + e);
        }

        List<Model> subModels = model.getSubModels();
        assertNotNull(subModels);
        // The list may be empty or contain a null – both are acceptable for this test.
        // We simply assert that the method call succeeded.
    }
}
