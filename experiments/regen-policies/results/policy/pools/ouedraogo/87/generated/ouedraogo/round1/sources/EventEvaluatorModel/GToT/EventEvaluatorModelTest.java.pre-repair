package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorModel}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>All public methods inherited from {@link NamedComponentModel},
 *       {@link ComponentModel} and {@link Model}.</li>
 *   <li>Basic functional verification (set / get, toString, equals, hashCode).</li>
 *   <li>Edge‑case scenarios such as null/empty values, self‑equality,
 *       handling of sub‑models and the protected {@code makeNewInstance()}
 *       factory method.</li>
 *   <li>Exception‑related behaviour (e.g. {@code NullPointerException}
 *       when a {@code null} sub‑model is added).</li>
 * </ul>
 *
 * <p>The tests use only the public API (or protected API accessed via a
 * small test‑only subclass) and do not rely on any external mocking
 * frameworks.</p>
 */
public class EventEvaluatorModelTest {

    /**
     * Helper subclass that exposes the protected {@code makeNewInstance()}
     * method so that it can be exercised in tests.
     */
    private static class TestableEventEvaluatorModel extends EventEvaluatorModel {
        public EventEvaluatorModel publicMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /* --------------------------------------------------------------------- */
    /*                     1.  Factory / makeNewInstance                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesCorrectType() {
        TestableEventEvaluatorModel model = new TestableEventEvaluatorModel();
        EventEvaluatorModel newInstance = model.publicMakeNewInstance();
        assertNotNull(newInstance);
        assertTrue(newInstance instanceof EventEvaluatorModel);
        // The new instance should be a fresh object (different reference)
        assertNotSame(model, newInstance);
    }

    /* --------------------------------------------------------------------- */
    /*                     2.  Name handling (INamedModel)                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myEvaluator");
        assertEquals("myEvaluator", model.getName());
    }

    @Test
    public void testSetNameToNull() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName(null);
        assertNull(model.getName());
    }

    @Test
    public void testSetNameToEmptyString() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("");
        assertEquals("", model.getName());
    }

    /* --------------------------------------------------------------------- */
    /*                     3.  Class name handling (ComponentModel)         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetClassName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClassName("com.example.MyEvaluator");
        assertEquals("com.example.MyEvaluator", model.getClassName());
    }

    @Test
    public void testClassNameDefaultIsNull() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertNull(model.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /*                     4.  Tag handling (Model)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetTag() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("myTag");
        assertEquals("myTag", model.getTag());
    }

    @Test
    public void testTagCanBeNull() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag(null);
        assertNull(model.getTag());
    }

    /* --------------------------------------------------------------------- */
    /*                     5.  Line number handling (Model)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetLineNumber() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());
    }

    @Test
    public void testDefaultLineNumberIsZero() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertEquals(0, model.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /*                     6.  Body text handling (Model)                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddTextAndGetBodyText() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.addText("Hello");
        model.addText("World");
        assertEquals("HelloWorld", model.getBodyText());
    }

    @Test
    public void testGetBodyTextWhenNoTextAdded() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertEquals("", model.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /*                     7.  Sub‑model handling (Model)                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddSubModelAndRetrieve() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        Model child = new Model();   // Model is concrete
        parent.addSubModel(child);
        List<Model> subModels = parent.getSubModels();
        assertThat(subModels, hasSize(1));
        assertSame(child, subModels.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrowsException() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        parent.addSubModel(null); // contract of ComponentModel is to throw NPE
    }

    /* --------------------------------------------------------------------- */
    /*                     8.  Skipping / Handling flags (Model)            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertFalse(model.isSkipped());
        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToChildren() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        Model child = new Model();
        parent.addSubModel(child);
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());

        // Reset to unhandled (there is no explicit reset method; we rely on
        // default state of a fresh instance)
        EventEvaluatorModel fresh = new EventEvaluatorModel();
        assertFalse(fresh.isHandled());
        assertFalse(fresh.isUnhandled());
    }

    /* --------------------------------------------------------------------- */
    /*                     9.  toString, idString, equals, hashCode        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringContainsClassName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        String str = model.toString();
        assertNotNull(str);
        assertThat(str, containsString(EventEvaluatorModel.class.getSimpleName()));
    }

    @Test
    public void testIdStringIsConsistent() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        String id1 = model.idString();
        String id2 = model.idString();
        assertEquals(id1, id2);
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        EventEvaluatorModel a = new EventEvaluatorModel();
        EventEvaluatorModel b = new EventEvaluatorModel();

        // Both empty / default objects should be equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property – they should no longer be equal
        a.setName("foo");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // Make b equal to a
        b.setName("foo");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithDifferentClass() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        ComponentModel other = new ComponentModel();
        assertNotEquals(model, other);
    }

    @Test
    public void testEqualsWithNull() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertNotEquals(model, null);
    }

    /* --------------------------------------------------------------------- */
    /*                     10.  Model.duplicate (static)                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("dupTest");
        original.setClassName("class");
        original.setTag("tag");
        original.setLineNumber(7);
        original.addText("text");

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof EventEvaluatorModel);
        EventEvaluatorModel copyEval = (EventEvaluatorModel) copy;

        // All mutable state should be duplicated
        assertEquals(original.getName(), copyEval.getName());
        assertEquals(original.getClassName(), copyEval.getClassName());
        assertEquals(original.getTag(), copyEval.getTag());
        assertEquals(original.getLineNumber(), copyEval.getLineNumber());
        assertEquals(original.getBodyText(), copyEval.getBodyText());

        // The copy should be equal according to equals()
        assertEquals(original, copyEval);
    }
}
