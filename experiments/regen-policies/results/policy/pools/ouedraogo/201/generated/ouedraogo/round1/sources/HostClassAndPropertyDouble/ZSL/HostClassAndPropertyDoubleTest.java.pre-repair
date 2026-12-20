/**
 * JUnit 4 test suite for {@link ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correctness of getters.</li>
 *   <li>All aspects of {@code equals(Object)} including reflexivity,
 *       symmetry, transitivity, handling of {@code null}, and type safety.</li>
 *   <li>Consistency between {@code equals} and {@code hashCode}.</li>
 *   <li>Behavior when the internal fields are {@code null}.</li>
 * </ul>
 *
 * No external libraries are used beyond JUnit 4 and Hamcrest, which are
 * already imported in the template.
 */
package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link HostClassAndPropertyDouble}.
 */
public class HostClassAndPropertyDoubleTest {

    // ----------------------------------------------------------------------
    // Helper classes used only as distinct host class types for testing.
    // ----------------------------------------------------------------------
    private static class DummyHostA {}
    private static class DummyHostB {}

    // ----------------------------------------------------------------------
    // Getter tests
    // ----------------------------------------------------------------------
    @Test
    public void testGetHostClassReturnsConstructorValue() {
        HostClassAndPropertyDouble h = new HostClassAndPropertyDouble(String.class, "someProperty");
        assertEquals(String.class, h.getHostClass());
    }

    @Test
    public void testGetPropertyNameReturnsConstructorValue() {
        HostClassAndPropertyDouble h = new HostClassAndPropertyDouble(Integer.class, "intProperty");
        assertEquals("intProperty", h.getPropertyName());
    }

    @Test
    public void testGettersWithNullValues() {
        HostClassAndPropertyDouble h = new HostClassAndPropertyDouble(null, null);
        assertNull(h.getHostClass());
        assertNull(h.getPropertyName());
    }

    // ----------------------------------------------------------------------
    // equals() contract tests
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        assertTrue(a.equals(a));
    }

    @Test
    public void testEqualsNullReturnsFalse() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        assertFalse(a.equals(null));
    }

    @Test
    public void testEqualsDifferentClassReturnsFalse() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testEqualsSameValuesAreEqual() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a)); // symmetry
    }

    @Test
    public void testEqualsDifferentHostClassNotEqual() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(DummyHostB.class, "prop");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsDifferentPropertyNameNotEqual() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(DummyHostA.class, "propB");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsBothFieldsNullAreEqual() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsHostClassNullOnlyOneSideNotEqual() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsPropertyNameNullOnlyOneSideNotEqual() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        // a == b and b == c => a == c
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    // ----------------------------------------------------------------------
    // hashCode() contract tests
    // ----------------------------------------------------------------------
    @Test
    public void testHashCodeConsistentAcrossInvocations() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        int first = a.hashCode();
        int second = a.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testEqualObjectsHaveSameHashCode() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(DummyHostA.class, "prop");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testUnequalObjectsMayHaveDifferentHashCodes() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHostA.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(DummyHostA.class, "propB");
        // Not required by the contract, but a good sanity check that hash codes differ
        // when the logical state differs.
        assertFalse(a.equals(b));
        // It's possible for hash codes to collide; we only assert that they are *not*
        // guaranteed to be equal, so we check the typical case.
        assertThat(a.hashCode(), Matchers.not(b.hashCode()));
    }

    @Test
    public void testHashCodeWhenFieldsAreNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        // The implementation uses 0 for null fields, so the hash should be deterministic.
        int expected = 31 * (31 * 1 + 0) + 0; // result = prime*1 + 0 for hostClass, then +0 for propertyName
        assertEquals(expected, a.hashCode());
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks using Hamcrest matchers
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsUsingHamcrestMatcher() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "name");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "name");
        assertThat(a, Matchers.equalTo(b));
    }

    @Test
    public void testNotEqualsUsingHamcrestMatcher() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "name");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "name");
        assertThat(a, Matchers.not(Matchers.equalTo(b)));
    }
}
