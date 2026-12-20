package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderModelTest {

    /** 
     * Verify that the overridden {@code makeNewInstance} creates a fresh 
     * {@link AppenderModel} instance and that it is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesFreshAppenderModel() {
        AppenderModel original = new AppenderModel();
        AppenderModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertTrue("Returned instance must be of type AppenderModel", copy instanceof AppenderModel);
        assertNotSame("Returned instance must be a different object", original, copy);
    }

    /** 
     * Test the {@code getName}/{@code setName} contract inherited from {@link NamedComponentModel}.
     */
    @Test
    public void testNameProperty() {
        AppenderModel model = new AppenderModel();
        assertNull("Initial name should be null", model.getName());

        model.setName("myAppender");
        assertEquals("Name should be stored correctly", "myAppender", model.getName());
    }

    /** 
     * Test the {@code getClassName}/{@code setClassName} contract inherited from {@link ComponentModel}.
     */
    @Test
    public void testClassNameProperty() {
        AppenderModel model = new AppenderModel();
        assertNull("Initial className should be null", model.getClassName());

        model.setClassName("ch.qos.logback.core.Appender");
        assertEquals("Class name should be stored correctly", "ch.qos.logback.core.Appender", model.getClassName());
    }

    /** 
     * Verify tag and line number handling from {@link Model}.
     */
    @Test
    public void testTagAndLineNumber() {
        AppenderModel model = new AppenderModel();

        model.setTag("myTag");
        assertEquals("Tag should be stored correctly", "myTag", model.getTag());

        model.setLineNumber(123);
        assertEquals("Line number should be stored correctly", 123, model.getLineNumber());
    }

    /** 
     * Verify that sub‑models can be added and retrieved.
     */
    @Test
    public void testSubModelManagement() {
        AppenderModel parent = new AppenderModel();
        AppenderModel child = new AppenderModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertNotNull("Sub‑model list must not be null", subs);
        assertEquals("There should be exactly one sub‑model", 1, subs.size());
        assertSame("The stored sub‑model must be the one we added", child, subs.get(0));
    }

    /** 
     * Verify body text accumulation.
     */
    @Test
    public void testBodyText() {
        AppenderModel model = new AppenderModel();

        model.addText("first");
        model.addText("second");
        assertEquals("Body text should be concatenated in order", "firstsecond", model.getBodyText());
    }

    /** 
     * Test the skip/handled flags, including deep propagation.
     */
    @Test
    public void testSkipAndHandledFlags() {
        AppenderModel parent = new AppenderModel();
        AppenderModel child = new AppenderModel();

        parent.addSubModel(child);

        // Initially nothing is marked
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());
        assertFalse(parent.isHandled());
        assertFalse(child.isHandled());

        // Mark the parent as skipped only
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse(child.isSkipped()); // child not affected

        // Deep mark as skipped – both parent and child should be skipped
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());

        // Mark as handled and verify propagation does NOT happen automatically
        parent.markAsHandled();
        assertTrue(parent.isHandled());
        assertFalse(child.isHandled());
    }

    /** 
     * Verify that {@link Model#duplicate(Model)} creates a deep copy that
     * preserves the logical state but is a distinct object.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        AppenderModel original = new AppenderModel();
        original.setName("orig");
        original.setClassName("origClass");
        original.setTag("origTag");
        original.setLineNumber(77);
        original.addText("body");

        // add a child to ensure deep copy of the sub‑model list
        AppenderModel child = new AppenderModel();
        child.setName("child");
        original.addSubModel(child);

        Model duplicate = Model.duplicate(original);
        assertNotNull("duplicate must not be null", duplicate);
        assertNotSame("duplicate must be a different instance", original, duplicate);
        assertTrue("duplicate should be an AppenderModel", duplicate instanceof AppenderModel);

        AppenderModel dupAppender = (AppenderModel) duplicate;

        // Verify that primitive / simple properties are equal
        assertEquals(original.getName(), dupAppender.getName());
        assertEquals(original.getClassName(), dupAppender.getClassName());
        assertEquals(original.getTag(), dupAppender.getTag());
        assertEquals(original.getLineNumber(), dupAppender.getLineNumber());
        assertEquals(original.getBodyText(), dupAppender.getBodyText());

        // Verify sub‑model list is duplicated (different list, same content)
        assertNotSame(original.getSubModels(), dupAppender.getSubModels());
        assertEquals(original.getSubModels().size(), dupAppender.getSubModels().size());
        assertEquals(((AppenderModel) original.getSubModels().get(0)).getName(),
                     ((AppenderModel) dupAppender.getSubModels().get(0)).getName());
    }

    /** 
     * Equality and hash‑code contract: an object must be equal to itself,
     * and two distinct objects with identical state must be equal and have the same hash code.
     */
    @Test
    public void testEqualsAndHashCode() {
        AppenderModel a = new AppenderModel();
        a.setName("same");
        a.setClassName("sameClass");
        a.setTag("tag");
        a.setLineNumber(10);
        a.addText("text");

        AppenderModel b = new AppenderModel();
        b.setName("same");
        b.setClassName("sameClass");
        b.setTag("tag");
        b.setLineNumber(10);
        b.addText("text");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric & transitive via equals
        assertTrue("Objects with same state must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));

        // Consistent hashCode
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change a property and verify inequality
        b.setLineNumber(99);
        assertFalse("Objects with different state must not be equal", a.equals(b));
    }

    /** 
     * Ensure {@code toString()} never returns {@code null} and contains the class name.
     */
    @Test
    public void testToStringContainsClassName() {
        AppenderModel model = new AppenderModel();
        String s = model.toString();

        assertNotNull("toString must not return null", s);
        assertThat("toString should contain simple class name", s, containsString("AppenderModel"));
    }

    /** 
     * Verify that the {@link PhaseIndicator} annotation is present and its value is {@link ProcessingPhase#SECOND}.
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("PhaseIndicator must declare SECOND processing phase",
                     ProcessingPhase.SECOND, annotation.phase());
    }
}
