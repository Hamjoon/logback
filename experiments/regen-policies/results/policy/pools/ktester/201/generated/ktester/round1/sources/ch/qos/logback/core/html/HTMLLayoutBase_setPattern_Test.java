package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import ch.qos.logback.core.pattern.DynamicConverter;

class HTMLLayoutBase_setPattern_Test {

    /**
     * Concrete instance of the abstract {@link HTMLLayoutBase}.
     */
    private HTMLLayoutBase<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass for testing purposes.
        layout = new HTMLLayoutBase<Object>() {

            @Override
            protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                // The default converter map is not needed for the setPattern tests.
                return new HashMap<>();
            }

            @Override
            public String doLayout(Object event) {
                // For the purpose of these tests the layout of an event is irrelevant.
                // Returning an empty string satisfies the abstract contract.
                return "";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help GC; not strictly required.
        layout = null;
    }

    @Test
    void setPatternShouldStoreProvidedPattern() {
        // given
        String expectedPattern = "%msg%n";
        // when
        layout.setPattern(expectedPattern);
        // then
        assertEquals(expectedPattern, layout.getPattern(), "The pattern stored by setPattern should be returned by getPattern");
    }

    @Test
    void setPatternWithNullShouldResultInNullPattern() {
        // when
        layout.setPattern(null);
        // then
        assertNull(layout.getPattern(), "Calling setPattern(null) should set the internal pattern to null");
    }

    /**
     * Parameterised test that verifies the method stores a variety of non‑null
     * patterns unchanged. The test also checks that the stored reference is
     * exactly the same object that was passed (no copying occurs).
     */
    @ParameterizedTest
    @ValueSource(strings = { // simple message with newline
    // typical logback pattern
    "%msg%n", // only literals
    "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n", // pattern with surrounding whitespace
    "Literal text without converters", // pattern using a converter with arguments
    "   %level   %msg   ", "%replace(%msg){'foo','bar'}" })
    void setPatternShouldStoreVariousNonNullPatterns(String pattern) {
        // when
        layout.setPattern(pattern);
        // then
        assertSame(pattern, layout.getPattern(), "setPattern should store the exact reference supplied");
    }

    /**
     * Parameterised test that covers edge‑case inputs: {@code null},
     * empty string and a string that contains only whitespace.
     *
     * The expectation is that {@code getPattern()} returns exactly what was
     * supplied – i.e. {@code null}, {@code ""} or the whitespace string.
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "\t\n" })
    void setPatternShouldHandleNullEmptyAndWhitespace(String pattern) {
        // when
        layout.setPattern(pattern);
        // then
        assertEquals(pattern, layout.getPattern(), "Pattern should be stored verbatim, even when null, empty or whitespace‑only");
    }
}
