package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /*** 1. List of public methods (including constructor) ***/
    // public FileSize(long size)
    // public long getSize()
    // public static FileSize valueOf(String fileSizeStr)
    // public String toString()
    // public boolean equals(Object o)
    // public int hashCode()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testConstructorAndGetSize() {
        FileSize fs = new FileSize(12345L);
        assertEquals(12345L, fs.getSize());
    }

    @Test
    public void testValueOfBytes() {
        FileSize fs = FileSize.valueOf("42");
        assertEquals(42L, fs.getSize());
    }

    @Test
    public void testValueOfKilobytes() {
        FileSize fs = FileSize.valueOf("2 kb");
        assertEquals(2L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfKilobytesPluralUpperCase() {
        FileSize fs = FileSize.valueOf("5 KBS");
        assertEquals(5L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfMegabytes() {
        FileSize fs = FileSize.valueOf("3 mb");
        assertEquals(3L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfGigabytes() {
        FileSize fs = FileSize.valueOf("1 gb");
        assertEquals(1L * FileSize.GB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testToStringBytes() {
        FileSize fs = new FileSize(512L);
        assertEquals("512 Bytes", fs.toString());
    }

    @Test
    public void testToStringKilobytes() {
        FileSize fs = new FileSize(2L * FileSize.KB_COEFFICIENT);
        assertEquals("2 KB", fs.toString());
    }

    @Test
    public void testToStringMegabytes() {
        FileSize fs = new FileSize(3L * FileSize.MB_COEFFICIENT);
        assertEquals("3 MB", fs.toString());
    }

    @Test
    public void testToStringGigabytes() {
        FileSize fs = new FileSize(4L * FileSize.GB_COEFFICIENT);
        assertEquals("4 GB", fs.toString());
    }

    @Test
    public void testEqualsAndHashCode_SameObject() {
        FileSize fs = new FileSize(1024L);
        assertTrue(fs.equals(fs));
        assertEquals(fs.hashCode(), fs.hashCode());
    }

    @Test
    public void testEqualsAndHashCode_EqualObjects() {
        FileSize a = new FileSize(2048L);
        FileSize b = new FileSize(2048L);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_DifferentSize() {
        FileSize a = new FileSize(1024L);
        FileSize b = new FileSize(2048L);
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_Null() {
        FileSize fs = new FileSize(123L);
        assertFalse(fs.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        FileSize fs = new FileSize(123L);
        String other = "not a FileSize";
        assertFalse(fs.equals(other));
    }

    /*** 3. Edge‑case & exception handling tests ***/

    @Test(expected = IllegalArgumentException.class)
    public void testValueOf_InvalidFormat_EmptyString() {
        FileSize.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOf_InvalidFormat_NonNumeric() {
        FileSize.valueOf("abc mb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOf_InvalidFormat_UnknownUnit() {
        FileSize.valueOf("10 tb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOf_InvalidFormat_MissingNumber() {
        FileSize.valueOf("kb");
    }

    @Test(expected = NullPointerException.class)
    public void testValueOf_NullArgument() {
        FileSize.valueOf(null);
    }

    @Test
    public void testToString_BoundaryJustBelowKB() {
        FileSize fs = new FileSize(FileSize.KB_COEFFICIENT - 1);
        assertEquals((FileSize.KB_COEFFICIENT - 1) + " Bytes", fs.toString());
    }

    @Test
    public void testToString_BoundaryExactlyKB() {
        FileSize fs = new FileSize(FileSize.KB_COEFFICIENT);
        assertEquals("1 KB", fs.toString());
    }

    @Test
    public void testToString_BoundaryJustBelowMB() {
        FileSize fs = new FileSize(FileSize.MB_COEFFICIENT - 1);
        assertEquals(((FileSize.MB_COEFFICIENT - 1) / FileSize.KB_COEFFICIENT) + " KB", fs.toString());
    }

    @Test
    public void testToString_BoundaryExactlyMB() {
        FileSize fs = new FileSize(FileSize.MB_COEFFICIENT);
        assertEquals("1 MB", fs.toString());
    }

    @Test
    public void testToString_BoundaryJustBelowGB() {
        FileSize fs = new FileSize(FileSize.GB_COEFFICIENT - 1);
        assertEquals(((FileSize.GB_COEFFICIENT - 1) / FileSize.MB_COEFFICIENT) + " MB", fs.toString());
    }

    @Test
    public void testToString_BoundaryExactlyGB() {
        FileSize fs = new FileSize(FileSize.GB_COEFFICIENT);
        assertEquals("1 GB", fs.toString());
    }

    @Test
    public void testValueOf_WhitespaceVariations() {
        FileSize fs = FileSize.valueOf("   7    Mb   ");
        assertEquals(7L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOf_LargeNumber_NoOverflowCheck() {
        // This test confirms the current implementation's behavior (wrap‑around) for overflow.
        // 2^63‑1 / KB_COEFFICIENT + 1 will overflow when multiplied by KB_COEFFICIENT.
        long large = Long.MAX_VALUE / FileSize.KB_COEFFICIENT + 1;
        FileSize fs = FileSize.valueOf(large + " kb");
        // Expected result is the overflowed long value.
        long expected = large * FileSize.KB_COEFFICIENT; // overflow occurs here
        assertEquals(expected, fs.getSize());
    }
}
