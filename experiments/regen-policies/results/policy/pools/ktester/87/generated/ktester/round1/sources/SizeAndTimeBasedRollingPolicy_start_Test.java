package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedRollingPolicy_start_Test {

    private TestablePolicy policy;

    private ContextBase context;

    /**
     * Concrete subclass that records error/info messages and allows the
     * {@code isUnboundedTotalSizeCap()} flag to be set.
     */
    static class TestablePolicy extends SizeAndTimeBasedRollingPolicy<Object> {

        private final List<String> errors = new ArrayList<>();

        private final List<String> infos = new ArrayList<>();

        // default: bounded
        private boolean unboundedTotalSizeCap = false;

        @Override
        public void addError(String msg) {
            // <-- must be public
            errors.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            // <-- must be public
            infos.add(msg);
        }

        /**
         * Allows tests to control the result of {@code isUnboundedTotalSizeCap()}.
         */
        @Override
        protected boolean isUnboundedTotalSizeCap() {
            return unboundedTotalSizeCap;
        }

        void setUnboundedTotalSizeCap(boolean flag) {
            this.unboundedTotalSizeCap = flag;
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
        context = new ContextBase();
        policy = new TestablePolicy();
        policy.setContext(context);
        // A minimal valid file name pattern – required by the parent start()
        // when the policy actually reaches super.start().
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects.
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    /**
     * Helper to obtain the private {@code timeBasedFileNamingAndTriggeringPolicy}
     *  field from the parent class via reflection.
     */
    private TimeBasedFileNamingAndTriggeringPolicy<Object> getTriggeringPolicy() throws Exception {
        Field f = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> tp = (TimeBasedFileNamingAndTriggeringPolicy<Object>) f.get(policy);
        return tp;
    }

    @Test
    void start_whenMaxFileSizeIsNull_addsErrorAndDoesNotStart() {
        // maxFileSize is left unset (null)
        policy.start();
        // Verify that the appropriate error was recorded.
        assertTrue(policy.getErrors().stream().anyMatch(msg -> msg.contains("maxFileSize property is mandatory")));
        // The policy should not be marked as started.
        assertFalse(policy.isStarted(), "Policy must not be started when maxFileSize is missing");
    }

    @Test
    void start_whenTotalSizeCapSmallerThanMaxFileSize_addsErrorAndDoesNotStart() {
        // Configure a valid maxFileSize.
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        // Configure a totalSizeCap that is *smaller* than maxFileSize.
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));
        policy.start();
        // Expect an error about the nonsensical totalSizeCap.
        assertTrue(policy.getErrors().stream().anyMatch(msg -> msg.contains("totalSizeCap of [") && msg.contains("is smaller than maxFileSize")), "Expected totalSizeCap validation error");
        // Policy must not be started.
        assertFalse(policy.isStarted(), "Policy must not be started when totalSizeCap < maxFileSize");
    }

    @Test
    void start_whenConfigurationIsValid_startsPolicyAndAddsInfo()throws Exception {
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("100MB"));
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors should be recorded for a valid configuration");
        assertTrue(policy.getInfos().stream().anyMatch(msg -> msg.contains("Archive files will be limited to [") && msg.contains("each")), "Expected info about archive file size limit");
        assertTrue(policy.isStarted(), "Policy should be started with a valid configuration");
        // Verify the triggering policy type and that the maxFileSize was propagated.
        TimeBasedFileNamingAndTriggeringPolicy<Object> tp = getTriggeringPolicy();
        assertTrue(tp instanceof SizeAndTimeBasedFNATP, "Expected SizeAndTimeBasedFNATP instance");
        // Use reflection to read the private maxFileSize field inside the FNATP.
        Field maxField = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
        maxField.setAccessible(true);
        FileSize maxInFnatp = (FileSize) maxField.get(tp);
        assertEquals(FileSize.valueOf("10MB"), maxInFnatp, "FNATP should receive the configured maxFileSize");
    }

    @Test
    void start_whenTotalSizeCapEqualsMaxFileSize_isValid() throws Exception {
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors expected when caps are equal");
        assertTrue(policy.isStarted(), "Policy should start when totalSizeCap equals maxFileSize");
    }

    @Test
    void start_whenUnboundedTotalSizeCap_true_ignoresTotalSizeCap() throws Exception {
        policy.setMaxFileSize(FileSize.valueOf("20MB"));
        // totalSizeCap intentionally smaller; should be ignored.
        policy.setTotalSizeCap(FileSize.valueOf("1MB"));
        policy.setUnboundedTotalSizeCap(true);
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors when totalSizeCap is unbounded");
        assertTrue(policy.isStarted(), "Policy should start when totalSizeCap is unbounded");
    }

    @Test
    void start_whenTotalSizeCapLargerThanMaxFileSize_isValid() throws Exception {
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("20MB"));
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors expected when totalSizeCap > maxFileSize");
        assertTrue(policy.isStarted(), "Policy should start when totalSizeCap > maxFileSize");
    }

    @Test
    void start_whenUnboundedAndTotalSizeCapSmaller_isValid() throws Exception {
        policy.setMaxFileSize(FileSize.valueOf("15MB"));
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));
        policy.setUnboundedTotalSizeCap(true);
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors when unbounded flag is true");
        assertTrue(policy.isStarted(), "Policy should start even if totalSizeCap < maxFileSize when unbounded");
    }

    @Test
    void start_whenMaxFileSizeZero_isValid() throws Exception {
        policy.setMaxFileSize(FileSize.valueOf("0B"));
        policy.setTotalSizeCap(FileSize.valueOf("0B"));
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "Zero maxFileSize should not cause errors");
        assertTrue(policy.getInfos().stream().anyMatch(msg -> msg.contains("Archive files will be limited to [0B]")), "Info about zero maxFileSize should be logged");
        assertTrue(policy.isStarted(), "Policy should start with zero maxFileSize");
    }

    @Test
    void start_whenTotalSizeCapNullAndBounded_throwsNullPointerException() {
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        // totalSizeCap left null (default)
        assertThrows(NullPointerException.class, policy::start, "Expected NPE when totalSizeCap is null and policy is bounded");
        assertFalse(policy.isStarted(), "Policy must not be started after NPE");
    }

    @Test
    void start_whenTotalSizeCapNullAndUnbounded_isValid() throws Exception {
        policy.setMaxFileSize(FileSize.valueOf("8MB"));
        policy.setUnboundedTotalSizeCap(true);
        // totalSizeCap remains null
        policy.start();
        assertTrue(policy.getErrors().isEmpty(), "No errors when totalSizeCap is null but unbounded");
        assertTrue(policy.isStarted(), "Policy should start when totalSizeCap is null and unbounded");
    }

    @Test
    void start_whenMaxFileSizeNegative_throwsIllegalArgumentException() {
        // Negative size is accepted by the setter but should cause the FNATP to reject it.
        policy.setMaxFileSize(FileSize.valueOf("-10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("20MB"));
        assertThrows(IllegalArgumentException.class, policy::start, "Expected IllegalArgumentException for negative maxFileSize");
        assertFalse(policy.isStarted(), "Policy must not be started after illegal maxFileSize");
    }

    @Test
    void start_whenTotalSizeCapNegative_logsErrorAndDoesNotStart() {
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("-5MB"));
        policy.start();
        assertTrue(policy.getErrors().stream().anyMatch(msg -> msg.contains("totalSizeCap of [-5MB]") && msg.contains("is smaller than maxFileSize")), "Expected error due to negative totalSizeCap");
        assertFalse(policy.isStarted(), "Policy must not be started when totalSizeCap is negative");
    }
}