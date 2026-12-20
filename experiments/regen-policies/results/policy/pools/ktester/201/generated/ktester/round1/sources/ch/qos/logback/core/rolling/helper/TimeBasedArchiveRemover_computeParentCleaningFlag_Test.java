package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import java.time.Instant;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_computeParentCleaningFlag_Test {

    @Mock
    Context // required by FileNamePattern ctor
    mockContext;

    /**
     * Helper to create a remover for a given pattern string.
     */
    private TimeBasedArchiveRemover createRemover(String pattern) {
        // FileNamePattern parses the pattern and builds the converter chain.
        FileNamePattern fnp = new FileNamePattern(pattern, mockContext);
        // RollingCalendar is not used by computeParentCleaningFlag, any instance works.
        RollingCalendar rc = new RollingCalendar("yyyyMMdd");
        return new TimeBasedArchiveRemover(fnp, rc);
    }

    @Test
    void returnsTrueWhenDatePatternContainsSlash() {
        // %d{yyyy/MM/dd} – the date pattern itself contains a '/'.
        TimeBasedArchiveRemover remover = createRemover("%d{yyyy/MM/dd}");
        // same instance used in ctor
        FileNamePattern fnp = remover.fileNamePattern;
        assertTrue(remover.computeParentCleaningFlag(fnp), "Expected true because the date pattern contains '/'");
    }

    @Test
    void returnsTrueWhenLiteralAfterDateContainsSlash() {
        // %d{yyyyMMdd}/log – the date pattern has no '/', but a literal "/log" follows.
        TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}/log");
        FileNamePattern fnp = remover.fileNamePattern;
        assertTrue(remover.computeParentCleaningFlag(fnp), "Expected true because a literal token after the date token contains '/'");
    }

    @Test
    void returnsFalseWhenNoSlashInPattern() {
        // %d{yyyyMMdd}log – neither the date pattern nor any literal contains '/'.
        TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}log");
        FileNamePattern fnp = remover.fileNamePattern;
        assertFalse(remover.computeParentCleaningFlag(fnp), "Expected false because the pattern does not contain any '/'");
    }

    @Test
    void mock_returnsTrueWhenPrimaryDatePatternContainsSlash() {
        // Arrange – mock FileNamePattern and DateTokenConverter
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
        // contains '/'
        when(mockDate.getDatePattern()).thenReturn("yyyy/MM/dd");
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
        // headTokenConverter can be null – it will never be inspected because we return early
        mockPattern.headTokenConverter = null;
        // dummy, not used
        TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}");
        // Act & Assert
        assertTrue(remover.computeParentCleaningFlag(mockPattern), "Method should return true when primary date pattern contains '/'");
    }

//     @Test
//     void mock_returnsTrueWhenLiteralAfterDateContainsSlash() {
//         // Arrange – primary date pattern without '/', followed by a LiteralConverter that returns "/logs/"
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         // no '/'
//         when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         // Build converter chain: DateTokenConverter -> LiteralConverter
//         LiteralConverter mockLiteral = mock(LiteralConverter.class);
//         // literal contains '/'
//         when(mockLiteral.getLiteral()).thenReturn("/logs/");
//         when(mockLiteral.getNext()).thenReturn(null);
//         when(mockDate.getNext()).thenReturn(mockLiteral);
//         mockPattern.headTokenConverter = mockDate;
//         TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}");
//         assertTrue(remover.computeParentCleaningFlag(mockPattern), "Method should return true when a literal token after the date contains '/'");
//     }

