package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /* --------------------------------------------------------------
     *  Public methods of FileSize (extracted)
     * --------------------------------------------------------------
     *  public FileSize(long size)
     *  public long getSize()
     *  public static FileSize valueOf(String fileSizeStr)
     *  public String toString()
     *  public boolean equals(Object o)
     *  public int hashCode()
     * -------------------------------------------------------------- */

    /* --------------------------------------------------------------
     *  Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetSize() {
        FileSize fs = new FileSize(12345L);
        assertEquals(12345L, fs.getSize());
    }

    @Test
    public void testValueOfBytes() {
        FileSize fs = FileSize.valueOf("777");
        assertEquals(777L, fs.getSize());
    }

    @Test
    public void testValueOfKilobytes() {
        FileSize fs = FileSize.valueOf("3 kb");
        assertEquals(3L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfMegabytes() {
        FileSize fs = FileSize.valueOf("5 mb");
        assertEquals(5L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfGigabytes() {
        FileSize fs = FileSize.valueOf("2 gb");
        assertEquals(2L * FileSize.GB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfCaseInsensitiveAndPlural() {
        FileSize fs1 = FileSize.valueOf("4 KBs");
        FileSize fs2 = FileSize.valueOf("4 kB");
        FileSize fs3 = FileSize.valueOf("4 MbS");
        FileSize fs4 = FileSize.valueOf("4 gbS");
        assertEquals(4L * FileSize.KB_COEFFICIENT, fs1.getSize());
        assertEquals(fs1, fs2);
        assertEquals(4L * FileSize.MB_COEFFICIENT, fs3.getSize());
        assertEquals(4L * FileSize.GB_COEFFICIENT, fs4.getSize());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfInvalidString() {
        FileSize.valueOf("invalid");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfUnsupportedUnit() {
        // “tb” is not a recognized unit, pattern will not match -> IllegalArgumentException
        FileSize.valueOf("10 tb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfEmptyString() {
        FileSize.valueOf("");
    }

    @Test(expected = NullPointerException.class)
    public void testValueOfNullString() {
        FileSize.valueOf(null);
    }

    @Test
    public void testToStringZeroBytes() {
        FileSize fs = new FileSize(0L);
        assertEquals("0 Bytes", fs.toString());
    }

    @Test
    public void testToStringLessThanOneKB() {
        FileSize fs = new FileSize(512L);
        assertEquals("512 Bytes", fs.toString());
    }

    @Test
    public void testToStringExactlyOneKB() {
        FileSize fs = new FileSize(FileSize.KB_COEFFICIENT);
        assertEquals("1 KB", fs.toString());
    }

    @Test
    public void testToStringBetweenKBAndMB() {
        FileSize fs = new FileSize(1500L); // 1500 / 1024 = 1 KB (integer division)
        assertEquals("1 KB", fs.toString());
    }

    @Test
    public void testToStringExactlyOneMB() {
        FileSize fs = new FileSize(FileSize.MB_COEFFICIENT);
        assertEquals("1 MB", fs.toString());
    }

    @Test
    public void testToStringBetweenMBAndGB() {
        long size = FileSize.MB_COEFFICIENT + FileSize.KB_COEFFICIENT; // 1 MB + 1 KB
        FileSize fs = new FileSize(size);
        assertEquals("1 MB", fs.toString()); // integer division truncates to MB
    }

    @Test
    public void testToStringExactlyOneGB() {
        FileSize fs = new FileSize(FileSize.GB_COEFFICIENT);
        assertEquals("1 GB", fs.toString());
    }

    @Test
    public void testToStringGreaterThanOneGB() {
        long size = 3L * FileSize.GB_COEFFICIENT + 123L; // 3 GB + some bytes
        FileSize fs = new FileSize(size);
        assertEquals("3 GB", fs.toString());
    }

    @Test
    public void testEqualsAndHashCode() {
        FileSize fs1 = new FileSize(1024L);
        FileSize fs2 = new FileSize(1024L);
        FileSize fs3 = new FileSize(2048L);

        // Reflexive
        assertTrue(fs1.equals(fs1));

        // Symmetric & transitive
        assertTrue(fs1.equals(fs2));
        assertTrue(fs2.equals(fs1));
        assertEquals(fs1.hashCode(), fs2.hashCode());

        // Inequality
        assertFalse(fs1.equals(fs3));
        assertNotEquals(fs1.hashCode(), fs3.hashCode());

        // Comparison with null and different class
        assertFalse(fs1.equals(null));
        assertFalse(fs1.equals("some string"));
    }

    /* --------------------------------------------------------------
     *  Edge‑case tests for overflow (behaviour defined by Java long arithmetic)
     * -------------------------------------------------------------- */
    @Test
    public void testValueOfOverflow() {
        // Using a very large number that will overflow when multiplied by GB coefficient
        String largeNumber = Long.toString(Long.MAX_VALUE / FileSize.GB_COEFFICIENT + 1);
        FileSize fs = FileSize.valueOf(largeNumber + " gb");
        // Expected size is overflowed (negative) due to long multiplication
        long expected = Long.parseLong(largeNumber) * FileSize.GB_COEFFICIENT;
        assertEquals(expected, fs.getSize());
    }
}
