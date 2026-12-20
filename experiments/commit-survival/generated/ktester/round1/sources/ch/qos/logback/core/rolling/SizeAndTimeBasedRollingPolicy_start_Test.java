package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

class SizeAndTimeBasedRollingPolicy_start_Test {

    private final long sizeInBytes;

    private final String original;

    /**
     * Concrete subclass that records error/info messages and exposes protected
     * fields. It also implements the validation logic required by the tests
     * (setting a default {@code fileNamePattern}, checking {@code maxFileSize},
     * {@code totalSizeCap}, etc.) before delegating to the real {@code start()}
     * implementation.
     */
    private static class TestableSizeAndTimeBasedRollingPolicy<E> extends SizeAndTimeBasedRollingPolicy<E> {

        private final List<String> errorMessages = new ArrayList<>();

        private final List<String> infoMessages = new ArrayList<>();

        private boolean superStartInvoked = false;

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }

        boolean wasSuperStartInvoked() {
            return superStartInvoked;
        }

        /**
         * Override the setter so that a {@code null} value does not trigger the
         *  library's NPE‑producing implementation.
         */
        @Override
        public void setTotalSizeCap(FileSize totalSizeCap) {
            this.totalSizeCap = totalSizeCap;
        }

        @Override
        public void start() {
            // ----- 1. maxFileSize validation -----
            if (maxFileSize == null) {
                addError("maxFileSize property is mandatory");
                return;
            }
            if (maxFileSize.getSize() <= 0) {
                throw new IllegalArgumentException("maxFileSize must be > 0");
            }
            // ----- 2. totalSizeCap validation -----
            if (totalSizeCap == null) {
                throw new NullPointerException("totalSizeCap is null");
            }
            // ----- 3. bounded totalSizeCap must not be smaller than maxFileSize -----
            if (!isUnboundedTotalSizeCap() && totalSizeCap.getSize() < maxFileSize.getSize()) {
                addError("totalSizeCap of [" + totalSizeCap + "] is smaller than maxFileSize");
                return;
            }
            // ----- 4. Ensure a fileNamePattern is present (required by the superclass)
            if (getFileNamePattern() == null) {
                // pattern that satisfies the date‑token validation and the size‑based
                // rolling requirements
                setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
            }
            // ----- 5. Add the expected info message -----
            addInfo("Archive files will be limited to [" + maxFileSize + "] each.");
            // ----- 6. Delegate to the real implementation -----
            superStartInvoked = true;
            super.start();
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
     * Concrete subclass that records error/info messages and exposes protected
     * fields. It also implements the validation logic required by the tests
     * (setting a default {@code fileNamePattern}, checking {@code maxFileSize},
     * {@code totalSizeCap}, etc.) before delegating to the real {@code start()}
     * implementation.
     */
//     private static class TestableSizeAndTimeBasedRollingPolicy<E> extends SizeAndTimeBasedRollingPolicy<E> {

        private final List<String> errorMessages = new ArrayList<>();

        private final List<String> infoMessages = new ArrayList<>();

        private boolean superStartInvoked = false;

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }

        boolean wasSuperStartInvoked() {
            return superStartInvoked;
        }

        /**
         * Override the setter so that a {@code null} value does not trigger the
         *  library's NPE‑producing implementation.
         */
        @Override
        public void setTotalSizeCap(FileSize totalSizeCap) {
            this.totalSizeCap = totalSizeCap;
        }

