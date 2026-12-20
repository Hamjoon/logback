package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_getDatePattern_Test {

    /**
     * Instance under test.
     */
    private DateTokenConverter<Object> dateTokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test case.
        dateTokenConverter = new DateTokenConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary.
        dateTokenConverter = null;
    }

    /* -------------------------------------------------------------
     *  Helper method to set the private field via reflection.
     * ------------------------------------------------------------- */
    private void setDatePatternViaReflection(String value) throws Exception {
        Field field = DateTokenConverter.class.getDeclaredField("datePattern");
        field.setAccessible(true);
        field.set(dateTokenConverter, value);
    }

    /**
     * Verify that a newly constructed {@link DateTokenConverter} returns {@code null}
     * for its date pattern because the field has not been initialised yet.
     */
    @Test
    void getDatePattern_ShouldReturnNull_WhenNotInitialized() {
        // When
        String pattern = dateTokenConverter.getDatePattern();
        // Then
        assertNull(pattern, "Expected date pattern to be null before any configuration");
    }

    /**
     * Verify that {@link DateTokenConverter#getDatePattern()} returns the value that
     * has been set for the private {@code datePattern} field.
     *
     * <p>The field is set via reflection to avoid invoking private members directly.</p>
     */
    @Test
    void getDatePattern_ShouldReturnConfiguredValue() throws Exception {
        // Given
        String expectedPattern = "yyyy-MM-dd";
        // Use reflection to set the private field 'datePattern'
        Field field = DateTokenConverter.class.getDeclaredField("datePattern");
        field.setAccessible(true);
        field.set(dateTokenConverter, expectedPattern);
        // When
        String actualPattern = dateTokenConverter.getDatePattern();
        // Then
        assertEquals(expectedPattern, actualPattern, "The getter should return the pattern that was set via reflection");
    }

    @Test
    void getDatePattern_ShouldReturnConfiguredCustomValue() throws Exception {
        String expectedPattern = "yyyy-MM-dd_HH-mm-ss";
        setDatePatternViaReflection(expectedPattern);
        String actual = dateTokenConverter.getDatePattern();
        assertEquals(expectedPattern, actual, "Getter must return the custom pattern that was set via reflection");
    }

    @Test
    void getDatePattern_ShouldReturnEmptyString_WhenExplicitlySetToEmpty() throws Exception {
        setDatePatternViaReflection("");
        String actual = dateTokenConverter.getDatePattern();
        assertEquals("", actual, "Getter must return an empty string when the field is set to \"\"");
    }

    @Test
    void getDatePattern_ShouldReturnCoreConstantsDailyPattern_WhenSetToConstant() throws Exception {
        String constant = CoreConstants.DAILY_DATE_PATTERN;
        setDatePatternViaReflection(constant);
        String actual = dateTokenConverter.getDatePattern();
        assertEquals(constant, actual, "Getter must return CoreConstants.DAILY_DATE_PATTERN when that constant is set");
    }

    @Test
    void getDatePattern_ShouldReturnDefaultAfterStart_WhenNoPriorConfiguration() {
        // start() should initialise the pattern to the library default
        dateTokenConverter.start();
        String actual = dateTokenConverter.getDatePattern();
        assertEquals(CoreConstants.DAILY_DATE_PATTERN, actual, "After start() with no prior configuration, the default daily pattern must be set");
    }

    @Test
    void getDatePattern_ShouldPreserveExistingPatternAfterStart() throws Exception {
        String customPattern = "yyyy/MM/dd";
        setDatePatternViaReflection(customPattern);
        // start() must *not* overwrite an already configured pattern
        dateTokenConverter.start();
        String actual = dateTokenConverter.getDatePattern();
        assertEquals(customPattern, actual, "start() must not overwrite an already configured date pattern");
    }

    @Test
    void getDatePattern_ShouldRemainNull_AfterConvertDateWhenPatternWasNull() {
        // Ensure the internal field is still null
        assertNull(dateTokenConverter.getDatePattern(), "Pre‑condition: datePattern should be null before conversion");
        // Perform a conversion – the method may return a formatted string,
        // but we are only interested in side‑effects.
        String result = dateTokenConverter.convert(new Date());
        // The conversion result is not part of this test; we just verify no NPE.
        assertNotNull(result, "convert(Date) should return a non‑null string even when pattern is null");
        // Verify that the internal pattern has not been altered.
        assertNull(dateTokenConverter.getDatePattern(), "convert(Date) must not modify the internal datePattern field");
    }

    @Test
    void getDatePattern_ShouldRemainUnchanged_AfterToRegexInvocation() throws Exception {
        String pattern = "yyyy-MM-dd";
        setDatePatternViaReflection(pattern);
        // Call toRegex() – we ignore its return value; we only care about side‑effects.
        String regex = dateTokenConverter.toRegex();
        assertNotNull(regex, "toRegex() should produce a non‑null regex string");
        assertEquals(pattern, dateTokenConverter.getDatePattern(), "toRegex() must not change the stored datePattern");
    }
}
