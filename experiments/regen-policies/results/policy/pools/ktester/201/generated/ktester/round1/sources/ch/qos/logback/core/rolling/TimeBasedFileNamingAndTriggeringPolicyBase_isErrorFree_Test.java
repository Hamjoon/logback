package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.status.StatusManager;
import java.util.List;

class TimeBasedFileNamingAndTriggeringPolicyBase_isErrorFree_Test {

    private static Context context;

    private static RollingFileAppender<Object> rfa;

    private static TimeBasedRollingPolicy<Object> tbrp;

    private static DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

//     private static StatusChecker statusChecker;

    @BeforeAll
    static void setupBeforeAll() {
        // shared objects for all tests
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        tbrp = new TimeBasedRollingPolicy<>();
        fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
    }

    @BeforeEach
    void setupBeforeEach() {
        // wire the components together – this mirrors the configuration performed in
        // Logback's own test suite.
        rfa.setContext(context);
        tbrp.setContext(context);
        fnatp.setContext(context);
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        fnatp.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the policies to avoid side‑effects between tests
        if (tbrp.isStarted()) {
            tbrp.stop();
        }
        if (fnatp.isStarted()) {
            fnatp.stop();
        }
    }

    /**
     * Calls a protected (or private) method on {@code target} via reflection.
     */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        return invokeProtected(target, methodName, new Class<?>[0]);
    }

    /**
     * Shortcut for methods without parameters.
     */
    private static void invokeProtected(Object target, String methodName) throws Exception {
        invokeProtected(target, methodName, new Class<?>[0]);
    }

    /**
     * Group: isErrorFree_initialState
     */
    static Stream<Arguments> isErrorFree_initialState() {
        return Stream.of(Arguments.of());
    }

    /**
     * Group: isErrorFree_afterWithErrors
     */
    static Stream<Arguments> isErrorFree_afterWithErrors() {
        return Stream.of(Arguments.of(true));
    }

    /**
     * Group: isErrorFree_afterSuccessfulStart
     */
    static Stream<Arguments> isErrorFree_afterSuccessfulStart() {
        return Stream.of(Arguments.of("valid"));
    }

    /**
     * Group: isErrorFree_afterFailedStart
     */
    static Stream<Arguments> isErrorFree_afterFailedStart() {
        return Stream.of(Arguments.of("missingRequiredFields"));
    }

    /**
     * Group: isErrorFree_unchangedByOtherOperations
     */
    static Stream<Arguments> isErrorFree_unchangedByOtherOperations() {
        return Stream.of(Arguments.of(1622548800000L, 1622548800000L));
    }

    /**
     * Helper that checks whether the {@link StatusManager} contains an {@link Status}
     * of the given level whose message matches the supplied regular expression.
     */
