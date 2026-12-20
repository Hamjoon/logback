package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /* ---------------------------------------------------------------------- */
    /*  List of public methods (including signatures)                         */
    /* ---------------------------------------------------------------------- */
    // public FileSize(long size)
    // public long getSize()
    // public static FileSize valueOf(String fileSizeStr)
    // public String toString()
    // public boolean equals(Object o)
    // public int hashCode()

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetSize() {
        long expected = 12345L;
        FileSize fs = new FileSize(expected);
        assertEquals("getSize() should return the size passed to the constructor", expected, fs.getSize());
    }

    @Test
    public void testValueOfBytes_NoUnit() {
        FileSize fs = FileSize.valueOf("42");
        assertEquals(42L, fs.getSize());
    }

    @Test
    public void testValueOfKilobytes_SingularAndPlural() {
        FileSize fs1 = FileSize.valueOf("2kb");
        FileSize fs2 = FileSize.valueOf("2kbs");
        long expected = 2L * FileSize.KB_COEFFICIENT;
        assertEquals(expected, fs1.getSize());
        assertEquals(expected, fs2.getSize());
    }

    @Test
    public void testValueOfMegabytes_CaseInsensitive() {
        FileSize fs = FileSize.valueOf("3Mb");
        long expected = 3L * FileSize.MB_COEFFICIENT;
        assertEquals(expected, fs.getSize());
    }

    @Test
    public void testValueOfGigabytes_WithSpacesBetweenNumberAndUnit() {
        FileSize fs = FileSize.valueOf("4   gb");
        long expected = 4L * FileSize.GB_COEFFICIENT;
        assertEquals(expected, fs.getSize());
    }

    @Test
    public void testToString_Bytes() {
        FileSize fs = new FileSize(500L); // less than 1 KB
        assertEquals("500 Bytes", fs.toString());
    }

    @Test
    public void testToString_Kilobytes() {
        FileSize fs = new FileSize(5L * FileSize.KB_COEFFICIENT); // exactly 5 KB
        assertEquals("5 KB", fs.toString());
    }

    @Test
    public void testToString_Megabytes() {
        FileSize fs = new FileSize(7L * FileSize.MB_COEFFICIENT + 123L); // >1 MB, <1 GB
        assertEquals("7 MB", fs.toString());
    }

    @Test
    public void testToString_Gigabytes() {
        FileSize fs = new FileSize(2L * FileSize.GB_COEFFICIENT);
        assertEquals("2 GB", fs.toString());
    }

    @Test
    public void testEqualsAndHashCode() {
        FileSize a = new FileSize(1024L);
        FileSize b = new FileSize(1024L);
        FileSize c = new FileSize(2048L);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertFalse(a.equals(null));
        assertFalse(a.equals("not a FileSize"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case and exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testValueOf_ZeroSize() {
        FileSize fs = FileSize.valueOf("0 mb");
        assertEquals(0L, fs.getSize());
        assertEquals("0 Bytes", fs.toString());
    }

    @Test
    public void testValueOf_LeadingAndTrailingSpaces_ShouldFail() {
        // The regex does NOT allow leading/trailing whitespace.
        try {
            FileSize.valueOf(" 10kb");
            fail("Expected IllegalArgumentException for leading space");
        } catch (IllegalArgumentException e) {
            // expected
        }

        try {
            FileSize.valueOf("10kb ");
            fail("Expected IllegalArgumentException for trailing space");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOf_InvalidFormat_NonNumeric() {
        FileSize.valueOf("abc");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOf_InvalidFormat_UnknownUnit() {
        FileSize.valueOf("10tb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOf_EmptyString() {
        FileSize.valueOf("");
    }

    @Test
    public void testValueOf_NegativeNumber_ShouldParse() {
        // The pattern accepts a leading '-'? No – pattern only allows [0-9]+, so negative numbers are illegal.
        try {
            FileSize.valueOf("-5kb");
            fail("Expected IllegalArgumentException for negative number");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testValueOf_OverflowBehaviour() {
        //  Long.MAX_VALUE / KB_COEFFICIENT + 1  => overflow when multiplied by KB_COEFFICIENT
        long tooBig = Long.MAX_VALUE / FileSize.KB_COEFFICIENT + 1;
        FileSize fs = FileSize.valueOf(tooBig + "kb");
        // The overflow will wrap around to a negative value (Java's long arithmetic)
        assertTrue("Overflow should produce a negative size", fs.getSize() < 0);
    }

    @Test
    public void testHashCode_Consistency() {
        FileSize fs = new FileSize(12345L);
        int first = fs.hashCode();
        int second = fs.hashCode();
        assertEquals(first, second);
    }
}
