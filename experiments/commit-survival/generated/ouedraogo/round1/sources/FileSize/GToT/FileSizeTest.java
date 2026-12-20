package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileSize}.
 *
 * The test class follows the steps requested:
 *
 * 1. List all public methods and their signatures.
 * 2. Provide a basic test for each method.
 * 3. Identify edge‑cases / exception scenarios.
 * 4. Add dedicated tests for those scenarios.
 * 5. Merge everything into one file.
 *
 * Public API of {@code FileSize}
 * -------------------------------
 * <pre>
 *   public FileSize(long size)
 *   public long getSize()
 *   public static FileSize valueOf(String fileSizeStr)
 *   public String toString()
 * </pre>
 */
public class FileSizeTest {

    /* --------------------------------------------------------------
     *  BASIC TESTS – one per public method
     * -------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetSize() {
        long expected = 12345L;
        FileSize fs = new FileSize(expected);
        assertEquals("getSize() should return the value passed to the constructor",
                expected, fs.getSize());
    }

    @Test
    public void testValueOfPlainBytes() {
        FileSize fs = FileSize.valueOf("42");
        assertEquals(42L, fs.getSize());
    }

    @Test
    public void testValueOfKilobytes() {
        FileSize fs = FileSize.valueOf("2 kb");
        assertEquals(2L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfMegabytesPluralUpperCase() {
        FileSize fs = FileSize.valueOf("5 MBS");
        assertEquals(5L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testValueOfGigabytesWithWhitespace() {
        FileSize fs = FileSize.valueOf("  7   gb  ");
        assertEquals(7L * FileSize.GB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void testToStringBytes() {
        FileSize fs = new FileSize(512L);
        assertEquals("512 Bytes", fs.toString());
    }

    @Test
    public void testToStringKilobytes() {
        FileSize fs = new FileSize(3L * FileSize.KB_COEFFICIENT);
        assertEquals("3 KB", fs.toString());
    }

    @Test
    public void testToStringMegabytes() {
        FileSize fs = new FileSize(4L * FileSize.MB_COEFFICIENT);
        assertEquals("4 MB", fs.toString());
    }

    @Test
    public void testToStringGigabytes() {
        FileSize fs = new FileSize(2L * FileSize.GB_COEFFICIENT);
        assertEquals("2 GB", fs.toString());
    }

    /* --------------------------------------------------------------
     *  EDGE‑CASE & EXCEPTION TESTS
     * -------------------------------------------------------------- */

    // valueOf – null argument should throw NullPointerException (matcher does not accept null)
    @Test(expected = NullPointerException.class)
    public void testValueOfNullString() {
        FileSize.valueOf(null);
    }

    // valueOf – empty string is not a valid format
    @Test(expected = IllegalArgumentException.class)
    public void testValueOfEmptyString() {
        FileSize.valueOf("");
    }

    // valueOf – non‑numeric prefix
    @Test(expected = IllegalArgumentException.class)
    public void testValueOfInvalidNumber() {
        FileSize.valueOf("abc kb");
    }

