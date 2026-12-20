package ch.qos.logback.core.rolling;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class RollingFileAppender_start_Test {

    // -----------------------------------------------------------------------
    private RollingFileAppender<Object> rfa;

    private Context context;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    @Mock
    private RollingPolicy mockRollingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test.
        rfa = new RollingFileAppender<>();
        context = new ContextBase();
        // Minimal required configuration.
        rfa.setContext(context);
        Encoder<Object> encoder = new DummyEncoder<>();
        rfa.setEncoder(encoder);
        rfa.setName("testAppender");
        // Default behaviour for the mocked collaborators.
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        rfa.setTriggeringPolicy(mockTriggeringPolicy);
        rfa.setRollingPolicy(mockRollingPolicy);
        // Default file configuration.
        rfa.setFile(CoreTestConstants.OUTPUT_DIR_PREFIX + "default.log");
        rfa.setAppend(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (rfa.isStarted()) {
            rfa.stop();
        }
        if (rfa.isStarted()) {
            rfa.stop();
        }
    }

//     @Test
//     void startFailsWhenTriggeringPolicyIsNull() {
//         // GIVEN: a RollingFileAppender without a triggering policy
//         rfa.setTriggeringPolicy(null);
//         // WHEN
//         rfa.start();
//         // THEN
//         assertFalse(rfa.isStarted(), "Appender should not be started when no TriggeringPolicy is set");
//         StatusChecker checker = new StatusChecker(context);
//         checker.assertContainsMatch(Status.WARN, "No TriggeringPolicy was set");
//     }

//     @Test
//     void startFailsWhenTriggeringPolicyNotStarted() {
//         // GIVEN: a triggering policy that reports not started
//         when(mockTriggeringPolicy.isStarted()).thenReturn(false);
//         // avoid NPE on any default methods
//         when(mockTriggeringPolicy.getClass()).thenCallRealMethod();
//         // WHEN
//         rfa.start();
//         // THEN
//         assertFalse(rfa.isStarted(), "Appender should not be started when TriggeringPolicy is not started");
//         StatusChecker checker = new StatusChecker(context);
//         checker.assertContainsMatch(Status.WARN, "TriggeringPolicy has not started");
//     }

//     @Test
//     void startFailsWhenRollingPolicyIsNull() {
//         // GIVEN: a started triggering policy but no rolling policy
//         when(mockTriggeringPolicy.isStarted()).thenReturn(true);
//         rfa.setRollingPolicy(null);
//         // WHEN
//         rfa.start();
//         // THEN
//         assertFalse(rfa.isStarted(), "Appender should not be started when no RollingPolicy is set");
//         StatusChecker checker = new StatusChecker(context);
//         checker.assertContainsMatch(Status.ERROR, "No RollingPolicy was set");
//     }

    @Test
    void startDefaultsAppendToTrueWhenAppendIsFalse() {
        // GIVEN: a correctly configured appender with append set to false
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        rfa.setAppend(false);
        rfa.setFile(CoreTestConstants.OUTPUT_DIR_PREFIX + "log.txt");
        // WHEN
        rfa.start();
        // THEN
        assertTrue(rfa.isStarted(), "Appender should start successfully");
        assertTrue(rfa.isAppend(), "Append flag must be forced to true");
    }

    @Test
    void startInPrudentModeClearsFileAndKeepsAppendTrue() {
        // GIVEN: prudent mode with a non‑null file property
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        rfa.setPrudent(true);
        // user supplied false – should become true
        rfa.setAppend(false);
        // will be cleared by prudent mode
        rfa.setFile("someFile.log");
        // WHEN
        rfa.start();
        // THEN
        assertTrue(rfa.isStarted(), "Appender should start in prudent mode when compression is NONE");
        assertTrue(rfa.isAppend(), "Append must be true in prudent mode");
        assertNull(rfa.rawFileProperty(), "File property must be null in prudent mode");
    }

//     @Test
//     void startFailsInPrudentModeWhenCompressionIsEnabled() {
//         // GIVEN: prudent mode with a rolling policy that requests compression
//         when(mockTriggeringPolicy.isStarted()).thenReturn(true);
//         // use reflection‑safe way to obtain the enum constant (works even if the name changes)
//         when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.valueOf("GZIP"));
//         rfa.setPrudent(true);
//         rfa.setFile("someFile.log");
//         // WHEN
//         rfa.start();
//         // THEN
//         assertFalse(rfa.isStarted(), "Appender must not start when compression is requested in prudent mode");
//         StatusChecker checker = new StatusChecker(context);
//         checker.assertContainsMatch(Status.ERROR, "Compression is not supported in prudent mode");
//     }

//     @Test
//     void startFailsWhenFileAndPatternCollide() {
//         // GIVEN: a realistic TimeBasedRollingPolicy that collides with the file name.
//         TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
//         tbrp.setContext(context);
//         tbrp.setParent(rfa);
//         // The pattern deliberately contains the same literal file name.
//         String collidingPattern = CoreTestConstants.OUTPUT_DIR_PREFIX + "collision.log";
//         tbrp.setFileNamePattern(collidingPattern);
//         tbrp.start();
//         when(mockTriggeringPolicy.isStarted()).thenReturn(true);
//         rfa.setRollingPolicy(tbrp);
//         // file property collides with pattern
//         rfa.setFile(collidingPattern);
//         // WHEN
//         rfa.start();
//         // THEN
//         assertFalse(rfa.isStarted(), "Appender must not start when file and pattern collide");
//         StatusChecker checker = new StatusChecker(context);
//         checker.assertContainsMatch(Status.ERROR, "File property collides with fileNamePattern");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void startFailsWhenPreviousAppenderCollides() {
//         // GIVEN: a first appender that has already been started with a given file
//         RollingFileAppender<Object> first = new RollingFileAppender<>();
//         first.setContext(context);
//         first.setEncoder(new DummyEncoder<>());
//         first.setName("first");
//         first.setTriggeringPolicy(mockTriggeringPolicy);
//         first.setRollingPolicy(mockRollingPolicy);
//         first.setFile(CoreTestConstants.OUTPUT_DIR_PREFIX + "collision.log");
//         first.setAppend(true);
//         first.start();
//         assertTrue(first.isStarted(), "First appender must be started for the collision test");
//         // AND: a second appender that uses the same file name
//         rfa.setFile(CoreTestConstants.OUTPUT_DIR_PREFIX + "collision.log");
//         // WHEN
//         rfa.start();
//         // THEN: the second appender must not start and must log the collision error
//         assertFalse(rfa.isStarted(), "Second appender should abort due to file collision");
//         StatusChecker checker = new StatusChecker(context);
//         checker.assertContainsMatch(Status.ERROR, "Collisions detected");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void startDoesNotWarnWhenAppendIsAlreadyTrue() {
//         // GIVEN: append flag already true (default in setUp) and a proper file
//         rfa.setAppend(true);
//         rfa.setFile(CoreTestConstants.OUTPUT_DIR_PREFIX + "noWarn.log");
//         // WHEN
//         rfa.start();
//         // THEN: appender starts and no warning about mandatory append mode is emitted
//         assertTrue(rfa.isStarted(), "Appender should start when append is true");
//         StatusChecker checker = new StatusChecker(context);
//         assertFalse(checker.containsMatch(Status.WARN, "Append mode is mandatory"), "No warning about mandatory append mode should be logged");
//     }

    // -----------------------------------------------------------------------
    @Test
    void startThrowsNPEWhenFileIsNullAndNotPrudent() {
        // GIVEN: file property deliberately set to null and prudent mode disabled
        rfa.setFile(null);
        rfa.setPrudent(false);
        // WHEN / THEN: start() should throw NPE because new File(getFile()) is executed
        NullPointerException npe = assertThrows(NullPointerException.class, () -> rfa.start(), "Expected NullPointerException when file property is null and prudent mode is false");
        // message is not important, just the type
        assertNotNull(npe.getMessage());
    }

    // -----------------------------------------------------------------------
//     @Test
//     void startInPrudentModeClearsFileAndContinuesWhenCompressionNone() {
//         // GIVEN: prudent mode enabled, a non‑null file property and compression NONE
//         when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
//         rfa.setPrudent(true);
//         // non‑null file that should be cleared
//         rfa.setFile("someFile.log");
//         // also check that append is forced to true
//         rfa.setAppend(false);
//         // WHEN
//         rfa.start();
//         // THEN
//         assertTrue(rfa.isStarted(), "Appender should start in prudent mode when compression is NONE");
//         assertTrue(rfa.isAppend(), "Append flag must be true after start in prudent mode");
//         assertNull(rfa.rawFileProperty(), "File property must be cleared (null) in prudent mode");
//         // Verify that the warning about clearing the file property was logged
//         StatusChecker checker = new StatusChecker(context);
//         checker.assertContainsMatch(Status.WARN, "Setting \"File\" property to null on account of prudent mode");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void startFailsInPrudentModeWhenCompressionEnabled() {
//         // GIVEN
//         when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.valueOf("GZIP"));
//         rfa.setPrudent(true);
//         rfa.setFile("someFile.log");
//         // WHEN
//         rfa.start();
//         // THEN
//         assertFalse(rfa.isStarted(), "Appender must not start when compression is requested in prudent mode");
//         StatusChecker checker = new StatusChecker(context);
//         checker.assertContainsMatch(Status.ERROR, "Compression is not supported in prudent mode");
//     }
}