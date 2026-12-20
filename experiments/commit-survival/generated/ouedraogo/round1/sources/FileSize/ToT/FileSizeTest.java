package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /* ---------- getSize() ---------- */

    @Test
    public void getSizeShouldReturnConstructorValue() {
        long expected = 12345L;
        FileSize fs = new FileSize(expected);
        assertEquals("getSize() must return the value supplied to the constructor", expected, fs.getSize());
    }

    /* ---------- valueOf(String) ---------- */

    @Test
    public void valueOfParsesBytesWhenNoUnitIsProvided() {
        FileSize fs = FileSize.valueOf("42");
        assertEquals(42L, fs.getSize());
    }

    @Test
    public void valueOfParsesKilobytesCaseInsensitiveAndWithPluralS() {
        FileSize fs = FileSize.valueOf("2 kBs");
        assertEquals(2L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void valueOfParsesMegabytesWithWhitespaceBetweenNumberAndUnit() {
        FileSize fs = FileSize.valueOf("7    mb");
        assertEquals(7L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void valueOfParsesGigabytesUpperCaseAndNoTrailingS() {
        FileSize fs = FileSize.valueOf("1 GB");
        assertEquals(1L * FileSize.GB_COEFFICIENT, fs.getSize());
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfThrowsWhenStringIsNotMatchingPattern() {
        // leading space is not allowed by the pattern
        FileSize.valueOf(" 5 mb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfThrowsWhenUnitIsUnknown() {
        // pattern accepts only kb|mb|gb|empty, so "tb" fails to match
        FileSize.valueOf("10 tb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfThrowsWhenNumberIsMissing() {
        FileSize.valueOf("mb");
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfThrowsWhenInputIsNull() {
        FileSize.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOfThrowsWhenInputIsEmptyString() {
        FileSize.valueOf("");
    }

    /* ---------- toString() ---------- */

    @Test
    public void toStringShowsBytesWhenSizeIsLessThanOneKB() {
        FileSize fs = new FileSize(0L);
        assertEquals("0 Bytes", fs.toString());

        fs = new FileSize(512L);
        assertEquals("512 Bytes", fs.toString());

        fs = new FileSize(FileSize.KB_COEFFICIENT - 1);
        assertEquals((FileSize.KB_COEFFICIENT - 1) + " Bytes", fs.toString());
    }

    @Test
    public void toStringShowsKilobytesWhenSizeIsAtLeastOneKBButLessThanOneMB() {
        FileSize fs = new FileSize(FileSize.KB_COEFFICIENT);
        assertEquals("1 KB", fs.toString());

        fs = new FileSize(5L * FileSize.KB_COEFFICIENT);
        assertEquals("5 KB", fs.toString());

        // size just below 1 MB should still be expressed in KB
        long justBelowMB = FileSize.MB_COEFFICIENT - FileSize.KB_COEFFICIENT;
        fs = new FileSize(justBelowMB);
        assertEquals((justBelowMB / FileSize.KB_COEFFICIENT) + " KB", fs.toString());
    }

    @Test
    public void toStringShowsMegabytesWhenSizeIsAtLeastOneMBButLessThanOneGB() {
        FileSize fs = new FileSize(FileSize.MB_COEFFICIENT);
        assertEquals("1 MB", fs.toString());

        fs = new FileSize(3L * FileSize.MB_COEFFICIENT);
        assertEquals("3 MB", fs.toString());

        // size just below 1 GB should still be expressed in MB
        long justBelowGB = FileSize.GB_COEFFICIENT - FileSize.MB_COEFFICIENT;
        fs = new FileSize(justBelowGB);
        assertEquals((justBelowGB / FileSize.MB_COEFFICIENT) + " MB", fs.toString());
    }

    @Test
    public void toStringShowsGigabytesWhenSizeIsAtLeastOneGB() {
        FileSize fs = new FileSize(FileSize.GB_COEFFICIENT);
        assertEquals("1 GB", fs.toString());

        fs = new FileSize(2L * FileSize.GB_COEFFICIENT);
        assertEquals("2 GB", fs.toString());

        // large value (e.g., 5 GB + some MB) should still be expressed in GB, truncated
        long size = 5L * FileSize.GB_COEFFICIENT + 123L * FileSize.MB_COEFFICIENT;
        fs = new FileSize(size);
        assertEquals("5 GB", fs.toString());
    }

    @Test
    public void toStringHandlesNegativeSizesConsistently() {
        // Although negative sizes are not produced by valueOf, the class allows construction.
        FileSize fs = new FileSize(-1L);
        // Division of negative numbers yields zero for absolute value less than coefficient
        assertEquals("-1 Bytes", fs.toString());

        fs = new FileSize(-FileSize.KB_COEFFICIENT);
        assertEquals("-1 KB", fs.toString());

        fs = new FileSize(-FileSize.MB_COEFFICIENT);
        assertEquals("-1 MB", fs.toString());

        fs = new FileSize(-FileSize.GB_COEFFICIENT);
        assertEquals("-1 GB", fs.toString());
    }

    /* ---------- Integration of valueOf and toString ---------- */

    @Test
    public void roundTripValueOfThenToStringProducesHumanReadableForm() {
        String[] inputs = {"1023", "1024", "2048 kb", "3 mb", "1 gb", "5 gBs", "0"};
        String[] expected = {"1023 Bytes", "1 KB", "2 MB", "3 MB", "1 GB", "5 GB", "0 Bytes"};

        for (int i = 0; i < inputs.length; i++) {
            FileSize fs = FileSize.valueOf(inputs[i]);
            assertThat("toString for input '" + inputs[i] + "'",
                    fs.toString(), is(equalTo(expected[i])));
        }
    }
}
