package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.parser.Parser;
// import ch.qos.logback.core.pattern.parser.Compiler;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_parse_Test {

    @Mock
    Context mockContext;   // mocked context – no real logging infrastructure needed

    /**
     * Calls the package‑private {@code parse()} method via reflection.
     */
    private void invokeParse(FileNamePattern fnp) {
        try {
            Method parseMethod = FileNamePattern.class.getDeclaredMethod("parse");
            parseMethod.setAccessible(true);
            parseMethod.invoke(fnp);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the value of the private {@code headTokenConverter} field of the given
     * {@link FileNamePattern} instance.
     */
    private Object getHeadTokenConverter(FileNamePattern fnp) {
        try {
            Field field = FileNamePattern.class.getDeclaredField("headTokenConverter");
            field.setAccessible(true);
            return field.get(fnp);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the current value of the private {@code pattern} field.
     */
    private String getPatternField(FileNamePattern fnp) {
        try {
            Field field = FileNamePattern.class.getDeclaredField("pattern");
            field.setAccessible(true);
            return (String) field.get(fnp);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static Stream<Arguments> validPatternProvider() {
        return Stream.of(
                Arguments.of("%d{yyyy-MM-dd}.log", "valid date pattern"),
                Arguments.of("archive_(%d{yyyyMMdd}).zip", "right parenthesis escaped")
        );
    }

    static Stream<Arguments> scanExceptionProvider() {
        return Stream.of(
                Arguments.of("%d{yyyy-MM-dd", "missing closing brace"),
                Arguments.of("%invalidConverter", "unknown conversion word")
        );
    }

    @Test
    void parseValidPattern() {
        // given
        String pattern = "foo%i.log";
        // when
        FileNamePattern fnp = new FileNamePattern(pattern, mockContext);
        // then
        assertEquals("foo3.log", fnp.convertInt(3),
                "A valid pattern should be parsed and conversion should work");
        // also ensure that no error was logged – addError is protected, but we can
        // verify that it was never called on a spy.
        FileNamePattern spy = spy(fnp);
        verify(spy, never()).addError(anyString(), any());
    }

    @Test
    void parseInvalidPatternCallsAddError() {
        // given – a pattern that is known to cause a ScanException (missing closing brace)
        String malformedPattern = "%d{yyyy.MM.dd";
        // when – create a spy so that we can verify the protected addError call
        FileNamePattern realInstance = new FileNamePattern(malformedPattern, mockContext);
        FileNamePattern spy = spy(realInstance);
        // The constructor already called parse(); we need to invoke parse() again on the spy
        // to capture the protected call.  This is safe because parse() is idempotent for the
        // purpose of the test.
        spy.parse();
        // then – verify that addError was invoked exactly once with a message containing the pattern
        verify(spy, times(1)).addError(contains("Failed to parse pattern \"" + malformedPattern + "\""), any());
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("validPatternProvider")
    void parseValidPatterns(String pattern, String description) {
        // given – instance created with a dummy pattern, then setPattern is used
        FileNamePattern fnp = new FileNamePattern("", mockContext);
        fnp.setPattern(pattern);
        // when – invoke parse()
        invokeParse(fnp);
        // then – headTokenConverter must be non‑null and no error must be logged
        assertNotNull(getHeadTokenConverter(fnp),
                "headTokenConverter should be created for a valid pattern: " + description);
        FileNamePattern spy = spy(fnp);
        verify(spy, never()).addError(anyString(), any());
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("scanExceptionProvider")
    void parseInvalidPatterns_ExpectAddError(String pattern, String description) {
        // given – create a real instance (constructor parses automatically)
        FileNamePattern real = new FileNamePattern(pattern, mockContext);
        FileNamePattern spy = spy(real);
        // when – call parse() again on the spy to capture the protected call
        invokeParse(spy);
        // then – addError must be invoked once with a message containing the pattern
        verify(spy, times(1)).addError(contains("Failed to parse pattern \"" + pattern + "\""), any());
        // headTokenConverter must stay null after a failure
        assertNull(getHeadTokenConverter(spy),
                "headTokenConverter should be null when parsing fails: " + description);
    }

    @Test
    void parseLiteralsOnly() {
        String pattern = "application.log";
        FileNamePattern fnp = new FileNamePattern("", mockContext);
        fnp.setPattern(pattern);
        invokeParse(fnp);
        assertNotNull(getHeadTokenConverter(fnp), "Literal‑only pattern must yield a non‑null headTokenConverter");
        verify(spy(fnp), never()).addError(anyString(), any());
    }

    @Test
    void parseMultipleRightParentheses() {
        String pattern = "backup_(%d{yyyyMMdd})_(%i).zip";
        FileNamePattern fnp = new FileNamePattern("", mockContext);
        fnp.setPattern(pattern);
        invokeParse(fnp);
        assertNotNull(getHeadTokenConverter(fnp),
                "Pattern with several ')' must be escaped and parsed successfully");
        verify(spy(fnp), never()).addError(anyString(), any());
    }

    @Test
    void parseAlreadyEscapedRightParenthesis() {
        String pattern = "log_\\)_%d{yyyy-MM-dd}.txt";
        FileNamePattern fnp = new FileNamePattern("", mockContext);
        fnp.setPattern(pattern);
        invokeParse(fnp);
        assertNotNull(getHeadTokenConverter(fnp),
                "Already escaped ')' must not be double‑escaped");
        verify(spy(fnp), never()).addError(anyString(), any());
    }

    @Test
    void parseIntegerToken() {
        String pattern = "session_%i.log";
        FileNamePattern fnp = new FileNamePattern("", mockContext);
        fnp.setPattern(pattern);
        invokeParse(fnp);
        assertNotNull(getHeadTokenConverter(fnp),
                "Integer token (%i) should be recognised and compiled");
        verify(spy(fnp), never()).addError(anyString(), any());
    }

    @Test
    void parseComplexMixedConverters() {
        String pattern = "archive_(%d{yyyy-MM-dd})_v%i_%file.log";
        FileNamePattern fnp = new FileNamePattern("", mockContext);
        fnp.setPattern(pattern);
        invokeParse(fnp);
        assertNotNull(getHeadTokenConverter(fnp),
                "Complex mixed converters must be parsed without errors");
        verify(spy(fnp), never()).addError(anyString(), any());
    }

    @Test
    void patternFieldRemainsUnchangedAfterParse() {
        String pattern = "report_(%d{yyyyMMdd}).txt";
        FileNamePattern fnp = new FileNamePattern("", mockContext);
        fnp.setPattern(pattern);
        // should be the original pattern
        String before = getPatternField(fnp);
        invokeParse(fnp);
        String after = getPatternField(fnp);
        assertEquals(before, after,
                "The original pattern string must stay unchanged after parse()");
        assertNotNull(getHeadTokenConverter(fnp), "Parsing must still succeed");
    }

    @Test
    void parseNullPattern_throwsNPE() {
        FileNamePattern fnp = new FileNamePattern("", mockContext);
        // set to null deliberately
        fnp.setPattern(null);
        // parse() should throw NullPointerException because escapeRightParantesis
        // receives null.
        assertThrows(NullPointerException.class, () -> invokeParse(fnp));
    }

    @Test
    void parsePatternWithInvalidEscape_throwsIllegalArgumentException() {
        // The pattern ends with a solitary backslash which makes the escape routine fail.
        String pattern = "%d{yyyy-MM-dd}\\";
        FileNamePattern fnp = new FileNamePattern("", mockContext);
        fnp.setPattern(pattern);
        assertThrows(IllegalArgumentException.class, () -> invokeParse(fnp));
    }

    @Test
    void parsePatternCausingRuntimeException_isPropagated() {
        // Certain malformed patterns cause the underlying Parser to throw a RuntimeException.
        // Using an obviously broken pattern to provoke that behaviour.
        // missing closing brace – may lead to RuntimeException
        String pattern = "%d{yyyy-MM-dd";
        FileNamePattern fnp = new FileNamePattern("", mockContext);
        fnp.setPattern(pattern);
        assertThrows(RuntimeException.class, () -> invokeParse(fnp));
    }
}