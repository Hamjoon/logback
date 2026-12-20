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
        // Arrange: create FileSize instances with various sizes
        FileSize sizeA = new FileSize(0L);
        FileSize sizeB = new FileSize(0L);
        FileSize sizeC = new FileSize(123456789L);
        FileSize sizeD = new FileSize(123456789L);
        FileSize sizeE = new FileSize(-42L);

        // Act & Assert: hashCode must be based solely on the internal 'size' field
        // 1. Same size → same hashCode
        assertEquals("Hash codes for equal sizes should be equal", sizeA.hashCode(), sizeB.hashCode());
        assertEquals("Hash codes for equal sizes should be equal", sizeC.hashCode(), sizeD.hashCode());

        // 2. Different size → likely different hashCode (not a strict requirement, but we check inequality)
        assertNotEquals("Hash codes for different sizes should differ", sizeA.hashCode(), sizeC.hashCode());
        assertNotEquals("Hash codes for different sizes should differ", sizeC.hashCode(), sizeE.hashCode());

        // 3. Verify the exact contract implementation: Objects.hashCode(size)
        int expectedZero = Objects.hashCode(Long.valueOf(0L));
        int expectedPositive = Objects.hashCode(Long.valueOf(123456789L));
        int expectedNegative = Objects.hashCode(Long.valueOf(-42L));

        assertEquals("Hash code must match Objects.hashCode(size) for zero", expectedZero, sizeA.hashCode());
        assertEquals("Hash code must match Objects.hashCode(size) for positive value", expectedPositive, sizeC.hashCode());
        assertEquals("Hash code must match Objects.hashCode(size) for negative value", expectedNegative, sizeE.hashCode());
    }
}
