package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

class PatternLayoutEncoderBase_setPattern_Test {

    private PatternLayoutEncoderBase<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // The class does not require any external collaborators for the
        // setPattern/getPattern behaviour, so we can instantiate it directly.
        encoder = new PatternLayoutEncoderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        encoder = null;
    }

    @Test
    void setPattern_assignsGivenValue() {
        // given
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        // when
        encoder.setPattern(expectedPattern);
        // then
        assertEquals(expectedPattern, encoder.getPattern(), "The pattern set via setPattern should be returned by getPattern");
    }

    @Test
    void setPattern_allowsNullValue() {
        // given
        String expectedPattern = null;
        // when
        encoder.setPattern(expectedPattern);
        // then
        assertNull(encoder.getPattern(), "Setting a null pattern should result in getPattern returning null");
    }

    /**
     * Parameterized test covering a variety of pattern strings, including
     * empty, simple, and complex patterns.
     */
    @ParameterizedTest
    @ValueSource(strings = { // empty pattern
    "", // minimal pattern
    "%msg%n", // typical pattern
    "%d{yyyy-MM-dd HH:mm:ss} %-5level %logger - %msg%n", // pattern with a converter
    "%replace(%msg){'foo','bar'}%n", // pattern with highlight
    "%highlight(%-5level){FATAL=red, ERROR=red, WARN=yellow}" })
    void setPattern_handlesVariousStrings(String pattern) {
        // when
        encoder.setPattern(pattern);
        // then
        assertEquals(pattern, encoder.getPattern(), "Pattern should be stored and returned exactly as provided");
    }

    /**
     * Ensure that calling {@code setPattern} does not unintentionally modify
     * the {@code outputPatternAsHeader} flag – its default value should stay {@code false}.
     */
    @Test
    void setPattern_doesNotAffectOutputPatternAsHeaderFlag() {
        // pre‑condition: default is false
        assertFalse(encoder.isOutputPatternAsHeader(), "Default value of outputPatternAsHeader should be false");
        // when
        encoder.setPattern("%msg%n");
        // then
        assertFalse(encoder.isOutputPatternAsHeader(), "setPattern must not change outputPatternAsHeader flag");
    }

    /**
     * Use reflection to confirm that the internal {@code pattern} field is
     * really updated. This demonstrates how to test non‑public state when
     * needed without breaking encapsulation.
     */
    @Test
    void setPattern_reflectionConfirmsFieldAssignment() throws NoSuchFieldException, IllegalAccessException {
        // given
        String expectedPattern = "%logger - %msg%n";
        // when
        encoder.setPattern(expectedPattern);
        // then – access the package‑private field via reflection
        Field patternField = PatternLayoutEncoderBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Object fieldValue = patternField.get(encoder);
        assertEquals(expectedPattern, fieldValue, "Reflection should reveal that the internal 'pattern' field holds the expected value");
    }
}
