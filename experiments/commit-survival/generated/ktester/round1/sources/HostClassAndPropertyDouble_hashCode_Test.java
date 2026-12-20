package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class HostClassAndPropertyDouble_hashCode_Test {

    /**
     * Utility method that reproduces the algorithm used in {@link HostClassAndPropertyDouble#hashCode()}.
     */
    private int expectedHashCode(Class<?> hostClass, String propertyName) {
        final int prime = 31;
        int result = 1;
        result = prime * result + (hostClass == null ? 0 : hostClass.hashCode());
        result = prime * result + (propertyName == null ? 0 : propertyName.hashCode());
        return result;
    }

    /**
     * Provides test data extracted from the supplied JSON cases.
     *
     * <ul>
     *   <li>Both fields {@code null}</li>
     *   <li>{@code hostClass} {@code null} and a non‑null {@code propertyName}</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> hashCodeProvider() {
        return Stream.of(// group: hashCode - both fields null
        org.junit.jupiter.params.provider.Arguments.of(null, null, "Both fields are null; the method should return the base result (31 * 31) = 961."), // group: hashCode - hostClass null, propertyName non-null
        org.junit.jupiter.params.provider.Arguments.of(null, "myProp", "hostClass is null while propertyName is a regular non‑empty string; " + "hashCode should incorporate only the propertyName hash."));
    }

    @Test
    void hashCode_bothNonNull_matchesManualCalculation() {
        // Both fields are non‑null – typical case
        HostClassAndPropertyDouble underTest = new HostClassAndPropertyDouble(String.class, "myProperty");
        int expected = expectedHashCode(String.class, "myProperty");
        assertEquals(expected, underTest.hashCode(), "hashCode should match the manual calculation when both fields are non‑null");
    }

    @Test
    void hashCode_hostClassNull_matchesManualCalculation() {
        HostClassAndPropertyDouble underTest = new HostClassAndPropertyDouble(null, "myProperty");
        int expected = expectedHashCode(null, "myProperty");
        assertEquals(expected, underTest.hashCode(), "hashCode should handle a null hostClass correctly");
    }

    @Test
    void hashCode_propertyNameNull_matchesManualCalculation() {
        // hostClass non‑null, propertyName null
        HostClassAndPropertyDouble underTest = new HostClassAndPropertyDouble(Integer.class, null);
        int expected = expectedHashCode(Integer.class, null);
        assertEquals(expected, underTest.hashCode(), "hashCode should handle a null propertyName correctly");
    }

    @Test
    void hashCode_bothNull_matchesManualCalculation() {
        HostClassAndPropertyDouble underTest = new HostClassAndPropertyDouble(null, null);
        int expected = expectedHashCode(null, null);
        assertEquals(expected, underTest.hashCode(), "hashCode should handle both fields being null");
    }

    @Test
    void hashCode_equalObjects_haveSameHashCode() {
        HostClassAndPropertyDouble first = new HostClassAndPropertyDouble(Double.class, "size");
        HostClassAndPropertyDouble second = new HostClassAndPropertyDouble(Double.class, "size");
        // The contract of hashCode states that equal objects must have the same hash code
        assertEquals(first, second, "Objects with identical state should be equal");
        assertEquals(first.hashCode(), second.hashCode(), "Equal objects must return the same hashCode");
    }

    @Test
    void hashCode_unequalObjects_mayDiffer() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Long.class, "value");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Long.class, "different");
        // They are not equal, so hash codes are allowed to differ (not required, but we check they are not forced equal)
        assertNotEquals(a, b, "Objects with different propertyName should not be equal");
        // It's possible they collide, but a typical implementation will not; we assert inequality to catch regressions
        assertNotEquals(a.hashCode(), b.hashCode(), "Unequal objects are expected to have different hashCodes in this implementation");
    }

    @ParameterizedTest(name = "[{index}] hostClass={0}, propertyName={1}")
    @MethodSource("hashCodeProvider")
    void hashCode_parameterized_cases(Class<?> hostClass, String propertyName, String description) {
        // Arrange
        HostClassAndPropertyDouble underTest = new HostClassAndPropertyDouble(hostClass, propertyName);
        int expected = expectedHashCode(hostClass, propertyName);
        // Act
        int actual = underTest.hashCode();
        // Assert
        assertEquals(expected, actual, () -> "hashCode mismatch: " + description);
    }
}
