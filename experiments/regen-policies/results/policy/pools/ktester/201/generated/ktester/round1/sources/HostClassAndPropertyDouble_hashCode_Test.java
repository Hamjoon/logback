package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HostClassAndPropertyDouble_hashCode_Test {

    // Instances used in several tests
    private HostClassAndPropertyDouble bothNull;

    private HostClassAndPropertyDouble hostOnly;

    private HostClassAndPropertyDouble propertyOnly;

    private HostClassAndPropertyDouble bothNonNull;

    private HostClassAndPropertyDouble duplicateOfBothNonNull;

    @BeforeEach
    void setupBeforeEach() {
        bothNull = new HostClassAndPropertyDouble(null, null);
        hostOnly = new HostClassAndPropertyDouble(String.class, null);
        propertyOnly = new HostClassAndPropertyDouble(null, "propName");
        bothNonNull = new HostClassAndPropertyDouble(Integer.class, "myProperty");
        duplicateOfBothNonNull = new HostClassAndPropertyDouble(Integer.class, "myProperty");
    }

    @AfterEach
    void teardownAfterEach() {
        bothNull = null;
        hostOnly = null;
        propertyOnly = null;
        bothNonNull = null;
        duplicateOfBothNonNull = null;
    }

    private static Stream<Arguments> hashCodeProvider() {
        return Stream.of(// Both fields null – expected = 961 (1 → 31 → 961)
        Arguments.of(null, null, 961), // hostClass null, propertyName = "myProp"
        // Expected = 31*31 + "myProp".hashCode()
        Arguments.of(null, "myProp", 31 * 31 + "myProp".hashCode()), // hostClass = String.class, propertyName null
        // Expected = 31 * (31 + String.class.hashCode()) + 0
        Arguments.of(String.class, null, 31 * (31 + String.class.hashCode())), // hostClass = Integer.class, propertyName = "size"
        // Expected = 31 * (31 + Integer.class.hashCode()) + "size".hashCode()
        Arguments.of(Integer.class, "size", 31 * (31 + Integer.class.hashCode()) + "size".hashCode()));
    }

    private static Stream<Arguments> hashCodeNullHostClassProvider() {
        return Stream.of(// both null → 961
        Arguments.of(null, 961), // propertyName = "a" (hash 97) → 31*31 + 97 = 1058
        Arguments.of("a", 31 * 31 + "a".hashCode()), // propertyName = "abc" (hash 96354) → 31*31 + 96354 = 97315
        Arguments.of("abc", 31 * 31 + "abc".hashCode()));
    }

    @Test
    void hashCode_allFieldsNull_returnsExpectedValue() {
        // expected calculation: result = 1; result = 31*1 + 0; result = 31*result + 0 => 961
        int expected = 961;
        assertEquals(expected, bothNull.hashCode(), "hashCode should match the manual calculation when both fields are null");
    }

    @Test
    void hashCode_onlyHostClassNonNull_returnsExpectedValue() {
        // hostClass = String.class
        int hostHash = String.class.hashCode();
        int expected = 31 * (31 * 1 + hostHash) + 0;
        assertEquals(expected, hostOnly.hashCode(), "hashCode should incorporate hostClass hash when propertyName is null");
    }

    @Test
    void hashCode_onlyPropertyNameNonNull_returnsExpectedValue() {
        // propertyName = "propName"
        int propHash = "propName".hashCode();
        int expected = 31 * (31 * 1 + 0) + propHash;
        assertEquals(expected, propertyOnly.hashCode(), "hashCode should incorporate propertyName hash when hostClass is null");
    }

    @Test
    void hashCode_bothFieldsNonNull_returnsExpectedValue() {
        // hostClass = Integer.class, propertyName = "myProperty"
        int hostHash = Integer.class.hashCode();
        int propHash = "myProperty".hashCode();
        int expected = 31 * (31 * 1 + hostHash) + propHash;
        assertEquals(expected, bothNonNull.hashCode(), "hashCode should combine both hostClass and propertyName hashes");
    }

    @Test
    void hashCode_consistency_multipleInvocations() {
        int first = bothNonNull.hashCode();
        int second = bothNonNull.hashCode();
        int third = bothNonNull.hashCode();
        assertEquals(first, second, "hashCode must be consistent across invocations");
        assertEquals(first, third, "hashCode must be consistent across invocations");
    }

    @Test
    void hashCode_equalObjects_haveSameHashCode() {
        assertEquals(bothNonNull, duplicateOfBothNonNull, "Objects with same hostClass and propertyName should be equal");
        assertEquals(bothNonNull.hashCode(), duplicateOfBothNonNull.hashCode(), "Equal objects must have the same hashCode");
    }

    @Test
    void hashCode_unequalObjects_mostLikelyDifferentHashCodes() {
        // Not a strict requirement, but we can verify that different data usually yields different hash codes
        assertNotEquals(hostOnly, propertyOnly, "Objects with different fields should not be equal");
        // It's possible (though unlikely) for hash codes to collide; we only assert they are not equal in this typical case
        assertNotEquals(hostOnly.hashCode(), propertyOnly.hashCode(), "Different objects are expected to have different hash codes");
    }

    /**
     * Test cases belonging to the generic {@code hashCode} group.
     *
     * The expected value is calculated manually using the same algorithm that
     * {@link HostClassAndPropertyDouble#hashCode()} implements.  This mirrors the
     * intent of the original JSON description while remaining independent of any
     * hard‑coded numbers that might become stale.
     */
    @ParameterizedTest(name = "[{index}] hostClass={0}, propertyName={1}")
    @MethodSource("hashCodeProvider")
    void hashCode_parameterized(Class<?> hostClass, String propertyName, Integer expectedFromJson) {
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
        // Manual calculation – identical to the implementation under test
        final int prime = 31;
        int result = 1;
        result = prime * result + (hostClass == null ? 0 : hostClass.hashCode());
        result = prime * result + (propertyName == null ? 0 : propertyName.hashCode());
        // If the JSON supplied an explicit expected value (non‑null), verify it matches.
        // Otherwise we simply assert that the method returns the manually computed value.
        if (expectedFromJson != null) {
            assertEquals(expectedFromJson.intValue(), result, "Manual calculation (based on JSON expected) does not match the algorithm");
        }
        assertEquals(result, instance.hashCode(), "hashCode should equal the manual calculation for the given inputs");
    }

    /**
     * Test cases where the {@code hostClass} is explicitly null.
     *
     * These correspond to the {@code hashCode_nullHostClass} group in the JSON.
     */
    @ParameterizedTest(name = "[{index}] propertyName={1}")
    @MethodSource("hashCodeNullHostClassProvider")
    void hashCode_nullHostClass_parameterized(String propertyName, int expected) {
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(null, propertyName);
        // Manual calculation (hostClass contributes 0)
        final int prime = 31;
        int result = 1;
        // hostClass == null
        result = prime * result + 0;
        result = prime * result + (propertyName == null ? 0 : propertyName.hashCode());
        assertEquals(expected, result, "Manual calculation based on JSON expected value should be correct");
        assertEquals(expected, instance.hashCode(), "hashCode should match the manual calculation when hostClass is null");
    }
}