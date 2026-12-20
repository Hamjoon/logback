package ch.qos.logback.core.rolling;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.locks.Lock;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_subAppend_6_SBTest {

    /**
     * This test verifies the behaviour of {@link RollingFileAppender#subAppend(Object)}.
     * <p>
     * The method must:
     * <ul>
     *   <li>obtain the {@code triggeringPolicyLock}</li>
     *   <li>ask the {@code triggeringPolicy} whether a rollover is required</li>
     *   <li>invoke {@code rollover()} when the policy returns {@code true}</li>
     *   <li>always delegate to {@code super.subAppend(event)}</li>
     * </ul>
     * The test uses a concrete subclass that exposes a public method delegating to the
     * protected {@code subAppend}.  Mockito spies are employed to verify that
     * {@code rollover()}, {@code lock()} and {@code unlock()} are called the expected
     * number of times.
     */
    @Test
    public void testSubAppend() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary file – the underlying FileAppender will write
        //    to it, but we never read the content, we only need a valid path.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("rollingTest", ".log");
        tempFile.deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Create a minimal LoggingEvent (the concrete type expected by the
        //    generic parameter of RollingFileAppender).
        // -----------------------------------------------------------------
        LoggingEvent event = new LoggingEvent();
        event.setMessage("test message");
        event.setLevel(Level.INFO);
        event.setLoggerName("test.logger");
        event.setThreadName(Thread.currentThread().getName());

        // -----------------------------------------------------------------
        // 3. Build a concrete subclass that simply exposes the protected
        //    subAppend method.
        // -----------------------------------------------------------------
        class TestAppender extends RollingFileAppender<LoggingEvent> {
            public void invokeSubAppend(LoggingEvent e) {
                // Calls the implementation we want to test
                super.subAppend(e);
            }
        }

        // -----------------------------------------------------------------
        // 4. Create a spy of the subclass so that we can verify protected
        //    method calls (rollover) while still executing the real code.
        // -----------------------------------------------------------------
        TestAppender realAppender = new TestAppender();
        TestAppender appender = Mockito.spy(realAppender);

        // -----------------------------------------------------------------
        // 5. Mock the TriggeringPolicy and the Lock used by the appender.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TriggeringPolicy<LoggingEvent> mockPolicy = mock(TriggeringPolicy.class);
        Lock mockLock = mock(Lock.class);

        // first call -> true (causes rollover), second call -> false
        when(mockPolicy.isTriggeringEvent(any(File.class), any()))
                .thenReturn(true)   // first invocation
                .thenReturn(false); // second invocation

        // -----------------------------------------------------------------
        // 6. Inject the mocks and required fields via reflection.
        // -----------------------------------------------------------------
        java.lang.reflect.Field policyField = RollingFileAppender.class.getDeclaredField("triggeringPolicy");
        policyField.setAccessible(true);
        policyField.set(appender, mockPolicy);

        java.lang.reflect.Field lockField = RollingFileAppender.class.getDeclaredField("triggeringPolicyLock");
        lockField.setAccessible(true);
        lockField.set(appender, mockLock);

        // currentlyActiveFile is used by the policy; initialise it to the temp file name.
        java.lang.reflect.Field activeFileField = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
        activeFileField.setAccessible(true);
        activeFileField.set(appender, tempFile.getAbsolutePath());

        // -----------------------------------------------------------------
        // 7. Configure the underlying FileAppender (file name, layout, context)
        //    and start it.
        // -----------------------------------------------------------------
        appender.setFile(tempFile.getAbsolutePath());

        // a simple layout so that the FileAppender can render the event
        PatternLayout layout = new PatternLayout();
        layout.setContext(appender.getContext());
        layout.setPattern("%msg%n");
        layout.start();
        appender.setLayout(layout);

        appender.setContext(ContextUtil.getContextBase());
        appender.start();

        // -----------------------------------------------------------------
        // 8. Invoke subAppend twice – the first time should trigger a rollover,
        //    the second time should not.
        // -----------------------------------------------------------------
        appender.invokeSubAppend(event); // triggers rollover
        appender.invokeSubAppend(event); // no rollover

        // -----------------------------------------------------------------
        // 9. Verify interactions.
        // -----------------------------------------------------------------
        // lock/unlock must be called for each subAppend invocation
        verify(mockLock, times(2)).lock();
        verify(mockLock, times(2)).unlock();

        // policy.isTriggeringEvent must be consulted for each event
        verify(mockPolicy, times(2)).isTriggeringEvent(any(File.class), eq(event));

        // rollover should be called exactly once (first event)
        verify(appender, times(1)).rollover();

        // super.subAppend (i.e. FileAppender.subAppend) must have written two lines.
        String content = new String(Files.readAllBytes(tempFile.toPath()));
        // each event writes the message followed by a newline; we expect it at least twice
        assertTrue("File should contain the logged message at least twice",
                content.split("test message").length >= 3);
    }
}
