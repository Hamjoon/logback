package ch.qos.logback.core;

import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_append_Test {

    private Context context;

    private ByteArrayOutputStream baos;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        baos = new ByteArrayOutputStream();
    }

    /**
     * When the appender has not been started, {@code append} must return
     * without invoking {@code subAppend}.
     */
    @Test
    void appendDoesNothingWhenAppenderNotStarted() {
        // Create a spy so we can verify calls to the protected method.
        OutputStreamAppender<Object> appender = spy(new OutputStreamAppender<>());
        // No call to start() – the appender remains not‑started.
        Object event = new Object();
        // Act
        appender.append(event);
        // Assert: subAppend must never have been called.
        verify(appender, never()).subAppend(any());
    }

    /**
     * When the appender is started, {@code append} must delegate to {@code subAppend}
     * exactly once with the supplied event.
     */
    @Test
    void appendInvokesSubAppendWhenAppenderStarted() {
        // Spy on a fresh instance.
        OutputStreamAppender<Object> appender = spy(new OutputStreamAppender<>());
        // Minimal required configuration for a successful start().
        appender.setContext(context);
        appender.setOutputStream(baos);
        // Mock an Encoder – the real encoding is irrelevant for this test.
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = mock(Encoder.class);
        when(encoder.encode(any())).thenReturn(new byte[0]);
        appender.setEncoder(encoder);
        // Start the appender (this sets the internal "started" flag).
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started after start()");
        Object event = new Object();
        // Act
        appender.append(event);
        // Assert: subAppend must have been called exactly once with the same event.
        verify(appender, times(1)).subAppend(event);
    }

    /**
     * When the appender is started and the supplied event is {@code null},
     * {@code subAppend} must still be invoked exactly once with {@code null}.
     */
    @ParameterizedTest
    @NullSource
    void appendInvokesSubAppendWithNullEventWhenStarted(Object nullEvent) {
        OutputStreamAppender<Object> appender = spy(new OutputStreamAppender<>());
        // Configure the appender so that start() succeeds.
        appender.setContext(context);
        appender.setOutputStream(baos);
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = mock(Encoder.class);
        when(encoder.encode(any())).thenReturn(new byte[0]);
        appender.setEncoder(encoder);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started after start()");
        // Act
        appender.append(nullEvent);
        // Assert: subAppend must have been called exactly once with null.
        verify(appender, times(1)).subAppend(nullEvent);
    }

    /**
     * If {@code subAppend} throws a runtime exception, {@code append} must not
     * catch it – the same exception should propagate to the caller.
     */
    @Test
    void appendPropagatesRuntimeExceptionFromSubAppend() {
        OutputStreamAppender<Object> appender = spy(new OutputStreamAppender<>());
        // Normal start‑up configuration.
        appender.setContext(context);
        appender.setOutputStream(baos);
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = mock(Encoder.class);
        // Use lenient stubbing because this test forces subAppend to throw
        // before the encoder is ever used.
        lenient().when(encoder.encode(any())).thenReturn(new byte[0]);
        appender.setEncoder(encoder);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started after start()");
        // Force subAppend to throw a specific RuntimeException.
        RuntimeException expected = new IllegalStateException("subAppend failure");
        doThrow(expected).when(appender).subAppend(any());
        // Act & Assert: the exception must bubble up unchanged.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.append("any event"), "append should propagate the RuntimeException from subAppend");
        assertSame(expected, thrown, "The propagated exception should be the exact one thrown by subAppend");
    }
}
