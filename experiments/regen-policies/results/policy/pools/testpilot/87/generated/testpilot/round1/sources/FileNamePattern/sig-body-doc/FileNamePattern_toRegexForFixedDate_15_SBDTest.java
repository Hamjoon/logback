package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;

/**
 * Tests for {@link FileNamePattern#toRegexForFixedDate(java.time.Instant)}.
 */
public class FileNamePattern_toRegexForFixedDate_15_SBDTest {

    @Test
    public void testToRegexForFixedDate() {
        // Arrange
        Context context = new ContextBase();
        Instant instant = Instant.parse("2023-01-15T10:20:30Z");

        // Pattern containing both a date token (%d) and an integer token (%i)
        FileNamePattern patternWithIndex = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", context);
        // Pattern containing only a date token
        FileNamePattern patternDateOnly = new FileNamePattern("app-%d{yyyyMMdd}.log", context);

        // Act
        String regexWithIndex = patternWithIndex.toRegexForFixedDate(instant);
        String regexDateOnly = patternDateOnly.toRegexForFixedDate(instant);

        // Assert
        // Expected: literal parts stay unchanged, %d is replaced by the formatted date,
        // %i is replaced by the regex group (\\d+)
        assertEquals("log-2023-01-15.(\\d+).txt", regexWithIndex);
        assertEquals("app-20230115.log", regexDateOnly);
    }
}
