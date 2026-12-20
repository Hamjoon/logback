package ch.qos.logback.core.model;
import ch.qos.logback.core.model.processor.PhaseIndicator;


import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderRefModelTest {

    /**
     * Verify that {@link AppenderRefModel#makeNewInstance()} returns a new,
     * distinct instance whose fields are at their default values.
     */
    @Test
    public void testMakeNewInstance() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("originalRef");
        original.setTag("originalTag");
        original.setLineNumber(42);

        AppenderRefModel copy = original.makeNewInstance();

        // Must be a different object
        assertNotSame(original, copy);

        // New instance should have default values (null for ref, tag, 0 for lineNumber)
        assertNull(copy.getRef());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
    }

    /**
     * Simple getter / setter contract for the {@code ref} property.
     */
    @Test
    public void testGetSetRef() {
        AppenderRefModel model = new AppenderRefModel();

        // default is null
        assertNull(model.getRef());

        model.setRef("myAppender");
        assertEquals("myAppender", model.getRef());

        // change to another value
        model.setRef("anotherAppender");
        assertEquals("anotherAppender", model.getRef());

        // allow null again
        model.setRef(null);
        assertNull(model.getRef());
    }

    /**
     * {@link AppenderRefModel#mirror(Model)} must copy the {@code ref}
     * field from the source model.
     */
    @Test
    public void testMirrorCopiesRef() {
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("sourceRef");

        AppenderRefModel target = new AppenderRefModel();
        target.setRef("targetRef");

        target.mirror(source);

        // After mirroring the ref should be equal to the source's ref
        assertEquals("sourceRef", target.getRef());
    }

    /**
     * Mirror should throw a {@link ClassCastException} when the supplied
     * model is not an {@link AppenderRefModel}.
     */
    @Test(expected = ClassCastException.class)
    public void testMirrorThrowsOnWrongType() {
        AppenderRefModel target = new AppenderRefModel();

        // Model is a concrete class (the superclass). Passing it should cause
        // the cast inside mirror() to fail.
        Model wrongType = new Model();
        target.mirror(wrongType);
    }

    /**
     * Equality and hash‑code contract:
     * <ul>
     *   <li>Two instances with the same {@code ref} are equal.</li>
     *   <li>Equality is reflexive, symmetric and transitive.</li>
     *   <li>Equal objects must have identical hash codes.</li>
     *   <li>Changing the {@code ref} changes the hash code.</li>
     *   <li>Instances compared with {@code null} or with a different class are not equal.</li>
     * </ul>
     */
    @Test
    public void testEqualsAndHashCode() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        AppenderRefModel c = new AppenderRefModel();

        // all default (null ref) -> should be equal
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertTrue(a.equals(c));
        assertEquals(a.hashCode(), b.hashCode());

        // set same non‑null ref
        a.setRef("sameRef");
        b.setRef("sameRef");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // different ref -> not equal
        c.setRef("differentRef");
        assertFalse(a.equals(c));
        assertFalse(b.equals(c));

        // hashCode must change when ref changes
        int hashBefore = a.hashCode();
        a.setRef("newRef");
        int hashAfter = a.hashCode();
        assertNotEquals(hashBefore, hashAfter);
    }

    /**
     * Ensure {@code equals(Object)} correctly handles {@code null} and
     * objects of other types.
     */
    @Test
    public void testEqualsWithNullAndOtherClass() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("someRef");

        // comparison with null
        assertFalse(model.equals(null));

        // comparison with a different class
        Model other = new Model();
        assertFalse(model.equals(other));
    }

    /**
     * Verify that the {@code @PhaseIndicator} annotation is present and
     * points to {@link ProcessingPhase#SECOND}.
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("PhaseIndicator annotation must be present", annotation);
        assertEquals(ProcessingPhase.SECOND, annotation.phase());
    }
}
