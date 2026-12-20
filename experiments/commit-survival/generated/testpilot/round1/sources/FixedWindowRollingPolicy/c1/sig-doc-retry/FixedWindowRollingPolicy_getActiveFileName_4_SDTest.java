package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FixedWindowRollingPolicy#getActiveFileName()}.
 *
 * The original test failed with a {@code NullPointerException} because
 * {@link FixedWindowRollingPolicy} expects a non‑null parent {@link FileAppender}
 * (it accesses {@code parent.isPrudent()} during {@code start()}).
 * Here we provide a mocked {@code FileAppender} that returns sensible values
 * for the methods used by the policy.
 */
public class FixedWindowRollingPolicy_getActiveFileName_4_SDTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange ------------------------------------------------------------
        // Mock the Logback context – required by both the policy and the appender
        Context mockContext = Mockito.mock(Context.class);

        // Mock a FileAppender – the policy needs a parent to be set before start()
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        Mockito.when(mockAppender.isPrudent()).thenReturn(false);
        // The parent appender's file is used as the base name for the active file
        Mockito.when(mockAppender.getFile()).thenReturn("logs/app.log");
        mockAppender.setContext(mockContext);

        // Create and configure the rolling policy
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(mockContext);
        policy.setParent(mockAppender);               // <-- crucial fix
        policy.setFileNamePattern("logs/app.%i.log");
        policy.setMaxIndex(5);                        // required for start()
        policy.start();                               // parses the pattern, etc.

        // Act ----------------------------------------------------------------
        String activeFileName = policy.getActiveFileName();

        // Assert -------------------------------------------------------------
        // The %i token should be replaced with 0 for the active (current) file
        assertEquals("logs/app.0.log", activeFileName);

        // Clean‑up
        policy.stop();
    }
}
