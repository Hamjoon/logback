package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /* ----------------------------------------------------------------------
     *  Public API extraction (for reference)
     * ----------------------------------------------------------------------
     *
     *  public FileSize(long size)
     *  public long getSize()
     *  public static FileSize valueOf(String fileSizeStr)
     *  public String toString()
     *  public boolean equals(Object o)
     *  public int hashCode()
     *
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void constructorAndGetSize_shouldReturnProvidedSize() {
        long expected = 12345L;
        FileSize fs = new FileSize(expected);
        assertEquals("getSize() must return the size supplied to the constructor", expected, fs.getSize());
    }

    @Test
    public void valueOf_withoutUnit_isTreatedAsBytes() {
        FileSize fs = FileSize.valueOf("256");
        assertEquals(256L, fs.getSize());
    }

    @Test
    public void valueOf_withKB_isConvertedCorrectly() {
        FileSize fs = FileSize.valueOf("3 kb");
        assertEquals(3L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void valueOf_withMB_isConvertedCorrectly() {
        FileSize fs = FileSize.valueOf("5 mb");
        assertEquals(5L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void valueOf_withGB_isConvertedCorrectly() {
        FileSize fs = FileSize.valueOf("2 gb");
        assertEquals(2L * FileSize.GB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void valueOf_caseInsensitiveAndPluralForms_areAccepted() {
        FileSize fs1 = FileSize.valueOf("7 KbS");
        FileSize fs2 = FileSize.valueOf("7 KB");
        assertEquals(fs1, fs2);
        assertEquals(7L * FileSize.KB_COEFFICIENT, fs1.getSize());
    }

    @Test
    public void toString_forBytes_returnsBytesLabel() {
        FileSize fs = new FileSize(512L);
        assertEquals("512 Bytes", fs.toString());
    }

    @Test
    public void toString_forExactOneKB_returnsKBLabel() {
        FileSize fs = new FileSize(FileSize.KB_COEFFICIENT);
        assertEquals("1 KB", fs.toString());
    }

    @Test
    public void toString_forBetweenKBAndMB_returnsKB() {
        FileSize fs = new FileSize(1500L); // 1 KB = 1024, 1500/1024 = 1 KB (integer division)
        assertEquals("1 KB", fs.toString());
    }

    @Test
    public void toString_forExactOneMB_returnsMBLabel() {
        FileSize fs = new FileSize(FileSize.MB_COEFFICIENT);
        assertEquals("1 MB", fs.toString());
    }

    @Test
    public void toString_forBetweenMBAndGB_returnsMB() {
        FileSize fs = new FileSize(FileSize.MB_COEFFICIENT + 500L);
        assertEquals("1 MB", fs.toString());
    }

    @Test
    public void toString_forExactOneGB_returnsGBLabel() {
        FileSize fs = new FileSize(FileSize.GB_COEFFICIENT);
        assertEquals("1 GB", fs.toString());
    }

    @Test
    public void toString_forLargeSize_returnsGB() {
        long size = 5L * FileSize.GB_COEFFICIENT + 123L;
        FileSize fs = new FileSize(size);
        assertEquals("5 GB", fs.toString());
    }

    @Test
    public void equalsAndHashCode_contract() {
        FileSize a = new FileSize(1024L);
        FileSize b = new FileSize(1024L);
        FileSize c = new FileSize(2048L);

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        FileSize d = new FileSize(1024L);
        assertTrue(a.equals(b));
        assertTrue(b.equals(d));
        assertTrue(a.equals(d));

        // consistency
        assertTrue(a.equals(b));
        assertTrue(a.equals(b));

        // null check
        assertFalse(a.equals(null));

        // different class
        assertFalse(a.equals("some string"));

        // different size
        assertFalse(a.equals(c));

        // hashCode consistency with equals
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case & exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void valueOf_withLeadingAndTrailingSpaces_isParsed() {
        FileSize fs = FileSize.valueOf("   10   mb   ");
        assertEquals(10L * FileSize.MB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void valueOf_withZero_isHandled() {
        FileSize fs = FileSize.valueOf("0");
        assertEquals(0L, fs.getSize());
        assertEquals("0 Bytes", fs.toString());
    }

    @Test
    public void valueOf_withNegativeNumber_isAccepted() {
        FileSize fs = FileSize.valueOf("-5 kb");
        assertEquals(-5L * FileSize.KB_COEFFICIENT, fs.getSize());
    }

    @Test
    public void valueOf_invalidFormat_throwsIllegalArgumentException() {
        String[] badInputs = {
                "",                     // empty
                "   ",                  // only spaces
                "abc",                  // no digits
                "123 xy",               // unknown unit
                "12.5 mb",              // decimal not allowed
                "10kb extra",           // extra trailing characters
                "kb",                   // missing number
        };
        for (String input : badInputs) {
            try {
                FileSize.valueOf(input);
                fail("Expected IllegalArgumentException for input: [" + input + "]");
            } catch (IllegalArgumentException e) {
                // expected
                assertThat(e.getMessage(), containsString(input));
            }
        }
    }

    @Test
    public void valueOf_nullInput_throwsNullPointerException() {
        try {
            FileSize.valueOf(null);
            fail("Expected NullPointerException when passing null to valueOf");
        } catch (NullPointerException e) {
            // expected – matcher throws NPE when the input is null
        }
    }

    @Test
    public void valueOf_veryLargeNumber_causesLongOverflow() {
        // 9,223,372,036,854,775,807 is Long.MAX_VALUE.
        // Using a value that will overflow when multiplied by KB_COEFFICIENT.
        String input = "9223372036854775807 kb";
        FileSize fs = FileSize.valueOf(input);
        // The multiplication overflows, resulting in a negative size.
        assertTrue("Overflow should produce a negative size", fs.getSize() < 0);
    }

    @Test
    public void toString_whenSizeIsNegative_showsNegativeBytes() {
        FileSize fs = new FileSize(-1024L);
        // The implementation does not have a special case for negatives,
        // it will fall through to the KB branch.
        assertEquals("-1 KB", fs.toString());
    }
}
