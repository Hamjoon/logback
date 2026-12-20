package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.ContextUtil;

@ExtendWith(MockitoExtension.class)
class FileAppender_setPrudent_Test {

    /**
     * Instance under test
     */
    private FileAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        appender = new FileAppender<>();
        // FileAppender (like all AppenderBase implementations) needs a non‑null
        // Context before start() is invoked.  Providing a ContextBase prevents the
        // NPE that occurs when start() tries to access the context.
        appender.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender if it was started by a future test.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<Arguments> provideSinglePrudentValues() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    @Test
    void setPrudent_toTrue_reflectedByIsPrudent() {
        // given
        assertFalse(appender.isPrudent(), "Default prudent flag should be false");
        // when
        appender.setPrudent(true);
        // then
        assertTrue(appender.isPrudent(), "Prudent flag should be true after setPrudent(true)");
    }

    @Test
    void setPrudent_toFalse_reflectedByIsPrudent() {
        // given
        // make sure we start from true
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "Setup: prudent flag should be true");
        // when
        appender.setPrudent(false);
        // then
        assertFalse(appender.isPrudent(), "Prudent flag should be false after setPrudent(false)");
    }

    /**
     * Verify that {@code setPrudent(value)} correctly updates the internal
     * state and can be observed via {@code isPrudent()}.
     */
    @ParameterizedTest(name = "setPrudent({0}) → isPrudent() == {0}")
    @MethodSource("provideSinglePrudentValues")
    void setPrudent_reflectedByIsPrudent(boolean value) {
        // pre‑condition: default is false
        assertFalse(appender.isPrudent(), "Default prudent flag should be false");
        // when
        appender.setPrudent(value);
        // then
        assertEquals(value, appender.isPrudent(), "Prudent flag should match the value passed to setPrudent");
    }

    /**
     * Verify idempotency – calling {@code setPrudent} with the same value
     * multiple times leaves the state unchanged and does not throw.
     */
    @ParameterizedTest(name = "setPrudent({0}) twice → isPrudent() == {0}")
    @MethodSource("provideSinglePrudentValues")
    void setPrudent_idempotent(boolean value) {
        // first call
        appender.setPrudent(value);
        assertEquals(value, appender.isPrudent(), "First call should set the flag correctly");
        // second call with the same value – should be a no‑op
        appender.setPrudent(value);
        assertEquals(value, appender.isPrudent(), "Second call with the same value should leave the flag unchanged");
    }

    /**
     * Ensure that the prudent flag can be changed after the appender has been
     * started.  The underlying file handling is stubbed out to avoid real I/O.
     */
    @Test
    void setPrudent_afterStart_reflectedByIsPrudent() throws IOException {
        // Create a spy so we can stub out the expensive openFile() call.
        FileAppender<Object> spyAppender = spy(new FileAppender<>());
        // The spy also needs a Context, otherwise start() will NPE.
        spyAppender.setContext(new ContextBase());
        // Stub openFile to do nothing – we are not interested in file I/O here.
        doNothing().when(spyAppender).openFile(anyString());
        // Minimal configuration required for start()
        spyAppender.setFile("dummy.log");
        // should succeed because openFile is stubbed
        spyAppender.start();
        // Verify that start() set the default prudent flag (false)
        assertFalse(spyAppender.isPrudent(), "Default prudent flag should be false before change");
        // Change the flag after start
        spyAppender.setPrudent(true);
        assertTrue(spyAppender.isPrudent(), "Prudent flag should be true after setPrudent(true) post‑start");
        // Change back to false
        spyAppender.setPrudent(false);
        assertFalse(spyAppender.isPrudent(), "Prudent flag should be false after setPrudent(false) post‑start");
        // Clean up
        spyAppender.stop();
    }

    /**
     * Verify that successive calls with alternating values correctly update
     * the flag each time, ending with the last supplied value.
     */
    @Test
    void setPrudent_toggleSequence_endsWithLastValue() {
        // true → false → true
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "After first call, flag should be true");
        appender.setPrudent(false);
        assertFalse(appender.isPrudent(), "After second call, flag should be false");
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "After third call, flag should be true again");
    }
}
