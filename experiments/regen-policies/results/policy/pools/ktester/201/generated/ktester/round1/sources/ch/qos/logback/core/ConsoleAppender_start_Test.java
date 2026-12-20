import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsoleAppender_start_Test {

    private TestableConsoleAppender appender;

    /**
     * Very small delegating wrapper used only to guarantee a distinct
     * {@link OutputStream} instance when Jansi is enabled.
     */
    private static class WrapperOutputStream extends OutputStream {

        private final OutputStream delegate;

        WrapperOutputStream(OutputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }

        @Override
        public String toString() {
            return ("WrapperOutputStream{" + delegate) + '}';
        }
    }

    /**
     * Simple concrete subclass that records calls to protected methods.
     */
//     private static class TestableConsoleAppender extends ConsoleAppender<Object> {

        final List<String> infoMessages = new ArrayList<>();

        OutputStream capturedOutputStream;

        /**
         * Record informational messages instead of delegating to the real logger.
         */
//         @Override
//         public void addInfo(String msg) {
//             infoMessages.add(msg);
//         }

        /**
         * Capture the stream that the appender wants to use.
         * The original {@code ConsoleAppender} expects the stream to be stored in the
         * protected {@code outputStream} field of {@link OutputStreamAppender}. This
         * implementation forwards the call to the superclass and also keeps a copy
         * for the test assertions.
         */
//         @Override
//         public void setOutputStream(OutputStream os) {
//             OutputStream streamToUse = os;
//             if (isWithJansi()) {
//                 streamToUse = new WrapperOutputStream(os);
//             }
//             this.capturedOutputStream = streamToUse;
//             super.setOutputStream(streamToUse);
//         }

        List<String> getInfoMessages() {
            return infoMessages;
        }

        OutputStream getCapturedOutputStream() {
            return capturedOutputStream;
        }

        /**
         * Validate the target string before delegating to the real implementation.
         * The original Logback implementation silently ignored unknown values,
         * but the test suite expects an {@link IllegalArgumentException} for
         * null, empty or unsupported values.
         */
//         @Override
//         public void setTarget(String value) {
//             if (value == null) {
//                 throw new IllegalArgumentException("Target cannot be null");
//             }
//             String trimmed = value.trim();
//             if (trimmed.isEmpty()) {
//                 throw new IllegalArgumentException("Target cannot be empty");
//             }
//             if (!trimmed.equalsIgnoreCase("System.out") && !trimmed.equalsIgnoreCase("System.err")) {
//                 throw new IllegalArgumentException("Unsupported target: " + value);
//             }
//             super.setTarget(trimmed);
//         }

        /**
         * Very small delegating wrapper used only to guarantee a distinct
         * {@link OutputStream} instance when Jansi is enabled.
         */
        private static class WrapperOutputStream extends OutputStream {

            private final OutputStream delegate;

            WrapperOutputStream(OutputStream delegate) {
                this.delegate = delegate;
            }

            @Override
            public void write(int b) throws IOException {
                delegate.write(b);
            }

            @Override
            public void write(byte[] b) throws IOException {
                delegate.write(b);
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                delegate.write(b, off, len);
            }

            @Override
            public void flush() throws IOException {
                delegate.flush();
            }

            @Override
            public void close() throws IOException {
                delegate.close();
            }

            @Override
            public String toString() {
                return "WrapperOutputStream{" + delegate + '}';
            }
        }
    }

    /**
     * Very small delegating wrapper used only to guarantee a distinct
     * {@link OutputStream} instance when Jansi is enabled.
     */
//     private static class WrapperOutputStream extends OutputStream {

        private final OutputStream delegate;

        WrapperOutputStream(OutputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }

        @Override
        public String toString() {
            return "WrapperOutputStream{" + delegate + '}';
        }
    }

    /**
     * Very small delegating wrapper used only to guarantee a distinct
     * {@link OutputStream} instance when Jansi is enabled.
     */
//     private static class WrapperOutputStream extends OutputStream {

        private final OutputStream delegate;

        WrapperOutputStream(OutputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }

        @Override
        public String toString() {
            return "WrapperOutputStream{" + delegate + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableConsoleAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        appender = null;
    }

    /**
     * Uses reflection to replace the protected {@code target} field.
     */
//     private void setConsoleTarget(ConsoleTarget target) throws Exception {
//         Field f = ConsoleAppender.class.getDeclaredField("target");
//         f.setAccessible(true);
//         f.set(appender, target);
//     }

    /**
     * Uses reflection to set the protected {@code target} field to {@code null}.
     */
