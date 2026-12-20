package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_getChildConverter_Test {

    private CompositeConverter<String> converterUnderTest;

    /**
     * Minimal concrete implementation of the abstract {@link CompositeConverter}
     * used only to exercise the {@code getChildConverter} method.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {

        @Override
        public String convert(String event) {
            // Not relevant for these tests
            return null;
        }

        @Override
        protected String transform(String event, String in) {
            // Not relevant for these tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a new concrete converter before each test to avoid cross‑test contamination.
        converterUnderTest = new TestCompositeConverter();
    }

    @Test
    void getChildConverter_returnsNullWhenNotSet() {
        // given – nothing has been set on the converter
        // when
        Converter<String> result = converterUnderTest.getChildConverter();
        // then
        assertNull(result, "Child converter should be null before it is set");
    }

    @Test
    void getChildConverter_returnsPreviouslySetConverter() {
        // given
        @SuppressWarnings("unchecked")
        Converter<String> mockChild = mock(Converter.class);
        converterUnderTest.setChildConverter(mockChild);
        // when
        Converter<String> result = converterUnderTest.getChildConverter();
        // then
        assertSame(mockChild, result, "getChildConverter should return the same converter instance that was set");
    }
}
