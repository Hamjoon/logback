package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class TimeBasedArchiveRemover_computeParentCleaningFlag_Test {

    /**
     * Helper to create a TimeBasedArchiveRemover with a given pattern.
     */
    private TimeBasedArchiveRemover createRemover(String pattern) {
        return createRemover("yyyy-MM-dd");
    }

    /**
     * Invokes the package‑private method via reflection.
     */
    private boolean invokeComputeParentCleaningFlag(TimeBasedArchiveRemover remover, FileNamePattern fnp) throws Exception {
        Method m = TimeBasedArchiveRemover.class.getDeclaredMethod("computeParentCleaningFlag", FileNamePattern.class);
        m.setAccessible(true);
        return (boolean) m.invoke(remover, fnp);
    }

    /**
     * Sets the {@code headTokenConverter} field of a {@link FileNamePattern} (it is package‑private).
     */
    private void setHeadTokenConverter(FileNamePattern fnp, Converter<Object> head) throws Exception {
        Field f = FileNamePattern.class.getDeclaredField("headTokenConverter");
        f.setAccessible(true);
        f.set(fnp, head);
    }

    /**
     * Supplies all test cases (normal, additional and exception groups).
     */
    private static Stream<Arguments> provideComputeParentCleaningFlagCases() throws Exception {
        // ---------- Helper lambdas ----------
        // create a mock DateTokenConverter with a given pattern
        java.util.function.Function<String, DateTokenConverter<Object>> dateToken = pattern -> {
            @SuppressWarnings("unchecked")
            DateTokenConverter<Object> dtc = mock(DateTokenConverter.class);
            when(dtc.getDatePattern()).thenReturn(pattern);
            // the date token may have a next converter – we leave it to the caller
            return dtc;
        };
        // create a mock LiteralConverter that returns the supplied string (may be null)
        java.util.function.Function<String, LiteralConverter> literal = s -> {
            LiteralConverter lc = mock(LiteralConverter.class);
            when(lc.convert(any())).thenReturn(s);
            return lc;
        };
        // generic mock for a non‑literal converter (e.g., OptionConverter)
        Converter<Object> nonLiteral = mock(Converter.class);
        // ---------- Test cases ----------
        return Stream.of(// 1. primary date pattern contains '/'
        Arguments.of("Primary date pattern contains '/' → true", buildFileNamePattern(dateToken.apply("yyyy/MM/dd"), null, null), true), // 2. literal after date contains '/'
        Arguments.of("Literal after date contains '/' → true", buildFileNamePattern(dateToken.apply("yyyyMMdd"), literal.apply("/logs/"), null), true), // 3. no slash anywhere
        Arguments.of("No '/' in date pattern nor literals → false", buildFileNamePattern(dateToken.apply("yyyyMMdd"), literal.apply("logs"), null), false), // 4. only non‑literal converters after date
        Arguments.of("Only non‑literal converters after date → false", buildFileNamePattern(dateToken.apply("yyyyMMdd"), nonLiteral, null), false), // 5. empty date pattern, no literals
        Arguments.of("Empty date pattern, no subsequent converters → false", buildFileNamePattern(dateToken.apply(""), null, null), false), // 6. non‑literal between date and literal containing '/'
        Arguments.of("Non‑literal between date and '/' literal → true", buildFileNamePattern(dateToken.apply("yyyyMMdd"), chain(dateToken.apply("yyyyMMdd"), nonLiteral, literal.apply("logs/archived")), null), true), // 7. literal containing '/' before primary date token
        Arguments.of("Literal with '/' before primary date token → false", // head chain: Literal('/') -> DateToken -> Literal('logs')
        chain(literal.apply("tmp/"), dateToken.apply("yyyyMMdd"), literal.apply("logs")), false), // 8. empty date pattern, later literal contains '/'
        Arguments.of("Empty date pattern, later '/' literal → true", buildFileNamePattern(dateToken.apply(""), literal.apply("app/logs"), null), true), // 9. primary date token null → NPE
        Arguments.of("Primary DateTokenConverter is null → NPE", mockFileNamePattern(null, null), NullPointerException.class), // 10. LiteralConverter returns null → NPE
        Arguments.of("LiteralConverter returns null → NPE", buildFileNamePattern(dateToken.apply("yyyyMMdd"), literal.apply(null), null), NullPointerException.class), // 11. Literal after date is empty string → false
        Arguments.of("Literal after date is empty string → false", buildFileNamePattern(dateToken.apply("yyyyMMdd"), literal.apply(""), null), false), // 12. Multiple literals after date, none contain '/' → false
        Arguments.of("Multiple literals after date, none contain '/' → false", buildFileNamePattern(dateToken.apply("yyyyMMdd"), chain(literal.apply("logs"), literal.apply("archive")), null), false), // 13. Multiple literals after date, one contains '/' → true
        Arguments.of("Multiple literals after date, one contains '/' → true", buildFileNamePattern(dateToken.apply("yyyyMMdd"), chain(literal.apply("logs"), literal.apply("/archive")), null), true), // 14. headTokenConverter == null → false
        Arguments.of("headTokenConverter is null → false", mockFileNamePattern(dateToken.apply("yyyyMMdd"), null), false), // 15. fileNamePattern == null → NPE
        Arguments.of("fileNamePattern is null → NPE", null, NullPointerException.class), // 16. Date pattern string is null → NPE
        Arguments.of("Date pattern string is null → NPE", buildFileNamePattern(dateTokenReturningNullPattern(), null, null), NullPointerException.class), // 17. LiteralConverter throws IllegalArgumentException
        Arguments.of("LiteralConverter throws IllegalArgumentException → IllegalArgumentException", buildFileNamePattern(dateToken.apply("yyyyMMdd"), literalThrowing(new IllegalArgumentException("bad literal")), null), IllegalArgumentException.class));
    }

    /**
     * Creates a mock {@link FileNamePattern} with the supplied primary date token and head token chain.
     */
    private static FileNamePattern mockFileNamePattern(DateTokenConverter<Object> primary, Converter<Object> head) throws Exception {
        FileNamePattern fnp = mock(FileNamePattern.class);
        when(fnp.getPrimaryDateTokenConverter()).thenReturn(primary);
        // set the package‑private field directly
        Field f = FileNamePattern.class.getDeclaredField("headTokenConverter");
        f.setAccessible(true);
        f.set(fnp, head);
        return fnp;
    }

    /**
     * Convenience wrapper that also sets the head token chain (may be null).
     */
    private static FileNamePattern buildFileNamePattern(DateTokenConverter<Object> primary, Converter<Object> firstAfterDate, Converter<Object> extra) throws Exception {
        // Build a chain: primary -> firstAfterDate -> extra (if provided)
        Converter<Object> chain = primary;
        if (firstAfterDate != null) {
            when(((Converter<Object>) primary).getNext()).thenReturn(firstAfterDate);
            chain = firstAfterDate;
        }
        if (extra != null) {
            when(((Converter<Object>) chain).getNext()).thenReturn(extra);
        } else {
            when(((Converter<Object>) chain).getNext()).thenReturn(null);
        }
        // headTokenConverter should point to the first token (the primary date token)
        return mockFileNamePattern(primary, primary);
    }

    /**
     * DateTokenConverter whose getDatePattern() returns null (to trigger NPE).
     */
    private static DateTokenConverter<Object> dateTokenReturningNullPattern() {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> dtc = mock(DateTokenConverter.class);
        when(dtc.getDatePattern()).thenReturn(null);
        when(dtc.getNext()).thenReturn(null);
        return dtc;
    }

    /**
     * LiteralConverter that throws the supplied exception when convert() is called.
     */
    private static LiteralConverter literalThrowing(RuntimeException ex) {
        LiteralConverter lc = mock(LiteralConverter.class);
        when(lc.convert(any())).thenThrow(ex);
        return lc;
    }

    @Test
    void whenDatePatternContainsSlash_parentCleaningFlagIsTrue() {
        // pattern where the date token itself contains a slash
        // e.g. "yyyy/MM/dd" – the slash is part of the date pattern
        TimeBasedArchiveRemover remover = createRemover("yyyy/MM/dd");
        assertTrue(remover.parentClean, "parentClean should be true when the date pattern contains a '/'");
    }

    @Test
    void whenLiteralAfterDateContainsSlash_parentCleaningFlagIsTrue() {
        // pattern where the literal part after the date token contains a slash
        // "%d{yyyy-MM-dd}/logs" is expressed as "yyyy-MM-dd'/logs'" after slashify
        TimeBasedArchiveRemover remover = createRemover("yyyy-MM-dd'/logs'");
        assertTrue(remover.parentClean, "parentClean should be true when a literal after the date token contains a '/'");
    }

    @Test
    void whenNoSlashAnywhere_parentCleaningFlagIsFalse() {
        // simple pattern without any slash
        TimeBasedArchiveRemover remover = createRemover("yyyy-MM-dd");
        assertFalse(remover.parentClean, "parentClean should be false when neither the date pattern nor any literal contains a '/'");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideComputeParentCleaningFlagCases")
//     void testComputeParentCleaningFlag(String description, FileNamePattern fnp, Object expected) throws Exception {
//         TimeBasedArchiveRemover remover = createRemover();
//         if (expected instanceof Boolean) {
//             boolean result = invokeComputeParentCleaningFlag(remover, fnp);
//             assertEquals(expected, result, description);
//         } else if (expected instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> invokeComputeParentCleaningFlag(remover, fnp), description);
//         } else {
//             fail("Invalid expected value in test data");
//         }
//     }

    /**
     * Builds an arbitrary chain of converters (varargs).
     */
    @SafeVarargs
    private static Converter<Object> chain(Converter<Object>... converters) {
        for (int i = 0; i < converters.length - 1; i++) {
            when(converters[i].getNext()).thenReturn(converters[i + 1]);
        }
        when(converters[converters.length - 1].getNext()).thenReturn(null);
        return converters[0];
    }
}