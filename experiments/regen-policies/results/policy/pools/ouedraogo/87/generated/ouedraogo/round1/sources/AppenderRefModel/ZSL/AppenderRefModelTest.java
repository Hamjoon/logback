package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderRefModelTest {

    /**
     * Verify that {@link AppenderRefModel#makeNewInstance()} creates a fresh instance
     * of the same concrete type and that the returned object is not the same as the caller.
     */
    @Test
    public void testMakeNewInstance() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("originalRef");
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some body");
        original.addSubModel(new Model()); // using the base Model as a sub‑model

        AppenderRefModel newInstance = original.makeNewInstance();

        // New instance must be of the same concrete class
        assertNotNull(newInstance);
        assertEquals(AppenderRefModel.class, newInstance.getClass());

        // It must be a different object (no shared identity)
        assertNotSame(original, newInstance);

        // By default the new instance should have default values (null / 0)
        assertNull(newInstance.getRef());
        assertNull(newInstance.getTag());
        assertEquals(0, newInstance.getLineNumber());
        assertTrue(newInstance.getSubModels().isEmpty());
        assertNull(newInstance.getBodyText());
    }

    /**
     * Verify that {@link AppenderRefModel#mirror(Model)} copies both the fields
     * defined in {@link AppenderRefModel} and those defined in its superclass {@link Model}.
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // Prepare source model with a mixture of superclass and subclass state
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("sourceRef");
        source.setTag("sourceTag");
        source.setLineNumber(100);
        source.addText("source body");
        Model subModel = new Model();
        subModel.setTag("subTag");
        source.addSubModel(subModel);

        // Destination model starts empty
        AppenderRefModel dest = new AppenderRefModel();
        dest.setRef("destRef"); // different initial value to ensure overwrite

        // Perform mirroring
        dest.mirror(source);

        // Verify subclass field is copied
        assertEquals("sourceRef", dest.getRef());

        // Verify superclass fields are copied
        assertEquals("sourceTag", dest.getTag());
        assertEquals(100, dest.getLineNumber());
        assertEquals("source body", dest.getBodyText());

        // Verify sub‑models are deep‑copied (the list reference is different but contains equivalent elements)
        List<Model> destSubs = dest.getSubModels();
        assertEquals(1, destSubs.size());
        assertNotSame(source.getSubModels(), destSubs);
        assertEquals("subTag", destSubs.get(0).getTag());
    }

    /**
     * Simple getter / setter test for the {@code ref} property.
     */
    @Test
    public void testGetSetRef() {
        AppenderRefModel model = new AppenderRefModel();
        assertNull(model.getRef());

        model.setRef("myAppender");
        assertEquals("myAppender", model.getRef());

        model.setRef(null);
        assertNull(model.getRef());
    }

    /**
     * Verify contract of {@link AppenderRefModel#equals(Object)} and {@link AppenderRefModel#hashCode()}.
     * Two instances are equal iff they are the same class and their {@code ref} values are equal
     * (and the superclass fields are also equal, as delegated to {@link Model#equals(Object)}).
     */
    @Test
    public void testEqualsAndHashCode() {
        AppenderRefModel a = new AppenderRefModel();
        a.setRef("appenderA");
        a.setTag("tag");
        a.setLineNumber(10);
        a.addText("body");

        AppenderRefModel b = new AppenderRefModel();
        b.setRef("appenderA");
        b.setTag("tag");
        b.setLineNumber(10);
        b.addText("body");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & consistent
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Change subclass field -> not equal
        b.setRef("differentRef");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // Reset ref, change superclass field -> not equal
        b.setRef("appenderA");
        b.setTag("differentTag");
        assertFalse(a.equals(b));

        // Compare with null and different class
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a deep copy using the
     * protected {@code makeNewInstance} and {@code mirror} methods.
     * This indirectly tests that {@code mirror} correctly copies the {@code ref}
     * attribute.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("dupRef");
        original.setTag("dupTag");
        original.setLineNumber(55);
        original.addText("dup body");

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof AppenderRefModel);

        AppenderRefModel copyCasted = (AppenderRefModel) copy;
        // All fields should be equal
        assertEquals(original.getRef(), copyCasted.getRef());
        assertEquals(original.getTag(), copyCasted.getTag());
        assertEquals(original.getLineNumber(), copyCasted.getLineNumber());
        assertEquals(original.getBodyText(), copyCasted.getBodyText());

        // Equality (as defined in AppenderRefModel) should hold
        assertEquals(original, copyCasted);
    }

    /**
     * Ensure the {@code @PhaseIndicator} annotation is present with the expected value.
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("PhaseIndicator annotation must be present", annotation);
        assertEquals(ProcessingPhase.SECOND, annotation.phase());
    }
}
