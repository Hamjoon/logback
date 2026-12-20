package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FileSize_toString_Test {

    // defined in {@link FileSize}.
    private static final long KB_CO = 1024L;

    private static final long MB_CO = 1024L * KB_CO;

    private static final long GB_CO = 1024L * MB_CO;

    private static Stream<Arguments> bytesProvider() {
        return Stream.of(arguments(0L, "0 Bytes", "Size is zero bytes – the first branch (inKB == 0) should be taken and return \"0 Bytes\"."), arguments(512L, "512 Bytes", "Size less than 1 KB (512 bytes) – still hits the first branch and returns the byte representation."), arguments(1023L, "1023 Bytes", "Maximum bytes that stay in the Bytes branch (size just below 1 KB)."), arguments(-1L, "-1 Bytes", "Negative size that stays in the Bytes branch (division by 1024 yields 0)."));
    }

    private static Stream<Arguments> kilobytesProvider() {
        return Stream.of(arguments(KB_CO, "1 KB", "Exact 1 KB (1024 bytes). inKB = 1, inMB = 0, so the second branch returns \"1 KB\"."), arguments(2 * KB_CO, "2 KB", "Two kilobytes (2048 bytes). inKB = 2, inMB = 0, triggers the KB branch."), arguments(KB_CO - 1, "0 Bytes", "One byte less than 1 KB should still be reported in bytes."), arguments(KB_CO + 1, "1 KB", "First byte over 1 KB should be represented in the KB branch."), arguments(-KB_CO - 1, "-1 KB", "Negative size just beyond -1 KB; falls into the KB branch with a negative value."));
    }

    private static Stream<Arguments> megabytesProvider() {
        return Stream.of(arguments(MB_CO, "1 MB", "Exact 1 MB (1024*1024 bytes). inMB = 1, inGB = 0, therefore the MB branch is taken."), arguments(5 * MB_CO, "5 MB", "Five megabytes. inMB = 5, inGB = 0, triggers the MB branch."), arguments(MB_CO - 1, "1023 KB", "One byte less than 1 MB should be reported in whole KB."), arguments(MB_CO + 1, "1 MB", "One byte over exactly 1 MB; integer division keeps the MB value at 1."), arguments(-MB_CO - 1, "-1 MB", "Negative size just beyond -1 MB; falls into the MB branch with a negative value."), arguments(1073741823L, "1023 MB", "Size just below 1 GB (1024*1024*1024‑1 bytes). inGB = 0, inMB = 1023, so the method returns \"1023 MB\"."));
    }

    private static Stream<Arguments> gigabytesProvider() {
        return Stream.of(arguments(GB_CO, "1 GB", "Exact 1 GB (1024*1024*1024 bytes). inGB = 1, the final branch returns \"1 GB\"."), arguments(5 * GB_CO, "5 GB", "Five gigabytes (5 * 1024 * 1024 * 1024). inGB = 5, the last return statement should produce \"5 GB\"."), arguments(GB_CO - 1, "1023 MB", "One byte less than 1 GB should be reported in whole MB."), arguments(GB_CO + 1, "1 GB", "One byte over exactly 1 GB; still falls into the GB branch with value 1."), arguments(GB_CO + KB_CO, "1 GB", "Just over 1 GB by one kilobyte; integer division yields 1 GB."), arguments(1073741825L, "1 GB", "One byte over exactly 1 GB; still falls into the GB branch with value 1."), arguments(9223372036854775807L, "8589934591 GB", "Maximum positive long value; verifies that the method correctly computes the GB representation without overflow."));
    }

    @Test
    void whenSizeIsLessThanOneKB_thenReturnsBytes() {
        FileSize fs = new FileSize(8);
        assertEquals("8 Bytes", fs.toString(), "A size smaller than 1 KB should be expressed in bytes");
    }

    @Test
    void whenSizeIsExactlyOneKB_thenReturnsKB() {
        FileSize fs = new FileSize(KB_CO);
        assertEquals("1 KB", fs.toString(), "Exactly 1 KB should be expressed as \"1 KB\"");
    }

    @Test
    void whenSizeIsBetweenOneKBAndOneMB_thenReturnsWholeKB() {
        // 8 KB + 3 bytes – the remainder is ignored by the implementation.
        FileSize fs = new FileSize(8 * KB_CO + 3);
        assertEquals("8 KB", fs.toString(), "Remainder bytes are discarded; only whole KB are shown");
    }

    @Test
    void whenSizeIsExactlyOneMB_thenReturnsMB() {
        FileSize fs = new FileSize(MB_CO);
        assertEquals("1 MB", fs.toString(), "Exactly 1 MB should be expressed as \"1 MB\"");
    }

    @Test
    void whenSizeIsBetweenOneMBAndOneGB_thenReturnsWholeMB() {
        // 8 MB + 3 KB – remainder KB is ignored.
        FileSize fs = new FileSize(8 * MB_CO + 3 * KB_CO);
        assertEquals("8 MB", fs.toString(), "Only whole MB are shown when size is in the MB range");
    }

    @Test
    void whenSizeIsExactlyOneGB_thenReturnsGB() {
        FileSize fs = new FileSize(GB_CO);
        assertEquals("1 GB", fs.toString(), "Exactly 1 GB should be expressed as \"1 GB\"");
    }

    @Test
    void whenSizeIsMultipleGB_thenReturnsWholeGB() {
        FileSize fs = new FileSize(8 * GB_CO);
        assertEquals("8 GB", fs.toString(), "Whole GB values should be displayed without remainder");
    }

    @Test
    void whenSizeIsZero_thenReturnsZeroBytes() {
        FileSize fs = new FileSize(0);
        assertEquals("0 Bytes", fs.toString(), "Zero size should be reported as \"0 Bytes\"");
    }

    @Test
    void whenSizeIsJustBelowNextUnit_thenReturnsCurrentUnit() {
        // One byte less than 1 KB
        FileSize justBelowKB = new FileSize(KB_CO - 1);
        assertEquals("0 Bytes", justBelowKB.toString(), "One byte less than 1 KB should still be reported in bytes");
        // One byte less than 1 MB
        FileSize justBelowMB = new FileSize(MB_CO - 1);
        assertEquals((MB_CO - 1) / KB_CO + " KB", justBelowMB.toString(), "One byte less than 1 MB should be reported in whole KB");
        // One byte less than 1 GB
        FileSize justBelowGB = new FileSize(GB_CO - 1);
        assertEquals((GB_CO - 1) / MB_CO + " MB", justBelowGB.toString(), "One byte less than 1 GB should be reported in whole MB");
    }

    /**
     * Bytes group – size values that stay in the first branch
     * ( {@code inKB == 0} ).
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("bytesProvider")
    void whenSizeIsInBytesBranch(long size, String expected, String description) {
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), description);
    }

    /**
     * Kilobytes group – size values that fall into the KB branch.
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("kilobytesProvider")
    void whenSizeIsInKilobytesBranch(long size, String expected, String description) {
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), description);
    }

    /**
     * Megabytes group – size values that fall into the MB branch.
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("megabytesProvider")
    void whenSizeIsInMegabytesBranch(long size, String expected, String description) {
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), description);
    }

    /**
     * Gigabytes group – size values that fall into the GB branch.
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("gigabytesProvider")
    void whenSizeIsInGigabytesBranch(long size, String expected, String description) {
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), description);
    }
}
