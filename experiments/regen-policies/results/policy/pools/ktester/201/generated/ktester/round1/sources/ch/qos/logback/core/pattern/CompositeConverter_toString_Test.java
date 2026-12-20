package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_toString_Test {

    /**
     * Instance of the class under test, created fresh for each test method.
     */
    private TestCompositeConverter converter;

    @Mock
//     private FormattingInfo // dependency from the super‑class
    mockFormattingInfo;

    @Mock
    private Converter<String> // child converter
    mockChildConverter;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {

        @Override
        public String convert(String event) {
            // not needed for toString() tests
            return null;
        }

        @Override
        protected String transform(String event, String in) {
            // not needed for toString() tests
            return null;
        }
    }

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
//     private static class TestCompositeConverter extends CompositeConverter<String> {

        @Override
        public String convert(String event) {
            // not needed for toString() tests
            return null;
        }

        @Override
        protected String transform(String event, String in) {
            // not needed for toString() tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        converter = new TestCompositeConverter();
    }

    /**
     * Uses reflection to set the {@code formattingInfo} field defined in the
     * {@link DynamicConverter} superclass. The field is package‑private in the
     * original library, but we keep the reflective approach to stay safe
     * against future visibility changes.
     */
    private void setFormattingInfo(Object target, Object value) throws Exception {
        Field field = DynamicConverter.class.getDeclaredField("formattingInfo");
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void toString_whenNoFormattingInfoAndNoChild_thenReturnsSimpleRepresentation() {
        // given: a fresh converter with default (null) fields
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<>", result);
    }

    @Test
    void toString_whenFormattingInfoOnly_thenIncludesFormattingInfo() throws Exception {
        // given
        when(mockFormattingInfo.toString()).thenReturn("FormattingInfo");
        setFormattingInfo(converter, mockFormattingInfo);
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<FormattingInfo>", result);
    }

    @Test
    void toString_whenFormattingInfoAndChild_thenIncludesBoth() throws Exception {
        // given
        when(mockFormattingInfo.toString()).thenReturn("fmtInfo");
        when(mockChildConverter.toString()).thenReturn("childConv");
        setFormattingInfo(converter, mockFormattingInfo);
        // childConverter has package‑private visibility, so we can set it directly
        converter.childConverter = mockChildConverter;
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<fmtInfo, children: childConv>", result);
    }

    @Test
    void toString_whenChildOnly_thenIncludesChild() {
        // given: only childConverter is set
        when(mockChildConverter.toString()).thenReturn("StubChild");
        converter.childConverter = mockChildConverter;
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<, children: StubChild>", result);
    }

    @Test
    void toString_whenFormattingInfoToStringThrows_thenPropagatesException() throws Exception {
        // given: formattingInfo.toString() throws RuntimeException
        when(mockFormattingInfo.toString()).thenThrow(new RuntimeException("fmt"));
        setFormattingInfo(converter, mockFormattingInfo);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.toString());
        assertEquals("fmt", ex.getMessage());
    }

    @Test
    void toString_whenChildConverterToStringThrows_thenPropagatesException() {
        // given: childConverter.toString() throws RuntimeException
        when(mockChildConverter.toString()).thenThrow(new RuntimeException("child"));
        converter.childConverter = mockChildConverter;
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.toString());
        assertEquals("child", ex.getMessage());
    }

    @Test
    void toString_whenBothToStringThrow_thenFormattingInfoExceptionIsPropagated() throws Exception {
        // given: both collaborators throw, but formattingInfo is evaluated first
        when(mockFormattingInfo.toString()).thenThrow(new RuntimeException("fmt"));
        when(mockChildConverter.toString()).thenThrow(new RuntimeException("child"));
        setFormattingInfo(converter, mockFormattingInfo);
        converter.childConverter = mockChildConverter;
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.toString());
        // The exception from formattingInfo should be the one we see
        assertEquals("fmt", ex.getMessage());
    }
}