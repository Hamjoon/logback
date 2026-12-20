package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_postProcess_Test {

    private TestSyslogAppender appender;

    private ByteArrayOutputStream outputStream;

    @Mock
    OutputStream // Mockito will inject a mock instance
    mockedStream;

    /**
     * Concrete test implementation of the abstract {@link SyslogAppenderBase}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // Not needed for postProcess tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // Not needed for postProcess tests
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Arbitrary severity – not used in postProcess
            return 0;
        }

        /**
         * Expose the protected {@code postProcess} for testing.
         */
        void invokePostProcess(Object event, OutputStream os) {
            super.postProcess(event, os);
        }
    }

    /**
     * Simple POJO used only for test readability.
     */
    private static final class DummyEvent {

        final String name;

        DummyEvent(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "DummyEvent{name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
        // Use a deterministic charset – the default in SyslogAppenderBase is UTF‑8,
        // but we set it explicitly to avoid NPE if the implementation ever uses it.
        appender.setCharset(Charset.forName("UTF-8"));
        outputStream = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references for GC – not strictly required but keeps the pattern tidy.
        appender = null;
        outputStream = null;
    }

    /**
     * Provides a variety of event objects, including {@code null},
     * primitives wrapped as objects, and a custom POJO.
     */
    private static Stream<Object> eventProvider() {
        return Stream.of(null, "simple string event", // Integer
        12345, // Double
        3.14, // custom object
        new DummyEvent("dummy"));
    }

    @Test
    void postProcessDoesNotModifyEmptyStreamWhenEventIsNull() {
        // GIVEN
        Object event = null;
        // should be empty
        byte[] before = outputStream.toByteArray();
        // WHEN
        appender.invokePostProcess(event, outputStream);
        // THEN
        byte[] after = outputStream.toByteArray();
        assertArrayEquals(before, after, "postProcess should not alter an empty stream");
    }

    @Test
    void postProcessDoesNotModifyStreamWhenEventIsNonNull() {
        // GIVEN
        // arbitrary payload
        Object event = new Object();
        String initialContent = "initial syslog payload";
        try {
            outputStream.write(initialContent.getBytes(appender.getCharset()));
        } catch (Exception e) {
            fail("Setup failed: unable to write to ByteArrayOutputStream", e);
        }
        byte[] before = outputStream.toByteArray();
        // WHEN
        appender.invokePostProcess(event, outputStream);
        // THEN
        byte[] after = outputStream.toByteArray();
        assertArrayEquals(before, after, "postProcess should leave the stream unchanged regardless of the event");
    }

    @Test
    void postProcessNeverThrowsException() {
        // GIVEN
        Object event = "some event";
        // Populate the stream with some data to ensure write operations are possible.
        try {
            outputStream.write("data".getBytes(appender.getCharset()));
        } catch (Exception e) {
            fail("Setup failed", e);
        }
        // WHEN / THEN
        assertDoesNotThrow(() -> appender.invokePostProcess(event, outputStream), "The base implementation of postProcess must not throw any exception");
    }

    @ParameterizedTest
    @MethodSource("eventProvider")
    void postProcessLeavesStreamUntouchedForVariousEvents(Object event) {
        // GIVEN: a stream pre‑filled with deterministic data
        String payload = "fixed payload";
        try {
            outputStream.write(payload.getBytes(appender.getCharset()));
        } catch (Exception e) {
            fail("Setup failed", e);
        }
        byte[] before = outputStream.toByteArray();
        // WHEN
        appender.invokePostProcess(event, outputStream);
        // THEN
        byte[] after = outputStream.toByteArray();
        assertArrayEquals(before, after, () -> "Stream must remain unchanged for event: " + String.valueOf(event));
    }

    @Test
    void postProcessAcceptsNullOutputStreamWithoutThrowing() {
        // GIVEN
        Object event = "any event";
        // WHEN / THEN
        assertDoesNotThrow(() -> appender.invokePostProcess(event, null), "postProcess should tolerate a null OutputStream");
    }

    @Test
    void postProcessDoesNotInteractWithOutputStreamMock() {
        // GIVEN
        Object event = new DummyEvent("mocked");
        // WHEN
        appender.invokePostProcess(event, mockedStream);
        // THEN: verify that no method on the mock was invoked
        verifyNoInteractions(mockedStream);
    }
}