package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_start_Test {

    private TestHTMLLayoutBase layout;

    @Mock
    private Context mockContext;

    /**
     * Concrete implementation of the abstract HTMLLayoutBase for testing.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the parser will use the built‑in converters.
            return new HashMap<>();
        }

        @Override
        public String getContentType() {
            return "text/html";
        }

        @Override
        public String getFileHeader() {
            return "";
        }

        @Override
        public String getFileFooter() {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        /**
         * Minimal implementation required by {@link LayoutBase}.
         * The tests focus on the {@code start()} method, so we simply return an
         * empty string for any supplied event.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    /**
     * A minimal {@link Converter} that returns an empty string. It is used when
     * the pattern is empty or when the parser returns {@code null}.
     *
     * @param <E> the type of the logging event
     */
    private static class EmptyConverter<E> extends Converter<E> {
        @Override
        public String convert(E event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayoutBase();
        layout.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        layout = null;
    }

    /**
     * Provides valid patterns together with a short description.
     *
     * <p>Both a typical conversion pattern ("%msg") and an empty pattern are
     * considered syntactically valid by {@link Parser}.
     */
    private static Stream<Arguments> validPatternProvider() {
        return Stream.of(
                Arguments.of("%msg", "well‑formed conversion pattern"),
                Arguments.of("", "empty pattern – represents a literal"));
    }

    @Test
    void start_WithValidPattern_ShouldMarkStarted() {
        layout.setPattern("%msg");
        layout.start();
        assertTrue(layout.isStarted(), "HTMLLayoutBase should be started when the pattern is valid");
    }

    @Test
    void start_WithInvalidPattern_ShouldNotMarkStarted() {
        layout.setPattern("%invalid{");
        layout.start();
        assertFalse(layout.isStarted(), "HTMLLayoutBase must not be started when the pattern is invalid");
    }

    @ParameterizedTest(name = "start_WithValidPattern_{index}: {1}")
    @MethodSource("validPatternProvider")
    void start_WithValidPattern_ShouldMarkStartedAndCreateHead(String pattern, String description) throws Exception {
        layout.setPattern(pattern);
        layout.start();
        assertTrue(layout.isStarted(),
                "HTMLLayoutBase should be started when the pattern is valid: " + description);

        // Verify that the internal 'head' field has been initialised
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(layout);
        assertNotNull(head, "The 'head' field must be initialised for a valid pattern: " + description);
    }

    @Test
    void start_WithInvalidPattern_ShouldNotMarkStartedAndLogError() {
        layout.setPattern("%invalidConversionWord");
        TestHTMLLayoutBase spyLayout = spy(layout);
        spyLayout.start();

        assertFalse(spyLayout.isStarted(),
                "HTMLLayoutBase must not be started when the pattern is invalid");
        verify(spyLayout, times(1)).addError(eq("Incorrect pattern found"), any(ScanException.class));
    }

    @Test
    void start_WithNullPattern_ShouldPropagateNullPointerException() {
        layout.setPattern(null);
        assertThrows(NullPointerException.class, layout::start,
                "Calling start() with a null pattern should propagate NullPointerException");
    }
}