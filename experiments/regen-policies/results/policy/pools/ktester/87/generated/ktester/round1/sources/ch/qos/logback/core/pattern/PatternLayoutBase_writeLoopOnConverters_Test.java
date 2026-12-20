package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_writeLoopOnConverters_Test {

    private TestPatternLayoutBase layout;

    @Mock
    private Converter<String> converter1;

    @Mock
    private Converter<String> converter2;

    // for closing MockitoAnnotations if needed
    private AutoCloseable mocks;

    /**
     * Concrete implementation used only for testing the protected method.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No default converters needed for this test
            return Collections.emptyMap();
        }

        // The abstract method from PatternLayoutBase must be implemented.
        // It is not used by the tests, so we simply delegate to the
        // protected writeLoopOnConverters method.
        @Override
        public String doLayout(String event) {
            return writeLoopOnConverters(event);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required for @Mock fields)
        mocks = MockitoAnnotations.openMocks(this);
        // Create the concrete layout instance
        layout = new TestPatternLayoutBase();
        // Build a simple two‑element converter chain:
        // converter1 -> converter2 -> null
        // Use lenient stubbing so that unused stubs do not trigger
        // UnnecessaryStubbingException under the default strict Mockito settings.
        lenient().when(converter1.getNext()).thenReturn(converter2);
        lenient().when(converter2.getNext()).thenReturn(null);
        // The layout's `head` field is package‑private, therefore we can set it directly.
        layout.head = converter1;
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito openMocks handle to avoid memory leaks.
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    void writeLoopOnConverters_appendsAllConverterOutputs() {
        // Arrange – define what each converter writes to the StringBuilder.
        // We use doAnswer to simulate the real Converter.write behaviour.
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            String event = invocation.getArgument(1);
            sb.append("first:").append(event);
            return null;
        }).when(converter1).write(any(StringBuilder.class), anyString());
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            String event = invocation.getArgument(1);
            sb.append("|second:").append(event);
            return null;
        }).when(converter2).write(any(StringBuilder.class), anyString());
        String testEvent = "EVENT";
        // Act – invoke the protected method (accessible because the test class is in the same package)
        String result = layout.writeLoopOnConverters(testEvent);
        // Assert – the result should contain the concatenated output of both converters
        assertEquals("first:EVENT|second:EVENT", result);
        // Verify that each converter's write method was called exactly once with the same event
        verify(converter1, times(1)).write(any(StringBuilder.class), eq(testEvent));
        verify(converter2, times(1)).write(any(StringBuilder.class), eq(testEvent));
    }

    @Test
    void writeLoopOnConverters_withNoConverters_returnsEmptyString() {
        // Arrange – make the chain empty
        layout.head = null;
        // Act
        String result = layout.writeLoopOnConverters("anyEvent");
        // Assert
        assertEquals("", result);
    }

    @Test
    void writeLoopOnConverters_converterThrowsIllegalStateException() {
        // Arrange – single converter that throws IllegalStateException
        layout.head = converter1;
        // No need to stub getNext(); a mock returns null by default.
        doThrow(new IllegalStateException("converter failure")).when(converter1).write(any(StringBuilder.class), anyString());
        // Act & Assert – the exception must propagate unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> layout.writeLoopOnConverters("testEvent"));
        assertEquals("converter failure", ex.getMessage());
        // Verify that write was invoked exactly once
        verify(converter1, times(1)).write(any(StringBuilder.class), eq("testEvent"));
    }

    @Test
    void writeLoopOnConverters_secondConverterThrowsIllegalArgumentException() {
        // Arrange – first converter works, second throws IllegalArgumentException
        // (the default chain from @BeforeEach is suitable, we only need to stub behaviours)
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("ok");
            return null;
        }).when(converter1).write(any(StringBuilder.class), anyString());
        doThrow(new IllegalArgumentException("second failure")).when(converter2).write(any(StringBuilder.class), anyString());
        // Act & Assert – the IllegalArgumentException must bubble up
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> layout.writeLoopOnConverters("testEvent"));
        assertEquals("second failure", ex.getMessage());
        // Verify ordering: first converter's write is called before the exception occurs
        verify(converter1, times(1)).write(any(StringBuilder.class), eq("testEvent"));
        verify(converter2, times(1)).write(any(StringBuilder.class), eq("testEvent"));
    }

    @Test
    void writeLoopOnConverters_nullEventThrowsNullPointerException() {
        // Arrange – a converter that validates the event and throws NPE on null
        layout.head = converter1;
        // No need to stub getNext(); a mock returns null by default.
        doThrow(new NullPointerException("event is null")).when(converter1).write(any(StringBuilder.class), isNull());
        // Act & Assert – passing null must result in NullPointerException
        NullPointerException ex = assertThrows(NullPointerException.class, () -> layout.writeLoopOnConverters(null));
        assertEquals("event is null", ex.getMessage());
        // Verify that the converter was invoked with a null event
        verify(converter1, times(1)).write(any(StringBuilder.class), isNull());
    }
}
