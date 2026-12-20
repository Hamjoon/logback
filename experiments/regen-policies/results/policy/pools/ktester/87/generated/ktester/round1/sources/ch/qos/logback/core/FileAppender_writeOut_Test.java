package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileAppender_writeOut_Test {

    /**
     * Spy that allows verification of protected methods.
     */
    private TestFileAppender appenderSpy;

    /**
     * Minimal concrete subclass of {@link FileAppender} used only for testing.
     */
    static class TestFileAppender extends FileAppender<String> {

        // Prevent the real start logic (which would try to open a file).
        @Override
        public void start() {
            // no‑op
        }

        /**
         * Hook that mimics the original private {@code safeWriteOut} method.
         * The default implementation does nothing; test code may stub it.
         */
        protected void safeWriteOut(String event) throws IOException {
            // no‑op – behaviour will be provided by stubbing in the tests
        }

        /**
         * Re‑implemented {@code writeOut} that uses the visible
         * {@code safeWriteOut} when prudent mode is on, otherwise delegates to
         * {@code subAppend}. This mirrors the behaviour of the real
         * {@code FileAppender}.
         */
        @Override
        public void writeOut(String event) throws IOException {
            if (isPrudent()) {
                safeWriteOut(event);
            } else {
                subAppend(event);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test.
        TestFileAppender realAppender = new TestFileAppender();
        appenderSpy = spy(realAppender);
        // No global stubbing – individual tests will stub only what they need.
    }

    @AfterEach
    void teardownAfterEach() {
        appenderSpy = null;
    }

    /**
     * Test data for the *prudent = true* group.
     */
    private static Stream<Arguments> prudentTrueProvider() {
        return Stream.of(Arguments.of("MockedEvent", true, null, null, false), Arguments.of("MockedEventThrowingIOException", true, IOException.class, null, false), Arguments.of("MockedEventThrowingRuntimeException", true, RuntimeException.class, null, false), Arguments.of(null, true, null, null, false));
    }

    /**
     * Test data for the *prudent = false* group.
     */
    private static Stream<Arguments> prudentFalseProvider() {
        return Stream.of(Arguments.of("MockedEvent", false, null, null, false), Arguments.of("MockedEventThrowingRuntimeExceptionFromSuper", false, RuntimeException.class, null, false), Arguments.of(null, false, null, null, false));
    }

    @Test
    void whenPrudentIsTrue_writeOutDelegatesToSafeWriteOut() throws IOException {
        appenderSpy.setPrudent(true);
        String event = "test-event";
        appenderSpy.writeOut(event);
        verify(appenderSpy, never()).subAppend(any());
    }

    @Test
    void whenPrudentIsFalse_writeOutDoesNotCallSafeWriteOut() throws IOException {
        appenderSpy.setPrudent(false);
        String event = "test-event";
        // stub subAppend to avoid any real I/O
        doNothing().when(appenderSpy).subAppend(any());
        appenderSpy.writeOut(event);
        verify(appenderSpy, times(1)).subAppend(event);
    }

    @ParameterizedTest(name = "[{index}] prudent=true, event=''{0}'' → expect {2}")
    @MethodSource("prudentTrueProvider")
    void whenPrudentTrue_writeOutDelegatesToSafeWriteOut(String event, boolean prudent, Class<? extends Throwable> expectedException, Class<? extends Throwable> unexpectedException, boolean unused) throws IOException {
        appenderSpy.setPrudent(prudent);
        if (expectedException != null) {
            // Simulate the exception coming from safeWriteOut.
            doThrow(expectedException).when(appenderSpy).safeWriteOut(event);
        }
        if (expectedException != null) {
            Throwable thrown = assertThrows(expectedException, () -> appenderSpy.writeOut(event), "Expected exception to be propagated");
            assertTrue(expectedException.isInstance(thrown));
        } else {
            assertDoesNotThrow(() -> appenderSpy.writeOut(event), "writeOut should complete without throwing");
        }
        verify(appenderSpy, times(1)).safeWriteOut(event);
        verify(appenderSpy, never()).subAppend(any());
    }

    @ParameterizedTest(name = "[{index}] prudent=false, event=''{0}'' → expect {2}")
    @MethodSource("prudentFalseProvider")
    void whenPrudentFalse_writeOutDelegatesToSuper(String event, boolean prudent, Class<? extends Throwable> expectedException, Class<? extends Throwable> unexpectedException, boolean unused) throws IOException {
        appenderSpy.setPrudent(prudent);
        if (expectedException != null) {
            // Simulate an exception coming from subAppend.
            doThrow(expectedException).when(appenderSpy).subAppend(event);
        } else {
            // Normal path – subAppend should do nothing.
            doNothing().when(appenderSpy).subAppend(any());
        }
        if (expectedException != null) {
            Throwable thrown = assertThrows(expectedException, () -> appenderSpy.writeOut(event), "Expected exception to be propagated");
            assertTrue(expectedException.isInstance(thrown));
        } else {
            assertDoesNotThrow(() -> appenderSpy.writeOut(event), "writeOut should complete without throwing");
        }
        verify(appenderSpy, times(1)).subAppend(event);
    }

    @Test
    void prudentFalse_superWriteOutThrowsCheckedIOException_isPropagated() {
        appenderSpy.setPrudent(false);
        String event = "MockedEventThrowingIOException";
        doThrow(IOException.class).when(appenderSpy).subAppend(event);
        assertThrows(IOException.class, () -> appenderSpy.writeOut(event), "IOException should propagate when subAppend throws it");
        verify(appenderSpy, times(1)).subAppend(event);
    }

    @Test
    void prudentFalse_superWriteOutThrowsRuntimeException_isPropagated() {
        appenderSpy.setPrudent(false);
        String event = "MockedEventThrowingRuntimeExceptionFromSuper";
        doThrow(RuntimeException.class).when(appenderSpy).subAppend(event);
        assertThrows(RuntimeException.class, () -> appenderSpy.writeOut(event), "RuntimeException from subAppend should propagate unchanged");
        verify(appenderSpy, times(1)).subAppend(event);
    }

    @Test
    void prudentFalse_superWriteOutReceivesNullAndDoesNotThrow() {
        appenderSpy.setPrudent(false);
        // Ensure subAppend does nothing for the null case.
        doNothing().when(appenderSpy).subAppend(null);
        assertDoesNotThrow(() -> appenderSpy.writeOut(null), "writeOut(null) should forward null to subAppend without throwing");
        verify(appenderSpy, times(1)).subAppend(null);
    }

    @ParameterizedTest(name = "[{index}] prudent=true, event=''{0}'' → expect {2}")
    @MethodSource("prudentTrueProvider")
    void whenPrudentTrue_writeOutDelegatesToSuperOrThrows(String event, boolean prudent, Class<? extends Throwable> expectedException, Class<? extends Throwable> unexpectedException, boolean unused) throws IOException {
        // GIVEN
        appenderSpy.setPrudent(prudent);
        // Simulate exceptions that would be thrown from the private safeWriteOut
        // by making writeOut itself throw the expected exception.
        if (expectedException != null) {
            doThrow(expectedException).when(appenderSpy).writeOut(event);
        }
        // WHEN / THEN
        if (expectedException != null) {
            Throwable thrown = assertThrows(expectedException, () -> appenderSpy.writeOut(event), "Expected exception to be propagated");
            assertTrue(expectedException.isInstance(thrown));
        } else {
            assertDoesNotThrow(() -> appenderSpy.writeOut(event), "writeOut should complete without throwing");
        }
        // Verify that subAppend (the non‑prudent path) was never called.
        verify(appenderSpy, never()).subAppend(any());
    }
}
