package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link AppenderRefModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for the {@code ref} property.</li>
 *   <li>Creation of a new instance via {@code makeNewInstance()}.</li>
 *   <li>Correct behaviour of {@code mirror(...)} – both the {@code ref} field and the
 *       fields defined in the super class {@link Model} are copied.</li>
 *   <li>Equality and hash‑code contracts, including interaction with the super‑class
 *       state.</li>
 * </ul>
 */
public class AppenderRefModelTest {

    /**
     * Simple sanity check that the {@code ref} property can be set and retrieved.
     */
    @Test
    public void testGetSetRef() {
        AppenderRefModel model = new AppenderRefModel();
        assertNull("Initial ref should be null", model.getRef());

        model.setRef("MY_APPENDER");
        assertEquals("Ref should be returned unchanged", "MY_APPENDER", model.getRef());

        model.setRef(null);
        assertNull("Ref can be reset to null", model.getRef());
    }

    /**
     * {@code makeNewInstance()} must return a brand‑new {@link AppenderRefModel}
     * with default values (i.e. {@code ref == null}).
     */
    @Test
    public void testMakeNewInstance() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("original");

        // The method is protected but we are in the same package, so we can call it.
        AppenderRefModel fresh = original.makeNewInstance();

        assertNotSame("A new instance should not be the same object", original, fresh);
        assertNull("The new instance must have a null ref", fresh.getRef());

        // Ensure that the new instance is of the correct type
        assertTrue("Instance must be of type AppenderRefModel", fresh instanceof AppenderRefModel);
    }

    /**
     * Verify that {@code mirror(...)} copies both the {@code ref} field and the
     * state defined in {@link Model} (tag, line number and body text).
     */
    @Test
    public void testMirrorCopiesRefAndSuperFields() {
        // Source model – fully populated
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("source-ref");
        source.setTag("source-tag");
        source.setLineNumber(42);
        source.addText("some body text");

        // Target model – initially empty
        AppenderRefModel target = new AppenderRefModel();
        target.setRef("old-ref");
        target.setTag("old-tag");
        target.setLineNumber(0);
        target.addText("old body");

        // Perform the mirroring
        target.mirror(source);

        // Verify that the AppenderRefModel specific field is copied
        assertEquals("Ref should be mirrored", "source-ref", target.getRef());

        // Verify that Model fields are mirrored
        assertEquals("Tag should be mirrored", "source-tag", target.getTag());
        assertEquals("Line number should be mirrored", 42, target.getLineNumber());
        assertEquals("Body text should be mirrored", "some body text", target.getBodyText());

        // Sub‑models are also copied by Model.mirror – we check that the list size matches
        // (source has none, so target should also have none after mirroring)
        assertTrue("Sub‑models list should be empty after mirroring", target.getSubModels().isEmpty());
    }

    /**
     * Equality must respect both the {@code ref} field and the state inherited from
     * {@link Model}. The hash‑code contract must be honoured as well.
     */
    @Test
    public void testEqualsAndHashCode() {
        AppenderRefModel a = new AppenderRefModel();
        a.setRef("APPENDER");
        a.setTag("TAG");
        a.setLineNumber(1);
        a.addText("text");

        AppenderRefModel b = new AppenderRefModel();
        b.setRef("APPENDER");
        b.setTag("TAG");
        b.setLineNumber(1);
        b.addText("text");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric & consistent
        assertTrue("Objects with identical state must be equal", a.equals(b));
        assertTrue("Symmetry", b.equals(a));

        // Hash code consistency
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change the ref – equality should break
        b.setRef("DIFFERENT");
        assertFalse("Different ref must make objects unequal", a.equals(b));
        assertFalse("Symmetry with different ref", b.equals(a));

        // Restore ref, change a super‑class field (tag)
        b.setRef("APPENDER");
        b.setTag("DIFFERENT_TAG");
        assertFalse("Different super‑class field must make objects unequal", a.equals(b));

        // Compare with null and different type
        assertFalse("Never equal to null", a.equals(null));
        assertFalse("Never equal to an unrelated type", a.equals("some string"));
    }

    /**
     * The {@code PhaseIndicator} annotation on the class should expose the correct
     * processing phase. This is a static property check and does not require an
     * instance.
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderRefModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Processing phase must be SECOND",
                ProcessingPhase.SECOND, annotation.phase());
    }
}
