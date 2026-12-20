package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_getDatePattern_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private DateTokenConverter<Object> dateTokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new converter before each test to guarantee isolation.
        dateTokenConverter = new DateTokenConverter<>();
        dateTokenConverter = new DateTokenConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the garbage collector
        // and makes the test intent clear.
        dateTokenConverter = null;
        dateTokenConverter = null;
    }

    static Stream<String> customPatternProvider() {
        return Stream.of(// example from the spec
        "yyyy/MM/dd HH:mm:ss.SSS", // used in the idempotent‑start test
        "yyyy/MM/dd");
    }

    /**
     * Verifies that a freshly instantiated {@code DateTokenConverter}
     * returns {@code null} for {@code getDatePattern()}.
     */
    @Test
    void getDatePattern_ShouldReturnNull_WhenConverterNotStarted() {
        // When: the converter has just been constructed (no start() call)
        String pattern = dateTokenConverter.getDatePattern();
        // Then: the pattern should be null
        assertNull(pattern, "Expected getDatePattern() to return null before the converter is started");
    }

    /**
     * Verifies that after invoking {@code start()}, the converter provides a
     * non‑null date pattern.  The exact value depends on the internal logic of
     * {@code start()}, but the contract guarantees it will not be {@code null}
     * once the component is started.
     *
     * <p>This test does not rely on any external configuration; it simply
     * calls {@code start()} and checks the observable result.</p>
     */
    @Test
    void getDatePattern_ShouldReturnNonNull_AfterStart() {
        // When: start the converter (the method is public and safe to call)
        dateTokenConverter.start();
        // Then: a date pattern must be available
        String pattern = dateTokenConverter.getDatePattern();
        assertNotNull(pattern, "Expected getDatePattern() to return a non‑null pattern after start()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDatePattern_ShouldReturnDefaultPattern_AfterStartWithoutOption() {
        // Start the converter without configuring any options
        dateTokenConverter.start();
        // The default pattern is CoreConstants.DAILY_DATE_PATTERN ("yyyy-MM-dd")
        assertEquals(CoreConstants.DAILY_DATE_PATTERN, dateTokenConverter.getDatePattern(), "Expected the default daily pattern after start()");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] custom pattern = \"{0}\"")
    @MethodSource("customPatternProvider")
    void getDatePattern_ShouldReturnCustomPattern_AfterStart(String customPattern) {
        // Supply the custom pattern as the first option
        dateTokenConverter.setOptionList(Arrays.asList(customPattern));
        // Start the converter – it should pick up the supplied pattern
        dateTokenConverter.start();
        assertEquals(customPattern, dateTokenConverter.getDatePattern(), "Expected the custom pattern to be returned after start()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDatePattern_ShouldFallbackToDefault_WhenEmptyPatternProvided() {
        // Configure an empty string as the pattern option
        dateTokenConverter.setOptionList(Arrays.asList(""));
        // Start the converter
        dateTokenConverter.start();
        // Expect the default daily pattern
        assertEquals(CoreConstants.DAILY_DATE_PATTERN, dateTokenConverter.getDatePattern(), "Empty pattern should be interpreted as no pattern and fallback to default");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDatePattern_ShouldRemainSame_AfterMultipleStarts() {
        // custom pattern for this test
        String custom = "yyyy/MM/dd";
        dateTokenConverter.setOptionList(Arrays.asList(custom));
        // First start – pattern is set
        dateTokenConverter.start();
        String first = dateTokenConverter.getDatePattern();
        // Second start – should be a no‑op regarding the pattern
        dateTokenConverter.start();
        String second = dateTokenConverter.getDatePattern();
        assertEquals(custom, first, "First start should initialise the custom pattern");
        assertEquals(custom, second, "Second start must not change the already‑initialised pattern");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDatePattern_ShouldReflectManualResetToNull() throws Exception {
        // Start the converter so that datePattern is non‑null
        dateTokenConverter.start();
        assertNotNull(dateTokenConverter.getDatePattern(), "Pre‑condition: pattern must be non‑null after start()");
        // Use reflection to set the private field back to null
        Field field = DateTokenConverter.class.getDeclaredField("datePattern");
        field.setAccessible(true);
        field.set(dateTokenConverter, null);
        // The getter should now return null
        assertNull(dateTokenConverter.getDatePattern(), "After reflective reset, getDatePattern() must return null");
    }
}