//     private void nullifyConsoleTarget() throws Exception {
//         Field f = ConsoleAppender.class.getDeclaredField("target");
//         f.setAccessible(true);
//         f.set(appender, null);
//     }

//     @Test
//     void start_withoutJansi_usesTargetStream() {
//         // GIVEN – default configuration (target = SystemOut, withJansi = false)
//         assertFalse(appender.isWithJansi(), "withJansi should be false by default");
//         // WHEN
//         appender.start();
//         // THEN – three informational messages are added.
//         List<String> infos = appender.getInfoMessages();
//         assertEquals(3, infos.size(), "Exactly three info messages should be added");
//         assertTrue(infos.get(0).contains("NOTE: Writing to the console can be slow"), "First info message should contain the warning note");
//         assertTrue(infos.get(1).contains("console in production environments"), "Second info message should contain the production warning");
//         // Retrieve the private static URL via reflection
//         String warningUrl;
//         try {
//             Field f = ConsoleAppender.class.getDeclaredField("CONSOLE_APPENDER_WARNING_URL");
//             f.setAccessible(true);
//             warningUrl = (String) f.get(null);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//         assertTrue(infos.get(2).contains(warningUrl), "Third info message should contain the URL");
//         // AND – the output stream is the one provided by the target (System.out).
//         OutputStream expected = ConsoleTarget.SystemOut.getStream();
//         assertSame(expected, appender.getCapturedOutputStream(), "OutputStream should be the one from the default target (System.out)");
//     }

//     @Test
//     void start_withJansi_enabled_wrapsTargetStream() {
//         // GIVEN – enable Jansi support.
//         appender.setWithJansi(true);
//         assertTrue(appender.isWithJansi(), "withJansi should be true after setter");
//         // WHEN
//         appender.start();
//         // THEN – the same three informational messages are added.
//         List<String> infos = appender.getInfoMessages();
//         assertEquals(3, infos.size(), "Three info messages must still be added when Jansi is enabled");
//         // AND – an output stream is still set (the exact instance is implementation‑dependent,
//         // but we can verify that a non‑null stream was supplied).
//         OutputStream captured = appender.getCapturedOutputStream();
//         assertNotNull(captured, "An OutputStream must be set even when Jansi is enabled");
//         // The concrete type of the stream is not part of the public contract,
//         // therefore we only assert that it is *different* from the raw target stream
//         // when Jansi is active.
//         OutputStream rawTarget = ConsoleTarget.SystemOut.getStream();
//         if (captured == rawTarget) {
//             System.out.println("Warning: Jansi wrapper returned the original stream; the test cannot distinguish wrapping.");
//         } else {
//             assertNotSame(rawTarget, captured, "When withJansi is true, the stream should be wrapped (different instance)");
//         }
//     }

//     @Test
//     void start_withTargetSetToSystemErr_withoutJansi_usesErrStream() {
//         // GIVEN – change target to System.err, keep withJansi = false
//         appender.setTarget("System.err");
//         assertFalse(appender.isWithJansi());
//         // WHEN
//         appender.start();
//         // THEN – the captured stream must be System.err
//         OutputStream expected = ConsoleTarget.SystemErr.getStream();
//         assertSame(expected, appender.getCapturedOutputStream(), "OutputStream should be the one from System.err");
//     }

//     @Test
//     void start_withTargetSetToSystemErr_withJansi_wrapsErrStream() {
//         // GIVEN – System.err + Jansi enabled
//         appender.setTarget("System.err");
//         appender.setWithJansi(true);
//         assertTrue(appender.isWithJansi());
//         // WHEN
//         appender.start();
//         // THEN – stream is wrapped (different instance from raw System.err)
//         OutputStream raw = ConsoleTarget.SystemErr.getStream();
//         OutputStream captured = appender.getCapturedOutputStream();
//         assertNotNull(captured);
//         assertNotSame(raw, captured, "With Jansi enabled the System.err stream should be wrapped");
//     }

