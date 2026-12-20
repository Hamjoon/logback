package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import java.util.Collections;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_writeLoopOnConverters_Test {

    @Mock
    private Converter<String> converter1;

    @Mock
    private Converter<String> converter2;

    private TestPatternLayoutBase layout;

    @Mock
    private Converter<String> // used for three‑converter scenarios
    converter3;

    /**
     * Concrete subclass used only for testing the protected method.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No default converters needed for this test
            return Collections.emptyMap();
        }

        /**
         * Exposes the protected {@code writeLoopOnConverters} for the test.
         */
        String invokeWriteLoopOnConverters(String event) {
            return super.writeLoopOnConverters(event);
        }

        /**
         * Minimal implementation of the abstract {@code doLayout} method.
         * The tests do not rely on this method, but it must be present
         * to make the class concrete.
         */
        @Override
        public String doLayout(String event) {
            // Delegating to the method under test provides a sensible default.
            return writeLoopOnConverters(event);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayoutBase();
        // Default chain (may be re‑configured inside each test):
        when(converter1.getNext()).thenReturn(converter2);
        when(converter2.getNext()).thenReturn(null);
        when(converter3.getNext()).thenReturn(null);
        // Default write behaviours – they will be overridden where needed.
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("first");
            return null;
        }).when(converter1).write(any(StringBuilder.class), any());
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("second");
            return null;
        }).when(converter2).write(any(StringBuilder.class), any());
        // Install the default chain.
        layout.head = converter1;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests.
        reset(converter1, converter2, converter3);
    }

    @Test
    void writeLoopOnConverters_iteratesThroughAllConverters_andBuildsString() {
        // GIVEN
        String event = "dummy-event";
        // WHEN
        String result = layout.invokeWriteLoopOnConverters(event);
        // THEN
        assertEquals("firstsecond", result, "The concatenated output should match the order of converters.");
        // Verify that each converter's write method was invoked exactly once with the same event.
        verify(converter1, times(1)).write(any(StringBuilder.class), eq(event));
        verify(converter2, times(1)).write(any(StringBuilder.class), eq(event));
        // Verify that the chain navigation was performed.
        verify(converter1, times(1)).getNext();
        verify(converter2, times(1)).getNext();
    }

    @Test
    void writeLoopOnConverters_headIsNull_returnsEmptyString() {
        // GIVEN
        // no converters configured
        layout.head = null;
        String event = "anyEvent";
        // WHEN
        String result = layout.invokeWriteLoopOnConverters(event);
        // THEN
        assertEquals("", result, "When head is null the method should return an empty string.");
    }

    @Test
    void writeLoopOnConverters_singleConverter_returnsItsOutput() {
        // GIVEN
        when(converter1.getNext()).thenReturn(null);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("A");
            return null;
        }).when(converter1).write(any(StringBuilder.class), any());
        layout.head = converter1;
        String event = "event1";
        // WHEN
        String result = layout.invokeWriteLoopOnConverters(event);
        // THEN
        assertEquals("A", result);
        verify(converter1, times(1)).write(any(StringBuilder.class), eq(event));
        verify(converter1, times(1)).getNext();
    }

    @Test
    void writeLoopOnConverters_multipleConverters_returnConcatenatedResult() {
        // GIVEN
        // Chain: converter1 -> converter2 -> converter3 -> null
        when(converter1.getNext()).thenReturn(converter2);
        when(converter2.getNext()).thenReturn(converter3);
        when(converter3.getNext()).thenReturn(null);
        // Each converter appends a distinct token.
        doAnswer(invocation -> {
            ((StringBuilder) invocation.getArgument(0)).append("A");
            return null;
        }).when(converter1).write(any(StringBuilder.class), any());
        doAnswer(invocation -> {
            ((StringBuilder) invocation.getArgument(0)).append("B");
            return null;
        }).when(converter2).write(any(StringBuilder.class), any());
        doAnswer(invocation -> {
            ((StringBuilder) invocation.getArgument(0)).append("C");
            return null;
        }).when(converter3).write(any(StringBuilder.class), any());
        layout.head = converter1;
        String event = "event2";
        // WHEN
        String result = layout.invokeWriteLoopOnConverters(event);
        // THEN
        assertEquals("ABC", result);
        verify(converter1).write(any(StringBuilder.class), eq(event));
        verify(converter2).write(any(StringBuilder.class), eq(event));
        verify(converter3).write(any(StringBuilder.class), eq(event));
    }

    @Test
    void writeLoopOnConverters_nullEvent_isHandledByConverters() {
        // GIVEN
        when(converter1.getNext()).thenReturn(null);
        doAnswer(invocation -> {
            ((StringBuilder) invocation.getArgument(0)).append("XYZ");
            return null;
        }).when(converter1).write(any(StringBuilder.class), isNull());
        layout.head = converter1;
        String event = null;
        // WHEN
        String result = layout.invokeWriteLoopOnConverters(event);
        // THEN
        assertEquals("XYZ", result);
        verify(converter1).write(any(StringBuilder.class), isNull());
    }

    @Test
    void writeLoopOnConverters_chainWithNullNextMidChain_terminatesEarly() {
        // GIVEN
        // First converter -> second converter -> null (mid‑chain null)
        when(converter1.getNext()).thenReturn(converter2);
        when(converter2.getNext()).thenReturn(null);
        doAnswer(invocation -> {
            ((StringBuilder) invocation.getArgument(0)).append("A");
            return null;
        }).when(converter1).write(any(StringBuilder.class), any());
        doAnswer(invocation -> {
            ((StringBuilder) invocation.getArgument(0)).append("B");
            return null;
        }).when(converter2).write(any(StringBuilder.class), any());
        layout.head = converter1;
        String event = "event3";
        // WHEN
        String result = layout.invokeWriteLoopOnConverters(event);
        // THEN
        assertEquals("AB", result);
        verify(converter1).write(any(StringBuilder.class), eq(event));
        verify(converter2).write(any(StringBuilder.class), eq(event));
    }

    @Test
    void writeLoopOnConverters_eventSensitiveConverter_writesEventString() {
        // GIVEN
        when(converter1.getNext()).thenReturn(null);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            String ev = invocation.getArgument(1);
            // write the event's toString()
            sb.append(ev);
            return null;
        }).when(converter1).write(any(StringBuilder.class), any());
        layout.head = converter1;
        String event = "HelloWorld";
        // WHEN
        String result = layout.invokeWriteLoopOnConverters(event);
        // THEN
        assertEquals("HelloWorld", result);
        verify(converter1).write(any(StringBuilder.class), eq(event));
    }

    @Test
    void writeLoopOnConverters_eventSensitiveConverter_numericString() {
        // GIVEN
        when(converter1.getNext()).thenReturn(null);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            String ev = invocation.getArgument(1);
            sb.append(ev);
            return null;
        }).when(converter1).write(any(StringBuilder.class), any());
        layout.head = converter1;
        String event = "12345";
        // WHEN
        String result = layout.invokeWriteLoopOnConverters(event);
        // THEN
        assertEquals("12345", result);
        verify(converter1).write(any(StringBuilder.class), eq(event));
    }

    @Test
    void writeLoopOnConverters_writeThrowsNullPointerException_propagates() {
        // GIVEN
        when(converter1.getNext()).thenReturn(null);
        doThrow(new NullPointerException("simulated NPE")).when(converter1).write(any(StringBuilder.class), any());
        layout.head = converter1;
        String event = "anyEvent";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> layout.invokeWriteLoopOnConverters(event), "NullPointerException should propagate unchanged.");
    }

    @Test
    void writeLoopOnConverters_writeThrowsIllegalArgumentException_propagates() {
        // GIVEN
        when(converter1.getNext()).thenReturn(null);
        doThrow(new IllegalArgumentException("illegal argument")).when(converter1).write(any(StringBuilder.class), any());
        layout.head = converter1;
        String event = "anyEvent";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> layout.invokeWriteLoopOnConverters(event), "IllegalArgumentException should propagate unchanged.");
    }

    @Test
    void writeLoopOnConverters_getNextThrowsRuntimeException_propagates() {
        // GIVEN
        when(converter1.getNext()).thenReturn(converter2);
        when(converter2.getNext()).thenThrow(new RuntimeException("next failure"));
        // Write behaviours are irrelevant for this test.
        layout.head = converter1;
        String event = "anyEvent";
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> layout.invokeWriteLoopOnConverters(event));
        assertEquals("next failure", ex.getMessage());
    }

    @Test
    void writeLoopOnConverters_writeThrowsError_propagates() {
        // GIVEN
        when(converter1.getNext()).thenReturn(null);
        doThrow(new AssertionError("simulated error")).when(converter1).write(any(StringBuilder.class), any());
        layout.head = converter1;
        String event = "anyEvent";
        // WHEN / THEN
        AssertionError err = assertThrows(AssertionError.class, () -> layout.invokeWriteLoopOnConverters(event));
        assertEquals("simulated error", err.getMessage());
    }
}
