package ch.qos.logback.core.model;

import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderModel}.
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>Correctness of the {@code makeNewInstance()} factory method.</li>
 *   <li>Behaviour inherited from {@link NamedComponentModel} and its super‑classes
 *       (e.g. name handling, class name handling, tag, line number, sub‑model list).</li>
 *   <li>Equality, hash‑code and {@code toString()} contracts.</li>
 *   <li>Presence and value of the {@link PhaseIndicator} annotation.</li>
 *   <li>Duplicate handling via {@link Model#duplicate(Model)}.</li>
 * </ul>
 *
 * <p>No mocking or subclassing of library classes is performed – we construct real
 * objects only through the public constructors and factory methods that are part of
 * the supplied API.</p>
 */
public class AppenderModelTest {

    /**
     * Verify that the {@code makeNewInstance()} method creates a fresh {@link AppenderModel}
     * instance of the correct runtime type and that the returned object is not the same
     * as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctAppenderModel() {
        AppenderModel original = new AppenderModel();
        original.setName("original");
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some body");
        original.addSubModel(new Model() {}); // anonymous concrete Model

        AppenderModel copy = original.makeNewInstance();

        // The copy must be an AppenderModel and not the same reference.
        assertNotNull(copy);
        assertTrue(copy instanceof AppenderModel);
        assertNotSame(original, copy);

        // The newly created instance must have default (null/zero) values,
        // i.e. makeNewInstance does not copy state.
        assertNull(copy.getName());
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getBodyText() == null || copy.getBodyText().isEmpty());
        assertTrue(copy.getSubModels().isEmpty());
    }

    /**
     * Test the {@link PhaseIndicator} annotation on the class.
     * The annotation must be present and its {@code phase()} value must be {@link ProcessingPhase#SECOND}.
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Phase must be SECOND", ProcessingPhase.SECOND, annotation.phase());
    }

    /**
     * Verify the basic getter/setter contract for the {@code name} property
     * inherited from {@link NamedComponentModel}.
     */
    @Test
    public void testNameProperty() {
        AppenderModel model = new AppenderModel();

        // default is null
        assertNull(model.getName());

        // set a name and read it back
        model.setName("myAppender");
        assertEquals("myAppender", model.getName());

        // set to empty string
        model.setName("");
        assertEquals("", model.getName());

        // set to null again
        model.setName(null);
        assertNull(model.getName());
    }

    /**
     * Verify the {@code className}, {@code tag} and {@code lineNumber} properties
     * inherited from {@link ComponentModel} and {@link Model}.
     */
    @Test
    public void testComponentAndModelProperties() {
        AppenderModel model = new AppenderModel();

        // Class name
        assertNull(model.getClassName());
        model.setClassName("ch.qos.logback.core.Appender");
        assertEquals("ch.qos.logback.core.Appender", model.getClassName());

        // Tag
        assertNull(model.getTag());
        model.setTag("appenderTag");
        assertEquals("appenderTag", model.getTag());

        // Line number
        assertEquals(0, model.getLineNumber());
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        // Body text handling
        assertNull(model.getBodyText());
        model.addText("first line");
        model.addText("\nsecond line");
        assertEquals("first line\nsecond line", model.getBodyText());

        // Sub‑model handling
        List<Model> subModels = model.getSubModels();
        assertTrue(subModels.isEmpty());

        Model child = new Model() {}; // concrete anonymous subclass
        model.addSubModel(child);
        assertEquals(1, model.getSubModels().size());
        assertSame(child, model.getSubModels().get(0));
    }

    /**
     * Test the {@link Model#duplicate(Model)} static method with an {@link AppenderModel}
     * instance. The duplicate must be a distinct object of the same runtime type and
     * must copy all mutable state (name, className, tag, lineNumber, body text,
     * sub‑models) but not share mutable collections.
     */
    @Test
    public void testDuplicateCopiesAllState() {
        AppenderModel original = new AppenderModel();
        original.setName("dupAppender");
        original.setClassName("dupClass");
        original.setTag("dupTag");
        original.setLineNumber(99);
        original.addText("body");
        Model child = new Model() {};
        original.addSubModel(child);

        Model duplicate = Model.duplicate(original);

        // The duplicate must be an AppenderModel and a different instance.
        assertTrue(duplicate instanceof AppenderModel);
        assertNotSame(original, duplicate);
        AppenderModel copy = (AppenderModel) duplicate;

        // All simple properties must be equal.
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // Sub‑models list must have same size and same elements (shallow copy of elements).
        assertEquals(original.getSubModels().size(), copy.getSubModels().size());
        assertSame(child, copy.getSubModels().get(0));

        // Changing the original's list must not affect the copy.
        original.addSubModel(new Model() {});
        assertEquals(1, copy.getSubModels().size());
    }

    /**
     * Verify the {@code equals(Object)} and {@code hashCode()} contracts.
     * Two {@link AppenderModel} objects with identical state must be equal and
     * have the same hash code, while differing state must break equality.
     */
    @Test
    public void testEqualsAndHashCode() {
        AppenderModel a = new AppenderModel();
        a.setName("equalTest");
        a.setClassName("classA");
        a.setTag("tagA");
        a.setLineNumber(1);
        a.addText("text");

        AppenderModel b = new AppenderModel();
        b.setName("equalTest");
        b.setClassName("classA");
        b.setTag("tagA");
        b.setLineNumber(1);
        b.addText("text");

        // Reflexive
        assertEquals(a, a);
        // Symmetric
        assertEquals(a, b);
        assertEquals(b, a);
        // Consistent hashCode
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field – equality must break
        b.setLineNumber(2);
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // Comparison with null and unrelated type
        assertNotEquals(a, null);
        assertNotEquals(a, "some string");
    }

    /**
     * Ensure that {@code toString()} returns a non‑null, non‑empty string that
     * contains the simple class name. The exact format is not specified, but
     * it must be helpful for debugging.
     */
    @Test
    public void testToStringContainsClassName() {
        AppenderModel model = new AppenderModel();
        String str = model.toString();

        assertNotNull(str);
        assertFalse(str.isEmpty());
        assertThat(str, containsString(AppenderModel.class.getSimpleName()));
    }

    /**
     * Verify the handling flags defined in {@link Model}:
     * <ul>
     *   <li>{@code markAsSkipped()} and {@code isSkipped()}</li>
     *   <li>{@code markAsHandled()}, {@code isHandled()}, {@code isUnhandled()}</li>
     * </ul>
     */
    @Test
    public void testProcessingFlags() {
        AppenderModel model = new AppenderModel();

        // Initial state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // Mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());

        // Mark as skipped – should not affect handled flag
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertTrue(model.isHandled());

        // Deep skip should also set the flag (no sub‑models in this test)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
    }
}
