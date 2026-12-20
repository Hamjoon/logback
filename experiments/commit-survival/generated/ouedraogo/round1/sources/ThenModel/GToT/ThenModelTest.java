package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ThenModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link Model}</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()}</li>
 *   <li>Typical use cases, edge‑case inputs and expected exceptions</li>
 * </ul>
 */
public class ThenModelTest {

    /* --------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Creates a fresh {@link ThenModel} with a preset tag and line number.
     */
    private ThenModel createSampleModel() {
        ThenModel m = new ThenModel();
        m.setTag("sample-tag");
        m.setLineNumber(42);
        return m;
    }

    /* --------------------------------------------------------------------- */
    /*  1. Construction & makeNewInstance                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesInstance() {
        ThenModel model = new ThenModel();
        assertNotNull("Constructor should create a non‑null instance", model);
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctThenModel() throws Exception {
        ThenModel original = new ThenModel();
        // use reflection to invoke the protected method
        java.lang.reflect.Method method = Model.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        ThenModel copy = (ThenModel) method.invoke(original);
        assertNotSame("makeNewInstance must return a new object", original, copy);
        assertTrue("Returned object must be instance of ThenModel", copy instanceof ThenModel);
    }

    /* --------------------------------------------------------------------- */
    /*  2. Tag handling (setTag / getTag)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetTagNormalValue() {
        ThenModel model = new ThenModel();
        model.setTag("myTag");
        assertEquals("Tag should be stored and returned unchanged", "myTag", model.getTag());
    }

    @Test
    public void testSetTagNull() {
        ThenModel model = new ThenModel();
        model.setTag(null);
        assertNull("Getting a null tag should return null", model.getTag());
    }

    /* --------------------------------------------------------------------- */
    /*  3. Line number handling (setLineNumber / getLineNumber)              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetLineNumberPositive() {
        ThenModel model = new ThenModel();
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void testSetLineNumberNegative() {
        ThenModel model = new ThenModel();
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /*  4. Sub‑model management (addSubModel / getSubModels)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndRetrieveSubModel() {
        ThenModel parent = new ThenModel();
        ThenModel child = new ThenModel();
        parent.addSubModel(child);

        List<Model> subs = parent.getSubModels();
        assertEquals("Parent should contain exactly one sub‑model", 1, subs.size());
        assertSame("The stored sub‑model must be the same instance that was added",
                child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelNullThrowsException() {
        ThenModel parent = new ThenModel();
        // According to typical Model implementations, adding a null sub‑model is illegal.
        parent.addSubModel(null);
    }

    /* --------------------------------------------------------------------- */
    /*  5. Skipping semantics (markAsSkipped / isSkipped / deepMarkAsSkipped) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ThenModel model = new ThenModel();
        assertFalse("Initially not skipped", model.isSkipped());
        model.markAsSkipped();
        assertTrue("After markAsSkipped() should be skipped", model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToChildren() {
        ThenModel parent = new ThenModel();
        ThenModel child1 = new ThenModel();
        ThenModel child2 = new ThenModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        parent.deepMarkAsSkipped();

        assertTrue("Parent must be marked as skipped", parent.isSkipped());
        assertTrue("Child1 must be marked as skipped", child1.isSkipped());
        assertTrue("Child2 must be marked as skipped", child2.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /*  6. Handling state (markAsHandled / isHandled / isUnhandled)          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandledStateTransitions() {
        ThenModel model = new ThenModel();
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        model.markAsHandled();

        assertTrue("After markAsHandled() should be handled", model.isHandled());
        assertFalse("After handling it is no longer unhandled", model.isUnhandled());
    }

    /* --------------------------------------------------------------------- */
    /*  7. Body text handling (addText / getBodyText)                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndGetBodyText() {
        ThenModel model = new ThenModel();
        model.addText("first");
        model.addText(" second");
        assertEquals("Body text should be concatenated in order", "first second", model.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /*  8. Duplicate utility (Model.duplicate)                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ThenModel original = createSampleModel();
        original.addText("payload");
        ThenModel child = new ThenModel();
        original.addSubModel(child);

        Model copy = Model.duplicate(original);

        // The copy must be a different object
        assertNotSame("duplicate must return a new instance", original, copy);
        // Equality (as defined by Model.equals) should hold
        assertEquals("duplicate should be equal to the original", original, copy);
        // Changing the copy must not affect the original (deep copy)
        if (copy instanceof ThenModel) {
            ((ThenModel) copy).setTag("modified");
            assertNotEquals("Modifying copy's tag must not affect original", original.getTag(), ((ThenModel) copy).getTag());
        }
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsException() {
        Model.duplicate(null);
    }

    /* --------------------------------------------------------------------- */
    /*  9. Equality & hashCode contract                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeConsistency() {
        ThenModel a = createSampleModel();
        ThenModel b = createSampleModel();

        assertEquals("Two models with same state must be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        b.setTag("different");
        assertNotEquals("Changing a field must break equality", a, b);
    }

    /* --------------------------------------------------------------------- */
    /*  10. toString provides a non‑null representation                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringIsNonNullAndContainsTag() {
        ThenModel model = new ThenModel();
        model.setTag("myTag");
        String repr = model.toString();
        assertNotNull("toString must never return null", repr);
        assertTrue("toString should contain the tag value", repr.contains("myTag"));
    }
}
