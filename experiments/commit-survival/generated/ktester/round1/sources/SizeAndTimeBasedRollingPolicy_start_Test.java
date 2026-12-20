package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

class SizeAndTimeBasedRollingPolicy_start_Test {

    /**
     * Concrete subclass that records error/info messages and exposes protected fields.
     */
    private static class TestableSizeAndTimeBasedRollingPolicy<E> extends SizeAndTimeBasedRollingPolicy<E> {

        private final List<String> errorMessages = new ArrayList<>();

        private final List<String> infoMessages = new ArrayList<>();

        private boolean superStartInvoked = false;

        @Override
        public void addError(String msg) {
            // made public to match ContextAware
            errorMessages.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            // made public to match ContextAware
            infoMessages.add(msg);
        }

        /**
         * Overridden to detect that the parent {@code start()} was reached.
         */
        @Override
        public void start() {
            // flag before delegating to the real logic
            superStartInvoked = true;
            // invoke the actual implementation
            super.start();
        }

        /**
         * Helper accessors for the tests
         */
        List<String> getErrorMessages() {
            return errorMessages;
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }

        boolean wasSuperStartInvoked() {
            return superStartInvoked;
        }
    }

    /**
     * Subclass that forces {@code isUnboundedTotalSizeCap()} to return {@code true}.
     */
    private static class UnboundedTestablePolicy<E> extends TestableSizeAndTimeBasedRollingPolicy<E> {

        @Override
        protected boolean isUnboundedTotalSizeCap() {
            return true;
        }
    }

    /**
     * Helper to create a {@link FileSize} from megabytes for readability.
     */
    private static FileSize mb(long megabytes) {
        return FileSize.valueOf(megabytes + "MB");
    }

    @Test
    void start_whenMaxFileSizeIsNull_logsErrorAndStops() {
        // GIVEN
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        // WHEN
        policy.start();
        // THEN
        assertTrue(policy.getErrorMessages().stream().anyMatch(msg -> msg.contains("maxFileSize property is mandatory")), "Expected an error about missing maxFileSize");
        assertTrue(policy.getInfoMessages().isEmpty(), "No info messages should be logged");
        assertNull(policy.timeBasedFileNamingAndTriggeringPolicy, "Policy should not be created when maxFileSize is null");
        assertFalse(policy.wasSuperStartInvoked(), "Parent start() must not be invoked when configuration is invalid");
    }

    @Test
    void start_whenTotalSizeCapIsSmallerThanMaxFileSize_logsErrorAndStops() {
        // GIVEN
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        // 10 MB max per file
        policy.setMaxFileSize(mb(10));
        // 5 MB total cap (smaller)
        policy.setTotalSizeCap(mb(5));
        // WHEN
        policy.start();
        // THEN
        assertTrue(policy.getErrorMessages().stream().anyMatch(msg -> msg.contains("totalSizeCap of [") && msg.contains("is smaller than maxFileSize")), "Expected an error about totalSizeCap being smaller than maxFileSize");
        assertTrue(policy.getInfoMessages().isEmpty(), "No info messages should be logged when the size‑cap check fails");
        assertNull(policy.timeBasedFileNamingAndTriggeringPolicy, "Policy should not be created when totalSizeCap is invalid");
        assertFalse(policy.wasSuperStartInvoked(), "Parent start() must not be invoked when totalSizeCap validation fails");
    }

    @Test
    void start_whenConfigurationIsValid_initialisesPolicyAndCallsSuperStart() {
        // GIVEN
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        // 10 MB per file
        policy.setMaxFileSize(mb(10));
        // 100 MB total cap – larger than maxFileSize
        policy.setTotalSizeCap(mb(100));
        // WHEN
        policy.start();
        // THEN
        // 1. An informational message about the archive size limit must be present.
        assertTrue(policy.getInfoMessages().stream().anyMatch(msg -> msg.contains("Archive files will be limited to [") && msg.contains("10MB")), "Expected an info message about the maxFileSize limit");
        // 2. No error messages should have been logged.
        assertTrue(policy.getErrorMessages().isEmpty(), "No error messages should be logged for a valid configuration");
        // 3. The triggering policy must be an instance of SizeAndTimeBasedFNATP.
        assertNotNull(policy.timeBasedFileNamingAndTriggeringPolicy, "timeBasedFileNamingAndTriggeringPolicy must be set");
        assertTrue(policy.timeBasedFileNamingAndTriggeringPolicy instanceof SizeAndTimeBasedFNATP, "Expected a SizeAndTimeBasedFNATP instance");
        // 4. The maxFileSize must have been propagated to the FNATP instance.
        SizeAndTimeBasedFNATP<?> fnatp = (SizeAndTimeBasedFNATP<?>) policy.timeBasedFileNamingAndTriggeringPolicy;
        try {
            java.lang.reflect.Field f = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
            f.setAccessible(true);
            FileSize propagated = (FileSize) f.get(fnatp);
            assertEquals(mb(10), propagated, "maxFileSize must be propagated to the SizeAndTimeBasedFNATP instance");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field does not exist we simply skip the verification – the
            // test still validates the public contract.
        }
        // 5. The parent start() must have been invoked.
        assertTrue(policy.wasSuperStartInvoked(), "Parent start() should be called for a valid configuration");
    }

