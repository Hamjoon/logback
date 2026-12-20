package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.HashMap;
import java.util.stream.Stream;
import ch.qos.logback.core.Context;
// <-- added import for LoggerContext
// import ch.qos.logback.classic.LoggerContext;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_postProcess_Test {

    @Mock
    Layout<String> layoutMock;

    @Mock
    SyslogOutputStream sosMock;

    TestSyslogAppender appender;

    Charset charset = Charset.forName("UTF-8");

    // used as a real OutputStream for direct calls
    ByteArrayOutputStream baos;

    /**
     * Concrete test implementation of the abstract {@link SyslogAppenderBase}.
     */
    static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private final Layout<String> layout;

        private final SyslogOutputStream sos;

        TestSyslogAppender(Layout<String> layout, SyslogOutputStream sos) {
            this.layout = layout;
            this.sos = sos;
        }

        @Override
        public Layout<String> buildLayout() {
            return layout;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            return sos;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // For the purpose of these tests the severity is irrelevant.
            return 0;
        }

        // Expose the protected postProcess for spying in tests.
        @Override
        protected void postProcess(Object event, OutputStream sw) {
            super.postProcess(event, sw);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ByteArrayOutputStream for each test.
        baos = new ByteArrayOutputStream();
        // Create the concrete appender instance with the mocked collaborators.
        appender = new TestSyslogAppender(layoutMock, sosMock);
        // Populate the fields that the base class expects.
        appender.setLayout(layoutMock);
        appender.setCharset(charset);
        appender.setSyslogHost("localhost");
        appender.setPort(SyslogConstants.SYSLOG_PORT);
        appender.setMaxMessageSize(SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT);
        appender.setSuffixPattern("%msg");
        // The appender needs a Context for start() to succeed.
//         Context ctx = new LoggerContext();
        appender.setContext(ctx);
        // Start the appender so that isStarted() returns true.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        appender.stop();
    }

    /**
     * Supplies the argument tuples required by {@link #postProcessHandlesVariousInputs}.
     * Each tuple mirrors a test case described in the JSON specification.
     */
    static Stream<Arguments> postProcessArguments() {
        // 1. both arguments null
        Arguments case1 = Arguments.of(null, null);
        // 2. simple string event + normal ByteArrayOutputStream
        Arguments case2 = Arguments.of("simple string event", new ByteArrayOutputStream());
        // 3. arbitrary Map event + normal ByteArrayOutputStream
        Arguments case3 = Arguments.of(new HashMap<>(), new ByteArrayOutputStream());
        // 4. custom OutputStream that does nothing on write
        OutputStream noopStream = new OutputStream() {

            @Override
            public void write(int b) {
                // intentionally empty
            }
        };
        Arguments case4 = Arguments.of("event with large payload", noopStream);
        // 5. null event + valid OutputStream
        Arguments case5 = Arguments.of(null, new ByteArrayOutputStream());
        // 6. Integer event + normal OutputStream
        Arguments case6 = Arguments.of(Integer.valueOf(42), new ByteArrayOutputStream());
        // 7. StringBuilder event + OutputStream that throws IOException on write
        OutputStream throwingWriteStream = new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced");
            }
        };
        Arguments case7 = Arguments.of(new StringBuilder("builder event"), throwingWriteStream);
        // 8. Simple Object event (placeholder for LoggingEvent) + normal OutputStream
        Arguments case8 = Arguments.of(new Object(), new ByteArrayOutputStream());
        // 9. null event + OutputStream that throws on write/flush but not on close
        OutputStream fullyThrowingStream = new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced");
            }

            @Override
            public void flush() throws IOException {
                throw new IOException("forced");
            }

            @Override
            public void close() throws IOException {
                // swallow to avoid JUnit's close handling from failing the test
            }
        };
        Arguments case9 = Arguments.of(null, fullyThrowingStream);
        // 10. Large byte array event + normal OutputStream
        Arguments case10 = Arguments.of(new byte[10_000], new ByteArrayOutputStream());
        // 11. Heterogeneous Object array event + normal OutputStream
        Arguments case11 = Arguments.of(new Object[] { "a", 1, true }, new ByteArrayOutputStream());
        return Stream.of(case1, case2, case3, case4, case5, case6, case7, case8, case9, case10, case11);
    }

    @Test
    void postProcessDoesNotThrowWhenCalledDirectly() {
        // The base implementation is a no‑op; we simply verify that it can be
        // invoked with arbitrary arguments without raising an exception.
        assertDoesNotThrow(() -> appender.postProcess("any-event", baos));
        // The ByteArrayOutputStream should remain unchanged.
        assertEquals(0, baos.size(), "postProcess should not write to the stream");
    }

    @Test
    void appendWorkflowInvokesPostProcess() throws Exception {
        // Arrange – layout returns a simple message, and the output stream behaves normally.
        String formattedMessage = "test message";
        when(layoutMock.doLayout("event")).thenReturn(formattedMessage);
        // The SyslogOutputStream mock simply accepts the write/flush calls.
        doNothing().when(sosMock).write(any(byte[].class));
        doNothing().when(sosMock).flush();
        // Spy on the concrete appender to verify that postProcess is called.
        TestSyslogAppender spyAppender = Mockito.spy(appender);
        // Act – invoke the public append method (which internally calls postProcess).
        spyAppender.append("event");
        // Assert – verify the interactions.
        verify(layoutMock, times(1)).doLayout("event");
        verify(sosMock, times(1)).write(formattedMessage.getBytes(charset));
        verify(sosMock, times(1)).flush();
        verify(spyAppender, times(1)).postProcess(eq("event"), any(OutputStream.class));
    }

    @Test
    void postProcessIsSafeWhenOutputStreamIsNull() {
        // The contract does not forbid a null OutputStream; ensure no NPE is thrown.
        assertDoesNotThrow(() -> appender.postProcess("event", null));
    }

    /**
     * Executes {@link SyslogAppenderBase#postProcess(Object, OutputStream)} with a
     * variety of argument combinations. The method is expected to complete
     * silently without throwing any exception, regardless of the concrete types
     * of the parameters or the behaviour of the supplied {@link OutputStream}.
     */
    @ParameterizedTest(name = "{index}: event={0}, stream={1}")
    @MethodSource("postProcessArguments")
    void postProcessHandlesVariousInputs(Object event, OutputStream sw) {
        assertDoesNotThrow(() -> appender.postProcess(event, sw), () -> "postProcess should not throw for event=" + event + " and stream=" + sw);
    }
}