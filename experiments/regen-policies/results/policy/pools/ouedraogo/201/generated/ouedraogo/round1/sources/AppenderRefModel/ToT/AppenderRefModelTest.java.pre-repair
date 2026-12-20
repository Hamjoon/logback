package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive JUnit 4 test suite for {@link AppenderRefModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter behaviour</li>
 *   <li>Protected {@code makeNewInstance}</li>
 *   <li>{@code mirror} with correct and incorrect argument types</li>
 *   <li>{@code equals} contract (ref null / non‑null, different class, symmetry, transitivity)</li>
 *   <li>{@code hashCode} consistency with {@code equals}</li>
 *   <li>Presence and value of the {@link PhaseIndicator} annotation</li>
 * </ul>
 *
 * No external mocking frameworks are used; all objects are real instances created via public
 * constructors or protected methods accessed through a test‑only subclass.
 */
public class AppenderRefModelTest {

    /**
     * Helper subclass that makes the protected {@code makeNewInstance} method public
     * so it can be exercised from the test code.
     */
    private static class TestableAppenderRefModel extends AppenderRefModel {
        @Override
        public AppenderRefModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /** Simple {@link Model} implementation that is *not* an {@link AppenderRefModel}. */
    private static class DummyModel extends Model {
        // No additional behaviour – used solely to trigger a ClassCastException in mirror().
    }

    /* ---------------------------------------------------------------------- */
    /*  Getter / Setter                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSetRef() {
        AppenderRefModel model = new AppenderRefModel();
        assertNull("Initial ref should be null", model.getRef());

        String refValue = "myAppender";
        model.setRef(refValue);
        assertEquals("Getter should return the value set via setter", refValue, model.getRef());

        // Change the value and verify again
        String newRef = "anotherAppender";
        model.setRef(newRef);
        assertEquals("Getter should reflect the updated value", newRef, model.getRef());
    }

    /* ---------------------------------------------------------------------- */
    /*  makeNewInstance (protected)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        TestableAppenderRefModel original = new TestableAppenderRefModel();
        original.setRef("originalRef");

        AppenderRefModel copy = original.makeNewInstance();

        // The new instance must be of the same runtime class
        assertNotNull(copy);
        assertTrue("Returned instance should be an AppenderRefModel", copy instanceof AppenderRefModel);
        assertNotSame("Returned instance must be a different object", original, copy);

        // New instance should have default state (ref == null)
        assertNull("New instance should have null ref by default", copy.getRef());
    }

    /* ---------------------------------------------------------------------- */
    /*  mirror                                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesRefAndSuperState() {
        // Prepare source model with a ref and some Model state
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("sourceRef");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // Target model initially empty
        AppenderRefModel target = new AppenderRefModel();

        // Mirror the source into target
        target.mirror(source);

        // Verify that the ref field was copied
        assertEquals("Ref should be mirrored from source to target", "sourceRef", target.getRef());

        // Verify that a few inherited fields are also mirrored (Model's mirror implementation)
        assertEquals("Tag should be mirrored", "sourceTag", target.getTag());
        assertEquals("Line number should be mirrored", 42, target.getLineNumber());
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorWithIncompatibleModelThrows() {
        AppenderRefModel model = new AppenderRefModel();
        DummyModel dummy = new DummyModel();

        // This should fail because DummyModel cannot be cast to AppenderRefModel inside mirror()
        model.mirror(dummy);
    }

    /* ---------------------------------------------------------------------- */
    /*  equals & hashCode                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsReflexiveAndNull() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("someRef");

        assertTrue("Object must be equal to itself", model.equals(model));
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        AppenderRefModel c = new AppenderRefModel();

        a.setRef("sharedRef");
        b.setRef("sharedRef");
        c.setRef("sharedRef");

        // Symmetry
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));

        // Transitivity
        assertTrue("b equals c", b.equals(c));
        assertTrue("a equals c", a.equals(c));
    }

    @Test
    public void testEqualsDifferentRefValues() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();

        a.setRef("refA");
        b.setRef("refB");

        assertFalse("Models with different ref values must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsBothRefsNull() {
        AppenderRefModel a = new AppenderRefModel(); // ref == null
        AppenderRefModel b = new AppenderRefModel(); // ref == null

        assertTrue("Both refs null => objects should be equal", a.equals(b));
    }

    @Test
    public void testEqualsOneRefNullOtherNot() {
        AppenderRefModel a = new AppenderRefModel(); // ref == null
        AppenderRefModel b = new AppenderRefModel();
        b.setRef("nonNull");

        assertFalse("One ref null, other non‑null => not equal", a.equals(b));
        assertFalse("Symmetric check", b.equals(a));
    }

    @Test
    public void testEqualsDifferentClass() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("someRef");

        DummyModel other = new DummyModel();

        assertFalse("Objects of different runtime classes must not be equal", model.equals(other));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        AppenderRefModel x = new AppenderRefModel();
        AppenderRefModel y = new AppenderRefModel();

        x.setRef("identical");
        y.setRef("identical");

        assertEquals("Equal objects must have same hashCode", x.hashCode(), y.hashCode());

        // Change one object's ref and verify hashCodes diverge (not a contract requirement but a useful check)
        y.setRef("different");
        assertNotEquals("Different refs should (likely) lead to different hashCodes", x.hashCode(), y.hashCode());
    }

    @Test
    public void testHashCodeWhenRefIsNull() {
        AppenderRefModel a = new AppenderRefModel(); // ref == null
        AppenderRefModel b = new AppenderRefModel(); // ref == null

        assertEquals("Both refs null => hashCodes should be equal", a.hashCode(), b.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  PhaseIndicator annotation verification                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPhaseIndicatorAnnotationPresentAndCorrect() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderRefModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("ProcessingPhase should be SECOND",
                ProcessingPhase.SECOND, annotation.phase());
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity checks (toString, idString) – using Model's methods */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringDoesNotThrowAndContainsClassName() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("testRef");
        String txt = model.toString();
        assertNotNull("toString should never return null", txt);
        assertThat("toString should contain class simple name", txt, containsString("AppenderRefModel"));
        assertThat("toString should contain the ref value", txt, containsString("testRef"));
    }

    @Test
    public void testIdStringIsStableAcrossDuplicates() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("idTest");
        original.setTag("tag");

        Model duplicate = Model.duplicate(original);
        assertEquals("idString should be equal for original and its duplicate",
                original.idString(), duplicate.idString());
    }
}
