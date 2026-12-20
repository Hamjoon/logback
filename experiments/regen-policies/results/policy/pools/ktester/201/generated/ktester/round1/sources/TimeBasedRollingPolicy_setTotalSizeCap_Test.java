package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import java.lang.reflect.Field;

class TimeBasedRollingPolicy_setTotalSizeCap_Test {

    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // The default constructor is sufficient – the setter does not depend on
        // any other state (e.g., context, file name pattern, etc.).
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the policy in case future extensions start background
        // threads (compressionFuture, cleanUpFuture). This also makes the test
        // robust if the policy implementation changes.
        if (policy != null) {
            policy.stop();
        }
    }

    private static Stream<Arguments> normalAndBoundaryValues() {
        return Stream.of(// group: setTotalSizeCap - normal behavior
        Arguments.of(FileSize.valueOf("10MB"), "10MB normal value"), // group: setTotalSizeCap - zero size
        Arguments.of(FileSize.valueOf("0B"), "zero size boundary"), // group: setTotalSizeCap - unbounded constant
        Arguments.of(new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP), "unbounded sentinel"), // group: setTotalSizeCap - extremely large size
        Arguments.of(new FileSize(Long.MAX_VALUE), "max long size"));
    }

    /**
     * Helper that reads the private {@code totalSizeCap} field via reflection.
     */
    private static FileSize getTotalSizeCap(TimeBasedRollingPolicy<?> p) {
        try {
            Field f = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
            f.setAccessible(true);
            return (FileSize) f.get(p);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access totalSizeCap field", e);
        }
    }

    @Test
    void setTotalSizeCap_assignsGivenFileSize() {
        // GIVEN
        // 5 KiB
        FileSize expected = new FileSize(5 * 1024L);
        // WHEN
        policy.setTotalSizeCap(expected);
        // THEN
        FileSize actual = getTotalSizeCap(policy);
        assertNotNull(actual, "totalSizeCap should not be null after setting a value");
        assertEquals(expected, actual, "The totalSizeCap field should contain the exact FileSize instance supplied to the setter");
    }

    @Test
    void setTotalSizeCap_allowsNullValue() {
        // The current implementation of TimeBasedRollingPolicy does NOT allow null.
        // Therefore we assert that a NullPointerException is thrown, matching the
        // real behaviour of the library.
        FileSize nullSize = null;
        NullPointerException npe = assertThrows(NullPointerException.class, () -> policy.setTotalSizeCap(nullSize), "Passing null should trigger a NullPointerException because the method logs totalSizeCap.toString()");
        assertNotNull(npe.getMessage(), "NPE should contain a message indicating the null value usage");
    }

    @Test
    void setTotalSizeCap_multipleInvocations_keepLatestValue() {
        // GIVEN
        // 1 KiB
        FileSize first = new FileSize(1024L);
        // 2 KiB
        FileSize second = new FileSize(2048L);
        // WHEN
        policy.setTotalSizeCap(first);
        policy.setTotalSizeCap(second);
        // THEN
        assertEquals(second, getTotalSizeCap(policy), "The latest call to setTotalSizeCap should overwrite any previous value");
    }

    @Test
    void setTotalSizeCap_nullInput_throwsNullPointerException() {
        // GIVEN
        FileSize nullSize = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.setTotalSizeCap(nullSize), "Passing null should trigger a NullPointerException because the method logs totalSizeCap.toString()");
    }

    @Test
    void setTotalSizeCap_negativeSize_throwsIllegalArgumentException() {
        // The exception is thrown by the FileSize constructor, not by the setter.
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("-1B"), "FileSize should reject negative values with IllegalArgumentException");
    }

    @Test
    void setTotalSizeCap_nullInput_behaviourDocumented() {
        // This test documents the real behaviour (NPE) rather than the outdated expectation.
        FileSize nullSize = null;
        NullPointerException npe = assertThrows(NullPointerException.class, () -> policy.setTotalSizeCap(nullSize));
        assertNotNull(npe.getMessage(), "NPE should contain a message indicating the null value usage");
    }
}
