package ch.qos.logback.core.util;

// Required imports
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /* -------------------------------------------------
     *  Constructor & getSize()
     * ------------------------------------------------- */
    @Test
    public void constructorAndGetSize_shouldReturnSuppliedValue() {
        long[] values = {0L, 1L, 1024L, 5L * FileSize.MB_COEFFICIENT, Long.MAX_VALUE};
        for (long v : values) {
            FileSize fs = new FileSize(v);
            assertEquals("size mismatch for value " + v, v, fs.getSize());
        }
    }

    /* -------------------------------------------------
     *  valueOf(String) – valid inputs
     * ------------------------------------------------- */
    @Test
    public void valueOf_shouldParseBytesWhenNoUnitProvided() {
        FileSize fs = FileSize.valueOf("123");
        assertEquals(123L, fs.getSize());
    }

    @Test
    public void valueOf_shouldParseKB_IrrespectiveOfCaseAndPlural() {
        FileSize fs1 = FileSize.valueOf("2kb");
        FileSize fs2 = FileSize.valueOf("2KB");
        FileSize fs3 = FileSize.valueOf("2kbs");
        FileSize fs4 = FileSize.valueOf("  2   kb  "); // whitespace tolerance

        long expected = 2L * FileSize.KB_COEFFICIENT;
        assertEquals(expected, fs1.getSize());
        assertEquals(expected, fs2.getSize());
        assertEquals(expected, fs3.getSize());
        assertEquals(expected, fs4.getSize());
    }

    @Test
    public void valueOf_shouldParseMB_IrrespectiveOfCaseAndPlural() {
        FileSize fs = FileSize.valueOf("3 MBs");
        long expected = 3L * FileSize.MB_COEFFICIENT;
        assertEquals(expected, fs.getSize());
    }

    @Test
    public void valueOf_shouldParseGB_IrrespectiveOfCaseAndPlural() {
        FileSize fs = FileSize.valueOf("4 gBs");
        long expected = 4L * FileSize.GB_COEFFICIENT;
        assertEquals(expected, fs.getSize());
    }

    @Test
    public void valueOf_shouldParseZeroCorrectly() {
        assertEquals(0L, FileSize.valueOf("0").getSize());
        assertEquals(0L, FileSize.valueOf("0 kb").getSize());
        assertEquals(0L, FileSize.valueOf("0 mb").getSize());
        assertEquals(0L, FileSize.valueOf("0 gb").getSize());
    }

    /* -------------------------------------------------
     *  valueOf(String) – invalid inputs
     * ------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void valueOf_shouldRejectEmptyString() {
        FileSize.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_shouldRejectNullString() {
        FileSize.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_shouldRejectNonNumeric() {
        FileSize.valueOf("abc");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_shouldRejectUnknownUnit() {
        FileSize.valueOf("12 xb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_shouldRejectTrailingGarbage() {
        FileSize.valueOf("12kb extra");
    }

    /* -------------------------------------------------
     *  toString() – various size boundaries
     * ------------------------------------------------- */
    @Test
    public void toString_shouldReportBytesWhenLessThanOneKB() {
        FileSize fs = new FileSize(512);
        assertEquals("512 Bytes", fs.toString());
    }

    @Test
    public void toString_shouldReportKBWhenBetweenOneKBAndOneMB() {
        long size = 5L * FileSize.KB_COEFFICIENT + 123; // 5 KB + some bytes
        FileSize fs = new FileSize(size);
        assertEquals("5 KB", fs.toString());
    }

    @Test
    public void toString_shouldReportExactKBWhenExactlyOneKB() {
        FileSize fs = new FileSize(FileSize.KB_COEFFICIENT);
        assertEquals("1 KB", fs.toString());
    }

    @Test
    public void toString_shouldReportMBWhenBetweenOneMBAndOneGB() {
        long size = 7L * FileSize.MB_COEFFICIENT + 4000;
        FileSize fs = new FileSize(size);
        assertEquals("7 MB", fs.toString());
    }

    @Test
    public void toString_shouldReportExactMBWhenExactlyOneMB() {
        FileSize fs = new FileSize(FileSize.MB_COEFFICIENT);
        assertEquals("1 MB", fs.toString());
    }

    @Test
    public void toString_shouldReportGBWhenAtLeastOneGB() {
        long size = 2L * FileSize.GB_COEFFICIENT + 12345;
        FileSize fs = new FileSize(size);
        assertEquals("2 GB", fs.toString());
    }

    @Test
    public void toString_shouldReportExactGBWhenExactlyOneGB() {
        FileSize fs = new FileSize(FileSize.GB_COEFFICIENT);
        assertEquals("1 GB", fs.toString());
    }

    /* -------------------------------------------------
     *  equals() and hashCode()
     * ------------------------------------------------- */
    @Test
    public void equals_shouldBeReflexive() {
        FileSize fs = new FileSize(1234L);
        assertTrue(fs.equals(fs));
    }

    @Test
    public void equals_shouldBeSymmetric() {
        FileSize a = new FileSize(500L);
        FileSize b = new FileSize(500L);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equals_shouldBeTransitive() {
        FileSize a = new FileSize(777L);
        FileSize b = new FileSize(777L);
        FileSize c = new FileSize(777L);
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equals_shouldReturnFalseForNullOrDifferentClass() {
        FileSize fs = new FileSize(1L);
        assertFalse(fs.equals(null));
        assertFalse(fs.equals("not a FileSize"));
    }

    @Test
    public void equals_shouldReturnFalseWhenSizesDiffer() {
        FileSize a = new FileSize(10L);
        FileSize b = new FileSize(20L);
        assertFalse(a.equals(b));
    }

    @Test
    public void hashCode_shouldBeConsistentWithEquals() {
        FileSize a = new FileSize(42L);
        FileSize b = new FileSize(42L);
        assertEquals(a.hashCode(), b.hashCode());

        FileSize c = new FileSize(43L);
        // Not required to be different, but very likely
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    /* -------------------------------------------------
     *  Additional sanity checks using Hamcrest matchers
     * ------------------------------------------------- */
    @Test
    public void toString_andValueOf_roundTripShouldYieldEqualObjects() {
        String[] inputs = {"0", "1 kb", "1023 kb", "2 mb", "5 gb", "12345"};
        for (String s : inputs) {
            FileSize original = FileSize.valueOf(s);
            FileSize roundTrip = FileSize.valueOf(original.toString().replaceAll(" Bytes", "")
                    .replaceAll(" KB", "kb")
                    .replaceAll(" MB", "mb")
                    .replaceAll(" GB", "gb"));
            assertThat("Round‑trip failed for input: " + s, roundTrip, equalTo(original));
        }
    }
}