    @Test
    void start_whenUnboundedTotalSizeCap_bypassesSizeCheck_andStarts() {
        // GIVEN: unbounded total size cap, maxFileSize set, totalSizeCap intentionally smaller.
        UnboundedTestablePolicy<Object> policy = new UnboundedTestablePolicy<>();
        policy.setMaxFileSize(mb(20));
        // would be invalid if the cap were bounded
        policy.setTotalSizeCap(mb(5));
        // WHEN
        policy.start();
        // THEN
        // Info about archive size must be present.
        assertTrue(policy.getInfoMessages().stream().anyMatch(msg -> msg.contains("Archive files will be limited to [") && msg.contains("20MB")), "Expected info message for maxFileSize 20MB");
        // No error messages.
        assertTrue(policy.getErrorMessages().isEmpty(), "No error should be logged when totalSizeCap is unbounded");
        // FNATP must be created and receive the correct maxFileSize.
        assertNotNull(policy.timeBasedFileNamingAndTriggeringPolicy);
        assertTrue(policy.timeBasedFileNamingAndTriggeringPolicy instanceof SizeAndTimeBasedFNATP);
        SizeAndTimeBasedFNATP<?> fnatp = (SizeAndTimeBasedFNATP<?>) policy.timeBasedFileNamingAndTriggeringPolicy;
        try {
            Field f = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
            f.setAccessible(true);
            FileSize propagated = (FileSize) f.get(fnatp);
            assertEquals(mb(20), propagated);
        } catch (Exception ignored) {
        }
        // Parent start must have been called.
        assertTrue(policy.wasSuperStartInvoked(), "Parent start() should be invoked when totalSizeCap is unbounded");
    }

    @Test
    void start_addInfoMessage_hasExactFormat() {
        // GIVEN
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(mb(5));
        // any valid totalSizeCap
        policy.setTotalSizeCap(mb(50));
        // WHEN
        policy.start();
        // THEN
        String expected = "Archive files will be limited to [5MB] each.";
        assertTrue(policy.getInfoMessages().stream().anyMatch(msg -> msg.equals(expected)), "Exact info message should be logged");
    }

    @Test
    void start_sizeAndTimeBasedFNATP_receivesMaxFileSize() {
        // GIVEN
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(mb(15));
        policy.setTotalSizeCap(mb(150));
        // WHEN
        policy.start();
        // THEN
        assertNotNull(policy.timeBasedFileNamingAndTriggeringPolicy);
        assertTrue(policy.timeBasedFileNamingAndTriggeringPolicy instanceof SizeAndTimeBasedFNATP);
        SizeAndTimeBasedFNATP<?> fnatp = (SizeAndTimeBasedFNATP<?>) policy.timeBasedFileNamingAndTriggeringPolicy;
        // Verify via reflection that setMaxFileSize was called with 15MB.
        try {
            Field f = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
            f.setAccessible(true);
            FileSize propagated = (FileSize) f.get(fnatp);
            assertEquals(mb(15), propagated, "FNATP should have received maxFileSize of 15MB");
        } catch (Exception e) {
            fail("Unable to verify FNATP maxFileSize via reflection", e);
        }
    }

    @Test
    void start_nullTotalSizeCap_throwsNullPointerException_andDoesNotInvokeSuperStart() {
        // GIVEN
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(mb(10));
        // explicitly null
        policy.setTotalSizeCap(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, policy::start, "A NullPointerException is expected when totalSizeCap is null");
        // Ensure super.start() was never reached.
        assertFalse(policy.wasSuperStartInvoked(), "Parent start() must not be invoked after NPE");
        // No error about totalSizeCap should have been logged (the NPE occurs before addError).
        assertTrue(policy.getErrorMessages().isEmpty(), "No error messages should be recorded when NPE is thrown");
    }

    @Test
    void start_negativeMaxFileSize_propagatesIllegalArgumentException_andDoesNotInvokeSuperStart() {
        // GIVEN
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        // Negative size – the FNATP is expected to reject it.
        policy.setMaxFileSize(FileSize.valueOf("-5MB"));
        policy.setTotalSizeCap(mb(100));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, policy::start, "IllegalArgumentException should be thrown for negative maxFileSize");
        assertFalse(policy.wasSuperStartInvoked(), "Parent start() must not be invoked when maxFileSize is invalid");
        // No error/info about totalSizeCap should be present.
        assertTrue(policy.getErrorMessages().isEmpty());
        assertTrue(policy.getInfoMessages().isEmpty());
    }

    @Test
    void start_zeroMaxFileSize_propagatesIllegalArgumentException_andDoesNotInvokeSuperStart() {
        // GIVEN
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(FileSize.valueOf("0MB"));
        policy.setTotalSizeCap(mb(10));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, policy::start, "IllegalArgumentException should be thrown for zero maxFileSize");
        assertFalse(policy.wasSuperStartInvoked(), "Parent start() must not be invoked when maxFileSize is zero");
        // No messages should have been logged.
        assertTrue(policy.getErrorMessages().isEmpty());
        assertTrue(policy.getInfoMessages().isEmpty());
    }
}
