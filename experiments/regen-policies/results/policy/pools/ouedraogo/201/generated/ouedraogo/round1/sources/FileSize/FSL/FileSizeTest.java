package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileSizeTest {

    /* --------------------------------------------------------------------- */
    /* Constructor and getter                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetSize() {
        FileSize fs = new FileSize(12345L);
        assertEquals(12345L, fs.getSize());
    }

    /* --------------------------------------------------------------------- */
    /* valueOf – basic parsing                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testValueOfBytesWhenNoUnitIsSpecified() {
        FileSize fs = FileSize.valueOf("42");
        assertEquals(42L, fs.getSize());
    }

    @Test
    public void testValueOfKilobytes() {
        // plain "kb"
        FileSize fs = FileSize.valueOf("2kb");
        assertEquals(2L * FileSize.KB_COEFFICIENT, fs.getSize());

        // plural "kbs"
        FileSize fsPlural = FileSize.valueOf("2kbs");
        assertEquals(fs, fsPlural);

        // spaces before unit and mixed case
        FileSize fsSpace = FileSize.valueOf("  3   Kb  ");
        assertEquals(3L * FileSize.KB_COEFFICIENT, fsSpace.getSize());
    }

    @Test
    public void testValueOfMegabytes() {
        FileSize fs = FileSize.valueOf("5mb");
        assertEquals(5L * FileSize.MB_COEFFICIENT, fs.getSize());

        FileSize fsPlural = FileSize.valueOf("5Mbs");
        assertEquals(fs, fsPlural);
    }

    @Test
    public void testValueOfGigabytes() {
        FileSize fs = FileSize.valueOf("1gb");
        assertEquals(1L * FileSize.GB_COEFFICIENT, fs.getSize());

        FileSize fsPlural = FileSize.valueOf("1GBs");
        assertEquals(fs, fsPlural);
    }

    @Test
    public void testValueOfZeroAndLargeValues() {
        assertEquals(0L, FileSize.valueOf("0").getSize());

        // a large number that stays within long range
        long large = 123456789L;
        FileSize fs = FileSize.valueOf(Long.toString(large) + "gb");
        assertEquals(large * FileSize.GB_COEFFICIENT, fs.getSize());
    }

    /* --------------------------------------------------------------------- */
    /* valueOf – invalid input                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testValueOfInvalidFormatThrowsException() {
        String[] badInputs = {
                "",               // empty
                "   ",            // whitespace only
                "abc",            // non‑numeric
                "12 xb",          // unknown unit
                "12kb extra",     // trailing garbage
                "-5kb",           // negative numbers are not matched by the regex
                null              // null should cause a NullPointerException from Matcher
        };

        for (String input : badInputs) {
            try {
                FileSize.valueOf(input);
                fail("Expected exception for input: " + input);
            } catch (IllegalArgumentException | NullPointerException e) {
                // expected – either IllegalArgumentException (format) or NPE (null)
                assertThat(e.getMessage(), notNullValue());
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /* toString – human readable representation                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringBytes() {
        assertEquals("0 Bytes", new FileSize(0L).toString());
        assertEquals("1 Bytes", new FileSize(1L).toString());
        assertEquals("512 Bytes", new FileSize(512L).toString());
    }

    @Test
    public void testToStringKilobytes() {
        // exactly 1 KB
        assertEquals("1 KB", new FileSize(FileSize.KB_COEFFICIENT).toString());

        // 1500 bytes -> 1 KB (integer division)
        assertEquals("1 KB", new FileSize(1500L).toString());

        // 2 * 1024 + 500 bytes -> 2 KB
        assertEquals("2 KB", new FileSize(2L * FileSize.KB_COEFFICIENT + 500L).toString());
    }

    @Test
    public void testToStringMegabytes() {
        // exactly 1 MB
        assertEquals("1 MB", new FileSize(FileSize.MB_COEFFICIENT).toString());

        // size just below 1 MB stays in KB
        assertEquals("1023 KB", new FileSize(FileSize.MB_COEFFICIENT - 1).toString());

        // 3 MB + some bytes
        long size = 3L * FileSize.MB_COEFFICIENT + 12345L;
        assertEquals("3 MB", new FileSize(size).toString());
    }

    @Test
    public void testToStringGigabytes() {
        // exactly 1 GB
        assertEquals("1 GB", new FileSize(FileSize.GB_COEFFICIENT).toString());

        // size just below 1 GB stays in MB
        assertEquals("1023 MB", new FileSize(FileSize.GB_COEFFICIENT - 1).toString());

        // 2 GB + extra bytes
        long size = 2L * FileSize.GB_COEFFICIENT + 999L;
        assertEquals("2 GB", new FileSize(size).toString());
    }

    /* --------------------------------------------------------------------- */
    /* equals and hashCode                                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEqualsReflexiveAndSymmetric() {
        FileSize a = new FileSize(123L);
        FileSize b = new FileSize(123L);
        FileSize c = new FileSize(456L);

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // inequality
        assertFalse(a.equals(c));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        FileSize fs = new FileSize(10L);
        assertFalse(fs.equals(null));
        assertFalse(fs.equals("not a FileSize"));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        FileSize a = new FileSize(777L);
        FileSize b = new FileSize(777L);
        FileSize c = new FileSize(888L);

        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testEqualsAndHashCodeContractInCollections() {
        java.util.Set<FileSize> set = new java.util.HashSet<>();
        FileSize first = new FileSize(1024L);
        FileSize duplicate = new FileSize(1024L);
        FileSize different = new FileSize(2048L);

        assertTrue(set.add(first));
        // duplicate should not be added because equals & hashCode say it's the same
        assertFalse(set.add(duplicate));
        // different size should be added
        assertTrue(set.add(different));

        assertEquals(2, set.size());
        assertThat(set, hasItem(first));
        assertThat(set, hasItem(different));
    }
}
