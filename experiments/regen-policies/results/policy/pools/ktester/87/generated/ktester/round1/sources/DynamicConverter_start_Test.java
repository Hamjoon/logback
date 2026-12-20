package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_start_Test {

    private TestDynamicConverter converter;

    /**
     * Concrete subclass used for testing the abstract {@link DynamicConverter}.
     * It provides a public accessor for the protected {@code getOptionList()}
     * method so that the tests can verify that the option list is preserved
     * across lifecycle calls.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {

        @Override
        public String convert(String event) {
            // No conversion logic needed for start() tests
            return null;
        }

        /**
         * Expose the protected option list for verification in tests.
         */
        public List<String> exposeOptionList() {
            return super.getOptionList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    @Test
    void startShouldSetStartedFlag() {
        // given – a freshly constructed converter (handled in @BeforeEach)
        // when
        converter.start();
        // then
        assertTrue(converter.isStarted(), "DynamicConverter.start() should set the internal 'started' flag to true");
    }

    @Test
    void startIsIdempotent() {
        // given
        // first call, should set started = true
        converter.start();
        // when
        // second call – should leave the flag true without side effects
        converter.start();
        // then
        assertTrue(converter.isStarted(), "Calling start() multiple times must keep the converter in the started state");
    }

    @Test
    void initiallyNotStarted() {
        // No start() call performed
        assertFalse(converter.isStarted(), "A newly created converter must report not started before any lifecycle method");
    }

    @Test
    void startAfterStopSetsStartedFlag() {
        // given
        // set to true
        converter.start();
        // back to false
        converter.stop();
        // when
        converter.start();
        // then
        assertTrue(converter.isStarted(), "After stop(), start() should transition the converter back to the started state");
    }

    @Test
    void startAfterMultipleStops() {
        // given
        converter.start();
        converter.stop();
        // extra stop – should be harmless
        converter.stop();
        // when
        converter.start();
        // then
        assertTrue(converter.isStarted(), "Multiple stop() calls followed by start() must still result in a started converter");
    }

    @Test
    void startRemainsTrueAfterStopStartIdempotence() {
        // given
        converter.start();
        converter.stop();
        // first start after stop
        converter.start();
        // when
        // second start – should stay true
        converter.start();
        // then
        assertTrue(converter.isStarted(), "After a stop/start cycle, further start() calls must keep the converter started");
    }

    @Test
    void startWithContextSetKeepsContext() {
        // given
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);
        // when
        converter.start();
        // then
        assertTrue(converter.isStarted(), "Converter should be started");
        assertSame(mockContext, converter.getContext(), "The Context set before start() must be unchanged after start()");
    }

    @Test
    void startWithoutContextLeavesContextNull() {
        // No context is set prior to start()
        // when
        converter.start();
        // then
        assertTrue(converter.isStarted(), "Converter should be started");
        assertNull(converter.getContext(), "If no Context is set before start(), getContext() should remain null");
    }

    @Test
    void startWithOptionListPreservesList() {
        // given
        List<String> options = Arrays.asList("opt1", "opt2");
        converter.setOptionList(options);
        // when
        converter.start();
        // then
        assertTrue(converter.isStarted(), "Converter should be started");
        assertEquals(options, converter.exposeOptionList(), "Option list supplied before start() must be preserved after start()");
    }

    @Test
    void startWithoutOptionListLeavesOptionListNull() {
        // No option list is set
        // when
        converter.start();
        // then
        assertTrue(converter.isStarted(), "Converter should be started");
        assertNull(converter.exposeOptionList(), "If no option list is set before start(), getOptionList() should remain null");
    }
}
