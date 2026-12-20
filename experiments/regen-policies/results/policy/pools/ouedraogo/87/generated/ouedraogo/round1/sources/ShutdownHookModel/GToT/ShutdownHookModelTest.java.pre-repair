package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}.</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()} method via reflection.</li>
 *   <li>Typical use cases, edge‑case inputs and expected exception scenarios.</li>
 * </ul>
 */
public class ShutdownHookModelTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper methods                                                         */
    /* ---------------------------------------------------------------------- */

    /**
     * Invokes the protected {@code makeNewInstance()} method on a given
     * {@link ShutdownHookModel} instance using reflection.
     *
     * @param model the instance on which to invoke the method
     * @return the newly created {@link ShutdownHookModel}
     * @throws Exception if reflection fails
     */
    private ShutdownHookModel invokeMakeNewInstance(ShutdownHookModel model) throws Exception {
        java.lang.reflect.Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object result = m.invoke(model);
        assertTrue("Result of makeNewInstance should be a ShutdownHookModel",
                result instanceof ShutdownHookModel);
        return (ShutdownHookModel) result;
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for basic getters / setters (ComponentModel)                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        String className = "ch.qos.logback.core.model.ShutdownHookModel";
        model.setClassName(className);
        assertEquals("Class name should be stored and returned correctly",
                className, model.getClassName());
    }

    @Test
    public void testSetClassNameWithNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        // According to the contract of ComponentModel, null is allowed (it clears the value)
        model.setClassName(null);
        assertNull("Class name should be null after setting null", model.getClassName());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for equality and hashCode (Model)                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeReflexive() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertTrue("Object must be equal to itself", model.equals(model));
        assertEquals("hashCode must be consistent with equals", model.hashCode(), model.hashCode());
    }

    @Test
    public void testEqualsWithDifferentObject() {
        ShutdownHookModel model1 = new ShutdownHookModel();
        ShutdownHookModel model2 = new ShutdownHookModel();
        assertTrue("Two freshly created models should be equal (no state set)", model1.equals(model2));
        assertEquals("Equal objects must have same hashCode", model1.hashCode(), model2.hashCode());
    }

    @Test
    public void testEqualsWithNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse("Model must not be equal to null", model.equals(null));
    }

    @Test
    public void testEqualsWithDifferentClass() {
        ShutdownHookModel model = new ShutdownHookModel();
        Object other = new Object();
        assertFalse("Model must not be equal to an object of a different class", model.equals(other));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for toString (Model)                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringContainsClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        String str = model.toString();
        assertNotNull("toString should never return null", str);
        // The default implementation in Model typically includes the class name
        assertThat("toString should contain the simple class name",
                str, containsString("ShutdownHookModel"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for makeNewInstance (protected)                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() throws Exception {
        ShutdownHookModel original = new ShutdownHookModel();
        ShutdownHookModel copy = invokeMakeNewInstance(original);
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        // The new instance should be equal in terms of Model state (both are empty)
        assertTrue("New instance should be equal to original when no state is set", original.equals(copy));
    }

    @Test
    public void testMakeNewInstanceCopiesClassName() throws Exception {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("my.Class");
        ShutdownHookModel copy = invokeMakeNewInstance(original);
        // By default, makeNewInstance creates a fresh instance without copying mutable state.
        // The expected behaviour (as per ComponentModel) is that the new instance is empty.
        assertNull("New instance should not inherit className from original", copy.getClassName());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for Model duplication (static method)                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("orig.Class");
        original.setTag("origTag");
        original.setLineNumber(42);

        Model duplicate = Model.duplicate(original);
        assertNotSame("duplicate must return a different object", original, duplicate);
        assertTrue("duplicate should be instance of ShutdownHookModel", duplicate instanceof ShutdownHookModel);
        ShutdownHookModel dup = (ShutdownHookModel) duplicate;

        // Verify that the duplicated state matches the original
        assertEquals("ClassName should be copied", original.getClassName(), dup.getClassName());
        assertEquals("Tag should be copied", original.getTag(), dup.getTag());
        assertEquals("LineNumber should be copied", original.getLineNumber(), dup.getLineNumber());
        // The equals implementation (in Model) should consider them equal
        assertTrue("Original and duplicate should be equal", original.equals(dup));
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsException() {
        Model.duplicate(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for skip/handle flags (Model)                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse("Initially not skipped", model.isSkipped());
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped should be true", model.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse("Initially not handled", model.isHandled());
        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled should be true", model.isHandled());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        ShutdownHookModel parent = new ShutdownHookModel();
        ShutdownHookModel child = new ShutdownHookModel();
        parent.addSubModel(child);

        parent.deepMarkAsSkipped();

        assertTrue("Parent should be marked as skipped", parent.isSkipped());
        assertTrue("Child should also be marked as skipped by deepMarkAsSkipped", child.isSkipped());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for sub‑model handling (Model)                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAndRetrieveSubModels() {
        ShutdownHookModel parent = new ShutdownHookModel();
        ShutdownHookModel child1 = new ShutdownHookModel();
        ShutdownHookModel child2 = new ShutdownHookModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals("Parent should contain exactly two sub‑models", 2, subs.size());
        assertTrue("First sub‑model should be child1", subs.contains(child1));
        assertTrue("Second sub‑model should be child2", subs.contains(child2));
    }

    @Test
    public void testGetSubModelsReturnsModifiableList() {
        ShutdownHookModel parent = new ShutdownHookModel();
        List<Model> subs = parent.getSubModels();
        // The list returned by Model is expected to be mutable (as per API contract)
        ShutdownHookModel child = new ShutdownHookModel();
        subs.add(child);
        assertEquals("List should reflect added element", 1, parent.getSubModels().size());
        assertSame("Added child should be present in parent's sub‑models", child, parent.getSubModels().get(0));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for body text handling (Model)                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddTextAndGetBodyText() {
        ShutdownHookModel model = new ShutdownHookModel();
        String text1 = "Hello";
        String text2 = "World";
        model.addText(text1);
        model.addText(text2);
        assertEquals("Body text should be concatenation of added texts", text1 + text2, model.getBodyText());
    }

    @Test
    public void testAddTextWithNullIsIgnored() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.addText(null);
        assertEquals("Body text should be empty when adding null", "", model.getBodyText());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for tag and line number (Model)                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTagGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();
        String tag = "myTag";
        model.setTag(tag);
        assertEquals("Tag getter should return the value set via setter", tag, model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();
        int line = 123;
        model.setLineNumber(line);
        assertEquals("Line number getter should return the value set via setter", line, model.getLineNumber());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for idString (Model) – basic sanity check                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIdStringIsNotNullOrEmpty() {
        ShutdownHookModel model = new ShutdownHookModel();
        String id = model.idString();
        assertNotNull("idString should never be null", id);
        assertFalse("idString should not be empty", id.isEmpty());
    }
}
