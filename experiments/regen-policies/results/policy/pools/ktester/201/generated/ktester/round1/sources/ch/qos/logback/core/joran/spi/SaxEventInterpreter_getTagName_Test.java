package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getTagName_Test {

    // --------------------------------------------------------------------- //
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    // --------------------------------------------------------------------- //
    private SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // The interpreter constructor used by the original library expects a
        // Context, a RuleStore, an ElementPath and a list of SaxEvents.
        // For the purpose of getTagName we can supply simple stubs.
        List<SaxEvent> emptyEventList = new ArrayList<>();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, new ElementPath(), emptyEventList);
    }

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * @return a stream of arguments: localName, qName, expected result, description
     */
    private static Stream<Arguments> tagNameProvider() {
        return Stream.of(// Both parameters are non‑null and localName has length > 0
        Arguments.of("logger", "log", "logger", "Both parameters non‑null, localName non‑empty → return localName"), // localName is null, fallback to qName
        Arguments.of(null, "log", "log", "localName null → return qName"), // localName empty string, fallback to qName
        Arguments.of("", "log", "log", "localName empty → return qName"), // Both parameters null → result should be null
        Arguments.of(null, null, null, "Both parameters null → return null"), // localName whitespace only (length > 0) → returned unchanged
        Arguments.of("   ", "fallback", "   ", "localName whitespace only (length > 0) → return localName"));
    }

    @Test
    void whenLocalNameIsNonEmpty_thenReturnedTagIsLocalName() {
        // given
        String localName = "myLocal";
        String qName = "myQualified";
        // when
        String tag = interpreter.getTagName(localName, qName);
        // then
        assertEquals(localName, tag, "Expected tag to be the local name when it is non‑empty");
    }

    @Test
    void whenLocalNameIsEmpty_thenReturnedTagIsQName() {
        // given
        String localName = "";
        String qName = "fallbackTag";
        // when
        String tag = interpreter.getTagName(localName, qName);
        // then
        assertEquals(qName, tag, "Expected tag to fall back to qName when localName is empty");
    }

    @Test
    void whenLocalNameIsNull_thenReturnedTagIsQName() {
        // given
        String localName = null;
        String qName = "onlyQName";
        // when
        String tag = interpreter.getTagName(localName, qName);
        // then
        assertEquals(qName, tag, "Expected tag to fall back to qName when localName is null");
    }

    @Test
    void whenBothNamesAreNull_thenReturnedTagIsNull() {
        // given
        String localName = null;
        String qName = null;
        // when
        String tag = interpreter.getTagName(localName, qName);
        // then
        assertNull(tag, "Expected null when both localName and qName are null");
    }

    @Test
    void whenLocalNameIsWhitespace_thenReturnedTagIsLocalName() {
        // given
        String localName = "   ";
        String qName = "qName";
        // when
        String tag = interpreter.getTagName(localName, qName);
        // then
        // The method only checks for null or length < 1, so whitespace is considered valid.
        assertEquals(localName, tag, "Whitespace localName should be returned as tag");
    }

    /**
     * Executes the {@code getTagName} method with various combinations of
     * {@code localName} and {@code qName} and verifies the returned value
     * matches the expected outcome.
     *
     * @param localName the first argument to {@code getTagName}
     * @param qName     the second argument to {@code getTagName}
     * @param expected  the expected return value
     * @param description a short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("tagNameProvider")
    void getTagName_behaviour(String localName, String qName, String expected, String description) {
        // when
        String actual = interpreter.getTagName(localName, qName);
        // then
        assertEquals(expected, actual, () -> String.format("Scenario: %s – expected <%s> but got <%s>", description, expected, actual));
    }
}