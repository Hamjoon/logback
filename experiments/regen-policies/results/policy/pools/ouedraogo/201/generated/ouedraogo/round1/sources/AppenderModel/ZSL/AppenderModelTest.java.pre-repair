package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderModelTest {

    /**
     * Verify that the {@code PhaseIndicator} annotation on {@link AppenderModel}
     * reports the expected processing phase (SECOND).
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Processing phase should be SECOND", ProcessingPhase.SECOND, annotation.phase());
    }

    /**
     * The protected {@code makeNewInstance()} method should create a fresh
     * {@link AppenderModel} that is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesNewAppenderModel() {
        AppenderModel original = new AppenderModel();
        AppenderModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("Returned instance must be of type AppenderModel", copy instanceof AppenderModel);
    }

    /**
     * Verify name getter/setter inherited from {@link NamedComponentModel}
     * and that {@code equals}/{@code hashCode} consider the name.
     */
    @Test
    public void testNamePropertyAndEquality() {
        AppenderModel a1 = new AppenderModel();
        AppenderModel a2 = new AppenderModel();

        a1.setName("myAppender");
        a2.setName("myAppender");

        assertEquals("Getter should return the name that was set", "myAppender", a1.getName());
        assertEquals("Two models with same name should be equal", a1, a2);
        assertEquals("Equal objects must have same hashCode", a1.hashCode(), a2.hashCode());

        a2.setName("different");
        assertNotEquals("Changing name must break equality", a1, a2);
    }

    /**
     * Verify class name getter/setter inherited from {@link ComponentModel}.
     */
    @Test
    public void testClassNameProperty() {
        AppenderModel model = new AppenderModel();
        model.setClassName("ch.qos.logback.core.Appender");
        assertEquals("Class name must be stored correctly", "ch.qos.logback.core.Appender", model.getClassName());
    }

    /**
     * Verify tag and line number handling from {@link Model}.
     */
    @Test
    public void testTagAndLineNumber() {
        AppenderModel model = new AppenderModel();

        model.setTag("appenderTag");
        model.setLineNumber(42);

        assertEquals("Tag should be stored correctly", "appenderTag", model.getTag());
        assertEquals("Line number should be stored correctly", 42, model.getLineNumber());
    }

    /**
     * Test sub‑model handling: adding a sub‑model and retrieving the list.
     */
    @Test
    public void testSubModelManagement() {
        AppenderModel parent = new AppenderModel();
        ComponentModel child = new ComponentModel();

        parent.addSubModel(child);
        List<Model> subModels = parent.getSubModels();

        assertThat("Sub‑model list must contain exactly one element", subModels, hasSize(1));
        assertSame("The stored sub‑model must be the one that was added", child, subModels.get(0));
    }

    /**
     * Verify the skip/handle flags and the deep version.
     */
    @Test
    public void testSkipAndHandleFlags() {
        AppenderModel parent = new AppenderModel();
        ComponentModel child = new ComponentModel();
        parent.addSubModel(child);

        // initially both are not skipped/handled
        assertFalse(parent.isSkipped());
        assertFalse(parent.isHandled());
        assertFalse(child.isSkipped());

        // mark parent as skipped
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse(child.isSkipped()); // child unchanged

        // deep mark as skipped should affect child as well
        parent.deepMarkAsSkipped();
        assertTrue(child.isSkipped());

        // mark as handled
        parent.markAsHandled();
        assertTrue(parent.isHandled());
    }

    /**
     * The static {@code duplicate} method should return a deep copy that is
     * equal but not the same reference.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        AppenderModel original = new AppenderModel();
        original.setName("dupAppender");
        original.setClassName("ch.example.DupAppender");
        original.setTag("dupTag");
        original.setLineNumber(7);

        Model copy = Model.duplicate(original);
        assertNotSame("Duplicate must be a different instance", original, copy);
        assertTrue("Duplicate must be equal to original", original.equals(copy));
        assertEquals("Hash codes must match", original.hashCode(), copy.hashCode());

        // Mutate copy and verify original is unaffected
        if (copy instanceof AppenderModel) {
            AppenderModel copyAppender = (AppenderModel) copy;
            copyAppender.setName("changed");
            assertNotEquals("After change, copy should not be equal to original", original, copyAppender);
            assertEquals("Original name must stay unchanged", "dupAppender", original.getName());
        }
    }

    /**
     * Verify that {@code mirror} copies all relevant fields from another model.
     */
    @Test
    public void testMirrorCopiesState() {
        AppenderModel source = new AppenderModel();
        source.setName("sourceName");
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(123);
        source.markAsSkipped();

        AppenderModel target = new AppenderModel();
        // ensure target starts with different values
        target.setName("targetName");
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(0);
        target.markAsHandled(); // opposite flag

        // Perform mirroring
        target.mirror(source);

        // Verify all fields were copied
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("Class name should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertTrue("Skipped flag should be mirrored", target.isSkipped());
        assertFalse("Handled flag should be mirrored (source not handled)", target.isHandled());
    }

    /**
     * Ensure {@code toString()} includes the class name and, when present,
     * the component name – this is the default behaviour from the super‑classes.
     */
    @Test
    public void testToStringIncludesRelevantInfo() {
        AppenderModel model = new AppenderModel();
        model.setClassName("ch.qos.logback.core.Appender");
        model.setName("myAppender");

        String stringRep = model.toString();

        assertThat(stringRep, containsString("AppenderModel"));
        assertThat(stringRep, containsString("myAppender"));
        assertThat(stringRep, containsString("ch.qos.logback.core.Appender"));
    }
}
