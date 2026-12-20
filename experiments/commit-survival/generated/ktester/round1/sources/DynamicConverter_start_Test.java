package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_start_Test {

    private TestConverter converter;

    @Mock
    private Context // used in context‑related tests
    mockContext;

    /**
     * Minimal concrete implementation of {@link DynamicConverter} for testing.
     */
    private static class TestConverter extends DynamicConverter<Object> {

        // FormattingConverter<E> defines several abstract methods. We provide
        // no‑op implementations because they are irrelevant for the start()
        // behaviour we are testing.
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new TestConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference (not strictly required, but keeps the
        // pattern consistent with the template).
        converter = null;
    }

    @Test
    @DisplayName("started flag should be false before start()")
    void startedIsFalseBeforeStart() {
        // GIVEN – a newly created converter (setup in @BeforeEach)
        // WHEN – we query its lifecycle state
        boolean started = converter.isStarted();
        // THEN – it should report not started
        assertFalse(started, "Converter should not be started before start() is invoked");
    }

    @Test
    @DisplayName("started flag becomes true after start()")
    void startSetsStartedFlag() {
        // GIVEN – a newly created converter (setup in @BeforeEach)
        assertFalse(converter.isStarted(), "Precondition: converter must be not started");
        // WHEN – we invoke start()
        converter.start();
        // THEN – the started flag should be true
        assertTrue(converter.isStarted(), "Converter should be started after start() is invoked");
    }

    @Test
    @DisplayName("isStarted() remains true after start() is called multiple times")
    void startIsIdempotentWhenCalledRepeatedly() {
        // GIVEN
        converter.start();
        assertTrue(converter.isStarted(), "Precondition: converter must be started");
        // WHEN – call start() again
        converter.start();
        // THEN – still started
        assertTrue(converter.isStarted(), "Calling start() repeatedly must not reset the flag");
    }

    @Test
    @DisplayName("isStarted() returns true after start() is called following a prior stop()")
    void startAfterStopResetsStartedFlag() {
        // GIVEN – start then stop
        converter.start();
        assertTrue(converter.isStarted(), "Precondition: converter must be started");
        // LifeCycle stop() should set started = false
        converter.stop();
        assertFalse(converter.isStarted(), "Precondition: converter must be stopped");
        // WHEN – start again
        converter.start();
        // THEN – started flag is true again
        assertTrue(converter.isStarted(), "After stop() and subsequent start(), the converter should be started");
    }

    @Test
    @DisplayName("isStarted() remains true after multiple start() calls even after an intervening stop/start sequence")
    void idempotenceAcrossStopStartCycles() {
        // GIVEN – start, stop, start
        converter.start();
        converter.stop();
        converter.start();
        assertTrue(converter.isStarted(), "Precondition: converter must be started after restart");
        // WHEN – call start() two more times
        converter.start();
        converter.start();
        // THEN – still started
        assertTrue(converter.isStarted(), "Repeated start() calls after a stop/start cycle must keep the flag true");
    }

    @Test
    @DisplayName("getOptionList() returns the same list instance that was set before start()")
    void startDoesNotModifyOptionList() {
        // GIVEN – a mutable option list
        List<String> optionList = new ArrayList<>();
        optionList.add("opt1");
        optionList.add("opt2");
        converter.setOptionList(optionList);
        assertSame(optionList, converter.getOptionList(), "Precondition: option list must be set correctly");
        // WHEN – start is invoked
        converter.start();
        // THEN – the same list instance and its contents are unchanged
        assertSame(optionList, converter.getOptionList(), "start() must not replace the option list reference");
        assertEquals(List.of("opt1", "opt2"), converter.getOptionList(), "start() must not modify the contents of the option list");
    }

    @Test
    @DisplayName("getContext() returns the same Context instance that was set before start()")
    void startDoesNotModifyContext() {
        // GIVEN – inject a mock Context
        converter.setContext(mockContext);
        assertSame(mockContext, converter.getContext(), "Precondition: context must be set correctly");
        // WHEN – start is invoked
        converter.start();
        // THEN – the same Context instance is still held
        assertSame(mockContext, converter.getContext(), "start() must not change the stored Context reference");
    }

    @Test
    @DisplayName("start() handles null context gracefully")
    void startHandlesNullContext() {
        // GIVEN – context is left as null (default state)
        assertNull(converter.getContext(), "Precondition: context should be null");
        // WHEN – start is invoked (should not throw)
        assertDoesNotThrow(() -> converter.start(), "start() must not throw when context is null");
        // THEN – started flag becomes true
        assertTrue(converter.isStarted(), "Converter should be started even when context is null");
    }
}
