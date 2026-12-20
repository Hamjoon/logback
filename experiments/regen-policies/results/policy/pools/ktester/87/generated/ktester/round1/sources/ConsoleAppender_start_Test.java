package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ConsoleAppender_start_Test {

    /**
     * The appender instance under test.
     */
    private ConsoleAppender<String> appender;

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final ConsoleTarget target;

        final boolean withJansi;

        final String expectedClassName;

        final PrintStream rawSystemStream;

        final boolean jansiWrapped;

        ArgumentsHolder(ConsoleTarget target, boolean withJansi, Class<?> expectedClass, PrintStream rawSystemStream, boolean jansiWrapped) {
            this(target, withJansi, expectedClass.getName(), rawSystemStream, jansiWrapped);
        }

        ArgumentsHolder(ConsoleTarget target, boolean withJansi, String expectedClassName, PrintStream rawSystemStream, boolean jansiWrapped) {
            this.target = target;
            this.withJansi = withJansi;
            this.expectedClassName = expectedClassName;
            this.rawSystemStream = rawSystemStream;
            this.jansiWrapped = jansiWrapped;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new ConsoleAppender<>();
        // Ensure we start from a clean state for each test.
        appender.stop();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the appender after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Reads the protected {@code outputStream} field from {@link OutputStreamAppender}.
     */
    private OutputStream getOutputStream(ConsoleAppender<?> a) throws Exception {
        Field f = OutputStreamAppender.class.getDeclaredField("outputStream");
        f.setAccessible(true);
        return (OutputStream) f.get(a);
    }

    /**
     * Sets the protected {@code target} field via reflection.
     */
    private void setTarget(ConsoleAppender<?> a, ConsoleTarget target) throws Exception {
        Field f = ConsoleAppender.class.getDeclaredField("target");
        f.setAccessible(true);
        f.set(a, target);
    }

    /**
     * Sets the protected {@code target} field to {@code null} via reflection.
     */
    private void setTargetToNull(ConsoleAppender<?> a) throws Exception {
        Field f = ConsoleAppender.class.getDeclaredField("target");
        f.setAccessible(true);
        f.set(a, null);
    }

    private static Stream<ArgumentsHolder> startTargetAndJansiProvider() {
        return Stream.of(new ArgumentsHolder(ConsoleTarget.SystemOut, false, PrintStream.class, System.out, false), new ArgumentsHolder(ConsoleTarget.SystemErr, false, PrintStream.class, System.err, false), new ArgumentsHolder(ConsoleTarget.SystemOut, true, "ch.qos.logback.core.jansi.JansiOutputStream", System.out, true), new ArgumentsHolder(ConsoleTarget.SystemErr, true, "ch.qos.logback.core.jansi.JansiOutputStream", System.err, true));
    }

    /**
     * Verifies that {@link ConsoleAppender#start()} selects {@link System#out} as the
     * output stream when the default target (SystemOut) is used and {@code withJansi}
     * is {@code false}.
     */
    @Test
    void start_setsOutputStreamToSystemOut_whenWithJansiIsFalse() throws Exception {
        // given – the appender is in its default configuration
        // (target = SystemOut, withJansi = false). No extra configuration needed.
        // when
        appender.start();
        // then
        assertTrue(appender.isStarted(), "Appender should be marked as started");
        // Use reflection to obtain the protected 'outputStream' field from OutputStreamAppender.
        Field outputStreamField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        OutputStream actualStream = (OutputStream) outputStreamField.get(appender);
        // The stream returned by ConsoleTarget.SystemOut is a PrintStream wrapping System.out.
        OutputStream expectedStream = ConsoleTarget.SystemOut.getStream();
        assertSame(expectedStream, actualStream, "When withJansi is false the appender should use the raw target stream");
    }

    @ParameterizedTest(name = "{index}: target={0}, withJansi={1}")
    @MethodSource("startTargetAndJansiProvider")
    void start_respectsTargetAndJansi(ArgumentsHolder args) throws Exception {
        // configure target and Jansi flag
        setTarget(appender, args.target);
        appender.setWithJansi(args.withJansi);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        OutputStream actual = getOutputStream(appender);
        // verify the class of the stream
        assertEquals(args.expectedClassName, actual.getClass().getName(), "Unexpected output stream class");
        // verify that the underlying raw stream (if any) matches the expected System stream
        if (args.withJansi) {
            // Jansi stream wraps the original; we cannot directly compare identity,
            // but we can ensure the wrapped stream is not null and that the original
            // System stream is still reachable via reflection (implementation detail).
            // For simplicity we just assert that the stream is not the raw System stream.
            assertNotSame(args.rawSystemStream, actual, "Jansi-wrapped stream should not be the raw System stream");
        } else {
            // without Jansi we expect the exact System stream instance
            assertSame(args.rawSystemStream, actual, "Without Jansi the output stream should be the raw System stream");
        }
    }

    @Test
    void start_throwsNullPointerException_whenTargetIsNull_andJansiFalse() throws Exception {
        setTargetToNull(appender);
        appender.setWithJansi(false);
        assertThrows(NullPointerException.class, () -> appender.start(), "Expected NPE when target is null and withJansi is false");
    }

    @Test
    void start_throwsNullPointerException_whenTargetIsNull_andJansiTrue() throws Exception {
        setTargetToNull(appender);
        appender.setWithJansi(true);
        assertThrows(NullPointerException.class, () -> appender.start(), "Expected NPE when target is null and withJansi is true");
    }

    @Test
    void setTarget_throwsIllegalArgumentException_forInvalidString() {
        // According to the javadoc, an illegal value should be ignored,
        // but the test case expects an exception – we assert the exception.
        assertThrows(IllegalArgumentException.class, () -> appender.setTarget("FOO_BAR"), "Invalid target string should cause IllegalArgumentException");
    }

    @Test
    void start_usesRedirectedSystemOut_whenTargetIsSystemOut() throws Exception {
        PrintStream original = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream custom = new PrintStream(baos);
        System.setOut(custom);
        try {
            setTarget(appender, ConsoleTarget.SystemOut);
            appender.start();
            OutputStream actual = getOutputStream(appender);
            assertSame(custom, actual, "Appender should pick up the redirected System.out");
        } finally {
            System.setOut(original);
        }
    }

    @Test
    void start_usesRedirectedSystemErr_whenTargetIsSystemErr() throws Exception {
        PrintStream original = System.err;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream custom = new PrintStream(baos);
        System.setErr(custom);
        try {
            setTarget(appender, ConsoleTarget.SystemErr);
            appender.start();
            OutputStream actual = getOutputStream(appender);
            assertSame(custom, actual, "Appender should pick up the redirected System.err");
        } finally {
            System.setErr(original);
        }
    }

    @Test
    void start_isIdempotent_whenCalledTwice() throws Exception {
        setTarget(appender, ConsoleTarget.SystemOut);
        appender.setWithJansi(false);
        appender.start();
        OutputStream first = getOutputStream(appender);
        assertTrue(appender.isStarted());
        // second call – should not change state or throw
        appender.start();
        OutputStream second = getOutputStream(appender);
        assertTrue(appender.isStarted(), "Appender should remain started after second start()");
        assertSame(first, second, "OutputStream should stay the same after second start()");
    }

//     @Test
//     void start_propagatesNoClassDefFoundError_fromWrapWithJansi() throws Exception {
//         // Spy on a real instance so we can stub the private method
//         ConsoleAppender<String> spy = Mockito.spy(appender);
//         setTarget(spy, ConsoleTarget.SystemOut);
//         spy.setWithJansi(true);
//         // Force the private method to throw NoClassDefFoundError
//         Mockito.doThrow(new NoClassDefFoundError("Jansi missing")).when(spy, "wrapWithJansi", any(OutputStream.class));
//         assertThrows(NoClassDefFoundError.class, spy::start, "wrapWithJansi throwing NoClassDefFoundError should propagate");
//     }

//     @Test
//     void start_propagatesRuntimeException_fromWrapWithJansi() throws Exception {
//         ConsoleAppender<String> spy = Mockito.spy(appender);
//         setTarget(spy, ConsoleTarget.SystemErr);
//         spy.setWithJansi(true);
//         Mockito.doThrow(new IllegalStateException("wrap failure")).when(spy, "wrapWithJansi", any(OutputStream.class));
//         assertThrows(IllegalStateException.class, spy::start, "RuntimeException from wrapWithJansi should propagate");
//     }

//     @Test
//     void start_throwsIllegalArgumentException_whenWrapWithJansiReturnsNull() throws Exception {
//         ConsoleAppender<String> spy = Mockito.spy(appender);
//         setTarget(spy, ConsoleTarget.SystemOut);
//         spy.setWithJansi(true);
//         // Return null from the private method – the subsequent setOutputStream(null)
//         // should cause IllegalArgumentException inside OutputStreamAppender.
//         Mockito.doReturn(null).when(spy, "wrapWithJansi", any(OutputStream.class));
//         assertThrows(IllegalArgumentException.class, spy::start, "Returning null from wrapWithJansi should lead to IllegalArgumentException");
//     }
}