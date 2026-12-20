package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /* -----------------------------------------------------------------------
     * Constructor & getSize
     * ----------------------------------------------------------------------- */
    @Test
    public void constructorShouldStoreProvidedSize() {
        long[] testValues = {0L, 1L, 1023L, 1024L, 10_000L, Long.MAX_VALUE};
        for (long v : testValues) {
            FileSize fs = new FileSize(v);
            assertEquals("size mismatch for value " + v, v, fs.getSize());
        }
    }

    /* -----------------------------------------------------------------------
     * valueOf – valid inputs
     * ----------------------------------------------------------------------- */
    @Test
    public void valueOfParsesBytesWhenNoUnitIsGiven() {
        assertEquals(new FileSize(123L), FileSize.valueOf("123"));
        assertEquals(new FileSize(0L), FileSize.valueOf("0"));
    }

    @Test
    public void valueOfParsesKilobytesWithOptionalPluralAndSpaces() {
        assertEquals(new FileSize(5L * FileSize.KB_COEFFICIENT), FileSize.valueOf("5kb"));
        assertEquals(new FileSize(5L * FileSize.KB_COEFFICIENT), FileSize.valueOf("5KB"));
        assertEquals(new FileSize(5L * FileSize.KB_COEFFICIENT), FileSize.valueOf("5kbs"));
        assertEquals(new FileSize(5L * FileSize.KB_COEFFICIENT), FileSize.valueOf("5 kb"));
        assertEquals(new FileSize(5L * FileSize.KB_COEFFICIENT), FileSize.valueOf("5   Kb"));
    }

    @Test
    public void valueOfParsesMegabytesWithOptionalPluralAndMixedCase() {
        assertEquals(new FileSize(2L * FileSize.MB_COEFFICIENT), FileSize.valueOf("2mb"));
        assertEquals(new FileSize(2L * FileSize.MB_COEFFICIENT), FileSize.valueOf("2MB"));
        assertEquals(new FileSize(2L * FileSize.MB_COEFFICIENT), FileSize.valueOf("2Mbs"));
        assertEquals(new FileSize(2L * FileSize.MB_COEFFICIENT), FileSize.valueOf("2 mb"));
        assertEquals(new FileSize(2L * FileSize.MB_COEFFICIENT), FileSize.valueOf("2   Mb"));
    }

    @Test
    public void valueOfParsesGigabytesWithOptionalPluralAndExtraSpaces() {
        assertEquals(new FileSize(7L * FileSize.GB_COEFFICIENT), FileSize.valueOf("7gb"));
        assertEquals(new FileSize(7L * FileSize.GB_COEFFICIENT), FileSize.valueOf("7GB"));
        assertEquals(new FileSize(7L * FileSize.GB_COEFFICIENT), FileSize.valueOf("7gbs"));
        assertEquals(new FileSize(7L * FileSize.GB_COEFFICIENT), FileSize.valueOf("7 gb"));
        assertEquals(new FileSize(7L * FileSize.GB_COEFFICIENT), FileSize.valueOf("7   GB"));
    }

    @Test
    public void valueOfHandlesZeroForAllUnits() {
        assertEquals(new FileSize(0L), FileSize.valueOf("0"));
        assertEquals(new FileSize(0L), FileSize.valueOf("0kb"));
        assertEquals(new FileSize(0L), FileSize.valueOf("0mb"));
        assertEquals(new FileSize(0L), FileSize.valueOf("0gb"));
    }

    /* -----------------------------------------------------------------------
     * valueOf – invalid inputs
     * ----------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void valueOfRejectsUnknownUnit() {
        FileSize.valueOf("10tb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfRejectsMissingNumber() {
        FileSize.valueOf("kb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfRejectsPartialUnit() {
        FileSize.valueOf("10k");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfRejectsTrailingGarbage() {
        FileSize.valueOf("10kbextra");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfRejectsLeadingWhitespace() {
        FileSize.valueOf(" 10kb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfRejectsEmptyString() {
        FileSize.valueOf("");
    }

    @Test(expected = NullPointerException.class)
    public void valueOfThrowsNPEWhenNullIsPassed() {
        FileSize.valueOf(null);
    }

    /* -----------------------------------------------------------------------
     * toString – formatting
     * ----------------------------------------------------------------------- */
    @Test
    public void toStringShowsBytesWhenSizeIsLessThanOneKB() {
        assertEquals("0 Bytes", new FileSize(0L).toString());
        assertEquals("1 Bytes", new FileSize(1L).toString());
        assertEquals("1023 Bytes", new FileSize(1023L).toString());
    }

    @Test
    public void toStringShowsKBWhenSizeIsAtLeastOneKBButLessThanOneMB() {
        assertEquals("1 KB", new FileSize(1L * FileSize.KB_COEFFICIENT).toString());
        assertEquals("2 KB", new FileSize(2L * FileSize.KB_COEFFICIENT).toString());
        // non‑exact multiple – integer division is used
        assertEquals("1 KB", new FileSize(1500L).toString());
    }

    @Test
    public void toStringShowsMBWhenSizeIsAtLeastOneMBButLessThanOneGB() {
        assertEquals("1 MB", new FileSize(1L * FileSize.MB_COEFFICIENT).toString());
        assertEquals("3 MB", new FileSize(3L * FileSize.MB_COEFFICIENT).toString());
        // non‑exact multiple
        assertEquals("1 MB", new FileSize(1L * FileSize.MB_COEFFICIENT + 500L).toString());
    }

    @Test
    public void toStringShowsGBWhenSizeIsAtLeastOneGB() {
        assertEquals("1 GB", new FileSize(1L * FileSize.GB_COEFFICIENT).toString());
        assertEquals("5 GB", new FileSize(5L * FileSize.GB_COEFFICIENT).toString());
        // non‑exact multiple
        assertEquals("2 GB", new FileSize(2L * FileSize.GB_COEFFICIENT + 123_456L).toString());
    }

    /* -----------------------------------------------------------------------
     * equals & hashCode
     * ----------------------------------------------------------------------- */
    @Test
    public void equalsIsReflexiveSymmetricAndTransitive() {
        FileSize a = new FileSize(1234L);
        FileSize b = new FileSize(1234L);
        FileSize c = new FileSize(1234L);

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equalsReturnsFalseForDifferentSizesOrOtherTypes() {
        FileSize a = new FileSize(100L);
        FileSize b = new FileSize(200L);
        assertFalse(a.equals(b));
        assertFalse(a.equals(null));
        assertFalse(a.equals("100"));
    }

    @Test
    public void hashCodeIsConsistentWithEquals() {
        FileSize a = new FileSize(777L);
        FileSize b = new FileSize(777L);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* -----------------------------------------------------------------------
     * Constants sanity check
     * ----------------------------------------------------------------------- */
    @Test
    public void coefficientsArePowersOf1024() {
        assertEquals(1024L, FileSize.KB_COEFFICIENT);
        assertEquals(1024L * 1024L, FileSize.MB_COEFFICIENT);
        assertEquals(1024L * 1024L * 1024L, FileSize.GB_COEFFICIENT);
    }

    /* -----------------------------------------------------------------------
     * Integration style test – round‑trip using valueOf and toString
     * ----------------------------------------------------------------------- */
    @Test
    public void roundTripFromStringToFileSizeToStringYieldsConsistentHumanReadableForm() {
        String[] inputs = {"1", "1kb", "1mb", "1gb", "1234", "56 mb", "78GB", "0", "0kb"};
        for (String s : inputs) {
            FileSize fs = FileSize.valueOf(s);
            // The toString representation must be one of the expected units
            String human = fs.toString();
            // Verify that human readable string contains a known unit suffix
            assertThat("Unexpected toString for input [" + s + "]", human,
                    anyOf(endsWith("Bytes"), endsWith("KB"), endsWith("MB"), endsWith("GB")));
        }
    }
}
