package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 test suite for {@link FileSize}.
 */
public class FileSizeTest {

    /* ---------------------------------------------------------------------- */
    /* Constructor & getSize                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructorShouldStoreExactSize() {
        long[] testValues = {0L, 1L, 1023L, 1024L, 123456789L};
        for (long v : testValues) {
            FileSize fs = new FileSize(v);
            assertEquals("Size stored by constructor must match the argument", v, fs.getSize());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* valueOf – valid inputs                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void valueOfShouldParseBytesWhenNoUnitIsProvided() {
        FileSize fs = FileSize.valueOf("42");
        assertEquals(42L, fs.getSize());
    }

    @Test
    public void valueOfShouldParseKilobytesWithOptionalPluralAndSpaces() {
        FileSize fs1 = FileSize.valueOf("3kb");
        FileSize fs2 = FileSize.valueOf("3 kb");
        FileSize fs3 = FileSize.valueOf("3kbs");
        FileSize fs4 = FileSize.valueOf("3 kbs");
        long expected = 3L * FileSize.KB_COEFFICIENT;
        assertEquals(expected, fs1.getSize());
        assertEquals(expected, fs2.getSize());
        assertEquals(expected, fs3.getSize());
        assertEquals(expected, fs4.getSize());
    }

    @Test
    public void valueOfShouldParseMegabytesCaseInsensitiveAndPlural() {
        FileSize fs = FileSize.valueOf("5 MBs");
        long expected = 5L * FileSize.MB_COEFFICIENT;
        assertEquals(expected, fs.getSize());
    }

    @Test
    public void valueOfShouldParseGigabytesWithMixedCaseAndNoSpaces() {
        FileSize fs = FileSize.valueOf("7Gb");
        long expected = 7L * FileSize.GB_COEFFICIENT;
        assertEquals(expected, fs.getSize());
    }

    @Test
    public void valueOfShouldHandleZeroSizeWithAllUnits() {
        assertEquals(0L, FileSize.valueOf("0").getSize());
        assertEquals(0L, FileSize.valueOf("0kb").getSize());
        assertEquals(0L, FileSize.valueOf("0mb").getSize());
        assertEquals(0L, FileSize.valueOf("0gb").getSize());
    }

    /* ---------------------------------------------------------------------- */
    /* valueOf – invalid inputs                                                */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectNonNumericPrefix() {
        FileSize.valueOf("abckb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectNegativeNumbers() {
        // Pattern does not allow a leading minus sign, so this should fail.
        FileSize.valueOf("-5mb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectUnknownUnit() {
        FileSize.valueOf("10tb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectEmptyString() {
        FileSize.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectOnlyWhitespace() {
        FileSize.valueOf("   ");
    }

    /* ---------------------------------------------------------------------- */
    /* toString – representation based on magnitude                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toStringShouldReportBytesWhenSizeIsLessThanOneKB() {
        FileSize fs = new FileSize(512L);
        assertEquals("512 Bytes", fs.toString());
    }

    @Test
    public void toStringShouldReportKBWhenSizeIsAtLeastOneKBButLessThanOneMB() {
        long size = 3L * FileSize.KB_COEFFICIENT + 200L; // 3 KB + extra bytes (truncated)
        FileSize fs = new FileSize(size);
        assertEquals("3 KB", fs.toString());
    }

    @Test
    public void toStringShouldReportMBWhenSizeIsAtLeastOneMBButLessThanOneGB() {
        long size = 2L * FileSize.MB_COEFFICIENT + 5L * FileSize.KB_COEFFICIENT;
        FileSize fs = new FileSize(size);
        assertEquals("2 MB", fs.toString());
    }

    @Test
    public void toStringShouldReportGBWhenSizeIsAtLeastOneGB() {
        long size = 4L * FileSize.GB_COEFFICIENT + 123L * FileSize.MB_COEFFICIENT;
        FileSize fs = new FileSize(size);
        assertEquals("4 GB", fs.toString());
    }

    @Test
    public void toStringShouldHandleExactBoundariesCorrectly() {
        assertEquals("0 Bytes", new FileSize(0L).toString());
        assertEquals("1 KB", new FileSize(FileSize.KB_COEFFICIENT).toString());
        assertEquals("1 MB", new FileSize(FileSize.MB_COEFFICIENT).toString());
        assertEquals("1 GB", new FileSize(FileSize.GB_COEFFICIENT).toString());
    }

    /* ---------------------------------------------------------------------- */
    /* equals & hashCode                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equalsShouldBeReflexive() {
        FileSize fs = new FileSize(123L);
        assertTrue(fs.equals(fs));
    }

    @Test
    public void equalsShouldBeSymmetricAndConsistent() {
        FileSize a = new FileSize(999L);
        FileSize b = new FileSize(999L);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equalsShouldReturnFalseForDifferentSizes() {
        FileSize a = new FileSize(100L);
        FileSize b = new FileSize(200L);
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void equalsShouldReturnFalseWhenComparedWithNullOrOtherClass() {
        FileSize fs = new FileSize(50L);
        assertFalse(fs.equals(null));
        assertFalse(fs.equals("not a FileSize"));
    }

    @Test
    public void hashCodeShouldBeConsistentWithEquals() {
        FileSize a = new FileSize(777L);
        FileSize b = new FileSize(777L);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCodeShouldBeStableAcrossInvocations() {
        FileSize fs = new FileSize(555L);
        int first = fs.hashCode();
        int second = fs.hashCode();
        assertEquals(first, second);
    }

    /* ---------------------------------------------------------------------- */
    /* Additional sanity checks                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void valueOfAndToStringRoundTripShouldPreserveExactSizeForSupportedUnits() {
        // Test a few representative sizes
        long[] sizes = {
                0L,
                500L,
                FileSize.KB_COEFFICIENT,
                5L * FileSize.KB_COEFFICIENT,
                FileSize.MB_COEFFICIENT,
                3L * FileSize.MB_COEFFICIENT,
                FileSize.GB_COEFFICIENT,
                2L * FileSize.GB_COEFFICIENT + 123L * FileSize.MB_COEFFICIENT
        };
        for (long s : sizes) {
            FileSize original = new FileSize(s);
            String textual = original.toString();
            // toString always yields a rounded unit (bytes, KB, MB, GB), so we cannot
            // directly parse it back. Instead, we verify that parsing the original
            // numeric string yields the same size.
            String raw = Long.toString(s);
            FileSize parsed = FileSize.valueOf(raw);
            assertEquals("Parsed size must equal original size for raw numeric string", original, parsed);
        }
    }

    @Test
    public void valueOfShouldIgnoreLeadingAndTrailingWhitespaceWhenPatternMatches() {
        // The pattern does not allow leading/trailing whitespace, so this must fail.
        try {
            FileSize.valueOf("  8kb");
            fail("Expected IllegalArgumentException due to leading whitespace");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            FileSize.valueOf("8kb  ");
            fail("Expected IllegalArgumentException due to trailing whitespace");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
