package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormatInfo_equals_Test {

    // Instances used across tests
    private FormatInfo defaultInfo;

    private FormatInfo sameAsDefault;

    private FormatInfo differentMin;

    private FormatInfo differentMax;

    private FormatInfo differentLeftPad;

    private FormatInfo differentLeftTruncate;

    // differs in every field
    private FormatInfo diffAll;

    @BeforeEach
    void setupBeforeEach() {
        // defaultInfo uses the no‑arg constructor (all defaults)
        defaultInfo = new FormatInfo();
        // an object with exactly the same field values as defaultInfo
        sameAsDefault = new FormatInfo();
        // objects that differ by a single field
        // min changed
        differentMin = new FormatInfo(5, Integer.MAX_VALUE, true, true);
        // max changed
        differentMax = new FormatInfo(Integer.MIN_VALUE, 10, true, true);
        differentLeftPad = new FormatInfo(Integer.MIN_VALUE, Integer.MAX_VALUE, false, // leftPad changed
        true);
        differentLeftTruncate = new FormatInfo(Integer.MIN_VALUE, Integer.MAX_VALUE, true, // leftTruncate changed
        false);
        // object that differs in *all* fields
        diffAll = new FormatInfo(7, 99, false, false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        defaultInfo = null;
        sameAsDefault = null;
        differentMin = null;
        differentMax = null;
        differentLeftPad = null;
        differentLeftTruncate = null;
        diffAll = null;
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(defaultInfo.equals(defaultInfo), "An object must be equal to itself");
    }

    @Test
    void equals_nullObject_returnsFalse() {
        assertFalse(defaultInfo.equals(null), "Comparing with null must return false");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        assertFalse(defaultInfo.equals("some string"), "Comparing with an unrelated class must return false");
    }

    @Test
    void equals_allFieldsEqual_returnsTrue() {
        assertTrue(defaultInfo.equals(sameAsDefault), "Two FormatInfo objects with identical field values must be equal");
    }

    @Test
    void equals_differentMin_returnsFalse() {
        assertFalse(defaultInfo.equals(differentMin), "Objects differing in 'min' must not be equal");
    }

    @Test
    void equals_differentMax_returnsFalse() {
        assertFalse(defaultInfo.equals(differentMax), "Objects differing in 'max' must not be equal");
    }

    @Test
    void equals_differentLeftPad_returnsFalse() {
        assertFalse(defaultInfo.equals(differentLeftPad), "Objects differing in 'leftPad' must not be equal");
    }

    @Test
    void equals_differentLeftTruncate_returnsFalse() {
        assertFalse(defaultInfo.equals(differentLeftTruncate), "Objects differing in 'leftTruncate' must not be equal");
    }

    /**
     * equalsMultipleDifferences
     */
    @Test
    void equals_multipleDifferences_returnsFalse() {
        assertFalse(defaultInfo.equals(diffAll), "When all fields differ, equals must return false");
    }
}