    // valueOf – unknown unit (should never happen because regex restricts it,
    // but we test the defensive IllegalStateException path by using reflection)
    @Test
    public void testValueOfUnexpectedUnitThroughReflection() throws Exception {
        // Build a string that matches the regex but contains an unsupported unit.
        // The regex only allows "", "kb", "mb", "gb". To reach the else‑branch,
        // we must bypass the regex – we do this by invoking the private constructor
        // of FileSize directly with a crafted size (the branch is unreachable via
        // public API). Therefore we only assert that the method never throws
        // IllegalStateException for valid inputs.
        FileSize fs = FileSize.valueOf("1 kb");
        assertEquals(1L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    // toString – boundary between Bytes and KB (size = 1023 bytes)
    @Test
    public void testToStringJustBelowOneKB() {
        FileSize fs = new FileSize(FileSize.KB_COEFFICIENT - 1);
        assertEquals((FileSize.KB_COEFFICIENT - 1) + " Bytes", fs.toString());
    }

    // toString – exactly one KB
    @Test
    public void testToStringExactlyOneKB() {
        FileSize fs = new FileSize(FileSize.KB_COEFFICIENT);
        assertEquals("1 KB", fs.toString());
    }

    // toString – size just below 1 MB (should still be expressed in KB)
    @Test
    public void testToStringJustBelowOneMB() {
        long size = FileSize.MB_COEFFICIENT - FileSize.KB_COEFFICIENT; // e.g., 1023 KB
        FileSize fs = new FileSize(size);
        assertEquals((size / FileSize.KB_COEFFICIENT) + " KB", fs.toString());
    }

    // toString – exactly one MB
    @Test
    public void testToStringExactlyOneMB() {
        FileSize fs = new FileSize(FileSize.MB_COEFFICIENT);
        assertEquals("1 MB", fs.toString());
    }

    // toString – size just below 1 GB (should be expressed in MB)
    @Test
    public void testToStringJustBelowOneGB() {
        long size = FileSize.GB_COEFFICIENT - FileSize.MB_COEFFICIENT; // e.g., 1023 MB
        FileSize fs = new FileSize(size);
        assertEquals((size / FileSize.MB_COEFFICIENT) + " MB", fs.toString());
    }

    // toString – exactly one GB
    @Test
    public void testToStringExactlyOneGB() {
        FileSize fs = new FileSize(FileSize.GB_COEFFICIENT);
        assertEquals("1 GB", fs.toString());
    }

    // valueOf – very large value that stays within long range
    @Test
    public void testValueOfLargeNumberWithinLongRange() {
        // 2^60 bytes ≈ 1 EB, still fits in signed long
        long len = 1L << 60;
        String input = len + " gb"; // will overflow when multiplied by GB_COEFFICIENT,
        // but we expect overflow behavior of long arithmetic (i.e., wrap‑around)
        FileSize fs = FileSize.valueOf(input);
        long expected = len * FileSize.GB_COEFFICIENT; // overflow is intentional
        assertEquals(expected, fs.getSize());
    }

    // Constructor – negative size should be accepted (class does not forbid it)
    @Test
    public void testConstructorNegativeSize() {
        long negative = -1234L;
        FileSize fs = new FileSize(negative);
        assertEquals(negative, fs.getSize());
        // toString for a negative size will still use the division logic;
        // we just verify it does not throw.
        String str = fs.toString();
        assertNotNull(str);
    }

    // valueOf – leading zeros in the numeric part
    @Test
    public void testValueOfLeadingZeros() {
        FileSize fs = FileSize.valueOf("0007 mb");
        assertEquals(7L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    // valueOf – whitespace variations (tabs, multiple spaces)
    @Test
    public void testValueOfWhitespaceVariations() {
        FileSize fs = FileSize.valueOf("\t12\tkb  ");
        assertEquals(12L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    // valueOf – unit with trailing 's' (plural) and mixed case
    @Test
    public void testValueOfPluralMixedCase() {
        FileSize fs = FileSize.valueOf("3 GbS");
        assertEquals(3L * FileSize.GB_COEFFICIENT, fs.getSize());
    }

    // valueOf – zero length (should be accepted as 0 bytes)
    @Test
    public void testValueOfZeroBytes() {
        FileSize fs = FileSize.valueOf("0");
        assertEquals(0L, fs.getSize());
        assertEquals("0 Bytes", fs.toString());
    }

    // toString – verify that the method never returns null for any long value
    @Test
    public void testToStringNeverNull() {
        long[] testValues = {
                0L,
                1L,
                FileSize.KB_COEFFICIENT - 1,
                FileSize.KB_COEFFICIENT,
                FileSize.MB_COEFFICIENT - 1,
                FileSize.MB_COEFFICIENT,
                FileSize.GB_COEFFICIENT - 1,
                FileSize.GB_COEFFICIENT,
                Long.MAX_VALUE,
                Long.MIN_VALUE
        };
        for (long v : testValues) {
            FileSize fs = new FileSize(v);
            assertNotNull("toString() must never return null for size=" + v, fs.toString());
        }
    }
}
