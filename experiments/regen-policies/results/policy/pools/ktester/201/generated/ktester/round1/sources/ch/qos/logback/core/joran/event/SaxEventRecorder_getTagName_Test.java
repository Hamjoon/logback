package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@DisplayName("SaxEventRecorder#getTagName unit tests")
class SaxEventRecorder_getTagName_Test {

    private SaxEventRecorder recorder;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase is a concrete implementation of Context used by Logback
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        recorder = null;
        context = null;
    }

    /**
     * Supplies the test data for {@link #getTagName_variousScenarios}.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>localName input</li>
     *   <li>qName input</li>
     *   <li>expected output</li>
     *   <li>human‑readable description</li>
     * </ul>
     */
    private static Stream<Arguments> provideTagNameCases() {
        return Stream.of(// localName is a non‑empty string; should be returned
        Arguments.of("logger", "logger-qname", "logger", "localName is non‑empty, qName ignored"), // localName is null; fallback to qName
        Arguments.of(null, "root", "root", "localName null => use qName"), // localName empty; fallback to qName
        Arguments.of("", "appender", "appender", "localName empty => use qName"), // both null => result null
        Arguments.of(null, null, null, "both parameters null => null result"), // both empty strings => empty qName returned
        Arguments.of("", "", "", "both parameters empty => empty result"), // localName non‑empty, qName null => localName wins
        Arguments.of("config", null, "config", "localName non‑empty, qName null => localName returned"), // localName whitespace only (length > 0) => returned unchanged
        Arguments.of("   ", "root", "   ", "localName whitespace only => returned as‑is"), // localName non‑empty, qName empty => localName wins
        Arguments.of("node", "", "node", "localName non‑empty, qName empty => localName returned"), // localName null, qName empty => empty string returned
        Arguments.of(null, "", "", "localName null, qName empty => empty result"), // localName empty, qName null => null result (fallback to null)
        Arguments.of("", null, null, "localName empty, qName null => null result"), // Unicode characters in localName => returned unchanged
        Arguments.of("αβγ", "delta", "αβγ", "localName contains Unicode => returned unchanged"));
    }

    @Test
    @DisplayName("When localName is non‑null and non‑empty, it is returned")
    void getTagName_returnsLocalNameWhenPresent() {
        // given
        String localName = "myLocal";
        String qName = "myQualified";
        // when
        String result = recorder.getTagName(localName, qName);
        // then
        assertEquals(localName, result, "The method should prefer the local name when it is not null/empty");
    }

    @Test
    @DisplayName("When localName is null, qName is returned")
    void getTagName_usesQNameWhenLocalNameIsNull() {
        // given
        String localName = null;
        String qName = "myQualified";
        // when
        String result = recorder.getTagName(localName, qName);
        // then
        assertEquals(qName, result, "The method should fall back to qName when localName is null");
    }

    @Test
    @DisplayName("When localName is empty, qName is returned")
    void getTagName_usesQNameWhenLocalNameIsEmpty() {
        // given
        String localName = "";
        String qName = "myQualified";
        // when
        String result = recorder.getTagName(localName, qName);
        // then
        assertEquals(qName, result, "The method should fall back to qName when localName is empty");
    }

    @Test
    @DisplayName("When both localName and qName are null, result is null")
    void getTagName_returnsNullWhenBothParametersAreNull() {
        // given
        String localName = null;
        String qName = null;
        // when
        String result = recorder.getTagName(localName, qName);
        // then
        assertNull(result, "If both arguments are null the method should return null");
    }

    /**
     * Parameterized test that iterates over every case defined in the JSON
     * specification. The {@code description} field is used as the display name
     * for easier identification of failing cases.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideTagNameCases")
    void getTagName_variousScenarios(String localName, String qName, String expected, String description) {
        // When
        String result = recorder.getTagName(localName, qName);
        // Then
        assertEquals(expected, result, description);
    }
}
