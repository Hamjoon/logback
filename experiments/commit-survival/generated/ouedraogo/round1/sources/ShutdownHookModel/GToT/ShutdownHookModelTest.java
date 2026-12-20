package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModel}.
 *
 * The tests cover:
 *   1. All public methods inherited from {@link ComponentModel} and {@link Model}.
 *   2. Edge‑case and exceptional scenarios (null values, negative numbers, type mismatches).
 *   3. Behaviour of the protected {@code makeNewInstance()} method via {@link Model#duplicate(Model)}.
 *
 * No external libraries (except JUnit, Hamcrest and the classes listed in the prompt) are used.
 */
public class ShutdownHookModelTest {

    /* ---------------------------------------------------------------------- */
    /* Helper methods                                                         */
    /* ---------------------------------------------------------------------- */

    /**
     * Creates a fresh {@link ShutdownHookModel} with a few
     * distinguishing properties so that equality / hash‑code tests can
     * differentiate between distinct instances.
     */
    private ShutdownHookModel createPopulatedModel() {
        ShutdownHookModel m = new ShutdownHookModel();
        m.setClassName("my.shutdown.Hook");
        m.setTag("shutdownTag");
        m.setLineNumber(42);
        m.addText("some body text");
        // add a simple sub‑model (plain Model instance)
        Model sub = new Model() {};   // anonymous concrete Model
        sub.setClassName("sub.Class");
        m.addSubModel(sub);
        return m;
    }

    /* ---------------------------------------------------------------------- */
    /* 1. Basic functionality tests                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceViaDuplicate() {
        // Model.duplicate internally calls the protected makeNewInstance()
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("original");
        Model copy = Model.duplicate(original);
        assertNotSame("duplicate should produce a new instance", original, copy);
        assertTrue("duplicate must be an instance of ShutdownHookModel",
                copy instanceof ShutdownHookModel);
        // className is not copied by duplicate (default behaviour), verify it is null
        assertNull(((ShutdownHookModel) copy).getClassName());
    }

    @Test
    public void testGetSetClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName("com.example.ShutdownHook");
        assertEquals("Getter should return the value set by setter",
                "com.example.ShutdownHook", model.getClassName());
    }

    @Test
    public void testSetClassNameNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName(null);
        assertNull("Class name may be set to null without throwing", model.getClassName());
    }

    @Test
    public void testGetSetTag() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setTag("myTag");
        assertEquals("Tag getter must return the previously set value",
                "myTag", model.getTag());
    }

    @Test
    public void testSetTagNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setTag(null);
        assertNull("Tag may be set to null", model.getTag());
    }

    @Test
    public void testGetSetLineNumber() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void testSetNegativeLineNumber() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setLineNumber(-5);
        assertEquals("Negative line numbers are allowed by the API",
                -5, model.getLineNumber());
    }

    @Test
    public void testAddSubModelAndRetrieve() {
        ShutdownHookModel model = new ShutdownHookModel();
        Model child = new Model() {};   // anonymous concrete Model
        model.addSubModel(child);
        List<Model> subs = model.getSubModels();
        assertThat(subs, hasSize(1));
        assertSame("The stored sub‑model must be the same instance that was added",
                child, subs.get(0));
    }

    @Test
    public void testAddNullSubModel() {
        ShutdownHookModel model = new ShutdownHookModel();
        try {
            model.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testAddTextAndGetBodyText() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.addText("first ");
        model.addText("second");
        assertEquals("Body text should be concatenated in order of addition",
                "first second", model.getBodyText());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse("Initially not skipped", model.isSkipped());
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped must be true", model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagates() {
        ShutdownHookModel parent = new ShutdownHookModel();
        Model child = new Model() {};
        parent.addSubModel(child);
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse("Initially not handled", model.isHandled());
        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled must be true", model.isHandled());
    }

    @Test
    public void testIsUnhandledWhenNeitherHandledNorSkipped() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertTrue("A fresh model is unhandled", model.isUnhandled());
    }

    @Test
    public void testToStringContainsClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName("my.ShutdownHook");
        String s = model.toString();
        assertThat(s, containsString("my.ShutdownHook"));
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Equality & hashCode edge cases                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertTrue("An object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEqualsNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse("Equals should return false for null", model.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        ShutdownHookModel model = new ShutdownHookModel();
        ComponentModel other = new ComponentModel();
        assertFalse("Objects of different runtime classes must not be equal", model.equals(other));
    }

    @Test
    public void testEqualsIdenticalContent() {
        ShutdownHookModel a = createPopulatedModel();
        ShutdownHookModel b = createPopulatedModel(); // same content, different instances
        assertTrue("Two models with identical state should be equal", a.equals(b));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDifferentContent() {
        ShutdownHookModel a = createPopulatedModel();
        ShutdownHookModel b = new ShutdownHookModel();
        b.setClassName("different");
        assertFalse("Models with different state must not be equal", a.equals(b));
    }

    @Test
    public void testHashCodeConsistency() {
        ShutdownHookModel model = createPopulatedModel();
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals("Repeated calls to hashCode must return same value", first, second);
    }

    /* ---------------------------------------------------------------------- */
    /* 3. idString behaviour (inherited from Model)                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIdStringIsNotNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        String id = model.idString();
        assertNotNull("idString should never be null", id);
        // The exact format is not specified; we only verify it's non‑empty
        assertFalse("idString should contain some characters", id.isEmpty());
    }
}
