package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderModelTest {

    /** Helper that creates a fully‑populated AppenderModel instance. */
    private AppenderModel createPopulatedModel() {
        AppenderModel model = new AppenderModel();
        model.setName("myAppender");
        model.setClassName("ch.qos.logback.core.AppenderBase");
        model.setTag("appenderTag");
        model.setLineNumber(42);
        model.addText("some body text");
        // add a sub‑model to verify deep operations
        AppenderModel sub = new AppenderModel();
        sub.setName("subAppender");
        model.addSubModel(sub);
        return model;
    }

    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertThat(annotation.phase(), is(ProcessingPhase.SECOND));
    }

    @Test
    public void testMakeNewInstanceCreatesNewAppenderModel() {
        AppenderModel original = new AppenderModel();
        AppenderModel copy = original.makeNewInstance(); // protected, same package access
        assertNotNull(copy);
        assertNotSame("makeNewInstance should return a new object", original, copy);
        assertTrue(copy instanceof AppenderModel);
        // default state – all inherited fields should be null / zero
        assertNull(copy.getName());
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getSubModels().isEmpty());
        assertNull(copy.getBodyText());
    }

    @Test
    public void testSetAndGetNameInherited() {
        AppenderModel model = new AppenderModel();
        assertNull(model.getName());
        model.setName("testAppender");
        assertEquals("testAppender", model.getName());
    }

    @Test
    public void testDuplicateCopiesAllFields() {
        AppenderModel original = createPopulatedModel();
        Model duplicate = Model.duplicate(original);
        assertNotNull(duplicate);
        assertTrue(duplicate instanceof AppenderModel);
        AppenderModel copy = (AppenderModel) duplicate;

        // Verify shallow fields are equal but not the same object where applicable
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // Sub‑models list should be a new list with duplicated elements
        List<Model> originalSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertNotSame(originalSubs, copySubs);
        assertEquals(originalSubs.size(), copySubs.size());

        // Each sub‑model should also be a duplicate, not the same reference
        for (int i = 0; i < originalSubs.size(); i++) {
            Model origSub = originalSubs.get(i);
            Model copySub = copySubs.get(i);
            assertNotSame(origSub, copySub);
            assertEquals(origSub.getName(), copySub.getName());
        }
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsNPE() {
        Model.duplicate(null);
    }

    @Test
    public void testMirrorCopiesAllFields() {
        AppenderModel source = createPopulatedModel();
        AppenderModel target = new AppenderModel();

        // Mirror is protected – accessible because test class is in the same package
        target.mirror(source);

        assertEquals(source.getName(), target.getName());
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Sub‑models must be mirrored (deep copy)
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        Model sourceSub = source.getSubModels().get(0);
        Model targetSub = target.getSubModels().get(0);
        assertNotSame(sourceSub, targetSub);
        assertEquals(sourceSub.getName(), targetSub.getName());
    }

    @Test
    public void testMarkAsSkippedAndHandledFlags() {
        AppenderModel model = new AppenderModel();

        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        model.markAsSkipped();
        assertTrue(model.isSkipped());

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        AppenderModel parent = new AppenderModel();
        AppenderModel child = new AppenderModel();
        parent.addSubModel(child);

        // Initially none are skipped
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        AppenderModel a = createPopulatedModel();
        AppenderModel b = createPopulatedModel();

        // They have identical content, so they should be equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Changing a field breaks equality
        b.setName("differentName");
        assertNotEquals(a, b);
        // hashCode may differ – not required but likely
    }

    @Test
    public void testToStringContainsClassNameAndName() {
        AppenderModel model = new AppenderModel();
        model.setName("myAppender");
        String str = model.toString();

        // The exact format is not specified, but we expect class name and name to appear
        assertThat(str, containsString(AppenderModel.class.getSimpleName()));
        assertThat(str, containsString("myAppender"));
    }
}
