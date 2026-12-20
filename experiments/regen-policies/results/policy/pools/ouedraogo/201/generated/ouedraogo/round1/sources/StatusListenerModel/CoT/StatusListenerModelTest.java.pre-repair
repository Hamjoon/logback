package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link StatusListenerModel}.
 *
 * The test class exercises:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}.</li>
 *   <li>Edge‑case handling such as null values, negative line numbers, empty collections, etc.</li>
 *   <li>Exception‑throwing scenarios (e.g. {@code Model.duplicate(null)}).</li>
 *   <li>Correct behaviour of the protected {@code makeNewInstance()} method via reflection.</li>
 * </ul>
 */
public class StatusListenerModelTest {

    /* -------------------------------------------------------------
     * Helper utilities
     * ------------------------------------------------------------- */

    /** Creates a fresh {@link StatusListenerModel} instance. */
    private StatusListenerModel newInstance() {
        return new StatusListenerModel();
    }

    /** Returns a simple {@link ComponentModel} that can be used as a sub‑model. */
    private ComponentModel newComponentModel() {
        return new ComponentModel();
    }

    /* -------------------------------------------------------------
     * 1.  Public method list (inherited) – basic sanity checks
     * ------------------------------------------------------------- */

    @Test
    public void testClassNameGetterSetter() {
        StatusListenerModel model = newInstance();

        // default value should be null
        assertNull(model.getClassName());

        // set a normal class name
        model.setClassName("ch.qos.logback.core.ConsoleAppender");
        assertEquals("ch.qos.logback.core.ConsoleAppender", model.getClassName());

        // set to null – should be allowed and return null afterwards
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        StatusListenerModel model = newInstance();

        assertNull(model.getTag());

        model.setTag("statusListener");
        assertEquals("statusListener", model.getTag());

        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        StatusListenerModel model = newInstance();

        // default line number is 0 (as per Model implementation)
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // negative line numbers are technically allowed (no validation in Model)
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        StatusListenerModel model = newInstance();

        assertEquals("", model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        StatusListenerModel model = newInstance();
        ComponentModel child1 = newComponentModel();
        ComponentModel child2 = newComponentModel();

        // initially empty
        List<Model> subs = model.getSubModels();
        assertNotNull(subs);
        assertTrue(subs.isEmpty());

        // add sub‑models
        model.addSubModel(child1);
        model.addSubModel(child2);

        subs = model.getSubModels();
        assertThat(subs, contains((Model) child1, (Model) child2));

        // Adding a null sub‑model should be tolerated (Model.addSubModel does not forbid null)
        model.addSubModel(null);
        subs = model.getSubModels();
        assertEquals(3, subs.size());
        assertNull(subs.get(2));
    }

    @Test
    public void testSkipAndHandledFlags() {
        StatusListenerModel model = newInstance();

        // default states
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set the flag (no sub‑models yet)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToChildren() {
        StatusListenerModel parent = newInstance();
        ComponentModel child = newComponentModel();
        parent.addSubModel(child);

        // Ensure child is not skipped initially
        assertFalse(child.isSkipped());

        // deepMarkAsSkipped on parent should affect child as well
        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        StatusListenerModel original = newInstance();
        original.setClassName("A");
        original.setTag("tag");
        original.setLineNumber(7);
        original.addText("body");
        Model duplicate = Model.duplicate(original);

        // Duplicate must be a different object
        assertNotSame(original, duplicate);
        // But it must be of the same runtime type
        assertTrue(duplicate instanceof StatusListenerModel);
        // And all public fields must be equal
        StatusListenerModel dupCast = (StatusListenerModel) duplicate;
        assertEquals(original.getClassName(), dupCast.getClassName());
        assertEquals(original.getTag(), dupCast.getTag());
        assertEquals(original.getLineNumber(), dupCast.getLineNumber());
        assertEquals(original.getBodyText(), dupCast.getBodyText());
        assertEquals(original.isSkipped(), dupCast.isSkipped());
        assertEquals(original.isHandled(), dupCast.isHandled());
        assertEquals(original.getSubModels().size(), dupCast.getSubModels().size());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsException() {
        // The Model.duplicate implementation throws NPE when argument is null
        Model.duplicate(null);
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        StatusListenerModel source = newInstance();
        source.setClassName("srcClass");
        source.setTag("srcTag");
        source.setLineNumber(123);
        source.addText("srcBody");
        source.markAsHandled();

        ComponentModel child = newComponentModel();
        child.setClassName("childClass");
        source.addSubModel(child);

        StatusListenerModel target = newInstance();
        // target is still empty / default
        target.mirror(source);

        // Verify that all fields are now equal
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(source.isHandled(), target.isHandled());
        assertEquals(source.getSubModels().size(), target.getSubModels().size());

        // The sub‑model list should contain a mirror of the original child
        Model mirroredChild = target.getSubModels().get(0);
        assertTrue(mirroredChild instanceof ComponentModel);
        assertEquals("childClass", ((ComponentModel) mirroredChild).getClassName());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        StatusListenerModel m1 = newInstance();
        StatusListenerModel m2 = newInstance();

        // Reflexive
        assertTrue(m1.equals(m1));

        // Symmetric and transitive with identical state
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));
        assertEquals(m1.hashCode(), m2.hashCode());

        // Change a field – equality should break
        m1.setClassName("different");
        assertFalse(m1.equals(m2));
        assertNotEquals(m1.hashCode(), m2.hashCode());

        // Null comparison
        assertFalse(m1.equals(null));

        // Different type comparison
        assertFalse(m1.equals("some string"));
    }

    /* -------------------------------------------------------------
     * 2.  Protected makeNewInstance() – accessed via reflection
     * ------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesFreshObject() throws Exception {
        StatusListenerModel prototype = newInstance();

        // Access the protected method
        Method makeNewInstance = StatusListenerModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);

        Object result = makeNewInstance.invoke(prototype);
        assertNotNull(result);
        assertTrue(result instanceof StatusListenerModel);
        // It must be a new instance, not the same reference
        assertNotSame(prototype, result);
    }
}
