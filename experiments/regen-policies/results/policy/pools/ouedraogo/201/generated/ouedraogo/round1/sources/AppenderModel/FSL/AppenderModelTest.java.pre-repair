package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.INamedModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderModelTest {

    /**
     * Verify that the {@code @PhaseIndicator} annotation is present and its value is {@link ProcessingPhase#SECOND}.
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Phase must be SECOND", ProcessingPhase.SECOND, annotation.phase());
    }

    /**
     * The overridden {@code makeNewInstance()} must return a fresh {@link AppenderModel} instance.
     */
    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        AppenderModel original = new AppenderModel();
        AppenderModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("Returned instance must be of type AppenderModel", copy instanceof AppenderModel);
    }

    /**
     * Basic property handling inherited from {@link NamedComponentModel}/{@link ComponentModel}/{@link Model}.
     */
    @Test
    public void testInheritedProperties() {
        AppenderModel model = new AppenderModel();

        // Name (INamedModel)
        model.setName("myAppender");
        assertEquals("myAppender", model.getName());

        // Class name (ComponentModel)
        model.setClassName("ch.qos.logback.core.Appender");
        assertEquals("ch.qos.logback.core.Appender", model.getClassName());

        // Tag and line number (Model)
        model.setTag("appenderTag");
        model.setLineNumber(123);
        assertEquals("appenderTag", model.getTag());
        assertEquals(123, model.getLineNumber());

        // Body text handling
        model.addText("first part");
        model.addText("second part");
        assertEquals("first partsecond part", model.getBodyText());

        // Sub‑model handling
        Model sub = new Model() { }; // anonymous concrete Model
        model.addSubModel(sub);
        List<Model> subs = model.getSubModels();
        assertEquals(1, subs.size());
        assertSame(sub, subs.get(0));
    }

    /**
     * Verify the skip/handle state transitions.
     */
    @Test
    public void testSkipAndHandleFlags() {
        AppenderModel model = new AppenderModel();

        // Initially everything is untouched
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue("After markAsSkipped -> isSkipped", model.isSkipped());
        assertFalse("Skipping does not imply handled", model.isHandled());
        assertFalse("Skipping clears unhandled flag", model.isUnhandled());

        // Reset to default for next part
        model = new AppenderModel();

        // Mark as handled
        model.markAsHandled();
        assertTrue("After markAsHandled -> isHandled", model.isHandled());
        assertFalse("Handled model is not skipped", model.isSkipped());
        assertFalse("Handled model is not unhandled", model.isUnhandled());

        // deepMarkAsSkipped should also set the flag
        model.deepMarkAsSkipped();
        assertTrue("After deepMarkAsSkipped -> isSkipped", model.isSkipped());
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates an equal but distinct copy.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        AppenderModel original = new AppenderModel();
        original.setName("dupAppender");
        original.setClassName("org.example.DupAppender");
        original.setTag("dupTag");
        original.setLineNumber(77);
        original.addText("body");
        Model sub = new Model() { };
        original.addSubModel(sub);

        Model copy = Model.duplicate(original);

        assertNotSame("duplicate must return a new instance", original, copy);
        assertTrue("duplicate must be equal according to equals()", original.equals(copy));
        assertEquals("hashCode must be equal for equal objects", original.hashCode(), copy.hashCode());

        // Changing the original must not affect the copy (shallow copy of sub‑models is acceptable,
        // but name/tag/etc. must be independent)
        original.setName("changedName");
        assertNotEquals("After mutation, names differ", original.getName(), ((AppenderModel) copy).getName());
    }

    /**
     * Equality and hash‑code contract: two fresh instances with identical state are equal.
     */
    @Test
    public void testEqualsAndHashCode() {
        AppenderModel a = new AppenderModel();
        AppenderModel b = new AppenderModel();

        // Same default state
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Diverge by setting a property
        a.setName("A");
        assertNotEquals("Different names -> not equal", a, b);
        b.setName("A");
        assertEquals("Same name restores equality", a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    /**
     * Verify that {@code toString()} returns a non‑null, informative representation.
     */
    @Test
    public void testToStringNotNullAndContainsName() {
        AppenderModel model = new AppenderModel();
        model.setName("stringTest");
        String str = model.toString();
        assertNotNull("toString must not return null", str);
        assertTrue("toString should contain the name", str.contains("stringTest"));
    }

    /**
     * Ensure that the model reports a non‑empty identifier string.
     */
    @Test
    public void testIdStringIsPresent() {
        AppenderModel model = new AppenderModel();
        String id = model.idString();
        assertNotNull("idString must not be null", id);
        assertFalse("idString should not be empty", id.isEmpty());
    }
}
