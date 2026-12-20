package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderRefModelTest {

    /* -------------------------------------------------
     * List of public methods in AppenderRefModel
     * -------------------------------------------------
     * public String getRef()
     * public void setRef(String ref)
     * public int hashCode()
     * public boolean equals(Object obj)
     * -------------------------------------------------
     */

    /** Helper to invoke protected methods via reflection */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /** 1. Basic getter / setter test */
    @Test
    public void testGetSetRef() {
        AppenderRefModel model = new AppenderRefModel();
        assertNull("Initial ref should be null", model.getRef());

        String refValue = "myAppender";
        model.setRef(refValue);
        assertEquals("Getter should return the value set by setter", refValue, model.getRef());

        // Edge case: set to empty string
        model.setRef("");
        assertEquals("Getter should handle empty string", "", model.getRef());

        // Edge case: set to null
        model.setRef(null);
        assertNull("Getter should return null after setting null", model.getRef());
    }

    /** 2. equals() – reflexive, null, different class, different ref, same ref */
    @Test
    public void testEqualsReflexive() {
        AppenderRefModel model = new AppenderRefModel();
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEqualsWithNull() {
        AppenderRefModel model = new AppenderRefModel();
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        AppenderRefModel model = new AppenderRefModel();
        String other = "some string";
        assertFalse("Object must not be equal to an instance of another class", model.equals(other));
    }

    @Test
    public void testEqualsDifferentRef() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();

        a.setRef("refA");
        b.setRef("refB");

        assertFalse("Objects with different ref values should not be equal", a.equals(b));
    }

    @Test
    public void testEqualsSameRef() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();

        String commonRef = "commonRef";
        a.setRef(commonRef);
        b.setRef(commonRef);

        assertTrue("Objects with same ref values should be equal", a.equals(b));
    }

    @Test
    public void testEqualsBothNullRef() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();

        // both refs are null by default
        assertTrue("Both refs null → objects should be equal", a.equals(b));
    }

    /** 3. hashCode() consistency with equals() */
    @Test
    public void testHashCodeConsistency() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();

        a.setRef("sameRef");
        b.setRef("sameRef");

        assertTrue("Objects that are equal must have same hashCode", a.equals(b));
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());

        // Change ref in one object → hashCodes should diverge (not mandatory but highly likely)
        b.setRef("differentRef");
        assertFalse("Objects now unequal → hashCodes likely differ", a.hashCode() == b.hashCode());
    }

    /** 4. Protected makeNewInstance() creates a fresh AppenderRefModel */
    @Test
    public void testMakeNewInstanceCreatesCorrectType() throws Exception {
        AppenderRefModel prototype = new AppenderRefModel();
        Object newInstance = invokeProtected(prototype, "makeNewInstance", new Class<?>[0]);

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("Returned object must be an AppenderRefModel",
                newInstance instanceof AppenderRefModel);
        // Ensure it's a different instance
        assertNotSame("Returned instance must be distinct from the prototype", prototype, newInstance);
    }

    /** 5. Protected mirror() copies the ref field correctly */
    @Test
    public void testMirrorCopiesRef() throws Exception {
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("sourceRef");

        AppenderRefModel target = new AppenderRefModel();
        target.setRef("initialTargetRef");

        // Invoke protected mirror on target, passing source
        invokeProtected(target, "mirror", new Class<?>[]{Model.class}, source);

        assertEquals("After mirror, target's ref must equal source's ref",
                source.getRef(), target.getRef());
    }

    /** 6. Edge case: mirror when source ref is null */
    @Test
    public void testMirrorWithNullRef() throws Exception {
        AppenderRefModel source = new AppenderRefModel(); // ref stays null
        AppenderRefModel target = new AppenderRefModel();
        target.setRef("nonNullRef");

        invokeProtected(target, "mirror", new Class<?>[]{Model.class}, source);
        assertNull("Target ref should become null after mirroring a source with null ref",
                target.getRef());
    }

    /** 7. Verify that the PhaseIndicator annotation is present with correct value */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderRefModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Processing phase must be SECOND",
                ProcessingPhase.SECOND, annotation.phase());
    }
}
