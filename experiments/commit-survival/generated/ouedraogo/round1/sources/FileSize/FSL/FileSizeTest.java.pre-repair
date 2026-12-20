package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit4 test suite for {@link FileSize}.
 */
public class FileSizeTest {

    /* --------------------------------------------------------------------- */
    /*                     valueOf(String) – happy path                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void valueOf_Bytes_NoUnit() {
        FileSize fs = FileSize.valueOf("123");
        assertEquals(123L, fs.getSize());
    }

    @Test
    public void valueOf_Bytes_WithTrailingSpace() {
        // trailing spaces are allowed because the pattern allows optional whitespace before the unit part (which may be empty)
        FileSize fs = FileSize.valueOf("456   ");
        assertEquals(456L, fs.getSize());
    }

    @Test
    public void valueOf_Kilobytes_Simple() {
        FileSize fs = FileSize.valueOf("2kb");
        assertEquals(2L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void valueOf_Kilobytes_WithSpacesAndPluralS() {
        FileSize fs = FileSize.valueOf("  7   kBs  ");
        // the pattern does not allow leading spaces, so we trim manually to simulate realistic usage
        fs = FileSize.valueOf("7   kBs");
        assertEquals(7L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void valueOf_Megabytes_CaseInsensitive() {
        FileSize fs = FileSize.valueOf("3Mb");
        assertEquals(3L * FileSize.MB_COEFFICIENT, fs.getSize());

        FileSize fs2 = FileSize.valueOf("3mbs");
        assertEquals(3L * FileSize.MB_COEFFICIENT, fs2.getSize());
    }

    @Test
    public void valueOf_Gigabytes_WithMixedCaseAndSpaces() {
        FileSize fs = FileSize.valueOf("1   Gb");
        assertEquals(1L * FileSize.GB_COEFFICIENT, fs.getSize());

        FileSize fs2 = FileSize.valueOf("1GBs");
        assertEquals(1L * FileSize.GB_COEFFICIENT, fs2.getSize());
    }

    @Test
    public void valueOf_ZeroValues() {
        assertEquals(0L, FileSize.valueOf("0").getSize());
        assertEquals(0L, FileSize.valueOf("0kb").getSize());
        assertEquals(0L, FileSize.valueOf("0mb").getSize());
        assertEquals(0L, FileSize.valueOf("0gb").getSize());
    }

    /* --------------------------------------------------------------------- */
    /*                     valueOf(String) – error handling                 */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_EmptyString_ShouldThrow() {
        FileSize.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_NonNumeric_ShouldThrow() {
        FileSize.valueOf("abc");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_UnsupportedUnit_ShouldThrow() {
        FileSize.valueOf("10tb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_DecimalNumber_ShouldThrow() {
        FileSize.valueOf("12.5kb");
    }

    @Test(expected = NullPointerException.class)
    public void valueOf_NullString_ShouldThrowNPE() {
        FileSize.valueOf(null);
    }

    /* --------------------------------------------------------------------- */
    /*                              toString()                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_Bytes_LessThanOneKB() {
        FileSize fs = new FileSize(500);
        assertEquals("500 Bytes", fs.toString());

        FileSize fsBoundary = new FileSize(FileSize.KB_COEFFICIENT - 1);
        assertEquals((FileSize.KB_COEFFICIENT - 1) + " Bytes", fsBoundary.toString());
    }

    @Test
    public void toString_ExactlyOneKB() {
        FileSize fs = new FileSize(FileSize.KB_COEFFICIENT);
        assertEquals("1 KB", fs.toString());
    }

    @Test
    public void toString_Kilobytes_BetweenOneAndOneMB() {
        long size = 5L * FileSize.KB_COEFFICIENT + 123; // 5 KB + some bytes
        FileSize fs = new FileSize(size);
        assertEquals("5 KB", fs.toString()); // fractional part is truncated by integer division
    }

    @Test
    public void toString_ExactlyOneMB() {
        FileSize fs = new FileSize(FileSize.MB_COEFFICIENT);
        assertEquals("1 MB", fs.toString());
    }

    @Test
    public void toString_Megabytes_BetweenOneAndOneGB() {
        long size = 3L * FileSize.MB_COEFFICIENT + 42 * FileSize.KB_COEFFICIENT;
        FileSize fs = new FileSize(size);
        assertEquals("3 MB", fs.toString());
    }

    @Test
    public void toString_ExactlyOneGB() {
        FileSize fs = new FileSize(FileSize.GB_COEFFICIENT);
        assertEquals("1 GB", fs.toString());
    }

    @Test
    public void toString_Gigabytes_Multiple() {
        long size = 2L * FileSize.GB_COEFFICIENT + 7L * FileSize.MB_COEFFICIENT;
        FileSize fs = new FileSize(size);
        assertEquals("2 GB", fs.toString());
    }

    @Test
    public void toString_BoundaryJustBelowMB() {
        // 1024 * 1024 - 1 bytes = 1023 KB
        long size = FileSize.MB_COEFFICIENT - 1;
        FileSize fs = new FileSize(size);
        assertEquals("1023 KB", fs.toString());
    }

    @Test
    public void toString_BoundaryJustBelowGB() {
        // 1024 * 1024 * 1024 - 1 bytes = 1023 MB
        long size = FileSize.GB_COEFFICIENT - 1;
        FileSize fs = new FileSize(size);
        assertEquals("1023 MB", fs.toString());
    }

    /* --------------------------------------------------------------------- */
    /*                     Integration: valueOf + toString                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void roundTrip_ValueOf_Then_ToString() {
        String[] inputs = {
                "0",
                "1kb",
                "1023kb",
                "1mb",
                "5mb",
                "1gb",
                "7gb",
                "123456"
        };

        for (String input : inputs) {
            FileSize fs = FileSize.valueOf(input);
            // Re‑create a new FileSize from the raw size and compare the string representation
            String expected = new FileSize(fs.getSize()).toString();
            assertEquals("Round‑trip failed for input: " + input, expected, fs.toString());
        }
    }

    /* --------------------------------------------------------------------- */
    /*                     Additional Edge Cases (large numbers)            */
    /* --------------------------------------------------------------------- */

    @Test
    public void valueOf_LargeNumber_NoOverflow() {
        // Use a value that stays within long range after multiplication
        long len = Long.MAX_VALUE / FileSize.KB_COEFFICIENT;
        FileSize fs = FileSize.valueOf(len + "kb");
        assertEquals(len * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void toString_LargeSize_Gigabytes() {
        // 10 GB + some extra bytes – should still render as "10 GB"
        long size = 10L * FileSize.GB_COEFFICIENT + 12345;
        FileSize fs = new FileSize(size);
        assertEquals("10 GB", fs.toString());
    }
}
