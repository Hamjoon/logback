package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getTagName_Test {

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // SaxEventRecorder requires a Context; ContextBase is a concrete implementation.
        Context context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required.
        recorder = null;
    }

    /**
     * Supplies all test cases extracted from the JSON specification.
     *
     * <ul>
     *   <li>non‑empty {@code localName} – should be returned.</li>
     *   <li>{@code localName} is {@code null} – fallback to {@code qName}.</li>
     *   <li>{@code localName} is empty – fallback to {@code qName}.</li>
     *   <li>whitespace {@code localName} – counts as length &gt; 0, so it is returned.</li>
     *   <li>both arguments {@code null} – result is {@code null}.</li>
     *   <li>both arguments empty – result is empty string.</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> tagNameProvider() {
        return Stream.of(arguments("logger", "log", "logger", "When localName is non‑null and has length > 0, the method should return localName and ignore qName."), arguments(null, "log", "log", "When localName is null, the method falls back to qName and returns it."), arguments("", "log", "log", "When localName is an empty string (length < 1), the method should replace it with qName."), arguments("   ", "log", "   ", "Whitespace characters count as length > 0, so the method returns the original localName."), arguments(null, null, null, "Both parameters are null; the method assigns qName (null) to tagName and returns null."), arguments("", "", "", "Both strings are empty; localName triggers the fallback, but qName is also empty, so an empty string is returned."));
    }

    @Test
    void returnsLocalNameWhenNonEmpty() {
        String localName = "myLocal";
        String qName = "myQualified";
        String result = recorder.getTagName(localName, qName);
        assertEquals(localName, result, "When localName is non‑null and non‑empty, it must be returned.");
    }

    @Test
    void fallsBackToQNameWhenLocalNameIsNull() {
        String localName = null;
        String qName = "fallbackName";
        String result = recorder.getTagName(localName, qName);
        assertEquals(qName, result, "When localName is null, the method should return qName.");
    }

    @Test
    void fallsBackToQNameWhenLocalNameIsEmpty() {
        String localName = "";
        String qName = "fallbackName";
        String result = recorder.getTagName(localName, qName);
        assertEquals(qName, result, "When localName is empty, the method should return qName.");
    }

    @Test
    void returnsNullWhenBothArgumentsAreNull() {
        String result = recorder.getTagName(null, null);
        assertNull(result, "When both localName and qName are null, the method should return null.");
    }

    /**
     * Parameterized test that checks the behaviour of {@code getTagName}.
     *
     * @param localName the first argument passed to {@code getTagName}
     * @param qName     the second argument passed to {@code getTagName}
     * @param expected  the expected return value
     * @param description a short description used as the assertion message
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("tagNameProvider")
    void getTagName_behaviour(String localName, String qName, String expected, String description) {
        String actual = recorder.getTagName(localName, qName);
        assertEquals(expected, actual, description);
    }
}
