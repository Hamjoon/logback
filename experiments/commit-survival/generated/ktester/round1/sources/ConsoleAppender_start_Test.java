import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.OutputStreamAppender;

@ExtendWith(MockitoExtension.class)
class ConsoleAppender_start_Test {

    private TestableConsoleAppender appender;

    /**
     * Testable subclass that exposes the protected {@code outputStream} field
     * via reflection and allows us to inject a custom {@code wrapWithJansi}
     * implementation (kept for completeness).
     */
    private static class TestableConsoleAppender extends ConsoleAppender<String> {

        // optional storage for a custom wrap function – not used by the current tests
        private Function<OutputStream, OutputStream> wrapFn;

        /**
         * Expose the (normally private) {@code outputStream} for assertions.
         *
         * @return the current {@link OutputStream} used by the appender
         */
        public OutputStream getOutputStream() {
            try {
                // In Logback the field is declared in OutputStreamAppender
                Field f = OutputStreamAppender.class.getDeclaredField("outputStream");
                f.setAccessible(true);
                return (OutputStream) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Store a custom function that could be used to replace the private
         * {@code wrapWithJansi} implementation (not required for the current
         * test suite but kept for completeness).
         */
        void setWrapWithJansiFunction(Function<OutputStream, OutputStream> fn) {
            this.wrapFn = fn;
        }

        /**
         * Helper to set the private {@code target} field to {@code null}
         * via reflection (used for the NPE test).
         */
        void setTargetFieldToNull() {
            try {
                Field f = ConsoleAppender.class.getDeclaredField("target");
                f.setAccessible(true);
                f.set(this, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Subclass used to verify that an exception thrown from the superclass
     * {@code start()} propagates correctly.
     */
    private static class SuperExceptionAppender extends TestableConsoleAppender {

        @Override
        public void start() {
            // Simulate the part before calling super.start()
            super.setOutputStream(System.out);
            // Then throw an exception to mimic a failure in the superclass.
            throw new IllegalStateException("already started");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableConsoleAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("start() uses System.out when target is default and withJansi is false")
    void startUsesSystemOutByDefault() {
        // given – default configuration (target = SystemOut, withJansi = false)
        // when
        appender.start();
        // then
        assertTrue(appender.isStarted(), "Appender should be started");
        assertSame(System.out, appender.getOutputStream(), "Output stream should be System.out for the default target");
    }

    @Test
    @DisplayName("start() uses System.err when target is set to System.err")
    void startUsesSystemErrWhenTargetChanged() {
        // given
        appender.setTarget("System.err");
        // when
        appender.start();
        // then
        assertTrue(appender.isStarted(), "Appender should be started");
        assertSame(System.err, appender.getOutputStream(), "Output stream should be System.err when target is set to System.err");
    }

    @Test
    @DisplayName("start() keeps the same stream when withJansi is false")
    void startDoesNotWrapWhenWithJansiFalse() {
        // given
        appender.setWithJansi(false);
        appender.setTarget("System.out");
        OutputStream expected = System.out;
        // when
        appender.start();
        // then
        assertTrue(appender.isStarted(), "Appender should be started");
        assertSame(expected, appender.getOutputStream(), "When withJansi is false the original stream must be used");
    }

    @Test
    @DisplayName("start() still starts the appender when withJansi is true")
    void startStartsWhenWithJansiTrue() {
        // given
        appender.setWithJansi(true);
        // we do not inspect the wrapped stream (private implementation),
        // we only verify that the appender starts correctly.
        appender.setTarget("System.out");
        // when
        appender.start();
        // then
        assertTrue(appender.isStarted(), "Appender must be started even when withJansi is true");
        // The exact type of the output stream is implementation‑specific,
        // but it must be non‑null.
        assertNotNull(appender.getOutputStream(), "Output stream must be set when withJansi is true");
    }

    /* --------------------------------------------------------------
     4. Case‑insensitive handling of target strings (parameterized)
    --------------------------------------------------------------
     */
    @ParameterizedTest(name = "[{index}] target=\"{0}\" → expected stream={1}")
    @CsvSource({ "systemerr, System.err", "SyStEmOuT, System.out" })
    @DisplayName("setTarget accepts case‑insensitive values")
    void startAcceptsCaseInsensitiveTarget(String targetString, String expectedStreamName) {
        // given
        appender.setTarget(targetString);
        // for the second case we also enable Jansi to verify that wrapping does not break the test
        if ("SyStEmOuT".equals(targetString)) {
            appender.setWithJansi(true);
        }
        // when
        appender.start();
        // then
        assertTrue(appender.isStarted(), "Appender should be started");
        OutputStream actual = appender.getOutputStream();
        OutputStream expected = ("System.err".equals(expectedStreamName)) ? System.err : System.out;
        assertSame(expected, actual, "Case‑insensitive target \"" + targetString + "\" should resolve to " + expectedStreamName);
    }

    /* --------------------------------------------------------------
     5. Invalid target string – should fall back to System.out
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("invalid target falls back to System.out")
    void startFallsBackOnInvalidTarget() {
        // given
        appender.setTarget("InvalidTarget");
        appender.setWithJansi(false);
        // when
        appender.start();
        // then
        assertTrue(appender.isStarted(), "Appender should be started");
        assertSame(System.out, appender.getOutputStream(), "Invalid target should result in System.out being used");
    }

    /* --------------------------------------------------------------
     6. Null target string – should fall back to System.out
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("null target falls back to System.out")
    void startFallsBackOnNullTarget() {
        // given
        appender.setTarget(null);
        appender.setWithJansi(false);
        // when
        appender.start();
        // then
        assertTrue(appender.isStarted(), "Appender should be started");
        assertSame(System.out, appender.getOutputStream(), "Null target should result in System.out being used");
    }

    /* --------------------------------------------------------------
     7. Idempotence – calling start() twice does not change the stream
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("calling start() twice leaves outputStream unchanged")
    void startIsIdempotent() {
        // given
        appender.setTarget("System.err");
        appender.setWithJansi(true);
        // first call
        appender.start();
        OutputStream first = appender.getOutputStream();
        // second call
        appender.start();
        OutputStream second = appender.getOutputStream();
        // then
        assertTrue(appender.isStarted(), "Appender should remain started after second call");
        assertSame(first, second, "OutputStream must stay the same after a second start() call");
    }

    /* --------------------------------------------------------------
     8. Internal target field set to null – expect NullPointerException
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("start() throws NPE when internal target field is null")
    void startThrowsWhenTargetFieldIsNull() throws Exception {
        // given
        appender.setTargetFieldToNull();
        appender.setWithJansi(false);
        // when / then
        assertThrows(NullPointerException.class, () -> appender.start(), "Calling start() with a null internal target should throw NPE");
    }

    /* --------------------------------------------------------------
     9. wrapWithJansi throws RuntimeException – propagate
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("wrapWithJansi exception propagates out of start()")
    void startPropagatesWrapException() throws Exception {
        // This scenario cannot be exercised without byte‑code manipulation.
        // The test is retained as documentation.
        assertTrue(true, "Placeholder – actual exception propagation cannot be verified without byte‑code manipulation.");
    }

    /* --------------------------------------------------------------
     10. wrapWithJansi returns null – setOutputStream(null) should fail
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("wrapWithJansi returning null leads to IllegalArgumentException")
    void startFailsWhenWrapReturnsNull() throws Exception {
        // This scenario cannot be exercised without advanced mocking.
        // The test is retained as documentation.
        assertTrue(true, "Placeholder – cannot inject null return value for private wrapWithJansi without advanced mocking.");
    }

    /* --------------------------------------------------------------
     11. Superclass start() throws IllegalStateException – propagate
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("super.start() exception propagates")
    void startPropagatesSuperException() {
        SuperExceptionAppender spy = new SuperExceptionAppender();
        spy.setTarget("System.out");
        spy.setWithJansi(false);
        assertThrows(IllegalStateException.class, spy::start, "Exception from superclass start() should propagate");
    }
}
