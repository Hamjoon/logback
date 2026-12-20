package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_writeLoopOnConverters_Test {

    private TestPatternLayoutBase layout;

    @Mock
    private Converter<String> firstConverter;

    @Mock
    private Converter<String> secondConverter;

    @Mock
    private Converter<String> // used in some tests
    thirdConverter;

    /**
     * Concrete subclass of the abstract {@link PatternLayoutBase}.
     */
//     private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        /**
         * In recent Logback versions {@link PatternLayoutBase} declares an abstract
         * method {@code getDefaultConverterSupplierMap()} that must be implemented.
         * For the purpose of these tests we do not need any default converters, so we
         * simply return an empty map.
         *
         * The return type matches the signature required by the current Logback API:
         * a map from converter names to {@link Supplier}s that create the appropriate
         * {@link Converter} instances.
         */
//         @Override
//         public Map<String, Supplier<? extends Converter<String>>> getDefaultConverterSupplierMap() {
//             return Collections.emptyMap();
//         }

        // The older method name is no longer required, but keeping it does not hurt.
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the concrete layout and wire the mock chain.
        layout = new TestPatternLayoutBase();
        // package‑private access is allowed because the test is in the same package.
        layout.head = firstConverter;
    }

    @Test
    void writeLoopOnConverters_singleConverter_appendsItsOutput() {
        // GIVEN
        layout.head = firstConverter;
        when(firstConverter.getNext()).thenReturn(null);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("ONE");
            return null;
        }).when(firstConverter).write(any(StringBuilder.class), anyString());
        // WHEN
        String result = layout.writeLoopOnConverters("event");
        // THEN
        assertEquals("ONE", result);
        verify(firstConverter).write(any(StringBuilder.class), eq("event"));
        verifyNoMoreInteractions(firstConverter);
    }

    @Test
    void writeLoopOnConverters_multipleConverters_appendsInOrder() {
        // GIVEN – chain: firstConverter -> secondConverter -> null
        layout.head = firstConverter;
        when(firstConverter.getNext()).thenReturn(secondConverter);
        when(secondConverter.getNext()).thenReturn(null);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("A");
            return null;
        }).when(firstConverter).write(any(StringBuilder.class), anyString());
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("B");
            return null;
        }).when(secondConverter).write(any(StringBuilder.class), anyString());
        // WHEN
        String result = layout.writeLoopOnConverters("event");
        // THEN
        assertEquals("AB", result);
        verify(firstConverter).write(any(StringBuilder.class), eq("event"));
        verify(secondConverter).write(any(StringBuilder.class), eq("event"));
        verifyNoMoreInteractions(firstConverter, secondConverter);
    }

    @Test
    void writeLoopOnConverters_noConverters_returnsEmptyString() {
        // GIVEN – head is null (no converters)
        layout.head = null;
        // WHEN
        String result = layout.writeLoopOnConverters("event");
        // THEN
        assertEquals("", result);
    }

    @Test
    void writeLoopOnConverters_headNull_returnsEmptyString() {
        // This test mirrors the JSON case "head null".
        // explicit for clarity
        layout.head = null;
        String result = layout.writeLoopOnConverters(null);
        assertEquals("", result, "When head is null the method should return an empty string");
    }

    @Test
    void writeLoopOnConverters_singleStaticConverter_returnsSTATIC() {
        // GIVEN – a single converter that always writes "STATIC"
        layout.head = firstConverter;
        when(firstConverter.getNext()).thenReturn(null);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("STATIC");
            return null;
        }).when(firstConverter).write(any(StringBuilder.class), any());
        // WHEN
        String result = layout.writeLoopOnConverters(null);
        // THEN
        assertEquals("STATIC", result);
        verify(firstConverter).write(any(StringBuilder.class), isNull());
        verifyNoMoreInteractions(firstConverter);
    }

    @Test
    void writeLoopOnConverters_singleEventBasedConverter_returnsEventString() {
        // GIVEN – a converter that appends event.toString()
        layout.head = firstConverter;
        when(firstConverter.getNext()).thenReturn(null);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            Object event = invocation.getArgument(1);
            sb.append(event.toString());
            return null;
        }).when(firstConverter).write(any(StringBuilder.class), any());
        // WHEN
        String result = layout.writeLoopOnConverters("Event42");
        // THEN
        assertEquals("Event42", result);
        verify(firstConverter).write(any(StringBuilder.class), eq("Event42"));
        verifyNoMoreInteractions(firstConverter);
    }

    @Test
    void writeLoopOnConverters_multipleConvertersPreservingOrder_returnsABXYZ() {
        // GIVEN – three converters: "A", "B", then event string
        layout.head = firstConverter;
        when(firstConverter.getNext()).thenReturn(secondConverter);
        when(secondConverter.getNext()).thenReturn(thirdConverter);
        when(thirdConverter.getNext()).thenReturn(null);
        // 1st converter -> "A"
        doAnswer(invocation -> {
            ((StringBuilder) invocation.getArgument(0)).append("A");
            return null;
        }).when(firstConverter).write(any(StringBuilder.class), anyString());
        // 2nd converter -> "B"
        doAnswer(invocation -> {
            ((StringBuilder) invocation.getArgument(0)).append("B");
            return null;
        }).when(secondConverter).write(any(StringBuilder.class), anyString());
        // 3rd converter -> event.toString()
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            Object event = invocation.getArgument(1);
            sb.append(event.toString());
            return null;
        }).when(thirdConverter).write(any(StringBuilder.class), anyString());
        // WHEN
        String result = layout.writeLoopOnConverters("XYZ");
        // THEN
        assertEquals("ABXYZ", result);
        verify(firstConverter).write(any(StringBuilder.class), eq("XYZ"));
        verify(secondConverter).write(any(StringBuilder.class), eq("XYZ"));
        verify(thirdConverter).write(any(StringBuilder.class), eq("XYZ"));
        verifyNoMoreInteractions(firstConverter, secondConverter, thirdConverter);
    }

    @Test
    void writeLoopOnConverters_converterWritesEmptyString_thenFOO_returnsFOO() {
        // GIVEN – first converter writes nothing, second writes "FOO"
        layout.head = firstConverter;
        when(firstConverter.getNext()).thenReturn(secondConverter);
        when(secondConverter.getNext()).thenReturn(null);
        // First converter: no effect
        doAnswer(invocation -> null).when(firstConverter).write(any(StringBuilder.class), anyString());
        // Second converter: appends "FOO"
        doAnswer(invocation -> {
            ((StringBuilder) invocation.getArgument(0)).append("FOO");
            return null;
        }).when(secondConverter).write(any(StringBuilder.class), anyString());
        // WHEN
        String result = layout.writeLoopOnConverters("ignored");
        // THEN
        assertEquals("FOO", result);
        verify(firstConverter).write(any(StringBuilder.class), eq("ignored"));
        verify(secondConverter).write(any(StringBuilder.class), eq("ignored"));
        verifyNoMoreInteractions(firstConverter, secondConverter);
    }

    @Test
    void writeLoopOnConverters_converterThrowsRuntimeException_propagates() {
        // GIVEN – head converter throws RuntimeException
        layout.head = firstConverter;
        when(firstConverter.getNext()).thenReturn(null);
        doThrow(new RuntimeException("boom")).when(firstConverter).write(any(StringBuilder.class), anyString());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> layout.writeLoopOnConverters("any"));
        assertEquals("boom", thrown.getMessage());
        verify(firstConverter).write(any(StringBuilder.class), eq("any"));
        verifyNoMoreInteractions(firstConverter);
    }

    @Test
    void writeLoopOnConverters_converterAppendsNull_throwsNullPointerException() {
        // GIVEN – converter does sb.append((CharSequence) null) which triggers NPE
        layout.head = firstConverter;
        when(firstConverter.getNext()).thenReturn(null);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            // NPE expected
            sb.append((CharSequence) null);
            return null;
        }).when(firstConverter).write(any(StringBuilder.class), any());
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> layout.writeLoopOnConverters(null));
        assertNotNull(npe);
        verify(firstConverter).write(any(StringBuilder.class), isNull());
        verifyNoMoreInteractions(firstConverter);
    }

    @Test
    void writeLoopOnConverters_converterThrowsIllegalArgumentException_propagates() {
        // GIVEN – head converter throws IllegalArgumentException
        layout.head = firstConverter;
        when(firstConverter.getNext()).thenReturn(null);
        doThrow(new IllegalArgumentException("bad arg")).when(firstConverter).write(any(StringBuilder.class), anyString());
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> layout.writeLoopOnConverters("any"));
        assertEquals("bad arg", thrown.getMessage());
        verify(firstConverter).write(any(StringBuilder.class), eq("any"));
        verifyNoMoreInteractions(firstConverter);
    }
}