package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getTagName_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    private SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor needs a Context, a RuleStore, an initial ElementPath
        // and a list of SaxEvent objects.  For the purpose of testing
        // getTagName we can safely pass a mock Context, a mock RuleStore,
        // an empty ElementPath and an empty list of events.
        List<SaxEvent> emptyEvents = Collections.emptyList();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, new ElementPath(), emptyEvents);
    }

    // -----------------------------------------------------------------------
    private String invokeGetTagName(String localName, String qName) {
        try {
            // The method is package‑private, therefore we can access it directly
            // from the test class which resides in the same package.
            return interpreter.getTagName(localName, qName);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getTagName", e);
        }
    }

    /**
     * Supplies all test cases extracted from the specification JSON.
     * Each {@link Arguments} contains:
     *   - localName (may be null)
     *   - qName (may be null)
     *   - expected result (may be null)
     *   - a human‑readable description
     */
    private static Stream<Arguments> provideTagNameCases() {
        // Helper to create a long string of 1000 'a' characters
        String longA = "a".repeat(1000);
        return Stream.of(// ---- Group: SaxEventInterpreter.getTagName ----
        Arguments.of("logger", "log", "logger", "When localName is a non‑empty string, the method should return it regardless of qName."), Arguments.of(null, "configuration", "configuration", "When localName is null, the method must fall back to qName."), Arguments.of("", "root", "root", "When localName is an empty string (length < 1), the method should return qName."), Arguments.of(null, null, null, "Both parameters are null; the fallback yields null."), Arguments.of("", "", "", "Both parameters are empty strings; after the fallback the result is the empty qName."), // ---- Group: SaxEventInterpreter.getTagName - additional ----
        Arguments.of("appender", null, "appender", "localName is non‑empty and qName is null; the method should return localName."), Arguments.of("appender", "", "appender", "localName is non‑empty while qName is an empty string; the method should still return localName."), Arguments.of(null, "", "", "localName is null and qName is an empty string; the fallback yields the empty string."), Arguments.of("", null, null, "localName is empty and qName is null; after fallback the result is null."), Arguments.of("   ", "fallback", "   ", "localName consists only of whitespace (length > 0); it should be returned unchanged."), Arguments.of("\t\n", "fallback", "\t\n", "localName contains control characters; method returns it because length > 0."), Arguments.of(longA, "short", longA, "localName is a very long string (1000 characters) and qName is short; method must return the long localName."), Arguments.of("0", "zero", "0", "localName is a numeric character string; it should be returned unchanged."));
    }

    // -----------------------------------------------------------------------
    @Test
    void whenLocalNameIsNonEmpty_thenReturnedIsLocalName() {
        // given
        String localName = "localTag";
        String qName = "qualifiedTag";
        // when
        String result = invokeGetTagName(localName, qName);
        // then
        assertEquals(localName, result, "If localName is non‑null and has length > 0, it must be returned");
    }

    @Test
    void whenLocalNameIsNull_thenReturnedIsQName() {
        // given
        String localName = null;
        String qName = "qualifiedTag";
        // when
        String result = invokeGetTagName(localName, qName);
        // then
        assertEquals(qName, result, "When localName is null, the method should fall back to qName");
    }

    @Test
    void whenLocalNameIsEmpty_thenReturnedIsQName() {
        // given
        String localName = "";
        String qName = "qualifiedTag";
        // when
        String result = invokeGetTagName(localName, qName);
        // then
        assertEquals(qName, result, "When localName is empty, the method should fall back to qName");
    }

    @Test
    void whenBothLocalNameAndQNameAreNull_thenResultIsNull() {
        // given
        String localName = null;
        String qName = null;
        // when
        String result = invokeGetTagName(localName, qName);
        // then
        assertNull(result, "If both parameters are null, the method should return null");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideTagNameCases")
    void testGetTagName(String localName, String qName, String expected, String description) {
        // when
        String result = invokeGetTagName(localName, qName);
        // then
        assertEquals(expected, result, description);
    }
}