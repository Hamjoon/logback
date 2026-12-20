package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    // ------------------------------------------------------------------------
    // Constructor & getSize()
    // ------------------------------------------------------------------------
    @Test
    public void testConstructorAndGetSize() {
        long[] testValues = {0L, 1L, 1024L, 123456789L, -42L};
        for (long v : testValues) {
            FileSize fs = new FileSize(v);
            assertEquals("getSize should return the value passed to the constructor", v, fs.getSize());
        }
    }

    // ------------------------------------------------------------------------
    // valueOf() – valid inputs
    // ------------------------------------------------------------------------
    @Test
    public void testValueOfBytes() {
        FileSize fs = FileSize.valueOf("123");
        assertEquals(123L, fs.getSize());
    }

    @Test
    public void testValueOfKilobytesVariousForms() {
        // simple space
        assertEquals(1L * FileSize.KB_COEFFICIENT, FileSize.valueOf("1 kb").getSize());
        // no space
        assertEquals(5L * FileSize.KB_COEFFICIENT, FileSize.valueOf("5kb").getSize());
        // upper‑case letters
        assertEquals(10L * FileSize.KB_COEFFICIENT, FileSize.valueOf("10KB").getSize());
        // plural form with trailing 's'
        assertEquals(2L * FileSize.KB_COEFFICIENT, FileSize.valueOf("2 kbs").getSize());
        // mixed case and extra spaces between number and unit
        assertEquals(3L * FileSize.KB_COEFFICIENT, FileSize.valueOf("3   Mb").getSize()); // actually MB – see next test
    }

    @Test
    public void testValueOfMegabytesVariousForms() {
        assertEquals(1L * FileSize.MB_COEFFICIENT, FileSize.valueOf("1 mb").getSize());
        assertEquals(7L * FileSize.MB_COEFFICIENT, FileSize.valueOf("7MB").getSize());
        assertEquals(4L * FileSize.MB_COEFFICIENT, FileSize.valueOf("4 mbs").getSize());
    }

    @Test
    public void testValueOfGigabytesVariousForms() {
        assertEquals(1L * FileSize.GB_COEFFICIENT, FileSize.valueOf("1 gb").getSize());
        assertEquals(3L * FileSize.GB_COEFFICIENT, FileSize.valueOf("3GB").getSize());
        assertEquals(2L * FileSize.GB_COEFFICIENT, FileSize.valueOf("2 gbs").getSize());
    }

    @Test
    public void testValueOfZeroAndLargeNumbers() {
        assertEquals(0L, FileSize.valueOf("0").getSize());
        assertEquals(0L * FileSize.KB_COEFFICIENT, FileSize.valueOf("0 kb").getSize());

        long huge = Long.MAX_VALUE / FileSize.GB_COEFFICIENT; // avoid overflow
        long expected = huge * FileSize.GB_COEFFICIENT;
        assertEquals(expected, FileSize.valueOf(huge + " gb").getSize());
    }

    // ------------------------------------------------------------------------
    // valueOf() – invalid inputs
    // ------------------------------------------------------------------------
    @Test
    public void testValueOfInvalidFormatThrowsIllegalArgumentException() {
        String[] invalidInputs = {
                "",               // empty string
                "   ",            // only blanks
                "abc",            // non‑numeric
                "10 tb",          // unsupported unit
                "10k",            // incomplete unit
                "10.5 kb",        // decimal not allowed
                "kb 10",          // wrong order
                "10 kb extra",    // extra trailing characters
                "10 kb s",        // stray characters after unit
        };

        for (String input : invalidInputs) {
            try {
                FileSize.valueOf(input);
                fail("Expected IllegalArgumentException for input: [" + input + "]");
            } catch (IllegalArgumentException e) {
                // expected
                assertThat(e.getMessage(), containsString("String value"));
            }
        }
    }

    @Test(expected = NullPointerException.class)
    public void testValueOfNullThrowsNullPointerException() {
        FileSize.valueOf(null);
    }

    // ------------------------------------------------------------------------
    // toString() – various ranges
    // ------------------------------------------------------------------------
    @Test
    public void testToStringBytes() {
        assertEquals("0 Bytes", new FileSize(0L).toString());
        assertEquals("1 Bytes", new FileSize(1L).toString());
        assertEquals("1023 Bytes", new FileSize(1023L).toString());
    }

    @Test
    public void testToStringKilobytes() {
        // exactly 1 KB
        assertEquals("1 KB", new FileSize(FileSize.KB_COEFFICIENT).toString());

        // size not an exact multiple – integer division floors
        assertEquals("1 KB", new FileSize(FileSize.KB_COEFFICIENT + 500).toString());

        // multiple KB but less than 1 MB
        assertEquals("123 KB", new FileSize(123L * FileSize.KB_COEFFICIENT).toString());
    }

    @Test
    public void testToStringMegabytes() {
        // exactly 1 MB
        assertEquals("1 MB", new FileSize(FileSize.MB_COEFFICIENT).toString());

        // 2 MB + some extra KB – floors to 2 MB
        long size = 2L * FileSize.MB_COEFFICIENT + 500L * FileSize.KB_COEFFICIENT;
        assertEquals("2 MB", new FileSize(size).toString());

        // many MB but still below 1 GB
        assertEquals("123 MB", new FileSize(123L * FileSize.MB_COEFFICIENT).toString());
    }

    @Test
    public void testToStringGigabytes() {
        // exactly 1 GB
        assertEquals("1 GB", new FileSize(FileSize.GB_COEFFICIENT).toString());

        // 3 GB + extra MB – floors to 3 GB
        long size = 3L * FileSize.GB_COEFFICIENT + 200L * FileSize.MB_COEFFICIENT;
        assertEquals("3 GB", new FileSize(size).toString());

        // large GB value
        assertEquals("42 GB", new FileSize(42L * FileSize.GB_COEFFICIENT).toString());
    }

    @Test
    public void testToStringNegativeValues() {
        // Although negative sizes are not typical, the implementation will still format them
        assertEquals("-1 Bytes", new FileSize(-1L).toString());
        assertEquals("-1 KB", new FileSize(-FileSize.KB_COEFFICIENT).toString());
        assertEquals("-1 MB", new FileSize(-FileSize.MB_COEFFICIENT).toString());
        assertEquals("-1 GB", new FileSize(-FileSize.GB_COEFFICIENT).toString());
    }
}
