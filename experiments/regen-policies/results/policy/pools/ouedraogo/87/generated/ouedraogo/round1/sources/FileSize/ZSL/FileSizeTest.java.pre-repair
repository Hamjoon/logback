package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /* -------------------- Constructor & getSize -------------------- */

    @Test
    public void constructorShouldStoreSize() {
        long expected = 12345L;
        FileSize fs = new FileSize(expected);
        assertEquals(expected, fs.getSize());
    }

    /* -------------------- valueOf -------------------- */

    @Test
    public void valueOfShouldParseBytesWhenNoUnitIsProvided() {
        FileSize fs = FileSize.valueOf("42");
        assertEquals(42L, fs.getSize());
    }

    @Test
    public void valueOfShouldParseKBWithVariousSpellingAndCase() {
        assertEquals(5L * FileSize.KB_COEFFICIENT, FileSize.valueOf("5kb").getSize());
        assertEquals(5L * FileSize.KB_COEFFICIENT, FileSize.valueOf("5 KB").getSize());
        assertEquals(5L * FileSize.KB_COEFFICIENT, FileSize.valueOf("5 KbS").getSize());
        assertEquals(5L * FileSize.KB_COEFFICIENT, FileSize.valueOf("5 kbs ").getSize());
    }

    @Test
    public void valueOfShouldParseMB() {
        assertEquals(2L * FileSize.MB_COEFFICIENT, FileSize.valueOf("2mb").getSize());
        assertEquals(2L * FileSize.MB_COEFFICIENT, FileSize.valueOf("2 MB").getSize());
        assertEquals(2L * FileSize.MB_COEFFICIENT, FileSize.valueOf("2 MbS").getSize());
    }

    @Test
    public void valueOfShouldParseGB() {
        assertEquals(3L * FileSize.GB_COEFFICIENT, FileSize.valueOf("3gb").getSize());
        assertEquals(3L * FileSize.GB_COEFFICIENT, FileSize.valueOf("3 GB").getSize());
        assertEquals(3L * FileSize.GB_COEFFICIENT, FileSize.valueOf("3 GbS").getSize());
    }

    @Test
    public void valueOfShouldIgnoreLeadingAndTrailingWhitespace() {
        FileSize fs = FileSize.valueOf("   7   mb   ");
        assertEquals(7L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectInvalidFormat() {
        FileSize.valueOf("12 xb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectNonNumericLength() {
        FileSize.valueOf("abc mb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfShouldRejectEmptyString() {
        FileSize.valueOf("");
    }

    @Test(expected = NullPointerException.class)
    public void valueOfShouldThrowNPEWhenNullPassed() {
        FileSize.valueOf(null);
    }

    /* -------------------- toString -------------------- */

    @Test
    public void toStringShouldReportBytesWhenSizeIsLessThanOneKB() {
        assertThat(new FileSize(0).toString(), is("0 Bytes"));
        assertThat(new FileSize(511).toString(), is("511 Bytes"));
        assertThat(new FileSize(FileSize.KB_COEFFICIENT - 1).toString(), is((FileSize.KB_COEFFICIENT - 1) + " Bytes"));
    }

    @Test
    public void toStringShouldReportKBWhenSizeIsAtLeastOneKBAndLessThanOneMB() {
        assertThat(new FileSize(FileSize.KB_COEFFICIENT).toString(), is("1 KB"));
        assertThat(new FileSize(5L * FileSize.KB_COEFFICIENT).toString(), is("5 KB"));
        assertThat(new FileSize(FileSize.MB_COEFFICIENT - 1).toString(),
                is((FileSize.MB_COEFFICIENT / FileSize.KB_COEFFICIENT - 1) + " KB"));
    }

    @Test
    public void toStringShouldReportMBWhenSizeIsAtLeastOneMBAndLessThanOneGB() {
        assertThat(new FileSize(FileSize.MB_COEFFICIENT).toString(), is("1 MB"));
        assertThat(new FileSize(7L * FileSize.MB_COEFFICIENT).toString(), is("7 MB"));
        assertThat(new FileSize(FileSize.GB_COEFFICIENT - 1).toString(),
                is((FileSize.GB_COEFFICIENT / FileSize.MB_COEFFICIENT - 1) + " MB"));
    }

    @Test
    public void toStringShouldReportGBWhenSizeIsAtLeastOneGB() {
        assertThat(new FileSize(FileSize.GB_COEFFICIENT).toString(), is("1 GB"));
        assertThat(new FileSize(3L * FileSize.GB_COEFFICIENT).toString(), is("3 GB"));
        // a size larger than 1 GB but not an exact multiple should still show GB (integer division)
        assertThat(new FileSize(FileSize.GB_COEFFICIENT + 12345).toString(), is("1 GB"));
    }

    /* -------------------- equals & hashCode -------------------- */

    @Test
    public void equalsShouldBeReflexive() {
        FileSize fs = new FileSize(100);
        assertTrue(fs.equals(fs));
    }

    @Test
    public void equalsShouldBeSymmetric() {
        FileSize a = new FileSize(200);
        FileSize b = new FileSize(200);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equalsShouldBeTransitive() {
        FileSize a = new FileSize(300);
        FileSize b = new FileSize(300);
        FileSize c = new FileSize(300);
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equalsShouldReturnFalseForDifferentSizes() {
        assertFalse(new FileSize(1).equals(new FileSize(2)));
    }

    @Test
    public void equalsShouldReturnFalseWhenComparedWithNull() {
        assertFalse(new FileSize(10).equals(null));
    }

    @Test
    public void equalsShouldReturnFalseWhenComparedWithDifferentClass() {
        assertFalse(new FileSize(10).equals("10"));
    }

    @Test
    public void hashCodeShouldBeConsistentWithEquals() {
        FileSize a = new FileSize(4096);
        FileSize b = new FileSize(4096);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCodeShouldBeStableAcrossCalls() {
        FileSize fs = new FileSize(12345);
        int first = fs.hashCode();
        int second = fs.hashCode();
        assertEquals(first, second);
    }

    /* -------------------- integration: valueOf + toString -------------------- */

    @Test
    public void valueOfAndToStringRoundTripShouldPreserveLogicalSize() {
        String[] inputs = {"0", "1023", "1024", "2048", "1 mb", "5 MB", "1 gb", "2 GB"};
        for (String input : inputs) {
            FileSize fs = FileSize.valueOf(input);
            // toString should produce a human‑readable representation that, when parsed again,
            // yields the same size (ignoring possible loss of precision due to integer division).
            String human = fs.toString();
            // Parse the human string back using valueOf (it supports the same formats)
            FileSize parsedAgain = FileSize.valueOf(human.toLowerCase().replace(" bytes", "").trim());
            assertEquals("Round‑trip failed for input: " + input, fs.getSize(), parsedAgain.getSize());
        }
    }
}
