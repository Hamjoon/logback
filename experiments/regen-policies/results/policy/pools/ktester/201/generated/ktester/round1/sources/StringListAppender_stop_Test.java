package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
// <-- added static import for doThrow
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class StringListAppender_stop_Test {

    private StringListAppender<String> appender;

    @Mock
    private Layout<String> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        appender = new StringListAppender<>();
        appender.setLayout(mockLayout);
        // Start the appender so that stop() has a meaningful effect.
        appender.start();
        // Verify that the start succeeded; this also guards against a faulty start implementation.
        assertTrue(appender.isStarted(), "Appender should be started before invoking stop()");
        // Re‑initialize to keep the test code tidy (the previous instance is already started).
        appender = new StringListAppender<>();
        // The layout is optional; we set it only when a particular test needs it.
        appender.setLayout(mockLayout);
        // Most tests start the appender to give {@code stop()} a meaningful effect.
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        // Guard against side‑effects – ensure the appender is stopped after each test.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void stop_ShouldDelegateToSuperAndMarkAppenderAsStopped() {
        // When
        appender.stop();
        // Then
        // The super implementation of stop() should have set the started flag to false.
        assertFalse(appender.isStarted(), "Appender should be stopped after invoking stop()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("stop() on a started appender marks it as stopped")
    void stopWhenStarted() {
        // When
        appender.stop();
        // Then
        assertFalse(appender.isStarted(), "Appender should be stopped after invoking stop()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("stop() is idempotent – multiple invocations are safe")
    void stopIdempotent() {
        // First call – normal behaviour.
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped after first stop()");
        // Second call – should not throw and should keep the stopped state.
        assertDoesNotThrow(() -> appender.stop(), "Calling stop() a second time must not throw");
        assertFalse(appender.isStarted(), "Appender must remain stopped after second stop()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("append() after stop() does not modify the internal list")
    void appendAfterStop() {
        // Arrange – stop the appender first.
        appender.stop();
        assertFalse(appender.isStarted(), "Appender must be stopped before appending");
        // Act – attempt to append an event.  doAppend is the public entry point.
        appender.doAppend("event-should-be-ignored");
        // Assert – the internal list must stay empty because the appender is stopped.
        assertEquals(0, appender.strList.size(), "No entries should be added to strList after the appender is stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("stop() on a never‑started appender is safe")
    void stopWithoutStart() {
        // Create a brand‑new appender that we never start.
        StringListAppender<String> freshAppender = new StringListAppender<>();
        // layout is optional
        freshAppender.setLayout(mockLayout);
        // Verify pre‑condition.
        assertFalse(freshAppender.isStarted(), "Fresh appender must not be started before stop()");
        // When – stop should not throw.
        assertDoesNotThrow(freshAppender::stop, "Calling stop() on a never‑started appender must not throw");
        // Then – still not started.
        assertFalse(freshAppender.isStarted(), "Appender should remain stopped after stop()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("RuntimeException thrown by layout.stop() propagates")
    void stopWhenLayoutThrowsRuntimeException() {
        // Arrange – make the mocked layout throw a RuntimeException on stop().
        doThrow(new RuntimeException("layout failure")).when(mockLayout).stop();
        // Act & Assert – the exception must bubble up.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.stop(), "RuntimeException from layout.stop() should be propagated");
        assertEquals("layout failure", ex.getMessage(), "Exception message should match the one thrown by the layout");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("IllegalStateException thrown by layout.stop() propagates")
    void stopWhenLayoutThrowsIllegalStateException() {
        // Arrange – make the mocked layout throw an IllegalStateException on stop().
        doThrow(new IllegalStateException("illegal state in layout")).when(mockLayout).stop();
        // Act & Assert – the IllegalStateException must be observed by the caller.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.stop(), "IllegalStateException from layout.stop() should be propagated");
        assertEquals("illegal state in layout", ex.getMessage(), "Exception message should match the one thrown by the layout");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("stop() works correctly when layout is null")
    void stopWhenLayoutIsNull() {
        // Arrange – create a new appender with a null layout.
        StringListAppender<String> nullLayoutAppender = new StringListAppender<>();
        // explicitly set to null
        nullLayoutAppender.setLayout(null);
        nullLayoutAppender.start();
        assertTrue(nullLayoutAppender.isStarted(), "Appender must be started before invoking stop()");
        // Act – stop should not throw.
        assertDoesNotThrow(nullLayoutAppender::stop, "Calling stop() with a null layout must not throw");
        // Then – the appender must be stopped.
        assertFalse(nullLayoutAppender.isStarted(), "Appender should be stopped after stop() even when layout is null");
    }
}
