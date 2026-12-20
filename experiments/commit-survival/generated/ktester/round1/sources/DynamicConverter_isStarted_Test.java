package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_isStarted_Test {

    private TestDynamicConverter converter;

    /**
     * Concrete subclass used for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public void start() {
            // The protected field {@code started} is defined in the superclass.
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        // The remaining abstract methods from FormattingConverter are not needed
        // for the purpose of this test, so we provide empty implementations.
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Subclass that overrides {@code start()} but does NOT modify the flag.
     */
    private static class NoFlagStartConverter extends DynamicConverter<Object> {

        @Override
        public void start() {
            // Intentionally leave {@code started} untouched.
        }

        @Override
        public void stop() {
            this.started = false;
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Subclass that overrides {@code stop()} but does NOT reset the flag.
     */
    private static class NoFlagStopConverter extends DynamicConverter<Object> {

        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            // Intentionally do not change {@code started}.
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the converter in case a test forgets to do so.
        if (converter.isStarted()) {
            converter.stop();
        }
        converter = null;
    }

    @Test
    @DisplayName("isStarted() should return false before start() is called")
    void shouldBeNotStartedInitially() {
        // given – a freshly constructed converter (setup in @BeforeEach)
        // when
        boolean started = converter.isStarted();
        // then
        assertFalse(started, "Converter should not be started before start() is invoked");
    }

    @Test
    @DisplayName("isStarted() should return true after start() is called")
    void shouldBeStartedAfterStart() {
        // given
        assertFalse(converter.isStarted(), "Pre‑condition: converter must be not started");
        // when
        converter.start();
        // then
        assertTrue(converter.isStarted(), "Converter should be started after start() is invoked");
    }

    @Test
    @DisplayName("isStarted() should return false after stop() is called")
    void shouldBeNotStartedAfterStop() {
        // given
        converter.start();
        assertTrue(converter.isStarted(), "Pre‑condition: converter must be started");
        // when
        converter.stop();
        // then
        assertFalse(converter.isStarted(), "Converter should not be started after stop() is invoked");
    }

    @Test
    @DisplayName("Manual flag manipulation via reflection should be reflected by isStarted()")
    void manualFlagManipulationViaReflection() throws Exception {
        Field startedField = DynamicConverter.class.getDeclaredField("started");
        startedField.setAccessible(true);
        // set to true
        startedField.set(converter, true);
        assertTrue(converter.isStarted(), "isStarted() must reflect manually set true flag");
        // set to false
        startedField.set(converter, false);
        assertFalse(converter.isStarted(), "isStarted() must reflect manually set false flag");
    }

    @Test
    @DisplayName("Calling start() twice should keep the converter started")
    void repeatedStartCalls() {
        converter.start();
        assertTrue(converter.isStarted(), "After first start() the converter must be started");
        // second call – should be idempotent
        converter.start();
        assertTrue(converter.isStarted(), "After second start() the converter must still be started");
    }

    @Test
    @DisplayName("Calling stop() twice after a start() should leave the converter not started")
    void repeatedStopCalls() {
        converter.start();
        assertTrue(converter.isStarted(), "Pre‑condition: converter must be started");
        converter.stop();
        assertFalse(converter.isStarted(), "After first stop() the converter must be not started");
        // second call – should stay false
        converter.stop();
        assertFalse(converter.isStarted(), "After second stop() the converter must still be not started");
    }

    @Test
    @DisplayName("Invoking stop() without a prior start() must keep the converter not started")
    void stopWithoutPriorStart() {
        assertFalse(converter.isStarted(), "Pre‑condition: converter must be not started");
        // should be a no‑op regarding the flag
        converter.stop();
        assertFalse(converter.isStarted(), "After stop() without start() the converter must remain not started");
    }

    @Test
    @DisplayName("After start(), manually resetting the flag to false via reflection")
    void startThenManualReset() throws Exception {
        converter.start();
        assertTrue(converter.isStarted(), "Pre‑condition: converter must be started");
        Field startedField = DynamicConverter.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(converter, false);
        assertFalse(converter.isStarted(), "Manual reset of the flag must be reflected by isStarted()");
    }

    @Test
    @DisplayName("After start() → stop(), manually setting the flag to true via reflection")
    void manualFlagSetTrueAfterStop() throws Exception {
        converter.start();
        converter.stop();
        assertFalse(converter.isStarted(), "Pre‑condition: converter must be not started after stop()");
        Field startedField = DynamicConverter.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(converter, true);
        assertTrue(converter.isStarted(), "Manual set to true after lifecycle calls must be reflected by isStarted()");
    }

    @Test
    @DisplayName("Interleaved start/stop/start sequence results in started = true")
    void interleavedStartStopStart() {
        converter.start();
        assertTrue(converter.isStarted(), "After first start() the converter must be started");
        converter.stop();
        assertFalse(converter.isStarted(), "After stop() the converter must be not started");
        converter.start();
        assertTrue(converter.isStarted(), "After second start() the converter must be started again");
    }

    @Test
    @DisplayName("Subclass overrides start() without setting the flag – isStarted() stays false")
    void subclassOverridesStartWithoutFlagChange() {
        NoFlagStartConverter sub = new NoFlagStartConverter();
        assertFalse(sub.isStarted(), "New subclass instance must not be started");
        // overridden start does nothing
        sub.start();
        assertFalse(sub.isStarted(), "After overridden start() that does not set the flag, isStarted() must remain false");
    }

    @Test
    @DisplayName("Subclass overrides stop() without resetting the flag – isStarted() stays true")
    void subclassOverridesStopWithoutFlagReset() {
        NoFlagStopConverter sub = new NoFlagStopConverter();
        sub.start();
        assertTrue(sub.isStarted(), "After start() the subclass must be started");
        // overridden stop does nothing
        sub.stop();
        assertTrue(sub.isStarted(), "After overridden stop() that does not reset the flag, isStarted() must still be true");
    }
}
