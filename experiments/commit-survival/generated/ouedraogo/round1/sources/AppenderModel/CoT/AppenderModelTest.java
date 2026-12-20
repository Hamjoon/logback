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
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JUnit‑4 test suite for {@link AppenderModel}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>All public methods inherited by {@code AppenderModel}
 *       (the class itself does not declare any public API).</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()} method via reflection.</li>
 *   <li>Edge‑case handling such as {@code null} values, empty strings and duplicate models.</li>
 *   <li>Equality, hash‑code consistency and {@code toString()} contract.</li>
 *   <li>State‑changing methods like {@code markAsSkipped()}, {@code markAsHandled()} etc.</li>
 * </ul>
 */
public class AppenderModelTest {

    /** Helper to obtain a fresh AppenderModel instance. */
    private AppenderModel newModel() {
        return new AppenderModel();
    }

    // -----------------------------------------------------------------------
    // 1.  Basic construction & makeNewInstance()
    // -----------------------------------------------------------------------

    @Test
    public void testMakeNewInstanceCreatesAppenderModel() throws Exception {
        AppenderModel original = newModel();

        // The method is protected – use reflection to invoke it.
        java.lang.reflect.Method m = AppenderModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object result = m.invoke(original);

        assertTrue("makeNewInstance should return an AppenderModel",
                result instanceof AppenderModel);
        assertNotSame("Returned instance must be a new object", original, result);
    }

    // -----------------------------------------------------------------------
    // 2.  INamedModel contract (getName / setName)
    // -----------------------------------------------------------------------

    @Test
    public void testSetAndGetName() {
        AppenderModel model = newModel();
        assertNull("Initial name should be null", model.getName());

        model.setName("myAppender");
        assertEquals("Name should be stored", "myAppender", model.getName());

        // Edge case: setting null should clear the name
        model.setName(null);
        assertNull("Name should be null after setting null", model.getName());

        // Edge case: empty string
        model.setName("");
        assertEquals("Empty string should be accepted as name", "", model.getName());
    }

    // -----------------------------------------------------------------------
    // 3.  ComponentModel contract (className handling)
    // -----------------------------------------------------------------------

    @Test
    public void testClassNameHandling() {
        AppenderModel model = newModel();

        // Default value is null
        assertNull("Initial className should be null", model.getClassName());

        model.setClassName("ch.qos.logback.core.Appender");
        assertEquals("Class name should be stored", "ch.qos.logback.core.Appender", model.getClassName());

        // Edge case: null
        model.setClassName(null);
        assertNull("Class name should be null after setting null", model.getClassName());

        // Edge case: empty string
        model.setClassName("");
        assertEquals("Empty string should be accepted as class name", "", model.getClassName());
    }

    // -----------------------------------------------------------------------
    // 4.  Tag handling (getTag / setTag)
    // -----------------------------------------------------------------------

    @Test
    public void testTagHandling() {
        AppenderModel model = newModel();
        assertNull("Initial tag should be null", model.getTag());

        model.setTag("myTag");
        assertEquals("Tag should be stored", "myTag", model.getTag());

        model.setTag(null);
        assertNull("Tag should be null after setting null", model.getTag());

        model.setTag("");
        assertEquals("Empty tag should be stored", "", model.getTag());
    }

    // -----------------------------------------------------------------------
    // 5.  Line number handling
    // -----------------------------------------------------------------------

    @Test
    public void testLineNumberHandling() {
        AppenderModel model = newModel();

        // Default line number is 0 (as per Model default)
        assertEquals("Default line number should be 0", 0, model.getLineNumber());

        model.setLineNumber(42);
        assertEquals("Line number should be stored", 42, model.getLineNumber());

        // Edge case: negative line number – Model does not forbid it, just store it.
        model.setLineNumber(-5);
        assertEquals("Negative line number should be stored as‑is", -5, model.getLineNumber());
    }

