package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileSize_equals_Test {

    // Instances used in the tests
    private FileSize sizeEight;

    private FileSize sizeEightCopy;

    private FileSize sizeNine;

    private Object someOtherObject;

    @BeforeEach
    void setupBeforeEach() {
        sizeEight = new FileSize(8L);
        // same logical size, different instance
        sizeEightCopy = new FileSize(8L);
        sizeNine = new FileSize(9L);
        // different class
        someOtherObject = new Object();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the garbage collector and makes the test intent clear
        sizeEight = null;
        sizeEightCopy = null;
        sizeNine = null;
        someOtherObject = null;
    }

    private static Stream<Arguments> providePrimaryEqualsCases() {
        // Build the objects once – they are immutable, so sharing is safe.
        FileSize oneMb = FileSize.valueOf("1MB");
        FileSize twoMb = FileSize.valueOf("2MB");
        Object otherClassInstance = new Object();
        return Stream.of(// sameInstance
        Arguments.of("Same instance (this == o) must return true.", oneMb, oneMb, true), // same logical size, distinct instances
        Arguments.of("Two distinct FileSize instances representing the same size must be equal.", oneMb, FileSize.valueOf("1MB"), true), // different sizes
        Arguments.of("Two FileSize objects with different sizes must not be equal.", oneMb, twoMb, false), // null comparison
        Arguments.of("Passing null to equals must return false.", oneMb, null, false), // different class
        Arguments.of("An object of a different class must cause equals to return false.", oneMb, otherClassInstance, false));
    }

    private static Stream<Arguments> provideAdditionalEqualsCases() {
        // Base instances
        FileSize oneMb = FileSize.valueOf("1MB");
        FileSize oneGb = FileSize.valueOf("1GB");
        FileSize zeroKb = FileSize.valueOf("0KB");
        // bytes, no unit
        FileSize zeroByte = FileSize.valueOf("0");
        FileSize oneGbFromMb = FileSize.valueOf("1024MB");
        FileSize oneMbFromKb = FileSize.valueOf("1024KB");
        // Subclass instance with same size as 1MB
        FileSize subclassSameSize = new FileSize(oneMb.getSize()) {
        };
        return Stream.of(// Different unit strings but same size
        Arguments.of("Equality must hold when the two instances represent the same size using different unit strings (1 MB == 1024 KB).", oneMb, oneMbFromKb, true), // Zero size equality (different textual representations)
        Arguments.of("Two FileSize objects both representing a size of zero must be equal.", zeroKb, zeroByte, true), // Large unit conversion (1 GB == 1024 MB)
        Arguments.of("Equality across larger units: 1 GB should be equal to 1024 MB.", oneGb, oneGbFromMb, true), // Clearly different sizes
        Arguments.of("Instances with clearly different sizes (1 GB vs 1 MB) must not be equal.", oneGb, oneMb, false), // Subclass instance – must be false because getClass() differs
        Arguments.of("Even if a subclass instance holds the same logical size, equals must return false because getClass() differs.", oneMb, subclassSameSize, false));
    }

    @Test
    void equalsShouldBeReflexive() {
        assertTrue(sizeEight.equals(sizeEight), "An object must be equal to itself (reflexive property).");
    }

    @Test
    void equalsShouldReturnFalseWhenComparedWithNull() {
        assertFalse(sizeEight.equals(null), "Comparing with null must return false.");
    }

    @Test
    void equalsShouldReturnFalseWhenComparedWithDifferentClass() {
        assertFalse(sizeEight.equals(someOtherObject), "Objects of different classes must not be considered equal.");
    }

    @Test
    void equalsShouldReturnFalseWhenSizesDiffer() {
        assertFalse(sizeEight.equals(sizeNine), "FileSize objects with different sizes must not be equal.");
    }

    @Test
    void equalsShouldReturnTrueForDifferentInstancesWithSameSize() {
        assertTrue(sizeEight.equals(sizeEightCopy), "Different FileSize instances with the same logical size must be equal.");
        // also verify symmetry
        assertTrue(sizeEightCopy.equals(sizeEight), "Equality must be symmetric.");
    }

    @Test
    void equalsShouldBeConsistentAcrossMultipleInvocations() {
        // Repeated calls should yield the same result
        for (int i = 0; i < 5; i++) {
            assertTrue(sizeEight.equals(sizeEightCopy), "Equality must be consistent across multiple invocations.");
        }
    }

    /**
     * Primary group: basic scenarios (same instance, same size via valueOf,
     * different size, null, different class).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("providePrimaryEqualsCases")
    void equalsPrimaryGroup(String description, FileSize subject, Object other, boolean expected) {
        assertEquals(expected, subject.equals(other), description);
    }

    /**
     * Additional group: unit conversion edge cases, zero size, large units,
     * and subclass handling.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideAdditionalEqualsCases")
    void equalsAdditionalGroup(String description, FileSize subject, Object other, boolean expected) {
        assertEquals(expected, subject.equals(other), description);
    }
}
