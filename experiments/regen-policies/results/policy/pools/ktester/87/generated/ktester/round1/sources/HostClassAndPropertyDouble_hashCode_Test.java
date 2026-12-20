package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class HostClassAndPropertyDouble_hashCode_Test {

    // Common test data
    private static final Class<?> NON_NULL_CLASS = String.class;

    private static final String NON_NULL_PROPERTY = "property";

    private HostClassAndPropertyDouble instanceWithBothNonNull;

    private HostClassAndPropertyDouble instanceWithNullClass;

    private HostClassAndPropertyDouble instanceWithNullProperty;

    private HostClassAndPropertyDouble anotherEqualInstance;

    @BeforeEach
    void setupBeforeEach() {
        // Instances used in the individual test cases
        instanceWithBothNonNull = new HostClassAndPropertyDouble(NON_NULL_CLASS, NON_NULL_PROPERTY);
        instanceWithNullClass = new HostClassAndPropertyDouble(null, NON_NULL_PROPERTY);
        instanceWithNullProperty = new HostClassAndPropertyDouble(NON_NULL_CLASS, null);
        anotherEqualInstance = new HostClassAndPropertyDouble(NON_NULL_CLASS, NON_NULL_PROPERTY);
    }

    /**
     * Provides combinations of constructor arguments together with the expected hash code.
     *
     * <p>The expected value is expressed as a {@link java.lang.Integer} that matches the algorithm:
     * <pre>
     *   int result = 1;
     *   result = 31 * result + (hostClass == null ? 0 : hostClass.hashCode());
     *   result = 31 * result + (propertyName == null ? 0 : propertyName.hashCode());
     * </pre>
     */
    private static Stream<Arguments> hashCodeBranchProvider() {
        final int prime = 31;
        // both null -> 31*31 = 961
        int bothNull = prime * (prime * 1 + 0) + 0;
        // hostClass non‑null, property null -> 31 * (31 + hostClass.hashCode())
        int hostNonNullPropNull = prime * (prime * 1 + String.class.hashCode()) + 0;
        // hostClass null, property non‑null -> 31*31 + property.hashCode()
        int hostNullPropNonNull = prime * (prime * 1 + 0) + "myProp".hashCode();
        // both non‑null -> 31 * (31 + hostClass.hashCode()) + property.hashCode()
        int bothNonNull = prime * (prime * 1 + String.class.hashCode()) + "myProp".hashCode();
        return Stream.of(Arguments.of(null, null, bothNull, "Both fields are null – verifies the branch where hostClass == null and propertyName == null."), Arguments.of(String.class, null, hostNonNullPropNull, "hostClass non‑null, propertyName null – tests the branch where hostClass != null and propertyName == null."), Arguments.of(null, "myProp", hostNullPropNonNull, "hostClass null, propertyName non‑null – tests the branch where hostClass == null and propertyName != null."), Arguments.of(String.class, "myProp", bothNonNull, "Both fields non‑null – covers the branch where both hostClass != null and propertyName != null."));
    }

    /**
     * Verify that the hash code is calculated according to the contract
     * (same algorithm as the implementation).
     */
    @Test
    void hashCode_WithNonNullFields_ShouldMatchManualCalculation() {
        // manual calculation using the same algorithm as the class
        final int prime = 31;
        int expected = 1;
        expected = prime * expected + NON_NULL_CLASS.hashCode();
        expected = prime * expected + NON_NULL_PROPERTY.hashCode();
        assertEquals(expected, instanceWithBothNonNull.hashCode(), "hashCode should match the manual calculation when both fields are non‑null");
    }

    @Test
    void hashCode_WithNullHostClass_ShouldTreatAsZero() {
        final int prime = 31;
        int expected = 1;
        // hostClass is null
        expected = prime * expected + 0;
        expected = prime * expected + NON_NULL_PROPERTY.hashCode();
        assertEquals(expected, instanceWithNullClass.hashCode(), "hashCode should treat a null hostClass as 0");
    }

    @Test
    void hashCode_WithNullPropertyName_ShouldTreatAsZero() {
        final int prime = 31;
        int expected = 1;
        expected = prime * expected + NON_NULL_CLASS.hashCode();
        // propertyName is null
        expected = prime * expected + 0;
        assertEquals(expected, instanceWithNullProperty.hashCode(), "hashCode should treat a null propertyName as 0");
    }

    @Test
    void hashCode_EqualObjects_ShouldReturnSameValue() {
        assertEquals(instanceWithBothNonNull, anotherEqualInstance, "Precondition: the two instances must be equal according to equals()");
        assertEquals(instanceWithBothNonNull.hashCode(), anotherEqualInstance.hashCode(), "Equal objects must have identical hash codes");
    }

    @Test
    void hashCode_DifferentObjects_ShouldLikelyBeDifferent() {
        HostClassAndPropertyDouble differentClass = new HostClassAndPropertyDouble(Integer.class, NON_NULL_PROPERTY);
        HostClassAndPropertyDouble differentProperty = new HostClassAndPropertyDouble(NON_NULL_CLASS, "otherProp");
        // Not a strict requirement, but we assert that at least one of the differing fields changes the hash code
        assertNotEquals(instanceWithBothNonNull.hashCode(), differentClass.hashCode(), "Different hostClass should affect hashCode");
        assertNotEquals(instanceWithBothNonNull.hashCode(), differentProperty.hashCode(), "Different propertyName should affect hashCode");
    }

    @ParameterizedTest(name = "{index}: hostClass={0}, propertyName={1} → expected={3}")
    @MethodSource("hashCodeBranchProvider")
    void hashCode_BranchCoverage(Class<?> hostClass, String propertyName, int expectedHash, String description) {
        // Arrange
        HostClassAndPropertyDouble subject = new HostClassAndPropertyDouble(hostClass, propertyName);
        // Act
        int actualHash = subject.hashCode();
        // Assert
        assertEquals(expectedHash, actualHash, () -> "Hash code mismatch: " + description);
    }

    @Test
    void hashCode_TwoDistinctObjectsWithIdenticalFields_ShouldBeEqual() {
        HostClassAndPropertyDouble first = new HostClassAndPropertyDouble(String.class, "myProp");
        HostClassAndPropertyDouble second = new HostClassAndPropertyDouble(String.class, "myProp");
        assertEquals(first, second, "Objects with identical fields must be equal");
        assertEquals(first.hashCode(), second.hashCode(), "Equal objects must produce identical hash codes");
    }

    @Test
    void hashCode_DifferentHostClass_ShouldYieldDifferentHash() {
        HostClassAndPropertyDouble base = new HostClassAndPropertyDouble(String.class, "myProp");
        HostClassAndPropertyDouble altered = new HostClassAndPropertyDouble(Integer.class, "myProp");
        assertNotEquals(base, altered, "Objects differing in hostClass should not be equal");
        assertNotEquals(base.hashCode(), altered.hashCode(), "Changing hostClass must affect the hash code");
    }

    @Test
    void hashCode_DifferentPropertyName_ShouldYieldDifferentHash() {
        HostClassAndPropertyDouble base = new HostClassAndPropertyDouble(String.class, "myProp");
        HostClassAndPropertyDouble altered = new HostClassAndPropertyDouble(String.class, "otherProp");
        assertNotEquals(base, altered, "Objects differing in propertyName should not be equal");
        assertNotEquals(base.hashCode(), altered.hashCode(), "Changing propertyName must affect the hash code");
    }
}
