package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_toString_Test {

    private TestCompositeConverter converter;

    @Mock
//     private FormattingInfo mockFormattingInfo;

    @Mock
    private Converter<Object> mockChildConverter;

    /**
     * Concrete subclass used only for testing the {@code toString()} method.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {

        @Override
        public String convert(Object event) {
            // not needed for toString tests
            return null;
        }

        @Override
        protected String transform(Object event, String in) {
            // not needed for toString tests
            return null;
        }
        // No need for a custom setter – we can use the protected final
        // setFormattingInfo(FormatInfo) method inherited from FormattingConverter.
    }

    @BeforeEach
    void setupBeforeEach() {
        converter = new TestCompositeConverter();
        // Mockito will provide sensible {@code toString()} values for the mocks.
        // Explicit stubbing is optional but makes the expected strings clearer.
        when(mockFormattingInfo.toString()).thenReturn("MockFormattingInfo");
        when(mockChildConverter.toString()).thenReturn("MockChildConverter");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the converter reference to help GC and avoid test cross‑contamination.
        converter = null;
    }

    @Test
    void toString_whenNoFormattingInfoAndNoChild_thenEmptyBracket() {
        // given – nothing is set on the converter
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<>", result);
    }

    @Test
    void toString_whenFormattingInfoOnly_thenShowsFormattingInfo() {
        // given
        // direct call to inherited method
        converter.setFormattingInfo(mockFormattingInfo);
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<MockFormattingInfo>", result);
    }

    @Test
    void toString_whenChildConverterOnly_thenShowsChild() {
        // given
        converter.setChildConverter(mockChildConverter);
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<, children: MockChildConverter>", result);
    }

    @Test
    void toString_whenBothFormattingInfoAndChild_thenShowsBoth() {
        // given
        converter.setFormattingInfo(mockFormattingInfo);
        converter.setChildConverter(mockChildConverter);
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<MockFormattingInfo, children: MockChildConverter>", result);
    }

    @Test
    void toString_whenFormattingInfoToStringThrowsRuntimeException_propagates() {
        // given – formattingInfo throws when its toString() is invoked
        when(mockFormattingInfo.toString()).thenThrow(new RuntimeException("fmt"));
        converter.setFormattingInfo(mockFormattingInfo);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.toString(), "Expected RuntimeException to be propagated");
        assertEquals("fmt", ex.getMessage());
    }

    @Test
    void toString_whenChildConverterToStringThrowsRuntimeException_propagates() {
        // given – childConverter throws when its toString() is invoked
        when(mockChildConverter.toString()).thenThrow(new RuntimeException("child"));
        converter.setChildConverter(mockChildConverter);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.toString(), "Expected RuntimeException to be propagated");
        assertEquals("child", ex.getMessage());
    }

    @Test
    void toString_whenBothFormattingInfoAndChildThrowFormattingInfoFirst_propagatesFormattingInfoException() {
        // given – both objects throw, but formattingInfo is processed first
        when(mockFormattingInfo.toString()).thenThrow(new RuntimeException("fmt"));
        when(mockChildConverter.toString()).thenThrow(new RuntimeException("child"));
        converter.setFormattingInfo(mockFormattingInfo);
        converter.setChildConverter(mockChildConverter);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.toString(), "Expected RuntimeException from formattingInfo to be propagated");
        assertEquals("fmt", ex.getMessage());
        // Verify that childConverter's toString() was never called because the method aborts early.
        verify(mockChildConverter, never()).toString();
    }
}