//     private void assertStatusContains(Status.Level level, String regex) {
//         StatusManager sm = context.getStatusManager();
//         List<Status> list = sm.getCopyOfStatusList();
//         boolean found = list.stream().anyMatch(s -> s.getLevel() == expected.getLevel() && s.getMessage() != null && s.getMessage().matches(regex));
//         assertTrue(found, "Expected a status with level " + expected.getLevel() + " matching: " + regex);
//     }

    @Test
    void testIsErrorFreeWhenConfigurationIsValid() {
        // a simple, valid file name pattern
        tbrp.setFileNamePattern("valid-%d{yyyy-MM-dd}.log");
        // start the rolling policy – this also starts the naming policy
        tbrp.start();
        // the policy should have started without errors
        assertTrue(tbrp.isStarted(), "TimeBasedRollingPolicy should be started");
        assertTrue(fnatp.isStarted(), "Naming policy should be started");
        assertTrue(fnatp.isErrorFree(), "Naming policy should be error‑free for a valid pattern");
    }

    @Test
    void testIsErrorFreeWhenPatternContainsIntegerToken() {
        // pattern containing an unsupported integer token (%i)
        String invalidPattern = "test-%d{yyyy-MM-dd'T'HH}-%i.log.zip";
        tbrp.setFileNamePattern(invalidPattern);
        // start the rolling policy – this will detect the illegal token
        tbrp.start();
        // The rolling policy must not start because of the configuration error
        assertFalse(tbrp.isStarted(), "TimeBasedRollingPolicy should not start with an invalid pattern");
        // The naming policy inherits the error state
        assertFalse(fnatp.isErrorFree(), "Naming policy should report errorFree == false after invalid pattern");
        // Verify that an appropriate error status was recorded
        assertStatusContains(Status.ERROR, ".*Filename pattern .* contains an integer token converter.*");
    }

    @ParameterizedTest
    @MethodSource("isErrorFree_initialState")
    void testIsErrorFree_initialState() {
        // A freshly created naming policy must be error‑free.
        assertTrue(fnatp.isErrorFree(), "Newly instantiated policy should report errorFree == true");
    }

    @ParameterizedTest
    @MethodSource("isErrorFree_afterWithErrors")
    void testIsErrorFree_afterWithErrors(boolean invokeWithErrors) throws Exception {
        // Expose the protected withErrors() via reflection.
        if (invokeWithErrors) {
            invokeProtected(fnatp, "withErrors");
        }
        assertFalse(fnatp.isErrorFree(), "After invoking withErrors() the policy must report errorFree == false");
    }

    @ParameterizedTest
    @MethodSource("isErrorFree_afterSuccessfulStart")
    void testIsErrorFree_afterSuccessfulStart(String configurePolicy) {
        // Configure a valid rolling policy (valid pattern) and start it.
        if ("valid".equals(configurePolicy)) {
            tbrp.setFileNamePattern("valid-%d{yyyy-MM-dd}.log");
            // this also starts fnatp
            tbrp.start();
        }
        assertTrue(tbrp.isStarted(), "TimeBasedRollingPolicy should be started");
        assertTrue(fnatp.isStarted(), "Naming policy should be started");
        assertTrue(fnatp.isErrorFree(), "After a successful start the policy must remain error‑free");
    }

    @ParameterizedTest
    @MethodSource("isErrorFree_afterFailedStart")
    void testIsErrorFree_afterFailedStart(String configurePolicy) {
        // Simulate a mis‑configuration: do NOT set a file name pattern.
        if ("missingRequiredFields".equals(configurePolicy)) {
            // Intentionally leave the pattern unset – start() will detect the error.
            tbrp.start();
        }
        // The rolling policy should refuse to start and the naming policy must be marked as erroneous.
        assertFalse(tbrp.isStarted(), "TimeBasedRollingPolicy must not start with missing configuration");
        assertFalse(fnatp.isErrorFree(), "Naming policy should report errorFree == false after a failed start");
        // Verify that an error status was recorded
        assertStatusContains(Status.ERROR, ".*FileNamePattern must be set.*");
    }

    @ParameterizedTest
    @MethodSource("isErrorFree_unchangedByOtherOperations")
    void testIsErrorFree_unchangedByOtherOperations(long currentTime, long dateInCurrentPeriod) throws Exception {
        // First, start the policy correctly so that it is in a normal running state.
        tbrp.setFileNamePattern("valid-%d{yyyy-MM-dd}.log");
        tbrp.start();
        assertTrue(fnatp.isErrorFree(), "Pre‑condition: policy must be error‑free after successful start");
        // Call the two protected mutators that must NOT affect the error flag.
        invokeProtected(fnatp, "setCurrentTime", new Class<?>[] { long.class }, currentTime);
        invokeProtected(fnatp, "setDateInCurrentPeriod", new Class<?>[] { long.class }, dateInCurrentPeriod);
        // The flag must remain true.
        assertTrue(fnatp.isErrorFree(), "Operations that do not affect error handling must leave errorFree unchanged");
    }
}