package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderRefModelTest {

    /**
     * Verify that the getter and setter for the {@code ref} property work as expected,
     * including handling of {@code null} values.
     */
    @Test
    public void testGetSetRef() {
        AppenderRefModel model = new AppenderRefModel();

        // default should be null
        assertNull(model.getRef());

        // set a non‑null value
        model.setRef("myAppender");
        assertEquals("myAppender", model.getRef());

        // change the value
        model.setRef("anotherAppender");
        assertEquals("anotherAppender", model.getRef());

        // set back to null
        model.setRef(null);
        assertNull(model.getRef());
    }

    /**
     * The {@code makeNewInstance} method is {@code protected} but the test class resides in the
     * same package, therefore it is directly accessible. The method must return a fresh
     * {@link AppenderRefModel} instance whose {@code ref} field is initially {@code null}.
     */
    @Test
    public void testMakeNewInstance() {
        AppenderRefModel prototype = new AppenderRefModel();
        AppenderRefModel newInstance = prototype.makeNewInstance();

        assertNotNull(newInstance);
        assertNotSame(prototype, newInstance);
        assertTrue(newInstance instanceof AppenderRefModel);
        assertNull(newInstance.getRef());
    }

    /**
     * {@code mirror} should copy the {@code ref} value from the source model to the target model.
     * It also delegates to {@code super.mirror} which copies common {@link Model} fields
     * (e.g., {@code tag}). We verify both behaviours.
     */
    @Test
    public void testMirrorCopiesRefAndSuperFields() {
        // source model with a ref and a tag
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("sourceRef");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // target model with different initial values
        AppenderRefModel target = new AppenderRefModel();
        target.setRef("targetRef");
        target.setTag("targetTag");
        target.setLineNumber(1);

        // perform the mirror operation
        target.mirror(source);

        // verify that the ref has been copied
        assertEquals("sourceRef", target.getRef());

        // verify that the super class fields have also been copied
        assertEquals("sourceTag", target.getTag());
        assertEquals(42, target.getLineNumber());
    }

    /**
     * Equality contract tests:
     * <ul>
     *   <li>Reflexive</li>
     *   <li>Symmetric</li>
     *   <li>Consistent with {@code hashCode}</li>
     *   <li>Handles {@code null} and different classes correctly</li>
     * </ul>
     */
    @Test
    public void testEqualsAndHashCode() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();

        // both have null ref -> should be equal
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // set same non‑null ref
        a.setRef("myAppender");
        b.setRef("myAppender");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // change ref on one instance
        b.setRef("differentAppender");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // compare with null and with an unrelated type
        assertFalse(a.equals(null));
        assertFalse(a.equals("someString"));
    }

    /**
     * Verify that {@code hashCode} changes when the mutable {@code ref} field changes.
     */
    @Test
    public void testHashCodeChangesWithRef() {
        AppenderRefModel model = new AppenderRefModel();

        int hashBefore = model.hashCode();
        model.setRef("first");
        int hashAfterFirst = model.hashCode();
        assertNotEquals(hashBefore, hashAfterFirst);

        model.setRef("second");
        int hashAfterSecond = model.hashCode();
        assertNotEquals(hashAfterFirst, hashAfterSecond);
    }

    /**
     * The {@code PhaseIndicator} annotation should be present on the class and report the
     * expected processing phase (SECOND). This is a lightweight sanity check that the
     * annotation metadata is retained at runtime.
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("PhaseIndicator annotation must be present", annotation);
        assertEquals(ProcessingPhase.SECOND, annotation.phase());
    }
}