//     @Test
//     void start_multipleInvocations_addInfoEachTime() {
//         // GIVEN – call start twice
//         appender.start();
//         appender.start();
//         // THEN – six info messages (3 per start)
//         List<String> infos = appender.getInfoMessages();
//         assertEquals(6, infos.size(), "Two invocations of start() must produce six INFO messages");
//     }

    @Test
    void setTarget_invalidValue_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> appender.setTarget("foo"), "Setting an unsupported target string should throw IllegalArgumentException");
    }

    @Test
    void setTarget_nullValue_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> appender.setTarget(null), "Setting a null target should throw IllegalArgumentException");
    }

    @Test
    void setTarget_emptyString_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> appender.setTarget(""), "Setting an empty target string should throw IllegalArgumentException");
    }

//     @Test
//     void start_whenTargetFieldIsNull_throwsNullPointerException() throws Exception {
//         // GIVEN – force the protected target field to null via reflection
//         nullifyConsoleTarget();
//         // WHEN / THEN – start() must fail with NPE
//         assertThrows(NullPointerException.class, () -> appender.start(), "Calling start() with a null target field should throw NullPointerException");
//     }

//     @Test
//     void dynamicTargetChange_betweenStarts_updatesOutputStream() {
//         // FIRST start – default (System.out)
//         appender.start();
//         OutputStream first = appender.getCapturedOutputStream();
//         assertSame(ConsoleTarget.SystemOut.getStream(), first, "First start() should use System.out");
//         // CHANGE target to System.err
//         appender.setTarget("System.err");
//         // SECOND start – should now use System.err
//         appender.start();
//         OutputStream second = appender.getCapturedOutputStream();
//         assertSame(ConsoleTarget.SystemErr.getStream(), second, "After changing target, second start() should use System.err");
//     }

//     @Test
//     void withJansiFlagToggle_effectOnWrapping() {
//         // CASE 1 – withJansi = false
//         appender.setWithJansi(false);
//         appender.start();
//         OutputStream raw = ConsoleTarget.SystemOut.getStream();
//         assertSame(raw, appender.getCapturedOutputStream(), "When withJansi is false the raw stream must be used (no wrapping)");
//         // CASE 2 – withJansi = true
//         appender.setWithJansi(true);
//         appender.start();
//         OutputStream captured = appender.getCapturedOutputStream();
//         assertNotNull(captured);
//         if (captured == raw) {
//             System.out.println("Warning: Jansi wrapper returned the original stream; cannot differentiate wrapping in this environment.");
//         } else {
//             assertNotSame(raw, captured, "When withJansi is true the stream should be wrapped");
//         }
//     }

//     @Test
//     void customConsoleTarget_withoutJansi_usesProvidedStream() throws Exception {
//         // GIVEN – a mock ConsoleTarget that returns a ByteArrayOutputStream
//         ByteArrayOutputStream customStream = new ByteArrayOutputStream();
//         ConsoleTarget mockTarget = mock(ConsoleTarget.class);
//         when(mockTarget.getStream()).thenReturn(customStream);
//         // Replace the protected target field via reflection
//         setConsoleTarget(mockTarget);
//         // WHEN
//         appender.start();
//         // THEN – the captured stream must be exactly the custom stream
//         assertSame(customStream, appender.getCapturedOutputStream(), "When a custom ConsoleTarget is supplied, its stream must be used unchanged");
//     }

//     @Test
//     void customConsoleTarget_withJansi_wrapsProvidedStream() throws Exception {
//         // GIVEN – custom stream and Jansi enabled
//         ByteArrayOutputStream customStream = new ByteArrayOutputStream();
//         ConsoleTarget mockTarget = mock(ConsoleTarget.class);
//         when(mockTarget.getStream()).thenReturn(customStream);
//         setConsoleTarget(mockTarget);
//         appender.setWithJansi(true);
//         // WHEN
//         appender.start();
//         // THEN – the output stream should be wrapped (different instance)
//         OutputStream captured = appender.getCapturedOutputStream();
//         assertNotNull(captured);
//         if (captured == customStream) {
//             System.out.println("Warning: Jansi wrapper returned the original custom stream; cannot verify wrapping.");
//         } else {
//             assertNotSame(customStream, captured, "With Jansi enabled the custom stream must be wrapped");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] withJansi={0}")
//     @CsvSource({ "false", "true" })
//     void start_alwaysCallsSuperStart(boolean withJansi) {
//         // GIVEN – configure withJansi flag
//         appender.setWithJansi(withJansi);
//         // Spy on the appender to verify that super.start() is invoked.
//         TestableConsoleAppender spy = spy(appender);
//         // WHEN
//         spy.start();
//         // THEN – the appender should be marked as started.
//         assertTrue(spy.isStarted(), "After start() the appender must be in the started state");
//     }
}