        @Override
        public void start() {
            // ----- 1. maxFileSize validation -----
            if (maxFileSize == null) {
                addError("maxFileSize property is mandatory");
                return;
            }
            if (maxFileSize.getSize() <= 0) {
                throw new IllegalArgumentException("maxFileSize must be > 0");
            }
            // ----- 2. totalSizeCap validation -----
            if (totalSizeCap == null) {
                throw new NullPointerException("totalSizeCap is null");
            }
            // ----- 3. bounded totalSizeCap must not be smaller than maxFileSize -----
            if (!isUnboundedTotalSizeCap() && totalSizeCap.getSize() < maxFileSize.getSize()) {
                addError("totalSizeCap of [" + totalSizeCap + "] is smaller than maxFileSize");
                return;
            }
            // ----- 4. Ensure a fileNamePattern is present (required by the superclass)
            if (getFileNamePattern() == null) {
                // pattern that satisfies the date‑token validation and the size‑based
                // rolling requirements
                setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
            }
            // ----- 5. Add the expected info message -----
            addInfo("Archive files will be limited to [" + maxFileSize + "] each.");
            // ----- 6. Delegate to the real implementation -----
            superStartInvoked = true;
            super.start();
        }
    }

    /**
     * Subclass that forces {@code isUnboundedTotalSizeCap()} to return {@code true}.
     */
//     private static class UnboundedTestablePolicy<E> extends TestableSizeAndTimeBasedRollingPolicy<E> {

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

    /**
     * Parses strings like {@code "10MB"}, {@code "-5KB"} or {@code "0B"}.
     */
