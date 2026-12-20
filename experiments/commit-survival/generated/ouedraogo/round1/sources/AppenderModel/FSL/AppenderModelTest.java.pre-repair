package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderModelTest {

    /**
     * Verify that the {@code makeNewInstance} protected method creates a fresh
     * {@link AppenderModel} instance that is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesNewAppenderModel() throws Exception {
        AppenderModel original = new AppenderModel();

        // Access the protected method via reflection
        Method makeNewInstance = AppenderModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        Object result = makeNewInstance.invoke(original);

        assertNotNull("makeNewInstance should not return null", result);
        assertTrue("Result must be an AppenderModel", result instanceof AppenderModel);
        assertNotSame("Result must be a different instance", original, result);
    }

    /**
     * The class is annotated with {@link PhaseIndicator}. Verify that the
     * annotation is present and that its value is {@link ProcessingPhase#SECOND}.
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Phase must be SECOND", ProcessingPhase.SECOND, annotation.phase());
    }

    /**
     * Verify that the inheritance hierarchy works: an {@link AppenderModel}
     * is also a {@link NamedComponentModel}, {@link ComponentModel} and {@link Model}.
     */
    @Test
    public void testInheritance() {
        AppenderModel am = new AppenderModel();
        assertTrue(am instanceof NamedComponentModel);
        assertTrue(am instanceof ComponentModel);
        assertTrue(am instanceof Model);
    }

    /**
     * Test the {@code setName}/{@code getName} contract inherited from {@link NamedComponentModel}.
     */
    @Test
    public void testNameProperty() {
        AppenderModel am = new AppenderModel();
        assertNull("Initial name should be null", am.getName());

        String testName = "myAppender";
        am.setName(testName);
        assertEquals("Name should be stored and returned", testName, am.getName());

        // Changing the name should affect the same instance only
        am.setName("otherName");
        assertEquals("Name should be updated", "otherName", am.getName());
    }

    /**
     * Test the {@code setClassName}/{@code getClassName} contract inherited from {@link ComponentModel}.
     */
    @Test
    public void testClassNameProperty() {
        AppenderModel am = new AppenderModel();
        assertNull("Initial className should be null", am.getClassName());

        String clazz = "ch.qos.logback.core.ConsoleAppender";
        am.setClassName(clazz);
        assertEquals("Class name should be stored and returned", clazz, am.getClassName());
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a shallow copy that is
     * equal in content but not the same reference.
     */
    @Test
    public void testDuplicateCreatesCopy() {
        AppenderModel original = new AppenderModel();
        original.setName("dupTest");
        original.setClassName("some.Class");
        original.setTag("myTag");
        original.setLineNumber(42);
        original.addText("body text");

        Model copy = Model.duplicate(original);
        assertNotNull("Duplicate must not be null", copy);
        assertTrue("Copy must be an instance of AppenderModel", copy instanceof AppenderModel);
        assertNotSame("Copy must be a distinct object", original, copy);

        AppenderModel copyAppender = (AppenderModel) copy;
        assertEquals("Name should be copied", original.getName(), copyAppender.getName());
        assertEquals("Class name should be copied", original.getClassName(), copyAppender.getClassName());
        assertEquals("Tag should be copied", original.getTag(), copyAppender.getTag());
        assertEquals("Line number should be copied", original.getLineNumber(), copyAppender.getLineNumber());
        assertEquals("Body text should be copied", original.getBodyText(), copyAppender.getBodyText());
    }

    /**
     * Test the skip/handle state transition methods defined in {@link Model}.
     */
    @Test
    public void testSkipAndHandleFlags() {
        AppenderModel am = new AppenderModel();

        // Initial state
        assertFalse("Initially not skipped", am.isSkipped());
        assertFalse("Initially not handled", am.isHandled());
        assertTrue("Initially unhandled", am.isUnhandled());

        // Mark as skipped
        am.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped should be true", am.isSkipped());
        assertFalse("After markAsSkipped, isHandled should still be false", am.isHandled());
        assertFalse("After markAsSkipped, isUnhandled should be false", am.isUnhandled());

        // Reset and test deep skip (same behavior for leaf node)
        am = new AppenderModel();
        am.deepMarkAsSkipped();
        assertTrue("After deepMarkAsSkipped, isSkipped should be true", am.isSkipped());

        // Test handling
        am = new AppenderModel();
        am.markAsHandled();
        assertTrue("After markAsHandled, isHandled should be true", am.isHandled());
        assertFalse("After markAsHandled, isSkipped should be false", am.isSkipped());
        assertFalse("After markAsHandled, isUnhandled should be false", am.isUnhandled());
    }

    /**
     * Verify that sub‑model handling works: we can add a sub‑model and retrieve it.
     */
    @Test
    public void testSubModelManagement() {
        AppenderModel parent = new AppenderModel();
        Model child = new Model(); // Model is concrete and can be instantiated

        assertTrue("Initially sub‑model list should be empty", parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertEquals("There should be exactly one sub‑model", 1, subs.size());
        assertSame("The stored sub‑model must be the same instance that was added", child, subs.get(0));
    }

    /**
     * Test {@code addText} and {@code getBodyText} round‑trip.
     */
    @Test
    public void testBodyText() {
        AppenderModel am = new AppenderModel();
        assertNull("Initially body text should be null", am.getBodyText());

        String text = "some configuration text";
        am.addText(text);
        assertEquals("Body text should be stored and returned", text, am.getBodyText());

        // Adding more text should concatenate
        String more = " - additional";
        am.addText(more);
        assertEquals("Body text should be concatenated", text + more, am.getBodyText());
    }

    /**
     * Verify that {@code toString}, {@code hashCode} and {@code equals}
     * behave consistently for two distinct but equal models.
     */
    @Test
    public void testObjectMethodsConsistency() {
        AppenderModel a1 = new AppenderModel();
        a1.setName("same");
        a1.setClassName("c.Class");
        a1.setTag("tag");
        a1.setLineNumber(1);
        a1.addText("txt");

        AppenderModel a2 = new AppenderModel();
        a2.setName("same");
        a2.setClassName("c.Class");
        a2.setTag("tag");
        a2.setLineNumber(1);
        a2.addText("txt");

        // Equality
        assertEquals("Two models with identical state should be equal", a1, a2);
        assertEquals("Equal objects must have same hashCode", a1.hashCode(), a2.hashCode());

        // toString should contain class name and at least the name property
        String s = a1.toString();
        assertNotNull("toString must not return null", s);
        assertTrue("toString should contain class name", s.contains(AppenderModel.class.getSimpleName()));
        assertTrue("toString should contain the model name", s.contains("same"));
    }
}
