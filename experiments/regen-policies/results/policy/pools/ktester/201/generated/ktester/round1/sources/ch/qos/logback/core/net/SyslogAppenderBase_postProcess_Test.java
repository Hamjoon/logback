package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_postProcess_Test {

    private TestSyslogAppender appender;

    @Mock
    private OutputStream mockOutputStream;

    /**
     * Concrete subclass used only for testing the protected {@code postProcess} method.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // Not needed for the postProcess test
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // Not needed for the postProcess test
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not needed for the postProcess test
            return 0;
        }

        /**
         * Exposes the protected {@code postProcess} method as {@code public} so that the test
         * can invoke it directly.
         */
        @Override
        public void postProcess(Object event, OutputStream sw) {
            super.postProcess(event, sw);
        }
    }

    /**
     * An {@link OutputStream} that throws if any write method is invoked.
     */
    private static class NoWriteOutputStream extends OutputStream {

        @Override
        public void write(int b) {
            throw new AssertionError("write(int) should never be called");
        }

        @Override
        public void write(byte[] b) throws IOException {
            throw new AssertionError("write(byte[]) should never be called");
        }

        @Override
        public void write(byte[] b, int off, int len) {
            throw new AssertionError("write(byte[],int,int) should never be called");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh appender for each test method.
        appender = new TestSyslogAppender();
        // The appender does not need to be started for the postProcess test,
        // but we initialise the charset to avoid NPEs in potential future extensions.
        appender.setCharset(java.nio.charset.StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to release any resources it might acquire
        // in future test extensions.
        appender.stop();
    }

    /**
     * Supplies the arguments for {@link #postProcess_NoOp(Object, OutputStream, String)}.
     */
    private static Stream<Arguments> postProcessNoOpProvider() {
        return Stream.of(// regular non‑null event + normal ByteArrayOutputStream
        Arguments.of(new Object(), new ByteArrayOutputStream(), "regular event with normal OutputStream"), // null event + normal ByteArrayOutputStream
        Arguments.of(null, new ByteArrayOutputStream(), "null event with normal OutputStream"), // regular event + NoWriteOutputStream (throws on write)
        Arguments.of(new Object(), new NoWriteOutputStream(), "regular event with NoWriteOutputStream"), // regular event + null OutputStream
        Arguments.of(new Object(), null, "regular event with null OutputStream"), // String event + normal ByteArrayOutputStream
        Arguments.of("String event", new ByteArrayOutputStream(), "String event with normal OutputStream"));
    }

    @Test
    void postProcessDoesNotInteractWithOutputStream() {
        // GIVEN
        Object dummyEvent = new Object();
        // WHEN
        appender.postProcess(dummyEvent, mockOutputStream);
        // THEN
        // The default implementation should not touch the OutputStream at all.
        verifyNoInteractions(mockOutputStream);
    }

    @Test
    void postProcessHandlesNullEventGracefully() {
        // GIVEN
        Object nullEvent = null;
        // WHEN / THEN
        // The method should simply return without throwing an exception.
        Assertions.assertDoesNotThrow(() -> appender.postProcess(nullEvent, mockOutputStream));
        // Still no interaction with the stream.
        verifyNoInteractions(mockOutputStream);
    }

    @Test
    void postProcessHandlesNullOutputStreamGracefully() {
        // GIVEN
        Object dummyEvent = new Object();
        // WHEN / THEN
        // Passing a null OutputStream should also not cause a NullPointerException.
        Assertions.assertDoesNotThrow(() -> appender.postProcess(dummyEvent, null));
    }

    /**
     * Parameterized test covering the scenarios described in the JSON test case group
     * {@code postProcess_NoOp}. Each row supplies an event object and an {@link OutputStream}
     * implementation, then asserts that no exception is thrown and that the stream remains
     * untouched.
     */
    @ParameterizedTest(name = "{index}: event={0}, stream={1}")
    @MethodSource("postProcessNoOpProvider")
    void postProcess_NoOp(Object event, OutputStream stream, String description) {
        // GIVEN – the parameters are supplied by the method source.
        // WHEN – invoke the method under test.
        Assertions.assertDoesNotThrow(() -> appender.postProcess(event, stream), "postProcess should not throw for: " + description);
        // THEN – verify the stream has not been modified.
        if (stream instanceof ByteArrayOutputStream) {
            ByteArrayOutputStream baos = (ByteArrayOutputStream) stream;
            Assertions.assertEquals(0, baos.size(), "ByteArrayOutputStream must remain empty after postProcess");
        } else if (stream != null) {
            // For mocks or custom streams we simply ensure no interaction occurred.
            // The mock case is handled by a dedicated test below; for NoWriteOutputStream
            // the fact that no AssertionError was thrown already proves the contract.
        }
    }

    /**
     * Verifies that the default implementation does not interact with a mocked
     * {@link OutputStream}. This mirrors the original test case but is kept separate
     * for clarity.
     */
    @Test
    void postProcessDoesNotInteractWithMockedOutputStream() {
        // GIVEN
        Object dummyEvent = new Object();
        // WHEN
        appender.postProcess(dummyEvent, mockOutputStream);
        // THEN
        verifyNoInteractions(mockOutputStream);
    }
}