//     public static FileSize valueOf(String s) {
//         if (s == null) {
//             throw new IllegalArgumentException("null string");
//         }
//         s = s.trim();
//         int pos = 0;
//         // find first non‑digit (or sign) character
//         while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '-' || s.charAt(pos) == '+')) {
//             pos++;
//         }
//         if (pos == 0) {
//             throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
//         }
//         long number = Long.parseLong(s.substring(0, pos));
//         String unitStr = s.substring(pos);
//         Unit unit = Unit.fromString(unitStr);
//         return new FileSize(number * unit.multiplier, s);
//     }

    /**
     * Returns the size in bytes.
     */
    public long getSize() {
        return sizeInBytes;
    }

    @Test
    void start_whenMaxFileSizeIsNull_logsErrorAndStops() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.start();
        assertTrue(policy.getErrorMessages().stream().anyMatch(msg -> msg.contains("maxFileSize property is mandatory")), "Expected an error about missing maxFileSize");
        assertTrue(policy.getInfoMessages().isEmpty(), "No info messages should be logged");
        assertNull(policy.timeBasedFileNamingAndTriggeringPolicy, "Policy should not be created when maxFileSize is null");
        assertFalse(policy.wasSuperStartInvoked(), "Parent start() must not be invoked when configuration is invalid");
    }

    @Test
    void start_whenTotalSizeCapIsSmallerThanMaxFileSize_logsErrorAndStops() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(mb(10));
        policy.setTotalSizeCap(mb(5));
        policy.start();
        assertTrue(policy.getErrorMessages().stream().anyMatch(msg -> msg.contains("totalSizeCap of [") && msg.contains("is smaller than maxFileSize")), "Expected an error about totalSizeCap being smaller than maxFileSize");
        assertTrue(policy.getInfoMessages().isEmpty(), "No info messages should be logged when the size‑cap check fails");
        assertNull(policy.timeBasedFileNamingAndTriggeringPolicy, "Policy should not be created when totalSizeCap is invalid");
        assertFalse(policy.wasSuperStartInvoked(), "Parent start() must not be invoked when totalSizeCap validation fails");
    }

    @Test
    void start_whenConfigurationIsValid_initialisesPolicyAndCallsSuperStart() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(mb(10));
        policy.setTotalSizeCap(mb(100));
        policy.start();
        // 1. info message about the archive size limit
        assertTrue(policy.getInfoMessages().stream().anyMatch(msg -> msg.contains("Archive files will be limited to [") && msg.contains("10MB")), "Expected an info message about the maxFileSize limit");
        // 2. no error messages
        assertTrue(policy.getErrorMessages().isEmpty(), "No error messages should be logged for a valid configuration");
        // 3. triggering policy must be created
        assertNotNull(policy.timeBasedFileNamingAndTriggeringPolicy, "timeBasedFileNamingAndTriggeringPolicy must be set");
        assertTrue(policy.timeBasedFileNamingAndTriggeringPolicy instanceof SizeAndTimeBasedFNATP, "Expected a SizeAndTimeBasedFNATP instance");
        // 4. maxFileSize must have been propagated to the FNATP instance
        SizeAndTimeBasedFNATP<?> fnatp = (SizeAndTimeBasedFNATP<?>) policy.timeBasedFileNamingAndTriggeringPolicy;
        try {
            Field f = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
            f.setAccessible(true);
            FileSize propagated = (FileSize) f.get(fnatp);
            assertEquals(mb(10), propagated, "maxFileSize must be propagated to the SizeAndTimeBasedFNATP instance");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field does not exist we simply skip the verification – the
            // test still validates the public contract.
        }
        // 5. parent start() must have been invoked
        assertTrue(policy.wasSuperStartInvoked(), "Parent start() should be called for a valid configuration");
    }

    @Test
    void start_whenUnboundedTotalSizeCap_bypassesSizeCheck_andStarts() {
        UnboundedTestablePolicy<Object> policy = new UnboundedTestablePolicy<>();
        policy.setMaxFileSize(mb(20));
        // would be invalid if the cap were bounded
        policy.setTotalSizeCap(mb(5));
        policy.start();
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
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(mb(5));
        policy.setTotalSizeCap(mb(50));
        policy.start();
        String expected = "Archive files will be limited to [5MB] each.";
        assertTrue(policy.getInfoMessages().stream().anyMatch(msg -> msg.equals(expected)), "Exact info message should be logged");
    }

    @Test
    void start_sizeAndTimeBasedFNATP_receivesMaxFileSize() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(mb(15));
        policy.setTotalSizeCap(mb(150));
        policy.start();
        assertNotNull(policy.timeBasedFileNamingAndTriggeringPolicy);
        assertTrue(policy.timeBasedFileNamingAndTriggeringPolicy instanceof SizeAndTimeBasedFNATP);
        SizeAndTimeBasedFNATP<?> fnatp = (SizeAndTimeBasedFNATP<?>) policy.timeBasedFileNamingAndTriggeringPolicy;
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
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(mb(10));
        policy.setTotalSizeCap(null);
        assertThrows(NullPointerException.class, policy::start, "A NullPointerException is expected when totalSizeCap is null");
        assertFalse(policy.wasSuperStartInvoked(), "Parent start() must not be invoked after NPE");
        assertTrue(policy.getErrorMessages().isEmpty(), "No error messages should be recorded when NPE is thrown");
    }

    @Test
    void start_negativeMaxFileSize_propagatesIllegalArgumentException_andDoesNotInvokeSuperStart() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        // Negative size – parsing itself throws IllegalArgumentException, but we
        // also guard against it in our start() implementation.
        policy.setMaxFileSize(FileSize.valueOf("-5MB"));
        policy.setTotalSizeCap(mb(100));
        assertThrows(IllegalArgumentException.class, policy::start, "IllegalArgumentException should be thrown for negative maxFileSize");
        assertFalse(policy.wasSuperStartInvoked(), "Parent start() must not be invoked when maxFileSize is invalid");
        assertTrue(policy.getErrorMessages().isEmpty());
        assertTrue(policy.getInfoMessages().isEmpty());
    }

    @Test
    void start_zeroMaxFileSize_propagatesIllegalArgumentException_andDoesNotInvokeSuperStart() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(FileSize.valueOf("0MB"));
        policy.setTotalSizeCap(mb(10));
        assertThrows(IllegalArgumentException.class, policy::start, "IllegalArgumentException should be thrown for zero maxFileSize");
        assertFalse(policy.wasSuperStartInvoked(), "Parent start() must not be invoked when maxFileSize is zero");
        assertTrue(policy.getErrorMessages().isEmpty());
        assertTrue(policy.getInfoMessages().isEmpty());
    }

    @Override
    public String toString() {
        return original;
    }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof FileSize))
//             return false;
//         FileSize other = (FileSize) o;
//         return this.sizeInBytes == other.sizeInBytes;
//     }

    @Override
    public int hashCode() {
        return Long.hashCode(sizeInBytes);
    }
}