    // -----------------------------------------------------------------------
    // 6.  Sub‑model collection handling
    // -----------------------------------------------------------------------

    @Test
    public void testAddAndRetrieveSubModels() {
        AppenderModel parent = newModel();
        Model child1 = new Model() {}; // anonymous concrete Model
        Model child2 = new Model() {};

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertEquals("Parent should contain exactly 2 sub‑models", 2, parent.getSubModels().size());
        assertTrue("First sub‑model should be child1", parent.getSubModels().contains(child1));
        assertTrue("Second sub‑model should be child2", parent.getSubModels().contains(child2));
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrowsException() {
        AppenderModel model = newModel();
        // According to the contract of ComponentModel.addSubModel, a null argument
        // results in a NullPointerException (standard List behavior).
        model.addSubModel(null);
    }

    // -----------------------------------------------------------------------
    // 7.  Body text handling
    // -----------------------------------------------------------------------

    @Test
    public void testBodyTextAddAndRetrieve() {
        AppenderModel model = newModel();
        assertNull("Initial body text should be null", model.getBodyText());

        model.addText("first");
        model.addText("second");

        // getBodyText concatenates the added strings (implementation detail of Model)
        String body = model.getBodyText();
        assertThat(body, Matchers.containsString("first"));
        assertThat(body, Matchers.containsString("second"));
    }

    // -----------------------------------------------------------------------
    // 8.  Duplicate utility
    // -----------------------------------------------------------------------

    @Test
    public void testDuplicateCreatesDeepCopy() {
        AppenderModel original = newModel();
        original.setName("orig");
        original.setClassName("origClass");
        original.setTag("origTag");
        original.setLineNumber(10);
        original.addText("text");

        Model copy = Model.duplicate(original);
        assertTrue("Duplicate should be instance of AppenderModel", copy instanceof AppenderModel);
        AppenderModel dup = (AppenderModel) copy;

        // Verify that all simple properties are equal but objects are distinct
        assertEquals(original.getName(), dup.getName());
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());

        // Changing the duplicate must not affect the original
        dup.setName("changed");
        assertEquals("orig", original.getName());
        assertEquals("changed", dup.getName());
    }

    // -----------------------------------------------------------------------
    // 9.  Skipping / handling flags
    // -----------------------------------------------------------------------

    @Test
    public void testSkippingAndHandlingFlags() {
        AppenderModel model = newModel();

        // Initial state
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue("After markAsSkipped should be skipped", model.isSkipped());

        // Mark as handled
        model.markAsHandled();
        assertTrue("After markAsHandled should be handled", model.isHandled());
        assertFalse("Handled implies not unhandled", model.isUnhandled());
    }

    // -----------------------------------------------------------------------
    // 10.  Equality, hashCode and toString
    // -----------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeConsistency() {
        AppenderModel a = newModel();
        AppenderModel b = newModel();

        // Both empty – should be equal
        assertEquals("Two empty models should be equal", a, b);
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());

        // Change a property in one instance
        a.setName("onlyA");
        assertNotEquals("Models with different names must not be equal", a, b);
        // hashCode may differ; not required to be different but we check inequality when possible
        assertNotEquals("Hash codes should differ after state change", a.hashCode(), b.hashCode());
    }

    @Test
    public void testToStringContainsClassNameAndName() {
        AppenderModel model = newModel();
        model.setName("myAppender");
        String s = model.toString();

        // The exact format is defined in ComponentModel / Model; we assert that
        // the class name and the name appear somewhere in the string.
        assertThat(s, Matchers.containsString(AppenderModel.class.getSimpleName()));
        assertThat(s, Matchers.containsString("myAppender"));
    }

    // -----------------------------------------------------------------------
    // 11.  PhaseIndicator annotation verification (metadata, not behaviour)
    // -----------------------------------------------------------------------

    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Phase must be SECOND", ProcessingPhase.SECOND, annotation.phase());
    }
}
