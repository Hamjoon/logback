package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileSize_equals_Test{

    // Shared fixtures
    private FileSize sizeZero;
    private FileSize sizeEightBytes;
    private FileSize sizeEightKB;
    private FileSize sizeEightKBClone;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        sizeZero = new FileSize(0L);
        sizeEightBytes = new FileSize(8L);
        sizeEightKB = new FileSize(8L * FileSize.KB_COEFFICIENT);
        // a different instance with the same logical size as sizeEightKB
        sizeEightKBClone = new FileSize(8L * FileSize.KB_COEFFICIENT);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to release
    }

    @Test
    void equals_isReflexive() {
        assertTrue(sizeEightBytes.equals(sizeEightBytes),
                "An object must be equal to itself");
    }

    @Test
    void equals_returnsFalseWhenComparedWithNull() {
        assertFalse(sizeEightKB.equals(null),
                "equals(null) should return false");
    }

    @Test
    void equals_returnsFalseWhenComparedWithDifferentClass() {
        assertFalse(sizeZero.equals("some string"),
                "equals(Object) must return false for objects of other classes");
    }

    @Test
    void equals_returnsTrueForDifferentInstancesWithSameSize() {
        assertTrue(sizeEightKB.equals(sizeEightKBClone),
                "Different instances with the same internal size should be equal");
        // also verify symmetry
        assertTrue(sizeEightKBClone.equals(sizeEightKB),
                "Equality must be symmetric");
    }

    @Test
    void equals_returnsFalseForDifferentSizes() {
        assertFalse(sizeEightBytes.equals(sizeEightKB),
                "Instances with different sizes must not be equal");
        assertFalse(sizeEightKB.equals(sizeEightBytes),
                "Equality must be symmetric for unequal sizes");
    }

    @Test
    void equals_respectsTransitivity() {
        FileSize a = new FileSize(12345L);
        FileSize b = new FileSize(12345L);
        FileSize c = new FileSize(12345L);

        // a == b and b == c implies a == c
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    void equals_isConsistentAcrossMultipleInvocations() {
        FileSize a = new FileSize(999L);
        FileSize b = new FileSize(999L);
        for (int i = 0; i < 10; i++) {
            assertTrue(a.equals(b), "Equality should be consistent across calls");
        }
    }
}