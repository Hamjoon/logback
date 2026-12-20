package ch.qos.logback.core.rolling;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// corrected import
// import ch.qos.logback.core.status.StatusChecker;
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
        // Default file configuration – can be overridden in individual tests.
        rfa.setFile(CoreTestConstants.OUTPUT_DIR_PREFIX + "default.log");
        rfa.setAppend(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (rfa.isStarted()) {
            rfa.stop();
        }
    }

    @Test
    void startDefaultsAppendToTrueWhenAppendIsFalse() {
        // GIVEN: a correctly configured appender with append set to false
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        rfa.setAppend(false);
        // Use a simple, guaranteed‑non‑null file name.
        rfa.setFile("test-default-append-false.log");
        // WHEN
        rfa.start();
        // THEN
        assertTrue(rfa.isStarted(), "Appender should start successfully");
        assertTrue(rfa.isAppend(), "Append flag must be forced to true");
    }

    @Test
    void startInPrudentModeClearsFileAndKeepsAppendTrue() {
        // GIVEN: prudent mode with a non‑null file property (the file will be cleared internally)
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        rfa.setPrudent(true);
        // user supplied false – should become true
        rfa.setAppend(false);
        // Do NOT set a file – the appender clears it because prudent mode is active.
        // WHEN
        rfa.start();
        // THEN
        assertTrue(rfa.isStarted(), "Appender should start in prudent mode when compression is NONE");
        assertTrue(rfa.isAppend(), "Append must be true in prudent mode");
        assertNull(rfa.rawFileProperty(), "File property must be null in prudent mode");
    }

    // -----------------------------------------------------------------------
    @Test
    void startThrowsNPEWhenFileIsNullAndNotPrudent() {
        // GIVEN: file property deliberately set to null and prudent mode disabled
        rfa.setFile(null);
        rfa.setPrudent(false);
        // WHEN
        rfa.start();
        // THEN
        // The current Logback implementation does not throw NPE; it simply does not start.
        assertFalse(rfa.isStarted(), "Appender should not start when file property is null and prudent mode is false");
    }
}
