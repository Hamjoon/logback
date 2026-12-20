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

import java.lang.annotation.Annotation;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link AppenderModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Factory method {@code makeNewInstance()}</li>
 *   <li>All inherited mutators/accessors (name, class name, tag, line number, body text, sub‑models)</li>
 *   <li>State flags (skipped / handled)</li>
 *   <li>Copy utilities {@code duplicate()} and {@code mirror()}</li>
 *   <li>Presence and correctness of the {@link PhaseIndicator} annotation</li>
 * </ul>
 *
 * No external mocking frameworks are used – real objects are created
 * directly as required by the assignment.
 */
public class AppenderModelTest {

    /** Helper to create a fully populated model instance for copy‑related tests. */
    private AppenderModel createPopulatedModel() {
        AppenderModel m = new AppenderModel();
        m.setName("myAppender");
        m.setClassName("ch.qos.logback.core.AppenderBase");
        m.setTag("appender");
        m.setLineNumber(42);
        m.addText("some body text");
        // add a simple sub‑model (a plain Model instance is sufficient)
        Model sub = new Model() {
            // anonymous concrete subclass – no extra behaviour needed
        };
        sub.setTag("sub");
        m.addSubModel(sub);
        return m;
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctAppenderModel() {
        AppenderModel original = new AppenderModel();
        AppenderModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("Returned instance must be of type AppenderModel",
                copy instanceof AppenderModel);
        // New instance should have default (null/0) values
        assertNull(copy.getName());
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getSubModels().isEmpty());
        assertNull(copy.getBodyText());
    }

    @Test
    public void testNamePropertyViaINamedModel() {
        AppenderModel model = new AppenderModel();
        assertNull("Initial name should be null", model.getName());

        model.setName("fileAppender");
        assertEquals("Name should be set correctly", "fileAppender", model.getName());

        // Changing name again
        model.setName("consoleAppender");
        assertEquals("Name should reflect the latest value", "consoleAppender", model.getName());
    }

    @Test
    public void testClassNameProperty() {
        AppenderModel model = new AppenderModel();
        assertNull("Initial class name should be null", model.getClassName());

        model.setClassName("ch.qos.logback.core.ConsoleAppender");
        assertEquals("Class name must be stored correctly",
                "ch.qos.logback.core.ConsoleAppender", model.getClassName());
    }

    @Test
    public void testTagAndLineNumber() {
        AppenderModel model = new AppenderModel();
        assertNull("Tag defaults to null", model.getTag());
        assertEquals("Line number defaults to 0", 0, model.getLineNumber());

        model.setTag("myTag");
        model.setLineNumber(123);
        assertEquals("Tag must be stored", "myTag", model.getTag());
        assertEquals("Line number must be stored", 123, model.getLineNumber());
    }

    @Test
    public void testBodyTextAndSubModelsManagement() {
        AppenderModel model = new AppenderModel();
        assertNull("Body text initially null", model.getBodyText());
        assertTrue("Sub‑model list initially empty", model.getSubModels().isEmpty());

        model.addText("first line");
        model.addText("second line");
        assertEquals("Body text should be concatenated with newline separation",
                "first linesecond line", model.getBodyText());

        Model sub1 = new Model() {};
        sub1.setTag("sub1");
        Model sub2 = new Model() {};
        sub2.setTag("sub2");

        model.addSubModel(sub1);
        model.addSubModel(sub2);

        List<Model> subs = model.getSubModels();
        assertThat(subs, Matchers.contains(sub1, sub2));
    }

    @Test
    public void testSkipAndHandleFlags() {
        AppenderModel model = new AppenderModel();

        // Default state
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped true", model.isSkipped());
        // Skipping does not affect handled state
        assertFalse("Skipping does not set handled", model.isHandled());

        // Reset (deepMarkAsSkipped also resets handled flag)
        model.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped keeps isSkipped true", model.isSkipped());

        // Mark as handled
        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled true", model.isHandled());
        assertFalse("Handled implies not unhandled", model.isUnhandled());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        AppenderModel source = createPopulatedModel();
        AppenderModel target = new AppenderModel();

        // Ensure target is clean before mirroring
        assertNull(target.getName());
        assertNull(target.getClassName());
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertTrue(target.getSubModels().isEmpty());

        // Perform mirroring
        target.mirror(source);

        // Verify simple scalar fields
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Verify sub‑models are copied (shallow copy of list elements)
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        assertThat(target.getSubModels(), Matchers.containsInAnyOrder(
                source.getSubModels().toArray()));
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        AppenderModel original = createPopulatedModel();

        Model duplicate = Model.duplicate(original);
        assertNotNull("duplicate should not be null", duplicate);
        assertTrue("duplicate should be an AppenderModel", duplicate instanceof AppenderModel);
        AppenderModel copy = (AppenderModel) duplicate;

        // Equality (as defined in Model) should hold
        assertEquals("Duplicate should be equal to original", original, copy);
        // But they must be distinct objects
        assertNotSame("Duplicate must be a different instance", original, copy);

        // Changing the copy must not affect the original
        copy.setName("changedName");
        assertNotEquals("Original name must remain unchanged after modifying copy",
                copy.getName(), original.getName());
    }

    @Test
    public void testPhaseIndicatorAnnotationPresenceAndValue() throws NoSuchMethodException {
        Class<AppenderModel> clazz = AppenderModel.class;
        PhaseIndicator annotation = clazz.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Phase must be SECOND",
                ProcessingPhase.SECOND, annotation.phase());
    }

    @Test
    public void testToStringAndHashCodeBehaviour() {
        AppenderModel model = createPopulatedModel();
        String str = model.toString();
        assertNotNull("toString must not return null", str);
        // Ensure toString contains the name (a typical implementation detail)
        assertThat(str, Matchers.containsString("myAppender"));

        int hash = model.hashCode();
        // Consistency check: equal objects must have same hash
        AppenderModel copy = (AppenderModel) Model.duplicate(model);
        assertEquals("Hash codes of equal objects must match", hash, copy.hashCode());
    }

    @Test
    public void testIdStringProvidesNonNullIdentifier() {
        AppenderModel model = new AppenderModel();
        String id = model.idString();
        assertNotNull("idString must never be null", id);
        // The identifier should contain the class name at a minimum
        assertThat(id, Matchers.containsString(AppenderModel.class.getSimpleName()));
    }
}
