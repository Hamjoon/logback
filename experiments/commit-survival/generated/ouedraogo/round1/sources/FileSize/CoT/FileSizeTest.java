package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /* -------------------------------------------------
     *  Public methods (including signatures) of FileSize
     * -------------------------------------------------
     * 1. public FileSize(long size)
     * 2. public long getSize()
     * 3. public static FileSize valueOf(String fileSizeStr)
     * 4. public String toString()
     * ------------------------------------------------- */

    /* ------------------------------
     *  Basic functionality tests
     * ------------------------------ */

    @Test
    public void testConstructorAndGetSize() {
        long expected = 12345L;
        FileSize fs = new FileSize(expected);
        assertEquals("getSize() should return the size passed to the constructor", expected, fs.getSize());
    }

    @Test
    public void testValueOfBytes() {
        FileSize fs = FileSize.valueOf("42");
        assertEquals(42L, fs.getSize());
    }

    @Test
    public void testValueOfKB() {
        FileSize fs = FileSize.valueOf("3 kb");
        assertEquals(3L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfKBWithTrailingS() {
        FileSize fs = FileSize.valueOf("7 kbs");
        assertEquals(7L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfMB() {
        FileSize fs = FileSize.valueOf("2 mb");
        assertEquals(2L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfGB() {
        FileSize fs = FileSize.valueOf("1 gb");
        assertEquals(1L * FileSize.GB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfCaseInsensitive() {
        FileSize fs = FileSize.valueOf("5 Mb");
        assertEquals(5L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testToStringBytes() {
        FileSize fs = new FileSize(512);
        assertEquals("512 Bytes", fs.toString());
    }

    @Test
    public void testToStringKB() {
        FileSize fs = new FileSize(3L * FileSize.KB_COEFFICIENT);
        assertEquals("3 KB", fs.toString());
    }

    @Test
    public void testToStringMB() {
        FileSize fs = new FileSize(4L * FileSize.MB_COEFFICIENT);
        assertEquals("4 MB", fs.toString());
    }

    @Test
    public void testToStringGB() {
        FileSize fs = new FileSize(2L * FileSize.GB_COEFFICIENT);
        assertEquals("2 GB", fs.toString());
    }

    /* -----------------------------------------
     *  Edge‑case & exception handling tests
     * ----------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfInvalidFormatThrowsIllegalArgumentException() {
        FileSize.valueOf("not-a-number");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfUnsupportedUnitThrowsIllegalArgumentException() {
        FileSize.valueOf("10 tb");
    }

    @Test(expected = NullPointerException.class)
    public void testValueOfNullThrowsNullPointerException() {
        FileSize.valueOf(null);
    }

    @Test
    public void testValueOfWithExtraSpaces() {
        FileSize fs = FileSize.valueOf("   15    mb   ");
        assertEquals(15L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testToStringZeroBytes() {
        FileSize fs = new FileSize(0);
        assertEquals("0 Bytes", fs.toString());
    }

    @Test
    public void testToStringExactKBBoundary() {
        FileSize fs = new FileSize(FileSize.KB_COEFFICIENT);
        assertEquals("1 KB", fs.toString());
    }

    @Test
    public void testToStringExactMBBoundary() {
        FileSize fs = new FileSize(FileSize.MB_COEFFICIENT);
        assertEquals("1 MB", fs.toString());
    }

    @Test
    public void testToStringExactGBBoundary() {
        FileSize fs = new FileSize(FileSize.GB_COEFFICIENT);
        assertEquals("1 GB", fs.toString());
    }

    @Test
    public void testToStringLargeSize() {
        long size = 5L * FileSize.GB_COEFFICIENT + 123L * FileSize.MB_COEFFICIENT + 456L * FileSize.KB_COEFFICIENT + 789L;
        FileSize fs = new FileSize(size);
        // Since toString() only shows the highest whole unit, it should be "5 GB"
        assertEquals("5 GB", fs.toString());
    }

    @Test
    public void testNegativeSizeToString() {
        FileSize fs = new FileSize(-1024);
        // The implementation does not guard against negative values;
        // it will produce "-1 KB"
        assertEquals("-1 KB", fs.toString());
    }

    @Test
    public void testValueOfMaximumLongWithoutOverflow() {
        // Use a value that stays within the long range after multiplication.
        long len = Long.MAX_VALUE / FileSize.KB_COEFFICIENT;
        FileSize fs = FileSize.valueOf(len + " kb");
        assertEquals(len * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfOverflowResultsInNegativeSize() {
        // This test demonstrates the current behaviour (no overflow handling)
        long len = Long.MAX_VALUE / FileSize.KB_COEFFICIENT + 1; // will overflow when multiplied
        FileSize fs = FileSize.valueOf(len + " kb");
        assertTrue("Overflow should produce a negative size", fs.getSize() < 0);
    }
}
