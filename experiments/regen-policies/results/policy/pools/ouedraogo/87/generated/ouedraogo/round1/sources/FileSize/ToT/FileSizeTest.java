package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /* ---------------------------------------------------------------------- */
    /* Constructor & getSize                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void constructorShouldStoreGivenSize() {
        long[] testValues = {0L, 1L, 1024L, 5_242_880L, Long.MAX_VALUE};
        for (long v : testValues) {
            FileSize fs = new FileSize(v);
            assertEquals("Stored size must match constructor argument", v, fs.getSize());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* valueOf – happy path (typical use cases)                                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void valueOfParsesBytesWhenNoUnitIsGiven() {
        FileSize fs = FileSize.valueOf("123");
        assertEquals(123L, fs.getSize());
    }

    @Test
    public void valueOfParsesKilobytesWithDifferentSpellingsAndCases() {
        FileSize fs1 = FileSize.valueOf("10kb");
        FileSize fs2 = FileSize.valueOf("10 KB");
        FileSize fs3 = FileSize.valueOf("10 KbS"); // plural and mixed case
        long expected = 10L * FileSize.KB_COEFFICIENT;
        assertEquals(expected, fs1.getSize());
        assertEquals(expected, fs2.getSize());
        assertEquals(expected, fs3.getSize());
    }

    @Test
    public void valueOfParsesMegabytesAndGigabytesCorrectly() {
        FileSize mb = FileSize.valueOf("2 mb");
        FileSize gb = FileSize.valueOf("3GBs");
        assertEquals(2L * FileSize.MB_COEFFICIENT, mb.getSize());
        assertEquals(3L * FileSize.GB_COEFFICIENT, gb.getSize());
    }

    @Test
    public void valueOfAcceptsZeroAndHandlesWhitespaceRobustly() {
        FileSize zeroBytes = FileSize.valueOf("0");
        FileSize zeroKB = FileSize.valueOf("0 kb");
        FileSize spaced = FileSize.valueOf("   7    mb   ");
        assertEquals(0L, zeroBytes.getSize());
        assertEquals(0L, zeroKB.getSize());
        assertEquals(7L * FileSize.MB_COEFFICIENT, spaced.getSize());
    }

    /* ---------------------------------------------------------------------- */
    /* valueOf – error scenarios                                                */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void valueOfThrowsWhenStringIsEmpty() {
        FileSize.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfThrowsWhenUnitIsUnsupported() {
        FileSize.valueOf("5 tb"); // "tb" is not part of the regex
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfThrowsWhenNumberIsMissing() {
        FileSize.valueOf("kb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfThrowsWhenStringIsCompletelyInvalid() {
        FileSize.valueOf("abc123");
    }

    @Test(expected = NullPointerException.class)
    public void valueOfThrowsNPEWhenNullIsPassed() {
        FileSize.valueOf(null);
    }

    /* ---------------------------------------------------------------------- */
    /* toString – various size ranges                                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void toStringShowsBytesWhenSizeIsLessThanOneKB() {
        assertEquals("0 Bytes", new FileSize(0L).toString());
        assertEquals("512 Bytes", new FileSize(512L).toString());
    }

    @Test
    public void toStringShowsKBWhenSizeIsAtLeastOneKBButLessThanOneMB() {
        long size = 3L * FileSize.KB_COEFFICIENT + 200; // 3KB + some bytes, truncates
        assertEquals("3 KB", new FileSize(size).toString());

        // Exactly 1 KB
        assertEquals("1 KB", new FileSize(FileSize.KB_COEFFICIENT).toString());
    }

    @Test
    public void toStringShowsMBWhenSizeIsAtLeastOneMBButLessThanOneGB() {
        long size = 4L * FileSize.MB_COEFFICIENT + 12345; // 4 MB + extra bytes
        assertEquals("4 MB", new FileSize(size).toString());

        // Exactly 1 MB
        assertEquals("1 MB", new FileSize(FileSize.MB_COEFFICIENT).toString());
    }

    @Test
    public void toStringShowsGBWhenSizeIsAtLeastOneGB() {
        long size = 2L * FileSize.GB_COEFFICIENT + 987654321L;
        assertEquals("2 GB", new FileSize(size).toString());

        // Exactly 1 GB
        assertEquals("1 GB", new FileSize(FileSize.GB_COEFFICIENT).toString());
    }

    /* ---------------------------------------------------------------------- */
    /* equals – contract checks                                                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void equalsIsReflexive() {
        FileSize fs = FileSize.valueOf("10 kb");
        assertTrue(fs.equals(fs));
    }

    @Test
    public void equalsIsSymmetric() {
        FileSize a = FileSize.valueOf("5 mb");
        FileSize b = new FileSize(5L * FileSize.MB_COEFFICIENT);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equalsHandlesNullAndDifferentClass() {
        FileSize fs = FileSize.valueOf("1 gb");
        assertFalse(fs.equals(null));
        assertFalse(fs.equals("not a FileSize"));
    }

    @Test
    public void equalsConsidersSizeOnly() {
        FileSize a = new FileSize(12345L);
        FileSize b = new FileSize(12345L);
        FileSize c = new FileSize(54321L);
        assertTrue(a.equals(b));
        assertFalse(a.equals(c));
    }

    /* ---------------------------------------------------------------------- */
    /* hashCode – consistency with equals                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void hashCodeIsConsistentWithEquals() {
        FileSize a = FileSize.valueOf("256 kb");
        FileSize b = new FileSize(256L * FileSize.KB_COEFFICIENT);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCodeChangesWhenSizeChanges() {
        FileSize a = new FileSize(1L);
        FileSize b = new FileSize(2L);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /* Additional sanity checks – toString and valueOf round‑trip               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void roundTripValueOfAndToStringPreservesSize() {
        long[] sizes = {
                0L,
                1L,
                FileSize.KB_COEFFICIENT - 1,
                FileSize.KB_COEFFICIENT,
                FileSize.MB_COEFFICIENT + 5000,
                FileSize.GB_COEFFICIENT * 3 + 123456789L
        };
        for (long sz : sizes) {
            FileSize original = new FileSize(sz);
            String textual = original.toString();
            // Parse back using valueOf; we need to adapt textual to a format valueOf understands.
            // valueOf expects a numeric value possibly followed by unit (kb/mb/gb). The toString output
            // already matches that pattern (e.g., "3 KB", "2 MB").
            FileSize parsed = FileSize.valueOf(textual.replaceAll(" Bytes", "").replaceAll(" ", "").toLowerCase());
            assertEquals("Round‑trip failed for size " + sz, original.getSize(), parsed.getSize());
        }
    }
}
