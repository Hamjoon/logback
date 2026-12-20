package ch.qos.logback.core;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_getOutputStream_Test {

    /**
     * Shared {@link Context} for all tests – it is inexpensive to create.
     */
    private static Context context;

    /**
     * The appender under test.
     */
    private OutputStreamAppender<Object> appender;

    @Mock
    private OutputStream mockOutputStream;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Context once for the whole test suite.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh appender for each test to avoid cross‑test contamination.
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
        context = null;
    }

    @Test
    void getOutputStream_beforeSet_returnsNull() {
        // The appender has just been instantiated – no output stream has been set.
        assertNull(appender.getOutputStream(), "getOutputStream() should return null before any output stream is configured");
    }

    @Test
    void getOutputStream_afterSet_returnsSameInstance() {
        // Use a real ByteArrayOutputStream to keep the test simple and deterministic.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        assertSame(baos, appender.getOutputStream(), "getOutputStream() must return the exact instance supplied via setOutputStream");
    }

    @Test
    void getOutputStream_afterStartAndStop_returnsSameInstance() {
        // Configure the appender with a mock output stream, start it, then stop it.
        appender.setOutputStream(mockOutputStream);
        appender.start();
        // The output stream should be the same while the appender is running.
        assertSame(mockOutputStream, appender.getOutputStream(), "During start, getOutputStream() should return the configured stream");
        appender.stop();
        // After stopping, the reference must still be the same (the appender does not replace it).
        assertSame(mockOutputStream, appender.getOutputStream(), "After stop, getOutputStream() should still return the originally configured stream");
    }

    @Test
    void getOutputStream_canBeCastedToSpecificImplementation() {
        // This mirrors the usage pattern shown in the production code.
        // We set a concrete subclass of OutputStream (ByteArrayOutputStream) and then cast.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start();
        // The cast should succeed without throwing ClassCastException.
        OutputStream retrieved = appender.getOutputStream();
        assertTrue(retrieved instanceof ByteArrayOutputStream, "The returned OutputStream should be an instance of the concrete class that was set");
        // Explicit cast to demonstrate the pattern.
        ByteArrayOutputStream casted = (ByteArrayOutputStream) retrieved;
        assertNotNull(casted, "Casted output stream must not be null");
    }

    /**
     * If the output stream is explicitly set to {@code null} via {@code setOutputStream(null)},
     * the getter should again return {@code null}.
     */
    @Test
    void getOutputStream_afterSetNull_returnsNull() {
        // Explicitly clear any previously configured stream.
        appender.setOutputStream(null);
        assertNull(appender.getOutputStream(), "getOutputStream() should return null after setOutputStream(null) is called");
    }
}
