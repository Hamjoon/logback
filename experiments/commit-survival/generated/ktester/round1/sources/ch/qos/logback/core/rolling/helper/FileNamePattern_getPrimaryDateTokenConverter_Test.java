package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_getPrimaryDateTokenConverter_Test {

    /**
     * Shared Logback context used by all tests.
     */
    private static Context context;

    /**
     * Functional interface used to configure the converter chain for a test case.
     */
    @FunctionalInterface
    private interface ConverterSetup {

        void setup(FileNamePattern fnp);
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a simple Context implementation is sufficient for the tests
        context = new ContextBase();
    }

    /**
     * Helper that overwrites the {@code headTokenConverter} field via reflection.
     */
    private static void setHeadTokenConverter(FileNamePattern fnp, Converter<Object> converter) {
        try {
            Field f = FileNamePattern.class.getDeclaredField("headTokenConverter");
            f.setAccessible(true);
            f.set(fnp, converter);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Supplies the normal traversal scenarios.
     */
    private static Stream<Arguments> normalCases() {
        // 1) headTokenConverter == null
        ConverterSetup caseNullHead = fnp -> setHeadTokenConverter(fnp, null);
        // 2) head is a primary DateTokenConverter
        DateTokenConverter<Object> primary1 = mock(DateTokenConverter.class);
        when(primary1.isPrimary()).thenReturn(true);
        when(primary1.getNext()).thenReturn(null);
        ConverterSetup caseHeadPrimary = fnp -> setHeadTokenConverter(fnp, primary1);
        // 3) head non‑primary DateTokenConverter, next primary
        DateTokenConverter<Object> nonPrimary = mock(DateTokenConverter.class);
        when(nonPrimary.isPrimary()).thenReturn(false);
        when(nonPrimary.getNext()).thenReturn(primary1);
        ConverterSetup caseSkipNonPrimary = fnp -> setHeadTokenConverter(fnp, nonPrimary);
        // 4) head non‑primary, next non‑primary → null
        DateTokenConverter<Object> nonPrimary2 = mock(DateTokenConverter.class);
        when(nonPrimary2.isPrimary()).thenReturn(false);
        when(nonPrimary2.getNext()).thenReturn(null);
        ConverterSetup caseAllNonPrimary = fnp -> setHeadTokenConverter(fnp, nonPrimary2);
        // 5) head generic Converter, next primary DateTokenConverter
        @SuppressWarnings("unchecked")
        Converter<Object> generic = mock(Converter.class);
        when(generic.getNext()).thenReturn(primary1);
        ConverterSetup caseGenericThenPrimary = fnp -> setHeadTokenConverter(fnp, generic);
        // 6) chain of generic converters only → null
        @SuppressWarnings("unchecked")
        Converter<Object> generic2 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> generic3 = mock(Converter.class);
        when(generic2.getNext()).thenReturn(generic3);
        when(generic3.getNext()).thenReturn(null);
        ConverterSetup caseAllGeneric = fnp -> setHeadTokenConverter(fnp, generic2);
        return Stream.of(Arguments.of("headTokenConverter is null → null", caseNullHead, null), Arguments.of("head is primary DateTokenConverter → head returned", caseHeadPrimary, primary1), Arguments.of("skip non‑primary head, return next primary", caseSkipNonPrimary, primary1), Arguments.of("no primary DateTokenConverter in chain → null", caseAllNonPrimary, null), Arguments.of("generic head followed by primary DateTokenConverter → primary returned", caseGenericThenPrimary, primary1), Arguments.of("only generic converters → null", caseAllGeneric, null));
    }

    /**
     * Supplies the deeper‑chain scenarios.
     */
    private static Stream<Arguments> additionalCases() {
        // primary at level 3 (generic → generic → primary)
        DateTokenConverter<Object> primaryL3 = mock(DateTokenConverter.class);
        when(primaryL3.isPrimary()).thenReturn(true);
        when(primaryL3.getNext()).thenReturn(null);
        @SuppressWarnings("unchecked")
        Converter<Object> gen1 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> gen2 = mock(Converter.class);
        when(gen1.getNext()).thenReturn(gen2);
        when(gen2.getNext()).thenReturn(primaryL3);
        ConverterSetup caseLevel3 = fnp -> setHeadTokenConverter(fnp, gen1);
        // head primary, next also primary → head should be returned
        DateTokenConverter<Object> primaryHead = mock(DateTokenConverter.class);
        DateTokenConverter<Object> primaryNext = mock(DateTokenConverter.class);
        when(primaryHead.isPrimary()).thenReturn(true);
        when(primaryHead.getNext()).thenReturn(primaryNext);
        when(primaryNext.isPrimary()).thenReturn(true);
        when(primaryNext.getNext()).thenReturn(null);
        ConverterSetup caseHeadAndNextPrimary = fnp -> setHeadTokenConverter(fnp, primaryHead);
        // generic → primary → primary → should return the first primary (level 2)
        DateTokenConverter<Object> primaryL2 = mock(DateTokenConverter.class);
        DateTokenConverter<Object> primaryL3b = mock(DateTokenConverter.class);
        when(primaryL2.isPrimary()).thenReturn(true);
        when(primaryL2.getNext()).thenReturn(primaryL3b);
        when(primaryL3b.isPrimary()).thenReturn(true);
        when(primaryL3b.getNext()).thenReturn(null);
        @SuppressWarnings("unchecked")
        Converter<Object> genA = mock(Converter.class);
        when(genA.getNext()).thenReturn(primaryL2);
        ConverterSetup caseGenericThenTwoPrimaries = fnp -> setHeadTokenConverter(fnp, genA);
        // chain of three generic converters → null
        @SuppressWarnings("unchecked")
        Converter<Object> g1 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> g2 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> g3 = mock(Converter.class);
        when(g1.getNext()).thenReturn(g2);
        when(g2.getNext()).thenReturn(g3);
        when(g3.getNext()).thenReturn(null);
        ConverterSetup caseAllGenericThree = fnp -> setHeadTokenConverter(fnp, g1);
        // non‑primary DateTokenConverter → generic → primary at level 4
        DateTokenConverter<Object> nonPrimary = mock(DateTokenConverter.class);
        when(nonPrimary.isPrimary()).thenReturn(false);
        @SuppressWarnings("unchecked")
        Converter<Object> genB = mock(Converter.class);
        DateTokenConverter<Object> primaryL4 = mock(DateTokenConverter.class);
        when(primaryL4.isPrimary()).thenReturn(true);
        when(primaryL4.getNext()).thenReturn(null);
        when(genB.getNext()).thenReturn(primaryL4);
        when(nonPrimary.getNext()).thenReturn(genB);
        ConverterSetup caseMixedLevel4 = fnp -> setHeadTokenConverter(fnp, nonPrimary);
        // generic → non‑primary DateTokenConverter → generic → primary at level 5
        DateTokenConverter<Object> nonPrimary5 = mock(DateTokenConverter.class);
        when(nonPrimary5.isPrimary()).thenReturn(false);
        @SuppressWarnings("unchecked")
        Converter<Object> genC = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> genD = mock(Converter.class);
        DateTokenConverter<Object> primaryL5 = mock(DateTokenConverter.class);
        when(primaryL5.isPrimary()).thenReturn(true);
        when(primaryL5.getNext()).thenReturn(null);
        when(genD.getNext()).thenReturn(primaryL5);
        when(nonPrimary5.getNext()).thenReturn(genD);
        when(genC.getNext()).thenReturn(nonPrimary5);
        ConverterSetup caseMixedLevel5 = fnp -> setHeadTokenConverter(fnp, genC);
        return Stream.of(Arguments.of("primary DateTokenConverter at level 3", caseLevel3, primaryL3), Arguments.of("head primary, next also primary → head returned", caseHeadAndNextPrimary, primaryHead), Arguments.of("generic → primary → primary → first primary returned", caseGenericThenTwoPrimaries, primaryL2), Arguments.of("chain of three generic converters → null", caseAllGenericThree, null), Arguments.of("non‑primary → generic → primary at level 4", caseMixedLevel4, primaryL4), Arguments.of("generic → non‑primary → generic → primary at level 5", caseMixedLevel5, primaryL5));
    }

    @Test
    void shouldReturnNullWhenPatternHasNoDateToken() {
        FileNamePattern fnp = new FileNamePattern("foo-%i.log", context);
        assertNull(fnp.getPrimaryDateTokenConverter(), "When the pattern does not contain any %d token, the primary date token converter must be null");
    }

    @Test
    void shouldReturnNonNullConverterWhenPatternHasSingleDateToken() {
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}.log", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc, "A pattern containing a single %d token must yield a non‑null converter");
        assertTrue(dtc.isPrimary(), "The returned DateTokenConverter must be marked as primary");
    }

    @Test
    void shouldReturnFirstDateTokenWhenMultipleDateTokensArePresent() {
        // The first token (%d{yyyy.MM.dd}) is expected to be the primary one
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}-%d{HH}.log", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc, "When multiple %d tokens exist, the primary converter must not be null");
        // DateTokenConverter does not expose a getPattern() method; the pattern is stored as the first option.
        assertEquals("yyyy.MM.dd", dtc.getFirstOption(), "The primary converter should correspond to the first date pattern");
    }

    @Test
    void nullTimeZoneByDefault() {
        FileNamePattern fnp = new FileNamePattern("%d{hh}", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc, "Primary DateTokenConverter must be present");
        assertNull(dtc.getZoneId(), "When no zone option is supplied, the ZoneId should be null");
    }

    @Test
    void settingTimeZoneOptionHasAnEffect() {
        ZoneId tz = ZoneId.of("Australia/Perth");
        FileNamePattern fnp = new FileNamePattern("%d{hh, " + tz.getId() + "}", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc, "Primary DateTokenConverter must be present");
        assertEquals(tz, dtc.getZoneId(), "The ZoneId configured in the pattern must be reflected in the converter");
    }

    /* -------------------------------------------------------------
     *  Normal traversal test cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCases")
    void normalTraversal(String description, ConverterSetup setup, DateTokenConverter<Object> expected) {
        FileNamePattern fnp = new FileNamePattern("", context);
        // apply the chain configuration
        setup.setup(fnp);
        // invoke the method under test
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertSame(expected, result, description);
            assertTrue(result.isPrimary(), "Returned converter must be primary");
        }
    }

    /* -------------------------------------------------------------
     *  Additional deeper‑chain test cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalCases")
    void additionalTraversal(String description, ConverterSetup setup, DateTokenConverter<Object> expected) {
        FileNamePattern fnp = new FileNamePattern("", context);
        setup.setup(fnp);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertSame(expected, result, description);
            assertTrue(result.isPrimary(), "Returned converter must be primary");
        }
    }

    /* -------------------------------------------------------------
     *  Exception propagation test cases
     * ------------------------------------------------------------- */
    @Test
    void primaryIsPrimaryThrowsExceptionIsPropagated() {
        FileNamePattern fnp = new FileNamePattern("", context);
        DateTokenConverter<Object> badPrimary = mock(DateTokenConverter.class);
        // isPrimary() throws IllegalStateException
        when(badPrimary.isPrimary()).thenThrow(new IllegalStateException("boom"));
        when(badPrimary.getNext()).thenReturn(null);
        setHeadTokenConverter(fnp, badPrimary);
        IllegalStateException ex = assertThrows(IllegalStateException.class, fnp::getPrimaryDateTokenConverter, "Exception from isPrimary() must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void genericGetNextThrowsExceptionIsPropagated() {
        FileNamePattern fnp = new FileNamePattern("", context);
        @SuppressWarnings("unchecked")
        Converter<Object> badConverter = mock(Converter.class);
        // getNext() throws IllegalArgumentException
        when(badConverter.getNext()).thenThrow(new IllegalArgumentException("bad next"));
        setHeadTokenConverter(fnp, badConverter);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, fnp::getPrimaryDateTokenConverter, "Exception from getNext() must propagate");
        assertEquals("bad next", ex.getMessage());
    }

    @Test
    void nullPointerDuringIsPrimaryIsPropagated() {
        FileNamePattern fnp = new FileNamePattern("", context);
        // custom DateTokenConverter whose internal state is null and causes NPE in isPrimary()
        DateTokenConverter<Object> npeConverter = mock(DateTokenConverter.class);
        when(npeConverter.isPrimary()).thenAnswer(invocation -> {
            // simulate NPE inside the method
            Object o = null;
            // will throw NPE
            return o.toString();
        });
        when(npeConverter.getNext()).thenReturn(null);
        setHeadTokenConverter(fnp, npeConverter);
        NullPointerException ex = assertThrows(NullPointerException.class, fnp::getPrimaryDateTokenConverter, "NPE from isPrimary() must propagate");
        // message is not important; just ensure the exception type is correct
    }
}
