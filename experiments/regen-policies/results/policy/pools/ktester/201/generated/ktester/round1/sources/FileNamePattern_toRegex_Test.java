package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.time.Instant;
import static org.mockito.Mockito.*;

// Mockito not strictly needed but kept from template
@ExtendWith(MockitoExtension.class)
class FileNamePattern_toRegex_Test {

    private static Context sharedContext;

    private FileNamePattern fileNamePattern;

    @BeforeAll
    static void setupBeforeAll() {
        // a single Context instance can be shared across all tests
        sharedContext = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // no resources to clean up for the current tests
        fileNamePattern = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // nothing special to release
        sharedContext = null;
    }

    /**
     * Helper that creates a FileNamePattern instance and injects the
     * supplied head converter via reflection (field is package‑private,
     * so we can set it directly).
     */
    private void initPatternWithHead(Converter<Object> head) {
        fileNamePattern = new FileNamePattern("", sharedContext);
        // the field is package‑private, therefore accessible from this test class
        fileNamePattern.headTokenConverter = head;
    }

    @Test
    void toRegex_literalOnly() {
        fileNamePattern = new FileNamePattern("foo.txt", sharedContext);
        String regex = fileNamePattern.toRegex();
        // the dot must be escaped for a regular expression
        assertEquals("foo\\.txt", regex);
    }

    @Test
    void toRegex_withIntegerToken() {
        fileNamePattern = new FileNamePattern("foo%i.log", sharedContext);
        String regex = fileNamePattern.toRegex();
        // integer token becomes \d+ and the dot before "log" is escaped
        assertEquals("foo\\d+\\.log", regex);
    }

    @Test
    void toRegex_withDateToken() {
        fileNamePattern = new FileNamePattern("foo%d{yyyy.MM.dd}", sharedContext);
        String regex = fileNamePattern.toRegex();
        // date token expands to a regex matching a 4‑digit year, a dot, 2‑digit month, a dot, 2‑digit day
        assertEquals("foo\\d{4}\\.\\d{2}\\.\\d{2}", regex);
    }

    @Test
    void toRegex_dateAndIntegerCombined() {
        fileNamePattern = new FileNamePattern("foo-%d{yyyy.MM.dd'T'}-%i.txt", sharedContext);
        String regex = fileNamePattern.toRegex();
        // expected pattern: literal "foo-", date part, literal "T-", integer part, literal ".txt"
        assertEquals("foo-\\d{4}\\.\\d{2}\\.\\d{2}T-\\d+\\.txt", regex);
    }

    @Test
    void toRegex_multipleTokens() {
        fileNamePattern = new FileNamePattern("%i-%d{yyyyMMdd}-%i.log", sharedContext);
        String regex = fileNamePattern.toRegex();
        // integer, date, integer, and literal ".log"
        assertEquals("\\d+-\\d{8}-\\d+\\.log", regex);
    }

    @Test
    void toRegex_EmptyConverterChain() {
        // headTokenConverter == null → empty regex
        initPatternWithHead(null);
        String regex = fileNamePattern.toRegex();
        assertEquals("", regex, "When the converter chain is empty the result must be an empty string");
    }

    @Test
    void toRegex_SingleLiteralConverter() {
        // Mock a LiteralConverter that returns a fixed literal
        @SuppressWarnings("unchecked")
        LiteralConverter literal = mock(LiteralConverter.class);
        when(literal.convert(null)).thenReturn("fixedText");
        when(literal.getNext()).thenReturn(null);
        initPatternWithHead(literal);
        String regex = fileNamePattern.toRegex();
        assertEquals("fixedText", regex, "A single LiteralConverter should produce its literal text");
    }

    @Test
    void toRegex_SingleIntegerTokenConverter() {
        // Mock an IntegerTokenConverter; its concrete behaviour is not used,
        // the method only checks the instanceof and appends \"\\d+\"
        IntegerTokenConverter integer = mock(IntegerTokenConverter.class);
        when(integer.getNext()).thenReturn(null);
        initPatternWithHead(integer);
        String regex = fileNamePattern.toRegex();
        assertEquals("\\d+", regex, "A single IntegerTokenConverter must be translated to \"\\\\d+\"");
    }

    @Test
    void toRegex_SingleDateTokenConverter() {
        // Mock a DateTokenConverter whose toRegex() returns a known placeholder
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> date = mock(DateTokenConverter.class);
        when(date.toRegex()).thenReturn("DATE_REGEX");
        when(date.getNext()).thenReturn(null);
        initPatternWithHead(date);
        String regex = fileNamePattern.toRegex();
        assertEquals("DATE_REGEX", regex, "DateTokenConverter should delegate to its toRegex() result");
    }

    @Test
    void toRegex_MixedConverterChain_Literal_Integer_Date_Literal() {
        // Build the chain: Literal("prefix") → Integer → Date → Literal("suffix")
        @SuppressWarnings("unchecked")
        LiteralConverter literalPrefix = mock(LiteralConverter.class);
        when(literalPrefix.convert(null)).thenReturn("prefix");
        // integer token
        IntegerTokenConverter integer = mock(IntegerTokenConverter.class);
        // date token
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> date = mock(DateTokenConverter.class);
        when(date.toRegex()).thenReturn("DATE_REGEX");
        // literal suffix
        @SuppressWarnings("unchecked")
        LiteralConverter literalSuffix = mock(LiteralConverter.class);
        when(literalSuffix.convert(null)).thenReturn("suffix");
        // Wire the chain
        when(literalPrefix.getNext()).thenReturn(integer);
        when(integer.getNext()).thenReturn(date);
        when(date.getNext()).thenReturn(literalSuffix);
        when(literalSuffix.getNext()).thenReturn(null);
        initPatternWithHead(literalPrefix);
        String regex = fileNamePattern.toRegex();
        assertEquals("prefix\\d+DATE_REGEXsuffix", regex, "Mixed chain must concatenate each part in order");
    }

    @Test
    void toRegex_MixedChain_NonMatchingConvertersOnly() {
        // A custom converter that is not an instance of the three recognised types
        @SuppressWarnings("unchecked")
        Converter<Object> custom = mock(Converter.class);
        when(custom.getNext()).thenReturn(null);
        initPatternWithHead(custom);
        String regex = fileNamePattern.toRegex();
        assertEquals("", regex, "Converters that do not match any branch should be ignored, yielding an empty string");
    }

    @Test
    void toRegex_LiteralConverterThrowsException() {
        // LiteralConverter that throws NPE when convert(null) is called
        @SuppressWarnings("unchecked")
        LiteralConverter badLiteral = mock(LiteralConverter.class);
        when(badLiteral.convert(null)).thenThrow(new NullPointerException("forced"));
        when(badLiteral.getNext()).thenReturn(null);
        initPatternWithHead(badLiteral);
        assertThrows(NullPointerException.class, () -> fileNamePattern.toRegex(), "toRegex() must propagate exceptions thrown by a converter");
    }
}
