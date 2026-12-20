package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedRollingPolicy_start_Test {

    private TestPolicy policy;

    /**
     * Concrete subclass that captures calls to the protected logging methods of
     * {@link SizeAndTimeBasedRollingPolicy}.  It also inherits all behaviour
     * of the real class, so the {@code start()} implementation under test is
     * executed unchanged.
     */
    private static class TestPolicy extends SizeAndTimeBasedRollingPolicy<Object> {

        final List<String> errors = new ArrayList<>();

        final List<String> infos = new ArrayList<>();

        @Override
        public void addError(String msg) {
            // made public to match ContextAware
            errors.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            // made public to match ContextAware
            infos.add(msg);
        }

        List<String> getErrors() {
            return errors;
        }

        List<String> getInfos() {
            return infos;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear any state that might have been left behind.
        policy = null;
    }

    /**
     * Helper to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // field might be declared in the concrete class itself
            try {
                Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper to set a private boolean flag that determines whether the totalSizeCap is unbounded.
     */
    private static void setUnboundedTotalSizeCap(TestPolicy policy, boolean value) {
        try {
            Field f = policy.getClass().getSuperclass().getDeclaredField("unboundedTotalSizeCap");
            f.setAccessible(true);
            f.setBoolean(policy, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void whenMaxFileSizeIsNull_startAddsErrorAndReturns() {
        // maxFileSize is left null (default)
        policy.start();
        assertEquals(1, policy.getErrors().size(), "Exactly one error should be reported when maxFileSize is not set");
        assertTrue(policy.getErrors().get(0).contains("maxFileSize property is mandatory"));
        assertTrue(policy.getInfos().isEmpty(), "No info messages should be logged when start aborts early");
    }

    @Test
    void whenTotalSizeCapSmallerThanMaxFileSize_startAddsErrorAndReturns() {
        // configure maxFileSize = 10 MB
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("10MB"));
        // configure totalSizeCap = 5 MB (smaller than maxFileSize)
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("5MB"));
        // make the cap bounded
        setUnboundedTotalSizeCap(policy, false);
        policy.start();
        assertEquals(1, policy.getErrors().size(), "Exactly one error should be reported when totalSizeCap < maxFileSize");
        String err = policy.getErrors().get(0);
        assertTrue(err.contains("totalSizeCap of [5MB] is smaller than maxFileSize [10MB]"), "Error message should mention the mismatched sizes");
        assertTrue(policy.getInfos().isEmpty(), "No info messages should be logged when start aborts due to size mismatch");
    }

    @Test
    void whenConfigurationIsValid_startInitialisesPolicyAndLogsInfo() throws Exception {
        // configure a valid maxFileSize = 10 MB
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("10MB"));
        // configure a totalSizeCap larger than maxFileSize = 20 MB
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("20MB"));
        // make the cap bounded
        setUnboundedTotalSizeCap(policy, false);
        policy.start();
        // No errors should be reported
        assertTrue(policy.getErrors().isEmpty(), "No errors should be logged for a valid configuration");
        // An info message about the archive file size limit should be present
        assertEquals(1, policy.getInfos().size(), "Exactly one info message should be logged for a valid configuration");
        assertTrue(policy.getInfos().get(0).contains("Archive files will be limited to [10MB]"), "Info message should contain the configured maxFileSize");
        // Verify that the internal triggering policy is of the expected type
        Field tnftpField = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        tnftpField.setAccessible(true);
        Object tnftp = tnftpField.get(policy);
        assertNotNull(tnftp, "timeBasedFileNamingAndTriggeringPolicy must be set");
        assertTrue(tnftp instanceof SizeAndTimeBasedFileNamingAndTriggeringPolicy, "The triggering policy should be an instance of SizeAndTimeBasedFileNamingAndTriggeringPolicy");
    }

    @Test
    void whenTotalSizeCapEqualsMaxFileSize_startSucceeds() throws Exception {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("100MB"));
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("100MB"));
        setUnboundedTotalSizeCap(policy, false);
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors expected when sizes are equal");
        assertFalse(policy.getInfos().isEmpty(), "Info message should be logged");
    }

    @Test
    void whenTotalSizeCapLargerThanMaxFileSize_startSucceeds() throws Exception {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("100MB"));
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("500MB"));
        setUnboundedTotalSizeCap(policy, false);
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors expected when totalSizeCap > maxFileSize");
        assertFalse(policy.getInfos().isEmpty(), "Info message should be logged");
    }

    @Test
    void whenTotalSizeCapIsUnbounded_startSucceeds() throws Exception {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("200MB"));
        // totalSizeCap is irrelevant when unbounded; leave it null
        setUnboundedTotalSizeCap(policy, true);
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors expected when totalSizeCap is unbounded");
        assertFalse(policy.getInfos().isEmpty(), "Info message should be logged");
    }

    @Test
    void whenTotalSizeCapJustOneByteSmaller_startAddsError() {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("100MB"));
        // 100 MB = 104857600 bytes, so 99.999999 MB ≈ 104857599 bytes
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("99.999999MB"));
        setUnboundedTotalSizeCap(policy, false);
        policy.start();
        assertEquals(1, policy.getErrors().size(), "Exactly one error should be reported when totalSizeCap is 1 byte smaller");
        assertTrue(policy.getErrors().get(0).contains("totalSizeCap of [99.999999MB] is smaller than maxFileSize [100MB]"));
    }

    @Test
    void whenUnboundedTrueAndTotalSizeCapSmaller_startSucceeds() throws Exception {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("200MB"));
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("50MB"));
        setUnboundedTotalSizeCap(policy, true);
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors expected when cap is unbounded even if totalSizeCap is smaller");
        assertFalse(policy.getInfos().isEmpty(), "Info message should be logged");
    }

    @Test
    void whenZeroByteSizes_startSucceeds() throws Exception {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("0B"));
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("0B"));
        setUnboundedTotalSizeCap(policy, false);
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "Zero‑byte maxFileSize should not cause an error");
        assertFalse(policy.getInfos().isEmpty(), "Info message should be logged for zero‑byte size");
        assertTrue(policy.getInfos().get(0).contains("Archive files will be limited to [0B]"));
    }

    @Test
    void whenExtremelyLargeSizes_startSucceeds() throws Exception {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("1TB"));
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("10TB"));
        setUnboundedTotalSizeCap(policy, false);
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "Very large sizes should be accepted");
        assertFalse(policy.getInfos().isEmpty(), "Info message should be logged");
    }

    @Test
    void addInfoMessageReflectsExactMaxFileSize() throws Exception {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("123KB"));
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("200KB"));
        setUnboundedTotalSizeCap(policy, false);
        policy.start();
        assertEquals(1, policy.getInfos().size(), "Exactly one info message should be produced");
        assertTrue(policy.getInfos().get(0).contains("Archive files will be limited to [123KB] each."), "Info message must contain the exact maxFileSize value");
    }

    @Test
    void whenTotalSizeCapIsNull_andBoundedFlagFalse_NullPointerExceptionIsThrown() {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("50MB"));
        // totalSizeCap left null
        setUnboundedTotalSizeCap(policy, false);
        assertThrows(NullPointerException.class, () -> policy.start(), "Accessing totalSizeCap.getSize() when totalSizeCap is null should throw NPE");
    }

    @Test
    void whenMaxFileSizeIsNegative_startThrowsIllegalArgumentException() {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("-10MB"));
        // totalSizeCap must be >= maxFileSize; set a large value to avoid earlier failure
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("100MB"));
        setUnboundedTotalSizeCap(policy, false);
        assertThrows(IllegalArgumentException.class, () -> policy.start(), "Negative maxFileSize should cause IllegalArgumentException from the embedded policy");
    }

    @Test
    void whenRequiredParentConfigurationMissing_superStartPropagatesIllegalStateException() throws Exception {
        // Set a valid maxFileSize and make the cap unbounded so SizeAndTimeBasedRollingPolicy
        // itself does not abort.
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("100MB"));
        setUnboundedTotalSizeCap(policy, true);
        // The parent class expects a non‑null fileNamePattern.  Force it to null.
        // field is declared in TimeBasedRollingPolicy
        setPrivateField(policy, "fileNamePattern", null);
        // The call to super.start() should now throw IllegalStateException.
        assertThrows(IllegalStateException.class, () -> policy.start(), "Missing required configuration in the parent should cause IllegalStateException");
    }

    @Test
    void startCreatesAndConfiguresSizeAndTimeBasedFileNamingAndTriggeringPolicy() throws Exception {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf("50MB"));
        setPrivateField(policy, "totalSizeCap", FileSize.valueOf("200MB"));
        setUnboundedTotalSizeCap(policy, false);
        policy.start();
        // Verify the internal triggering policy type
        Field tnftpField = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        tnftpField.setAccessible(true);
        Object tnftp = tnftpField.get(policy);
        assertNotNull(tnftp, "Triggering policy must be instantiated");
        assertTrue(tnftp instanceof SizeAndTimeBasedFileNamingAndTriggeringPolicy, "Triggering policy should be a SizeAndTimeBasedFileNamingAndTriggeringPolicy");
        // Verify that the embedded policy received the same maxFileSize
        Field maxSizeField = SizeAndTimeBasedFileNamingAndTriggeringPolicy.class.getDeclaredField("maxFileSize");
        maxSizeField.setAccessible(true);
        FileSize configured = (FileSize) maxSizeField.get(tnftp);
        assertEquals(FileSize.valueOf("50MB"), configured, "Embedded policy must be configured with the same maxFileSize");
    }

    @ParameterizedTest(name = "[{index}] max={0}, total={1}, unbounded={2}")
    @CsvSource({ // max, total, unbounded
    // totalSizeCap ignored when unbounded
    "'10MB', '20MB', false", // totalSizeCap ignored when unbounded
    "'100MB', '100MB', false", "'200MB', '', true", "'0B', '0B', false", "'1TB', '10TB', false" })
    void validConfigurations_startSucceeds(String max, String total, boolean unbounded) throws Exception {
        setPrivateField(policy, "maxFileSize", FileSize.valueOf(max));
        if (!total.isEmpty()) {
            setPrivateField(policy, "totalSizeCap", FileSize.valueOf(total));
        }
        setUnboundedTotalSizeCap(policy, unbounded);
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors should be logged for valid configuration: max=" + max + ", total=" + total + ", unbounded=" + unbounded);
        assertFalse(policy.getInfos().isEmpty(), "Info message should be logged for valid configuration");
    }
}
