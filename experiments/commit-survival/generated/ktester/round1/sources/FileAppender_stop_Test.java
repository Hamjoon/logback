package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import java.util.Collections;
import java.util.HashMap;
import ch.qos.logback.core.util.ContextUtil;

@ExtendWith(MockitoExtension.class)
class FileAppender_stop_Test {

    // -----------------------------------------------------------------------
    private FileAppender<Object> appender;

    @Mock
    private Context // Logback context used by the appender
    mockContext;

    @Mock
    private Map<String, String> // The collision map returned by ContextUtil
    mockMap;

    // Mock for the static utility class
    private MockedStatic<ContextUtil> contextUtilMock;

    @Mock
    private Map<String, String> // Mock for a mutable collision map
    mockMutableMap;

    /**
     * A concrete {@link FileAppender} that throws a {@link RuntimeException}
     * from {@code stopInternal()} to simulate a failure in the superclass
     * stop logic.
     */
    private static class ThrowingFileAppender<E> extends FileAppender<E> {

        // No @Override annotation because the superclass in the used Logback version
        // does not declare a visible stopInternal method.
        protected void stopInternal() {
            // Simulate failure after any superclass cleanup (if any)
            throw new RuntimeException("super stop failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test
        appender = new FileAppender<>();
        // Prepare the static mock for ContextUtil
        contextUtilMock = mockStatic(ContextUtil.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock after each test
        if (contextUtilMock != null) {
            contextUtilMock.close();
        }
    }

    @Test
    void stop_whenNotStarted_shouldDoNothingAndNotTouchCollisionMap() {
        // GIVEN – the appender has never been started (default state)
        // WHEN
        appender.stop();
        // THEN – the static helper must never be called because the method returns early
        contextUtilMock.verifyNoInteractions();
        // The appender should still be not started
        assertFalse(appender.isStarted(), "Appender should remain not started");
    }

    @Test
    void stop_whenStartedAndMapPresent_shouldRemoveAppenderNameFromMap() {
        // GIVEN
        appender.setContext(mockContext);
        // make start() succeed
        appender.setFile("test.log");
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        // Mock ContextUtil to return a non‑null mutable map
        contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(mockMutableMap);
        // WHEN
        appender.stop();
        // THEN – the map's remove method must be invoked with the appender's name
        verify(mockMutableMap, times(1)).remove(eq("testAppender"));
        // The static method must have been called exactly once
        contextUtilMock.verify(() -> ContextUtil.getFilenameCollisionMap(mockContext), times(1));
        // After stop the appender should be stopped
        assertFalse(appender.isStarted(), "Appender should be stopped after stop()");
    }

    @Test
    void stop_whenStartedButMapIsNull_shouldNotAttemptRemoval() {
        // GIVEN
        appender.setContext(mockContext);
        appender.setFile("test.log");
        appender.start();
        assertTrue(appender.isStarted());
        // ContextUtil returns null (no collision map)
        contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(null);
        // WHEN
        appender.stop();
        // THEN – no interaction with the mock map (because it is null)
        verifyNoInteractions(mockMutableMap);
        // The static call still occurs once
        contextUtilMock.verify(() -> ContextUtil.getFilenameCollisionMap(mockContext), times(1));
        assertFalse(appender.isStarted());
    }

    @Test
    void stop_whenStartedButNameIsNull_shouldNotRemoveFromMap() {
        // GIVEN
        appender.setContext(mockContext);
        appender.setFile("test.log");
        // explicitly set a null name
        appender.setName(null);
        appender.start();
        assertTrue(appender.isStarted());
        // ContextUtil returns a valid mutable map
        contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(mockMutableMap);
        // WHEN
        appender.stop();
        // THEN – remove must NOT be called because the appender name is null
        verify(mockMutableMap, never()).remove(anyString());
        contextUtilMock.verify(() -> ContextUtil.getFilenameCollisionMap(mockContext), times(1));
        assertFalse(appender.isStarted());
    }

    @Test
    void stop_whenStartedAndContextIsNull_shouldThrowNPE() {
        // GIVEN
        // context is null – we do NOT set any context beforehand
        appender.setContext(null);
        appender.setName("fa3");
        appender.setFile("test.log");
        appender.start();
        assertTrue(appender.isStarted());
        // ContextUtil will be called with a null context – let the real method run
        // (which will cause a NPE because the argument is null)
        contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(null)).thenCallRealMethod();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.stop(), "Expected NullPointerException when ContextUtil is invoked with a null context");
        // Verify that ContextUtil was indeed accessed once with a null argument
        contextUtilMock.verify(() -> ContextUtil.getFilenameCollisionMap(null), times(1));
        // The appender remains started because the exception aborts the stop logic
        assertTrue(appender.isStarted(), "Appender should still be started after NPE");
    }

    @Test
    void stop_whenStartedAndMapIsUnmodifiable_shouldPropagateUnsupportedOperationException() {
        // GIVEN
        appender.setContext(mockContext);
        appender.setFile("test.log");
        appender.setName("fa4");
        appender.start();
        assertTrue(appender.isStarted());
        // Create an unmodifiable map containing a dummy entry
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<String, String>() {

            {
                put("dummy", "value");
            }
        });
        // Mock ContextUtil to return the unmodifiable map
        contextUtilMock.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(unmodifiable);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> appender.stop(), "Expected UnsupportedOperationException when removing from an unmodifiable map");
        // Verify that ContextUtil was accessed exactly once
        contextUtilMock.verify(() -> ContextUtil.getFilenameCollisionMap(mockContext), times(1));
        // The appender remains started because the exception aborts the stop logic
        assertTrue(appender.isStarted(), "Appender should still be started after exception");
    }

    @Test
    void stop_whenSuperStopThrowsRuntimeException_shouldPropagateAndNotTouchCollisionMap() {
        // GIVEN
        ThrowingFileAppender<Object> throwingAppender = new ThrowingFileAppender<>();
        throwingAppender.setContext(mockContext);
        throwingAppender.setFile("test.log");
        throwingAppender.setName("fa2");
        throwingAppender.start();
        assertTrue(throwingAppender.isStarted());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, throwingAppender::stop, "RuntimeException from super.stop() should propagate");
        assertEquals("super stop failure", thrown.getMessage());
        // Verify that ContextUtil was never touched because the exception aborts the method
        contextUtilMock.verifyNoInteractions();
        // The appender's started flag stays true because the real stop logic never completed
        assertTrue(throwingAppender.isStarted(), "Appender should still be started after super.stop() exception");
    }
}