//     @Test
//     void mock_returnsFalseWhenNoSlashAnywhere() {
//         // Arrange – primary date pattern without '/', literal after date returns "logs"
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         LiteralConverter mockLiteral = mock(LiteralConverter.class);
//         // no '/'
//         when(mockLiteral.getLiteral()).thenReturn("logs");
//         when(mockLiteral.getNext()).thenReturn(null);
//         when(mockDate.getNext()).thenReturn(mockLiteral);
//         mockPattern.headTokenConverter = mockDate;
//         TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}");
//         assertFalse(remover.computeParentCleaningFlag(mockPattern), "Method should return false when neither date pattern nor literals contain '/'");
//     }

    @Test
    void mock_returnsFalseWhenChainHasNonLiteralConvertersOnly() {
        // Arrange – chain: IntegerTokenConverter -> DateTokenConverter -> IntegerTokenConverter
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        // Primary date token (no '/')
        DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
        when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
        // Non‑literal converters
        Converter<Object> mockInt1 = mock(Converter.class);
        Converter<Object> mockInt2 = mock(Converter.class);
        when(mockInt1.getNext()).thenReturn(mockDate);
        when(mockDate.getNext()).thenReturn(mockInt2);
        when(mockInt2.getNext()).thenReturn(null);
        mockPattern.headTokenConverter = mockInt1;
        TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}");
        assertFalse(remover.computeParentCleaningFlag(mockPattern), "Method should return false when no LiteralConverter with '/' is present");
    }

//     @Test
//     void mock_returnsTrueWhenLaterLiteralContainsSlashEvenIfEarlierLiteralIsNull() {
//         // Arrange – chain: DateTokenConverter -> Literal(null) -> Literal("sub/dir")
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         // First literal returns empty string (no '/')
//         LiteralConverter firstLiteral = mock(LiteralConverter.class);
//         when(firstLiteral.getLiteral()).thenReturn("");
//         // Second literal returns a string containing '/'
//         LiteralConverter secondLiteral = mock(LiteralConverter.class);
//         when(secondLiteral.getLiteral()).thenReturn("sub/dir");
//         // Link the chain
//         when(firstLiteral.getNext()).thenReturn(secondLiteral);
//         when(secondLiteral.getNext()).thenReturn(null);
//         when(mockDate.getNext()).thenReturn(firstLiteral);
//         mockPattern.headTokenConverter = mockDate;
//         TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}");
//         assertTrue(remover.computeParentCleaningFlag(mockPattern), "Method should return true when any later literal contains '/'");
//     }

    @Test
    void throwsNPEWhenFileNamePatternIsNull() {
        TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}");
        assertThrows(NullPointerException.class, () -> remover.computeParentCleaningFlag(null), "Passing null FileNamePattern should throw NullPointerException");
    }

    @Test
    void throwsNPEWhenPrimaryDateTokenConverterIsNull() {
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(null);
        // headTokenConverter is irrelevant for this case
        mockPattern.headTokenConverter = null;
        TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}");
        assertThrows(NullPointerException.class, () -> remover.computeParentCleaningFlag(mockPattern), "Null primary DateTokenConverter should cause NullPointerException");
    }

    @Test
    void throwsNPEWhenDatePatternIsNull() {
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
        // date pattern null
        when(mockDate.getDatePattern()).thenReturn(null);
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
        mockPattern.headTokenConverter = mockDate;
        TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}");
        assertThrows(NullPointerException.class, () -> remover.computeParentCleaningFlag(mockPattern), "Null date pattern string should cause NullPointerException");
    }

//     @Test
//     void throwsNPEWhenLiteralConvertReturnsNull() {
//         // Arrange – primary date pattern without '/', literal returns null
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         LiteralConverter mockLiteral = mock(LiteralConverter.class);
//         // literal is null – this should trigger NPE inside the method
//         when(mockLiteral.getLiteral()).thenReturn(null);
//         when(mockLiteral.getNext()).thenReturn(null);
//         when(mockDate.getNext()).thenReturn(mockLiteral);
//         mockPattern.headTokenConverter = mockDate;
//         TimeBasedArchiveRemover remover = createRemover("%d{yyyyMMdd}");
//         assertThrows(NullPointerException.class, () -> remover.computeParentCleaningFlag(mockPattern), "LiteralConverter returning null should cause NullPointerException");
//     }
}