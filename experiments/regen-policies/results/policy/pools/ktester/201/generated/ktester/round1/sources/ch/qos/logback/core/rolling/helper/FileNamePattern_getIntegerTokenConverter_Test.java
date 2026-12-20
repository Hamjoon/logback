package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_getIntegerTokenConverter_Test {

    private Context context;

    /**
     * Simple holder for the data required by each parameterised test case.
     */
    private static class TestCase {

        final String description;

        // the value to assign to headTokenConverter
        final Converter<Object> chainHead;

        // null if we expect null
        final Class<?> expectedResultClass;

        TestCase(String description, Converter<Object> chainHead, Class<?> expectedResultClass) {
            this.description = description;
            this.chainHead = chainHead;
            this.expectedResultClass = expectedResultClass;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test guarantees isolation.
        context = new ContextBase();
    }

    /**
     * Provides the different scenarios described in the JSON test specification.
     */
    private static Stream<TestCase> getIntegerTokenConverterCases() {
        // 1. headTokenConverter == null  → expect null
        TestCase caseNullHead = new TestCase("headTokenConverter is null", null, null);
        // 2. headTokenConverter is IntegerTokenConverter → expect that instance
        IntegerTokenConverter intConverterHead = mock(IntegerTokenConverter.class);
        TestCase caseHeadIsInt = new TestCase("headTokenConverter itself is IntegerTokenConverter", intConverterHead, IntegerTokenConverter.class);
        // 3. head → LiteralConverter → IntegerTokenConverter → expect the second
        IntegerTokenConverter intConverterSecond = mock(IntegerTokenConverter.class);
        Converter<Object> literalFirst = mock(LiteralConverter.class);
        when(literalFirst.getNext()).thenReturn(intConverterSecond);
        TestCase caseSecondIsInt = new TestCase("IntegerTokenConverter is the second token in the chain", literalFirst, IntegerTokenConverter.class);
        // 4. chain of non‑integer converters ending with null → expect null
        Converter<Object> litA = mock(LiteralConverter.class);
        Converter<Object> litB = mock(LiteralConverter.class);
        when(litA.getNext()).thenReturn(litB);
        when(litB.getNext()).thenReturn(null);
        TestCase caseNoInt = new TestCase("no IntegerTokenConverter in the chain (ends with null)", litA, null);
        // 5. head → Literal → Literal → IntegerTokenConverter → expect third token
        IntegerTokenConverter intConverterThird = mock(IntegerTokenConverter.class);
        Converter<Object> lit1 = mock(LiteralConverter.class);
        Converter<Object> lit2 = mock(LiteralConverter.class);
        Converter<Object> lit3 = mock(LiteralConverter.class);
        when(lit1.getNext()).thenReturn(lit2);
        when(lit2.getNext()).thenReturn(lit3);
        when(lit3.getNext()).thenReturn(intConverterThird);
        TestCase caseThirdIsInt = new TestCase("IntegerTokenConverter is the third token after two literals", lit1, IntegerTokenConverter.class);
        return Stream.of(caseNullHead, caseHeadIsInt, caseSecondIsInt, caseNoInt, caseThirdIsInt);
    }

    /**
     * When the pattern contains an integer token (%i) the method must return a
     * non‑null {@link IntegerTokenConverter}.
     */
    @Test
    void getIntegerTokenConverter_returnsConverter_whenPatternHasIntegerToken() {
        // GIVEN a pattern that includes the %i token
        FileNamePattern fnp = new FileNamePattern("log-%i.txt", context);
        // WHEN we ask for the integer token converter
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        // THEN it should be present
        assertNotNull(itc, "IntegerTokenConverter should be found for pattern containing %i");
    }

    /**
     * When the pattern does not contain any integer token the method must return {@code null}.
     */
    @Test
    void getIntegerTokenConverter_returnsNull_whenPatternHasNoIntegerToken() {
        // GIVEN a pattern without %i
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        // WHEN we ask for the integer token converter
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        // THEN it should be null
        assertNull(itc, "IntegerTokenConverter should be null when pattern has no %i token");
    }

    /**
     * If the pattern contains multiple integer tokens the method should return the
     * first one encountered in the converter chain.
     */
    @Test
    void getIntegerTokenConverter_returnsFirstConverter_whenMultipleIntegerTokens() {
        // GIVEN a pattern with two %i tokens
        FileNamePattern fnp = new FileNamePattern("%i-%i.log", context);
        // WHEN we retrieve the integer token converter
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        // THEN it should be non‑null (the first %i)
        assertNotNull(itc, "Should return the first IntegerTokenConverter when multiple are present");
    }

    /**
     * The public helper {@link FileNamePattern#hasIntegerTokenCOnverter()} should
     * be consistent with {@link #getIntegerTokenConverter()}.
     */
    @Test
    void hasIntegerTokenCOnverter_consistencyCheck() {
        // GIVEN a pattern with an integer token
        FileNamePattern withInt = new FileNamePattern("file-%i.log", context);
        // AND a pattern without an integer token
        FileNamePattern withoutInt = new FileNamePattern("file-%d{yyyy-MM-dd}.log", context);
        // WHEN we call the convenience method
        boolean hasInt = withInt.hasIntegerTokenCOnverter();
        boolean hasNoInt = withoutInt.hasIntegerTokenCOnverter();
        // THEN the results must match the presence of the converter
        assertTrue(hasInt, "Pattern with %i should report having an IntegerTokenConverter");
        assertFalse(hasNoInt, "Pattern without %i should report not having an IntegerTokenConverter");
    }

    /**
     * Parameterised test that walks through the various chain configurations
     * and asserts that {@link FileNamePattern#getIntegerTokenConverter()} returns
     * the expected result.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("getIntegerTokenConverterCases")
    void getIntegerTokenConverter_behaviour(TestCase tc) {
        // GIVEN a FileNamePattern instance with a manually injected converter chain
        FileNamePattern fnp = new FileNamePattern("%dummy%", context);
        // Directly set the package‑private field (same package, no reflection needed)
        fnp.headTokenConverter = tc.chainHead;
        // WHEN we invoke the method under test
        IntegerTokenConverter result = fnp.getIntegerTokenConverter();
        // THEN the outcome matches the expectation described in the test case
        if (tc.expectedResultClass == null) {
            assertNull(result, "Expected null when no IntegerTokenConverter is present");
        } else {
            assertNotNull(result, "Expected a non‑null IntegerTokenConverter");
            assertTrue(tc.expectedResultClass.isInstance(result), "Result should be an instance of " + tc.expectedResultClass.getSimpleName());
        }
    }

    /**
     * Additional sanity check using the public API (pattern parsing) to ensure
     * that the method also works when the converter chain is built by the
     * real parsing logic.
     */
    @Test
    void getIntegerTokenConverter_viaPatternParsing() {
        // Pattern with a single %i token
        FileNamePattern withInt = new FileNamePattern("log-%i.txt", context);
        assertNotNull(withInt.getIntegerTokenConverter(), "Parser should create an IntegerTokenConverter for pattern containing %i");
        // Pattern without any integer token
        FileNamePattern withoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        assertNull(withoutInt.getIntegerTokenConverter(), "Parser should not create an IntegerTokenConverter when pattern lacks %i");
    }
}