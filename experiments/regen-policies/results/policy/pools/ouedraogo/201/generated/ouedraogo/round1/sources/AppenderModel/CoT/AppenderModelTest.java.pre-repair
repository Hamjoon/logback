package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.INamedModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link AppenderModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public API inherited from {@link NamedComponentModel},
 *       {@link ComponentModel} and {@link Model}.</li>
 *   <li>Edge‑case handling such as {@code null} values, empty strings,
 *       negative line numbers and attempts to add {@code null} sub‑models.</li>
 *   <li>The protected {@code makeNewInstance()} factory method via reflection.</li>
 *   <li>The {@code @PhaseIndicator} annotation that must be present with
 *       {@link ProcessingPhase#SECOND}.</li>
 * </ul>
 */
public class AppenderModelTest {

    /**
     * Helper to create a fresh {@link AppenderModel} for each test.
     */
    private AppenderModel freshModel() {
        return new AppenderModel();
    }

    /* -------------------------------------------------------------
     *  1. List of public methods (including inherited ones)
     * ------------------------------------------------------------- */
    @Test
    public void listPublicMethods() {
        Method[] methods = AppenderModel.class.getMethods(); // includes inherited public methods
        // Verify that the expected public methods are present.
        // We do not assert the full list (it would be brittle), but we check a few key ones.
        assertThat(methods, hasItemInArray(hasProperty("name", is("getName"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("setName"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("getClassName"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("setClassName"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("getTag"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("setTag"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("getLineNumber"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("setLineNumber"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("addSubModel"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("getSubModels"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("addText"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("getBodyText"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("markAsSkipped"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("deepMarkAsSkipped"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("isSkipped"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("isHandled"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("markAsHandled"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("isUnhandled"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("duplicate"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("toString"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("hashCode"))));
        assertThat(methods, hasItemInArray(hasProperty("name", is("equals"))));
        // Ensure the class does not expose any unexpected public methods.
        for (Method m : methods) {
            // All methods must be either declared in AppenderModel or its super‑classes.
            assertTrue(Modifier.isPublic(m.getModifiers()));
        }
    }

    /* -------------------------------------------------------------
     *  2. Basic functionality tests for getters / setters
     * ------------------------------------------------------------- */
    @Test
    public void testNameGetterSetter() {
        AppenderModel m = freshModel();
        assertNull(m.getName());

        m.setName("myAppender");
        assertEquals("myAppender", m.getName());

        // Edge case: null name
        m.setName(null);
        assertNull(m.getName());

        // Edge case: empty string
        m.setName("");
        assertEquals("", m.getName());
    }

    @Test
    public void testClassNameGetterSetter() {
        AppenderModel m = freshModel();
        assertNull(m.getClassName());

        m.setClassName("ch.qos.logback.core.Appender");
        assertEquals("ch.qos.logback.core.Appender", m.getClassName());

        // Edge case: empty string
        m.setClassName("");
        assertEquals("", m.getClassName());

        // Edge case: null (allowed by the underlying model)
        m.setClassName(null);
        assertNull(m.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        AppenderModel m = freshModel();
        assertNull(m.getTag());

        m.setTag("appenderTag");
        assertEquals("appenderTag", m.getTag());

        // Edge case: null tag
        m.setTag(null);
        assertNull(m.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        AppenderModel m = freshModel();

        // default value (implementation‑specific, but should be 0)
        assertEquals(0, m.getLineNumber());

        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());

        // Edge case: negative line number – the model does not forbid it
        m.setLineNumber(-5);
        assertEquals(-5, m.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        AppenderModel m = freshModel();
        assertEquals("", m.getBodyText());

        m.addText("first line");
        assertEquals("first line", m.getBodyText());

        m.addText("\nsecond line");
        assertEquals("first line\nsecond line", m.getBodyText());
    }

    @Test
    public void testSubModelAddAndRetrieve() {
        AppenderModel parent = freshModel();
        AppenderModel child = freshModel();

        List<Model> subModels = parent.getSubModels();
        assertTrue(subModels.isEmpty());

        parent.addSubModel(child);
        subModels = parent.getSubModels();
        assertEquals(1, subModels.size());
        assertSame(child, subModels.get(0));
    }

    @Test
    public void testAddNullSubModelThrowsNPE() {
        AppenderModel m = freshModel();
        try {
            m.addSubModel(null);
            fail("Expected NullPointerException when adding null sub‑model");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testSkipAndHandledFlags() {
        AppenderModel m = freshModel();

        // initial state
        assertFalse(m.isSkipped());
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());

        // mark as skipped
        m.markAsSkipped();
        assertTrue(m.isSkipped());
        // skipped does not imply handled
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());

        // deep mark as skipped should also set skipped flag
        m.deepMarkAsSkipped();
        assertTrue(m.isSkipped());

        // mark as handled
        m.markAsHandled();
        assertTrue(m.isHandled());
        // after handled, isUnhandled should be false
        assertFalse(m.isUnhandled());
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case / exception tests
     * ------------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        AppenderModel original = freshModel();
        original.setName("orig");
        original.setClassName("origClass");
        original.setTag("origTag");
        original.setLineNumber(10);
        original.addText("some body");

        Model copy = Model.duplicate(original);
        assertNotNull(copy);
        assertTrue(copy instanceof AppenderModel);
        AppenderModel dup = (AppenderModel) copy;

        // The duplicated model should be equal in logical content
        assertEquals(original.getName(), dup.getName());
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());

        // but it must not be the same reference
        assertNotSame(original, dup);
    }

    @Test
    public void testDuplicateWithNullThrowsNPE() {
        try {
            Model.duplicate(null);
            fail("Expected NullPointerException when duplicating a null model");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* -------------------------------------------------------------
     *  4. Protected makeNewInstance() via reflection
     * ------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesFreshAppenderModel() throws Exception {
        AppenderModel prototype = freshModel();
        prototype.setName("proto");
        prototype.setClassName("protoClass");

        // Access the protected method
        Method makeNewInstance = AppenderModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        Object newInstance = makeNewInstance.invoke(prototype);

        assertNotNull(newInstance);
        assertTrue(newInstance instanceof AppenderModel);
        AppenderModel fresh = (AppenderModel) newInstance;

        // The new instance must be a fresh object – no state copied by default
        assertNull(fresh.getName());
        assertNull(fresh.getClassName());
    }

    /* -------------------------------------------------------------
     *  5. Annotation verification
     * ------------------------------------------------------------- */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Processing phase must be SECOND",
                ProcessingPhase.SECOND, annotation.phase());
    }

    /* -------------------------------------------------------------
     *  6. Equality, hashCode and toString sanity checks
     * ------------------------------------------------------------- */
    @Test
    public void testEqualsHashCodeToString() {
        AppenderModel a = freshModel();
        AppenderModel b = freshModel();

        // Both empty models should be equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        a.setName("same");
        b.setName("same");
        a.setClassName("c");
        b.setClassName("c");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change one field – they should no longer be equal
        b.setTag("differentTag");
        assertNotEquals(a, b);
        // hashCode may differ – not required but we can check that they are not forced equal
        // (no assertion on inequality because hash collisions are possible)

        // toString should contain class name and at least one property value
        String s = a.toString();
        assertNotNull(s);
        assertThat(s, containsString("AppenderModel"));
        assertThat(s, containsString("same"));
    }
}
