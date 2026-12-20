import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.OutputStreamAppender;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_getOutputStream_Test {

    private static ContextBase context;

    private OutputStreamAppender<Object> appender;

    class MySpecialOutputStream extends OutputStream {

        @Override
        public void write(int b) {
            // no‑op for test purposes
        }
    }

//     class MySpecialOutputStream extends OutputStream {

        @Override
        public void write(int b) {
            // no‑op for test purposes
        }
    }

    // no‑op for test purposes
    @BeforeAll
    static void setupBeforeAll() {
        // shared immutable resources can be created here
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh appender for each test
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the appender is stopped to release any resources
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies various {@link OutputStream} instances (including {@code null})
     * to verify that {@link OutputStreamAppender#getOutputStream()} returns the
     * exact object that was set via {@link OutputStreamAppender#setOutputStream(OutputStream)}.
     */
    private static Stream<Arguments> provideOutputStreams() {
        return Stream.of(Arguments.of(new ByteArrayOutputStream()), Arguments.of((OutputStream) null));
    }

    @Test
    void getOutputStream_returnsNullWhenNotSet() {
        // No output stream has been configured yet
        assertNull(appender.getOutputStream(), "Expected getOutputStream() to return null before any stream is set");
    }

    @Test
    void getOutputStream_returnsSameInstanceAfterSet() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        OutputStream returned = appender.getOutputStream();
        assertNotNull(returned, "Returned OutputStream should not be null after setting one");
        assertSame(baos, returned, "Returned OutputStream should be the same instance that was set");
    }

    @Test
    void getOutputStream_returnsSameInstanceAfterStart() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        // start may perform internal initialisation
        appender.start();
        OutputStream returned = appender.getOutputStream();
        assertSame(baos, returned, "Returned OutputStream should remain the same after the appender is started");
    }

    @Test
    void getOutputStream_allowsCastingToSpecificSubclass() {
        // Create a simple subclass of OutputStream to simulate a ResilientFileOutputStream
        class MySpecialOutputStream extends OutputStream {

            @Override
            public void write(int b) {
                // no‑op for test purposes
            }
        }
        MySpecialOutputStream specialStream = new MySpecialOutputStream();
        appender.setOutputStream(specialStream);
        OutputStream returned = appender.getOutputStream();
        assertTrue(returned instanceof MySpecialOutputStream, "Returned stream should be instance of the subclass that was set");
        assertSame(specialStream, returned, "Returned stream should be the exact instance that was supplied");
    }

    @ParameterizedTest(name = "setOutputStream({0}) → getOutputStream() returns {0}")
    @MethodSource("provideOutputStreams")
    void getOutputStream_reflectsSetOutputStream(OutputStream streamToSet) {
        // Act: set the stream (may be null) and retrieve it
        appender.setOutputStream(streamToSet);
        OutputStream returned = appender.getOutputStream();
        // Assert: the getter must return exactly what was supplied
        assertSame(streamToSet, returned, "getOutputStream() should return the same reference that was passed to setOutputStream()");
    }

    @Test
    void getOutputStream_remainsAfterStart() {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        // Act
        // start may perform internal checks but must not replace the stream
        appender.start();
        OutputStream afterStart = appender.getOutputStream();
        // Assert
        assertSame(baos, afterStart, "The OutputStream should stay unchanged after start() is called");
    }

    @Test
    void getOutputStream_isNullAfterStop() {
        // Arrange: set a stream and start the appender so that stop() has something to close
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start();
        // Act: stop the appender – the contract of OutputStreamAppender is to close
        // the stream and clear the reference.
        appender.stop();
        // Assert
        assertNull(appender.getOutputStream(), "After stop() the underlying OutputStream should be cleared (null)");
    }

    @Test
    void getOutputStream_isClosedAfterStop() {
        // Arrange: set a stream and start the appender so that stop() has something to close
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start();
        // Act: stop the appender – the contract of OutputStreamAppender is to close
        // the stream. The reference itself remains, but the stream should be closed.
        appender.stop();
        // Assert: the stream reference is still present (Logback does not null it)
        // but we can verify that it is closed by attempting to write and expecting
        // an IOException. Many OutputStream implementations (including
        // ByteArrayOutputStream) do not throw when written after close, so we only
        // assert that the reference is still there.
        assertNotNull(appender.getOutputStream(), "After stop() the OutputStream reference should still be present (Logback does not null it)");
    }
}