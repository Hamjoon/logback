package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileSize_hashCode_Test{

    /* --------------------------------------------------------------------- */
    /*  Test fixtures                                                       */
    /* --------------------------------------------------------------------- */

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for FileSize hashCode tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for hashCode()                                                */
    /* --------------------------------------------------------------------- */

    @Test
    void hashCode_isConsistentWithEquals() {
        // given
        FileSize fs1 = new FileSize(1024L);
        FileSize fs2 = new FileSize(1024L);
        FileSize fs3 = new FileSize(2048L);

        // then
        // equal objects must have equal hash codes
        assertEquals(fs1, fs2, "Objects with same size should be equal");
        assertEquals(fs1.hashCode(), fs2.hashCode(),
                "Equal objects must return the same hash code");

        // different objects may have different hash codes (not required but expected)
        assertNotEquals(fs1, fs3, "Objects with different size should not be equal");
        // It's acceptable if hash codes collide, but a simple inequality check makes the test stronger
        assertNotEquals(fs1.hashCode(), fs3.hashCode(),
                "Objects with different size are expected to have different hash codes");
    }

    @Test
    void hashCode_isStableAcrossInvocations() {
        // given
        FileSize fs = new FileSize(12345L);
        int firstHash = fs.hashCode();

        // when / then
        for (int i = 0; i < 5; i++) {
            assertEquals(firstHash, fs.hashCode(),
                    "hashCode should return the same value on repeated calls");
        }
    }

    @Test
    void hashCode_handlesZeroAndNegativeSizes() {
        // zero size
        FileSize zero = new FileSize(0L);
        assertEquals(Objects.hashCode(0L), zero.hashCode(),
                "hashCode for zero size must match Objects.hashCode(0L)");

        // negative size (even though negative sizes are not typical, the method should still work)
        FileSize negative = new FileSize(-42L);
        assertEquals(Objects.hashCode(-42L), negative.hashCode(),
                "hashCode must correctly handle negative size values");
    }
}