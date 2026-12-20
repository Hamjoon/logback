package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Tests for {@link FileSize#hashCode()}.
 */
public class FileSize_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Arrange: create FileSize instances with different sizes
        FileSize sizeZero = new FileSize(0L);
        FileSize sizePositive = new FileSize(123456789L);
        FileSize sizeNegative = new FileSize(-987654321L);
        FileSize sizeDuplicate = new FileSize(123456789L); // same logical size as sizePositive

        // Act & Assert: hashCode must be based solely on the internal 'size' field
        // Expected hash code is Objects.hashCode(Long.valueOf(<size>))
        assertEquals(Objects.hashCode(Long.valueOf(0L)), sizeZero.hashCode());
        assertEquals(Objects.hashCode(Long.valueOf(123456789L)), sizePositive.hashCode());
        assertEquals(Objects.hashCode(Long.valueOf(-987654321L)), sizeNegative.hashCode());

        // Two FileSize objects with the same size must have identical hash codes
        assertEquals(sizePositive.hashCode(), sizeDuplicate.hashCode());

        // Different sizes should (very likely) produce different hash codes
        // This is not a strict requirement of hashCode, but for primitive long values
        // the resulting Long hash codes are distinct for the chosen test data.
        assertNotEquals(sizeZero.hashCode(), sizePositive.hashCode());
        assertNotEquals(sizeZero.hashCode(), sizeNegative.hashCode());
        assertNotEquals(sizePositive.hashCode(), sizeNegative.hashCode());
    }
}
