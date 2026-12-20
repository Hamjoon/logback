package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>The protected {@code makeNewInstance()} overridden in {@code ImplicitModel}</li>
 *   <li>Typical use cases, edge cases and expected exception scenarios</li>
 * </ul>
 *
 * No mocking frameworks are used – real objects are instantiated as required.
 */
public class ImplicitModelTest {

    /**
     * Helper subclass that exposes the protected {@code makeNewInstance()}
     * method so it can be invoked from the test code.
     */
    private static class TestableImplicitModel extends ImplicitModel {
        @Override
        public ImplicitModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  makeNewInstance() – protected overridden method                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesDistinctImplicitModel() {
        TestableImplicitModel original = new TestableImplicitModel();
        ImplicitModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance() must not return null", copy);
        assertTrue("Returned instance must be of type ImplicitModel",
                copy instanceof ImplicitModel);
        assertNotSame("Returned instance must be a new object", original, copy);
    }

    /* --------------------------------------------------------------------- */
    /* 2.  getClassName() / setClassName(String) – inherited from ComponentModel */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetAndGetClassName() {
        ImplicitModel model = new ImplicitModel();

        // normal value
        String className = "ch.qos.logback.core.model.ImplicitModel";
        model.setClassName(className);
        assertEquals(className, model.getClassName());

        // null value – allowed by the API, should simply return null
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  toString() – inherited, should never be null and contain class name */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringContainsClassName() {
        ImplicitModel model = new ImplicitModel();
        model.setClassName("MyClass");
        String str = model.toString();

        assertNotNull("toString() must not return null", str);
        assertThat(str, containsString("ImplicitModel"));
        // The class name we set should appear if the implementation includes it
        assertThat(str, containsString("MyClass"));
    }

    /* --------------------------------------------------------------------- */
    /* 4.  equals(Object) / hashCode() – inherited from ComponentModel/Model   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        ImplicitModel m1 = new ImplicitModel();
        ImplicitModel m2 = new ImplicitModel();

        // initially both are equal (no state set)
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // change state on one instance
        m1.setClassName("A");
        assertNotEquals(m1, m2);
        // hashCodes may differ after state change
        assertNotEquals(m1.hashCode(), m2.hashCode());

        // make them equal again
        m2.setClassName("A");
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // equality with null and different type
        assertNotEquals(m1, null);
        assertNotEquals(m1, "some string");
    }

    /* --------------------------------------------------------------------- */
    /* 5.  Tag handling – getTag()/setTag(String) (Model)                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTagSetAndGet() {
        ImplicitModel model = new ImplicitModel();

        // default tag is null
        assertNull(model.getTag());

        String tag = "myTag";
        model.setTag(tag);
        assertEquals(tag, model.getTag());

        // setting null clears the tag
        model.setTag(null);
        assertNull(model.getTag());
    }

    /* --------------------------------------------------------------------- */
    /* 6.  Line number – getLineNumber()/setLineNumber(int) (Model)          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testLineNumberSetAndGet() {
        ImplicitModel model = new ImplicitModel();

        // default line number is 0 (as per typical implementation)
        assertEquals(0, model.getLineNumber());

        int line = 123;
        model.setLineNumber(line);
        assertEquals(line, model.getLineNumber());

        // negative numbers are technically allowed; test that they are stored unchanged
        int negative = -5;
        model.setLineNumber(negative);
        assertEquals(negative, model.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /* 7.  Sub‑model management – addSubModel(Model) / getSubModels()        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAddAndRetrieveSubModels() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child = new ImplicitModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertNotNull(subs);
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelRejectsNull() {
        ImplicitModel parent = new ImplicitModel();
        // According to the contract of many collection‑like APIs, adding null should throw NPE.
        parent.addSubModel(null);
    }

    /* --------------------------------------------------------------------- */
    /* 8.  Body text handling – addText(String) / getBodyText() (Model)      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAddTextAndGetBodyText() {
        ImplicitModel model = new ImplicitModel();

        // initially empty
        assertEquals("", model.getBodyText());

        model.addText("Hello");
        assertEquals("Hello", model.getBodyText());

        model.addText(", World!");
        assertEquals("Hello, World!", model.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testAddTextRejectsNull() {
        ImplicitModel model = new ImplicitModel();
        model.addText(null);
    }

    /* --------------------------------------------------------------------- */
    /* 9.  Skipping handling – markAsSkipped(), isSkipped(), deepMarkAsSkipped() */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMarkAsSkippedBehaviour() {
        ImplicitModel model = new ImplicitModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child = new ImplicitModel();
        parent.addSubModel(child);

        // only parent is marked initially
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse(child.isSkipped());

        // deepMarkAsSkipped should affect both
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /* 10.  Duplicate – static Model.duplicate(Model) (Model)                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ImplicitModel original = new ImplicitModel();
        original.setClassName("Original");
        original.setTag("tag");
        original.setLineNumber(42);
        original.addText("sample");

        Model copy = Model.duplicate(original);

        assertNotNull(copy);
        assertTrue(copy instanceof ImplicitModel);
        assertNotSame(original, copy);
        assertEquals(original, copy);
        // Ensure mutable state is independent
        ((ImplicitModel) copy).setClassName("Changed");
        assertNotEquals(original.getClassName(), ((ImplicitModel) copy).getClassName());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateRejectsNullArgument() {
        Model.duplicate(null);
    }

    /* --------------------------------------------------------------------- */
    /* 11.  Handled / Unhandled state – markAsHandled(), isHandled(), isUnhandled() */
    /* --------------------------------------------------------------------- */
    @Test
    public void testHandledStateTransitions() {
        ImplicitModel model = new ImplicitModel();

        // default state
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    /* --------------------------------------------------------------------- */
    /* 12.  idString() – should return a non‑null identifier                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIdStringIsNonNull() {
        ImplicitModel model = new ImplicitModel();
        assertNotNull("idString() must not return null", model.idString());
    }
}
