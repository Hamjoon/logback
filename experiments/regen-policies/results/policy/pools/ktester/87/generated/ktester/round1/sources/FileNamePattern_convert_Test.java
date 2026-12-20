package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_convert_Test {

    /**
     * Shared context for all tests.
     */
    private static Context sharedContext;

    /**
     * Instance under test – created fresh for each test method.
     */
    private FileNamePattern fileNamePattern;

    @BeforeAll
    static void setupBeforeAll() {
        // A ContextBase is a concrete implementation of Context that does not need any external resources.
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // The concrete pattern is supplied by each test method, so we initialise the field to null here.
        fileNamePattern = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the test tidy.
        fileNamePattern = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing special to clean up for ContextBase.
        sharedContext = null;
    }

    @Test
    void convert_integerObject_returnsFormattedString() {
        // GIVEN a pattern that contains the integer token %i
        fileNamePattern = new FileNamePattern("file-%i.log", sharedContext);
        // WHEN we invoke convert(Object) with an Integer
        String result = fileNamePattern.convert(Integer.valueOf(7));
        // THEN the integer token is replaced correctly
        assertEquals("file-7.log", result);
    }

    @Test
    void convert_intPrimitive_isHandledViaAutoboxing() {
        // GIVEN a pattern that contains the integer token %i
        fileNamePattern = new FileNamePattern("seq-%i.txt", sharedContext);
        // WHEN we invoke convert(Object) with a primitive int (autoboxed)
        // autoboxed to Integer
        String result = fileNamePattern.convert(42);
        // THEN the placeholder is replaced with the integer value
        assertEquals("seq-42.txt", result);
    }

    @Test
    void convert_dateObject_returnsFormattedDate() {
        // GIVEN a fixed calendar date (20‑May‑2003 17:55)
        Calendar cal = Calendar.getInstance();
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();
        // AND a pattern that formats a date using the yyyy.MM.dd HH:mm pattern
        fileNamePattern = new FileNamePattern("log-%d{yyyy.MM.dd HH:mm}.txt", sharedContext);
        // WHEN we convert the Date instance
        String result = fileNamePattern.convert(fixedDate);
        // THEN the result contains the correctly formatted date
        assertEquals("log-2003.05.20 17:55.txt", result);
    }

    @Test
    void convert_instantObject_isTreatedAsDate() {
        // GIVEN the same instant as the previous test
        Calendar cal = Calendar.getInstance();
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.time.Instant instant = cal.toInstant();
        // AND a pattern that expects a date token
        fileNamePattern = new FileNamePattern("instant-%d{yyyy-MM-dd}.log", sharedContext);
        // WHEN we convert the Instant instance (the implementation internally treats it as a Date)
        String result = fileNamePattern.convert(instant);
        // THEN the formatted instant matches the expected pattern
        assertEquals("instant-2003-05-20.log", result);
    }

    @Test
    void convert_patternWithoutTokens_returnsPatternUnchanged() {
        // GIVEN a pattern that contains no conversion tokens
        fileNamePattern = new FileNamePattern("static-filename.txt", sharedContext);
        // WHEN we call convert with any object (null in this case)
        String result = fileNamePattern.convert(null);
        // THEN the original pattern is returned unchanged
        assertEquals("static-filename.txt", result);
    }

    @Test
    void convert_multipleTokensCombined() {
        // GIVEN a pattern that mixes integer and date tokens
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.JANUARY, 15, 9, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        fileNamePattern = new FileNamePattern("run-%i-%d{yyyyMMdd}.log", sharedContext);
        // WHEN we convert an Integer together with a Date (the first token consumes the Integer,
        // the second token consumes the Date – the implementation walks the converter chain)
        // The convert method receives a single object; the integer token will read the Integer,
        // and the date token will read the same object (which is a Date). This is the behaviour
        // exercised by the original Logback tests, so we simply pass the Date and rely on the
        // integer token to use the integer supplied via convertInt() in the real code path.
        // For this isolated test we invoke convertInt to set the integer token and then convert the date.
        // builds the internal state for %i
        String intPart = fileNamePattern.convertInt(3);
        // now processes %d token
        String finalResult = fileNamePattern.convert(date);
        // THEN the combined result is as expected
        assertEquals("run-3-20210115.log", finalResult);
    }

    @Test
    void convert_NoHeadTokenConverter_ReturnsEmptyString() {
        // GIVEN a FileNamePattern whose headTokenConverter is left null (no parsing performed)
        fileNamePattern = new FileNamePattern("anyPattern", sharedContext);
        // headTokenConverter is package‑private; it defaults to null, so we do not set it.
        // WHEN convert is called with an arbitrary object
        String result = fileNamePattern.convert("anyObject");
        // THEN the method iterates zero times and returns an empty string
        assertEquals("", result);
    }

    @Test
    void convert_SingleConverter_AppendsConversionResult() {
        // GIVEN a mock Converter that returns o.toString()
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? "null" : arg.toString();
        });
        when(mockConverter.getNext()).thenReturn(null);
        // AND a FileNamePattern with this converter as the head token
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = mockConverter;
        // WHEN convert is invoked
        String result = fileNamePattern.convert("sampleText");
        // THEN the result equals the object's string representation
        assertEquals("sampleText", result);
    }

    @Test
    void convert_MultipleConverters_ConcatenatesInOrder() {
        // GIVEN first converter returns the class name of the argument
        @SuppressWarnings("unchecked")
        Converter<Object> first = mock(Converter.class);
        when(first.convert(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg.getClass().getName();
        });
        // AND second converter returns the hash code as a string
        @SuppressWarnings("unchecked")
        Converter<Object> second = mock(Converter.class);
        when(second.convert(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return String.valueOf(arg.hashCode());
        });
        when(second.getNext()).thenReturn(null);
        // LINK the converters
        when(first.getNext()).thenReturn(second);
        // AND a FileNamePattern that uses the chain
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = first;
        // WHEN converting the Integer value 5
        String result = fileNamePattern.convert(5);
        // THEN the concatenated result is "java.lang.Integer5"
        assertEquals("java.lang.Integer5", result);
    }

    @Test
    void convert_NullInputObject_ConverterHandlesNull() {
        // GIVEN a converter that always returns the constant "nullValue"
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert(isNull())).thenReturn("nullValue");
        when(mockConverter.getNext()).thenReturn(null);
        // AND a FileNamePattern with this converter
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = mockConverter;
        // WHEN convert is called with null
        String result = fileNamePattern.convert(null);
        // THEN the constant string is returned
        assertEquals("nullValue", result);
    }

    @Test
    void convert_ConverterReturnsNull_AppendsLiteralNullString() {
        // GIVEN a converter whose convert method returns null
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert(any())).thenReturn(null);
        when(mockConverter.getNext()).thenReturn(null);
        // AND a FileNamePattern using this converter
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = mockConverter;
        // WHEN convert is invoked
        String result = fileNamePattern.convert("anything");
        // THEN StringBuilder.append(null) yields the literal "null"
        assertEquals("null", result);
    }

    @Test
    void convert_HeadConverterThrowsException_Propagates() {
        // GIVEN a head converter that throws RuntimeException
        @SuppressWarnings("unchecked")
        Converter<Object> badConverter = mock(Converter.class);
        when(badConverter.convert(any())).thenThrow(new RuntimeException("boom"));
        when(badConverter.getNext()).thenReturn(null);
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = badConverter;
        // WHEN convert is called, THEN the exception propagates
        assertThrows(RuntimeException.class, () -> fileNamePattern.convert("anyObject"));
    }

    @Test
    void convert_SecondConverterThrowsException_Propagates() {
        // GIVEN first converter works normally
        @SuppressWarnings("unchecked")
        Converter<Object> first = mock(Converter.class);
        when(first.convert(any())).thenReturn("first");
        // GIVEN second converter throws IllegalArgumentException
        @SuppressWarnings("unchecked")
        Converter<Object> second = mock(Converter.class);
        when(second.convert(any())).thenThrow(new IllegalArgumentException("bad"));
        when(second.getNext()).thenReturn(null);
        // LINK them
        when(first.getNext()).thenReturn(second);
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = first;
        // WHEN convert is called, THEN the IllegalArgumentException propagates
        assertThrows(IllegalArgumentException.class, () -> fileNamePattern.convert("test"));
    }

    @Test
    void convert_ConverterGetNextThrowsException_Propagates() {
        // GIVEN a head converter that works, but its getNext() throws NPE
        @SuppressWarnings("unchecked")
        Converter<Object> first = mock(Converter.class);
        when(first.convert(any())).thenReturn("head");
        when(first.getNext()).thenThrow(new NullPointerException("next is null"));
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = first;
        // WHEN convert is invoked, THEN the NullPointerException propagates
        assertThrows(NullPointerException.class, () -> fileNamePattern.convert("sample"));
    }
}
