package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FileSize_toString_Test {

    private static Stream<org.junit.jupiter.params.provider.Arguments> conversionCasesProvider() {
        return Stream.of(// Bytes range
        arguments(0L, "0 Bytes", "Size is zero, inKB == 0 branch should return \"0 Bytes\"."), arguments(500L, "500 Bytes", "Size less than 1 KB (1024), still inKB == 0, expect Bytes representation."), arguments(1023L, "1023 Bytes", "Maximum value that stays in the Bytes branch (just below 1 KB)."), // Kilobytes range
        arguments(1024L, "1 KB", "Exactly 1 KB, inKB == 1, inMB == 0, should hit the KB branch."), arguments(512000L, "500 KB", "Typical KB value (500 KB). inKB > 0, inMB == 0, expects KB output."), arguments(1_048_575L, "1023 KB", "One byte less than 1 MB, still inMB == 0, verifies upper edge of KB branch."), // Megabytes range
        arguments(1_048_576L, "1 MB", "Exactly 1 MB, inMB == 1, inGB == 0, should take the MB branch."), arguments(524_288_000L, "500 MB", "Typical MB value (500 MB). inMB > 0, inGB == 0, expects MB output."), arguments(1_073_741_823L, "1023 MB", "One byte less than 1 GB, still inGB == 0, verifies upper edge of MB branch."), // Gigabytes range
        arguments(1_073_741_824L, "1 GB", "Exactly 1 GB, inGB == 1, should hit the final GB branch."), arguments(5_368_709_120L, "5 GB", "Typical GB value (5 GB). inGB > 0, final branch returns GB representation."), // Negative size (handled by raw arithmetic, no exception)
        arguments(-1024L, "-1024 Bytes", "Negative size (invalid logically) but method uses integer division; inKB == -1, not zero, falls through to GB branch after calculations, resulting in \"-1024 Bytes\" because the first condition (inKB == 0) is false and subsequent divisions truncate toward zero."));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> additionalEdgeCasesProvider() {
        return Stream.of(arguments(1L, "1 Bytes", "Smallest positive size, still in Bytes branch (inKB == 0)."), arguments(-1L, "-1 Bytes", "Negative size whose absolute value is less than 1 KB, division yields inKB == 0, so Bytes branch is taken."), arguments(-1025L, "-1 KB", "Negative size just below -1 KB. inKB == -1, inMB == 0, therefore the KB branch is used."), arguments(1_099_511_627_775L, "1023 GB", "One byte less than 1 TB (1024 GB). inGB == 1023, confirming the upper edge of the GB branch."), arguments(1_099_511_627_776L, "1024 GB", "Exactly 1 TB (1024 GB). Checks that large GB values are correctly reported."), arguments(4_294_967_295L, "3 GB", "Maximum 32‑bit unsigned value (4 GB‑1). Verifies correct GB conversion for values that span multiple gigabytes."), arguments(Long.MAX_VALUE, "8589934591 GB", "Long.MAX_VALUE. Tests that the method handles the largest positive long without overflow and returns the correct GB string."), arguments(Long.MIN_VALUE, "-8589934592 GB", "Long.MIN_VALUE. Ensures that extreme negative values are processed without exception and produce the expected GB representation."));
    }

    @Test
    void testToString_Bytes() {
        // size smaller than 1 KB should be expressed in Bytes
        FileSize fs = new FileSize(0);
        assertEquals("0 Bytes", fs.toString());
        fs = new FileSize(7);
        assertEquals("7 Bytes", fs.toString());
        fs = new FileSize(1023);
        assertEquals("1023 Bytes", fs.toString());
    }

    @Test
    void testToString_Kilobytes() {
        // any size that yields at least 1 KB but less than 1 MB should be expressed in KB
        // exactly 1 KB
        FileSize fs = new FileSize(1024);
        assertEquals("1 KB", fs.toString());
        // 8 KB + 3 bytes → still 8 KB
        fs = new FileSize(8 * 1024 + 3);
        assertEquals("8 KB", fs.toString());
        // just under 1 MB
        fs = new FileSize(1024 * 1024 - 1);
        assertEquals("1023 KB", fs.toString());
    }

    @Test
    void testToString_Megabytes() {
        // any size that yields at least 1 MB but less than 1 GB should be expressed in MB
        // exactly 1 MB
        FileSize fs = new FileSize(1024L * 1024);
        assertEquals("1 MB", fs.toString());
        // 8 MB + 3 KB → still 8 MB
        fs = new FileSize(8L * 1024 * 1024 + 3 * 1024);
        assertEquals("8 MB", fs.toString());
        // just under 1 GB
        fs = new FileSize(1024L * 1024 * 1024 - 1);
        assertEquals("1023 MB", fs.toString());
    }

    @Test
    void testToString_Gigabytes() {
        // any size that yields at least 1 GB should be expressed in GB
        // exactly 1 GB
        FileSize fs = new FileSize(1024L * 1024 * 1024);
        assertEquals("1 GB", fs.toString());
        // 8 GB
        fs = new FileSize(8L * 1024 * 1024 * 1024L);
        assertEquals("8 GB", fs.toString());
        // Very large size – still should be expressed in GB
        fs = new FileSize(Long.MAX_VALUE / 2);
        long expectedGB = fs.getSize() / FileSize.GB_COEFFICIENT;
        assertEquals(expectedGB + " GB", fs.toString());
    }

    /**
     * Covers the "FileSize.toString() conversion cases" group.
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("conversionCasesProvider")
    void testToString_ConversionCases(long size, String expected, String description) {
        // The description is only used for readability in the test report.
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), description);
    }

    /**
     * Covers the "FileSize.toString() additional edge cases" group.
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("additionalEdgeCasesProvider")
    void testToString_AdditionalEdgeCases(long size, String expected, String description) {
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), description);
    }
}
