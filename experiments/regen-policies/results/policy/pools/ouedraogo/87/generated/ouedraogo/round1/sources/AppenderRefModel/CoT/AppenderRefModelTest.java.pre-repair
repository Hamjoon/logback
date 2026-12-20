package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JUnit‑4 test suite for {@link AppenderRefModel}.
 *
 * The test class covers:
 * <ul>
 *   <li>All public methods declared in {@code AppenderRefModel}.</li>
 *   <li>Typical usage scenarios.</li>
 *   <li>Edge‑case handling (null values, empty strings, long strings, cross‑class comparisons).</li>
 *   <li>Contractual properties of {@code equals()} and {@code hashCode()}.</li>
 * </ul>
 */
public class AppenderRefModelTest {

    /** --------------------------------------------------------------------
     *  Helper methods
     *  ----------------------------------------------------------------- */
    private AppenderRefModel createWithRef(String ref) {
        AppenderRefModel m = new AppenderRefModel();
        m.setRef(ref);
        return m;
    }

    /** --------------------------------------------------------------------
     *  1. Basic getter / setter
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetAndGetRef() {
        AppenderRefModel model = new AppenderRefModel();
        assertNull("Initial ref should be null", model.getRef());

        String sample = "myAppender";
        model.setRef(sample);
        assertEquals("Getter should return the value set by setter", sample, model.getRef());

        // setting to null must be allowed and reflected by the getter
        model.setRef(null);
        assertNull("Getter should return null after setting null", model.getRef());
    }

    /** --------------------------------------------------------------------
     *  2. equals() – basic contract
     *  ----------------------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        AppenderRefModel model = createWithRef("A");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEqualsSymmetric() {
        AppenderRefModel a = createWithRef("B");
        AppenderRefModel b = createWithRef("B");
        assertTrue("a should equal b", a.equals(b));
        assertTrue("b should equal a", b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        AppenderRefModel a = createWithRef("C");
        AppenderRefModel b = createWithRef("C");
        AppenderRefModel c = createWithRef("C");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsNullComparison() {
        AppenderRefModel model = createWithRef("D");
        assertFalse("Comparing with null must return false", model.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        AppenderRefModel model = createWithRef("E");
        String other = "someString";
        assertFalse("Comparing with an object of a different class must return false", model.equals(other));
    }

    @Test
    public void testEqualsSameRef() {
        AppenderRefModel a = createWithRef("sharedRef");
        AppenderRefModel b = createWithRef("sharedRef");
        assertTrue("Objects with the same ref should be equal", a.equals(b));
    }

    @Test
    public void testEqualsDifferentRef() {
        AppenderRefModel a = createWithRef("ref1");
        AppenderRefModel b = createWithRef("ref2");
        assertFalse("Objects with different ref values must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsBothNullRef() {
        AppenderRefModel a = createWithRef(null);
        AppenderRefModel b = createWithRef(null);
        assertTrue("Both refs null -> objects should be equal", a.equals(b));
    }

    /** --------------------------------------------------------------------
     *  3. equals() – interaction with superclass state
     *  ----------------------------------------------------------------- */
    @Test
    public void testEqualsConsidersSuperclassFields() {
        // Both models have the same ref but different tags (a field defined in Model)
        AppenderRefModel a = createWithRef("tagged");
        AppenderRefModel b = createWithRef("tagged");

        a.setTag("firstTag");
        b.setTag("secondTag"); // different tag

        // The Model class implements equals() based on its own fields.
        // Hence, even though the ref is identical, the objects must NOT be equal.
        assertFalse("Different superclass state (tag) must make equals() return false", a.equals(b));
    }

    /** --------------------------------------------------------------------
     *  4. hashCode() – contract with equals()
     *  ----------------------------------------------------------------- */
    @Test
    public void testHashCodeConsistencyForEqualObjects() {
        AppenderRefModel a = createWithRef("hashRef");
        AppenderRefModel b = createWithRef("hashRef");

        // Ensure they are equal first
        assertTrue(a.equals(b));

        // Equal objects must have identical hash codes
        assertEquals("Equal objects must have the same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeChangesWhenRefChanges() {
        AppenderRefModel model = createWithRef("initial");
        int hashBefore = model.hashCode();

        model.setRef("changed");
        int hashAfter = model.hashCode();

        assertNotEquals("Changing the ref should affect hashCode", hashBefore, hashAfter);
    }

    /** --------------------------------------------------------------------
     *  5. Edge cases – long strings and special characters
     *  ----------------------------------------------------------------- */
    @Test
    public void testLongStringRef() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('x');
        }
        String longRef = sb.toString();

        AppenderRefModel model = new AppenderRefModel();
        model.setRef(longRef);
        assertEquals("Getter must return the long string unchanged", longRef, model.getRef());

        // Equality with another instance holding the same long string
        AppenderRefModel other = new AppenderRefModel();
        other.setRef(longRef);
        assertTrue("Two models with identical long refs must be equal", model.equals(other));
        assertEquals("Hash codes must match for equal long‑ref objects", model.hashCode(), other.hashCode());
    }

    @Test
    public void testSpecialCharactersInRef() {
        String special = "appender-!@#$%^&*()_+[]{}|;':,.<>/?`~";
        AppenderRefModel model = createWithRef(special);
        AppenderRefModel copy = createWithRef(special);
        assertTrue("Objects with special‑character refs should be equal", model.equals(copy));
        assertEquals("Hash codes must be equal for special‑character refs", model.hashCode(), copy.hashCode());
    }

    /** --------------------------------------------------------------------
     *  6. Verification of @PhaseIndicator annotation (reflective check)
     *  ----------------------------------------------------------------- */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("@PhaseIndicator annotation must be present", annotation);
        assertEquals("Processing phase must be SECOND as declared",
                ProcessingPhase.SECOND, annotation.phase());
    }
}
