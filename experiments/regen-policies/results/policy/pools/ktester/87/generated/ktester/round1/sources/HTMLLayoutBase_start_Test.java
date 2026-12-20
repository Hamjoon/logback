package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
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

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayoutBase();
        layout.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test class tidy.
        layout = null;
    }

    /**
     * Provides valid patterns together with a short description.
     *
     * <p>Both a typical conversion pattern ("%msg") and an empty pattern are
     * considered syntactically valid by {@link Parser}.
     */
    private static Stream<Arguments> validPatternProvider() {
        return Stream.of(Arguments.of("%msg", "well‑formed conversion pattern"), Arguments.of("", "empty pattern – represents a literal"));
    }

    @Test
    void start_WithValidPattern_ShouldMarkStarted() {
        // GIVEN a valid conversion pattern
        layout.setPattern("%msg");
        // WHEN start() is invoked
        layout.start();
        // THEN the layout is marked as started
        assertTrue(layout.isStarted(), "HTMLLayoutBase should be started when the pattern is valid");
    }

    @Test
    void start_WithInvalidPattern_ShouldNotMarkStarted() {
        // GIVEN an invalid conversion pattern that forces the parser to throw ScanException
        // The pattern "%invalid{" is syntactically incorrect and triggers a ScanException.
        layout.setPattern("%invalid{");
        // WHEN start() is invoked
        layout.start();
        // THEN the layout must not be started
        assertFalse(layout.isStarted(), "HTMLLayoutBase must not be started when the pattern is invalid");
    }

    @ParameterizedTest(name = "start_WithValidPattern_{index}: {1}")
    @MethodSource("validPatternProvider")
    void start_WithValidPattern_ShouldMarkStartedAndCreateHead(String pattern, String description) throws Exception {
        // GIVEN a valid conversion pattern
        layout.setPattern(pattern);
        // WHEN start() is invoked
        layout.start();
        // THEN the layout is marked as started
        assertTrue(layout.isStarted(), "HTMLLayoutBase should be started when the pattern is valid: " + description);
        // AND the internal 'head' converter chain is non‑null
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(layout);
        assertNotNull(head, "The 'head' field must be initialised for a valid pattern: " + description);
    }

    @Test
    void start_WithInvalidPattern_ShouldNotMarkStartedAndLogError() {
        // GIVEN a pattern that triggers a ScanException (unknown conversion word)
        layout.setPattern("%invalidConversionWord");
        // Spy on the layout to verify that addError is called
        TestHTMLLayoutBase spyLayout = spy(layout);
        // WHEN start() is invoked
        spyLayout.start();
        // THEN the layout must not be started
        assertFalse(spyLayout.isStarted(), "HTMLLayoutBase must not be started when the pattern is invalid");
        // AND an error should have been recorded via addError(...)
        verify(spyLayout, times(1)).addError(eq("Incorrect pattern found"), any(ScanException.class));
    }

    @Test
    void start_WithNullPattern_ShouldPropagateNullPointerException() {
        // GIVEN a null pattern
        layout.setPattern(null);
        // WHEN start() is invoked, THEN a NullPointerException is expected
        assertThrows(NullPointerException.class, layout::start, "Calling start() with a null pattern should propagate NullPointerException");
    }
}
