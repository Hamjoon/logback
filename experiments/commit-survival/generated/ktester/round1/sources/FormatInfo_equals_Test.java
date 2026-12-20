package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormatInfo_equals_Test {

    @Test
    void equals_sameInstance_returnsTrue() {
        // Identity comparison – the same reference must be equal to itself.
        FormatInfo fi = new FormatInfo(1, 2, true, false);
        assertTrue(fi.equals(fi), "An object must be equal to itself");
    }

    @Test
    void equals_null_returnsFalse() {
        // Null argument must yield false.
        FormatInfo fi = new FormatInfo(1, 2, true, false);
        assertFalse(fi.equals(null), "An object must not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        // Objects of a different runtime class must not be equal.
        FormatInfo fi = new FormatInfo(1, 2, true, false);
        String other = "not a FormatInfo";
        assertFalse(fi.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    void equals_allFieldsMatch_returnsTrue() {
        // Two distinct objects with the same non‑default field values must be equal.
        FormatInfo a = new FormatInfo(5, 10, false, true);
        FormatInfo b = new FormatInfo(5, 10, false, true);
        assertTrue(a.equals(b), "Objects with identical field values must be equal");
        // Symmetry check
        assertTrue(b.equals(a), "Equality must be symmetric");
    }

    @Test
    void equals_minDiffers_returnsFalse() {
        FormatInfo a = new FormatInfo(5, 10, false, true);
        FormatInfo b = new FormatInfo(6, 10, false, true);
        assertFalse(a.equals(b), "Objects differing in 'min' must not be equal");
    }

    @Test
    void equals_maxDiffers_returnsFalse() {
        FormatInfo a = new FormatInfo(5, 10, false, true);
        FormatInfo b = new FormatInfo(5, 11, false, true);
        assertFalse(a.equals(b), "Objects differing in 'max' must not be equal");
    }

    @Test
    void equals_leftPadDiffers_returnsFalse() {
        FormatInfo a = new FormatInfo(5, 10, true, true);
        FormatInfo b = new FormatInfo(5, 10, false, true);
        assertFalse(a.equals(b), "Objects differing in 'leftPad' must not be equal");
    }

    @Test
    void equals_leftTruncateDiffers_returnsFalse() {
        FormatInfo a = new FormatInfo(5, 10, true, false);
        FormatInfo b = new FormatInfo(5, 10, true, true);
        assertFalse(a.equals(b), "Objects differing in 'leftTruncate' must not be equal");
    }

    @Test
    void equals_defaultConstructor_equality() {
        // Default constructor sets min = Integer.MIN_VALUE, max = Integer.MAX_VALUE,
        // leftPad = true, leftTruncate = true.
        FormatInfo a = new FormatInfo();
        FormatInfo b = new FormatInfo();
        assertTrue(a.equals(b), "Two default‑constructed instances must be equal");
        // Symmetry check
        assertTrue(b.equals(a), "Equality must be symmetric");
    }

    @Test
    void equals_defaultAndCustomDiffer_returnsFalse() {
        // uses default values
        FormatInfo defaultInfo = new FormatInfo();
        FormatInfo customInfo = new FormatInfo(0, 0, false, false);
        assertFalse(defaultInfo.equals(customInfo), "Default and custom instances must not be equal");
    }

    @Test
    void equals_subclassInstance_returnsTrue() {
        // An anonymous subclass does not add state; equality should still hold.
        FormatInfo base = new FormatInfo(3, 7, true, false);
        FormatInfo sub = new FormatInfo(3, 7, true, false) {
        };
        assertTrue(base.equals(sub), "Subclass instance with identical fields must be equal");
        assertTrue(sub.equals(base), "Equality must be symmetric with subclass instance");
    }

    @Test
    void equals_extremeValues_returnsTrue() {
        // Use Integer.MAX_VALUE for min and Integer.MIN_VALUE for max – values are
        // unconventional but still valid for the equality logic.
        FormatInfo a = new FormatInfo();
        a.setMin(Integer.MAX_VALUE);
        a.setMax(Integer.MIN_VALUE);
        a.setLeftPad(false);
        a.setLeftTruncate(true);
        FormatInfo b = new FormatInfo();
        b.setMin(Integer.MAX_VALUE);
        b.setMax(Integer.MIN_VALUE);
        b.setLeftPad(false);
        b.setLeftTruncate(true);
        assertTrue(a.equals(b), "Objects with identical extreme values must be equal");
        assertTrue(b.equals(a), "Equality must be symmetric for extreme values");
    }
}
