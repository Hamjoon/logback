package ch.qos.logback.core.joran.spi;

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
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getTagName_Test {

    // -----------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    ElementPath mockInitialElementPath;

    // -----------------------------------------------------------------
    private SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor also expects a List<SaxEvent>. For the purpose of
        // testing getTagName we can safely pass an empty immutable list.
        List<SaxEvent> emptyEvents = Collections.emptyList();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, mockInitialElementPath, emptyEvents);
    }

    /**
     * Provides all test scenarios extracted from the JSON specification.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>localName (may be {@code null})</li>
     *   <li>qName (may be {@code null})</li>
     *   <li>expected result</li>
     *   <li>human‑readable description (used as {@code @DisplayName})</li>
     * </ul>
     */
    private static Stream<Arguments> tagNameProvider() {
        return Stream.of(// 1. localName null, qName "root"
        Arguments.of(null, "root", "root", "When localName is null, the method should fall back to qName and return it."), // 2. localName empty, qName "configuration"
        Arguments.of("", "configuration", "configuration", "When localName is an empty string, the method should use qName as the tag name."), // 3. localName non‑empty, qName ignored
        Arguments.of("appender", "ignored", "appender", "When localName is a non‑empty string, it should be returned unchanged, ignoring qName."), // 4. localName empty, qName null
        Arguments.of("", null, null, "If both localName is empty and qName is null, the method returns null (fallback to qName)."), // 5. both null
        Arguments.of(null, null, null, "Both localName and qName are null; the method should return null."), // 6. localName null, qName empty
        Arguments.of(null, "", "", "localName is null and qName is an empty string; the method should fall back to qName and return the empty string."), // 7. both empty strings
        Arguments.of("", "", "", "Both localName and qName are empty strings; after falling back, the method returns the empty string."), // 8. localName whitespace only
        Arguments.of(" ", "fallbackTag", " ", "localName contains only whitespace (length > 0); it should be returned unchanged, ignoring qName."), // 9. localName non‑empty, qName null
        Arguments.of("appender", null, "appender", "localName is non‑empty while qName is null; the method must return localName."), // 10. Unicode characters in localName
        Arguments.of("тест", "fallback", "тест", "localName contains Unicode characters; it should be returned unchanged."), // 11. Single‑character localName
        Arguments.of("a", "b", "a", "Single‑character localName with a different qName; the method should return the single character localName."));
    }

    @Test
    void whenLocalNameIsNonEmpty_thenReturnedIsLocalName() {
        // given
        String localName = "myLocal";
        String qName = "myQualified";
        // when
        String result = interpreter.getTagName(localName, qName);
        // then
        assertEquals(localName, result, "When a non‑empty localName is supplied, it should be returned even if qName is present.");
    }

    @Test
    void whenLocalNameIsNull_thenReturnedIsQName() {
        // given
        String localName = null;
        String qName = "myQualified";
        // when
        String result = interpreter.getTagName(localName, qName);
        // then
        assertEquals(qName, result, "When localName is null, the method should fall back to qName.");
    }

    @Test
    void whenLocalNameIsEmpty_thenReturnedIsQName() {
        // given
        String localName = "";
        String qName = "myQualified";
        // when
        String result = interpreter.getTagName(localName, qName);
        // then
        assertEquals(qName, result, "When localName is an empty string, the method should fall back to qName.");
    }

    @Test
    void whenBothLocalNameAndQNameAreNull_thenResultIsNull() {
        // given
        String localName = null;
        String qName = null;
        // when
        String result = interpreter.getTagName(localName, qName);
        // then
        assertNull(result, "When both arguments are null, the method should return null.");
    }

    @Test
    void whenLocalNameIsWhitespaceAndQNameIsProvided_thenReturnedIsLocalName() {
        // given
        String localName = "   ";
        String qName = "myQualified";
        // when
        String result = interpreter.getTagName(localName, qName);
        // then
        // The implementation only checks for null or length < 1, so whitespace is considered valid.
        assertEquals(localName, result, "Whitespace is a valid non‑empty string; the method should return it.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("tagNameProvider")
    void getTagName_behaviour(String localName, String qName, String expected, String description) {
        // When
        String result = interpreter.getTagName(localName, qName);
        // Then
        assertEquals(expected, result, description);
    }
}
