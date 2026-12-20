package ch.qos.logback.core.model;
import ch.qos.logback.core.model.processor.PhaseIndicator;


import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefModel}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functionality of each method</li>
 *   <li>Edge‑case and exception scenarios (null values, type mismatches, etc.)</li>
 *   <li>Correctness of {@code equals()} / {@code hashCode()} contracts</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()} and {@code mirror(...)} methods
 *       (accessible because the test resides in the same package).</li>
 * </ul>
 */
public class AppenderRefModelTest {

    /* ---------------------------------------------------------------------- */
    /* 1.  Public methods of AppenderRefModel (including signatures)          */
    /* ---------------------------------------------------------------------- */
    // protected AppenderRefModel makeNewInstance()
    // protected void mirror(Model that)
    // public String getRef()
    // public void setRef(String ref)
    // public int hashCode()
    // public boolean equals(Object obj)

    /* ---------------------------------------------------------------------- */
    /* 2.  Basic functionality tests                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("originalRef");

        AppenderRefModel fresh = original.makeNewInstance();

        // The new instance must be of the same type but have default state (null ref)
        assertNotSame("makeNewInstance should return a new object", original, fresh);
        assertNull("New instance must have null ref", fresh.getRef());
    }

    @Test
    public void testSetAndGetRef() {
        AppenderRefModel model = new AppenderRefModel();

        // Typical use‑case
        model.setRef("myAppender");
        assertEquals("Getter should return the value set via setter", "myAppender", model.getRef());

        // Edge case: empty string
        model.setRef("");
        assertEquals("Empty string should be stored correctly", "", model.getRef());

        // Edge case: null value (allowed – no validation in the class)
        model.setRef(null);
        assertNull("Null value should be stored as null", model.getRef());
    }

    @Test
    public void testMirrorCopiesRef() {
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("sourceRef");

        AppenderRefModel target = new AppenderRefModel();
        target.setRef("targetRef");

        // Mirror should copy the ref from source to target
        target.mirror(source);
        assertEquals("After mirroring, target.ref must equal source.ref", "sourceRef", target.getRef());
    }

    @Test
    public void testHashCodeAndEqualsContract() {
        AppenderRefModel a = new AppenderRefModel();
        a.setRef("sameRef");

        AppenderRefModel b = new AppenderRefModel();
        b.setRef("sameRef");

        // Equality
        assertTrue("Objects with same ref must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));

        // Hash code consistency
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Changing ref breaks equality
        b.setRef("differentRef");
        assertFalse("Objects with different ref must not be equal", a.equals(b));
        // hashCode may differ – not required but we check that they are likely different
        assertNotEquals("Hash codes should differ after state change", a.hashCode(), b.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  Edge‑case and exception handling tests                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsWithNullAndDifferentTypes() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("someRef");

        // Compare with null
        assertFalse("Object must not be equal to null", model.equals(null));

        // Compare with different class
        Model otherModel = new Model(); // plain Model instance
        assertFalse("Object must not be equal to an instance of a different class", model.equals(otherModel));
    }

    @Test
    public void testEqualsWhenRefIsNull() {
        AppenderRefModel a = new AppenderRefModel(); // ref == null
        AppenderRefModel b = new AppenderRefModel(); // ref == null

        assertTrue("Both refs null => objects should be equal", a.equals(b));
        assertEquals("Hash codes must match when both refs are null", a.hashCode(), b.hashCode());

        b.setRef("nonNull");
        assertFalse("One null ref vs non‑null ref => not equal", a.equals(b));
    }

    @Test(expected = NullPointerException.class)
    public void testMirrorWithNullArgumentThrowsNPE() {
        AppenderRefModel model = new AppenderRefModel();
        // The protected method is accessible from the same package; passing null should NPE
        model.mirror(null);
    }

    @Test
    public void testLargeStringRef() {
        AppenderRefModel model = new AppenderRefModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longRef = sb.toString();

        model.setRef(longRef);
        assertEquals("Long string ref should be stored and retrieved correctly", longRef, model.getRef());

        // Verify that equals works with large strings
        AppenderRefModel other = new AppenderRefModel();
        other.setRef(longRef);
        assertTrue("Objects with identical large refs must be equal", model.equals(other));
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  Verification of ProcessingPhase annotation (metadata)              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderRefModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Processing phase must be SECOND",
                ProcessingPhase.SECOND, annotation.phase());
    }
}
