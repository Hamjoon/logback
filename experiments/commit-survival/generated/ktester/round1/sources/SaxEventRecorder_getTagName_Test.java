package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getTagName_Test {

    private static Context context;

    private SaxEventRecorder recorder;

    @BeforeAll
    static void setupBeforeAll() {
        // A simple Context implementation suitable for tests.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // The real SaxEventRecorder has a constructor that accepts a Context.
        // This constructor does not influence getTagName(), so we can use it safely.
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        context = null;
    }

    /**
     * Supplies the test data for {@link #testGetTagName(String, String, String, String)}.
     *
     * Each {@link Arguments} entry corresponds to one test case from the JSON
     * specification.  The order of parameters is:
     * <ul>
     *   <li>localName – may be {@code null}</li>
     *   <li>qName – may be {@code null}</li>
     *   <li>expected – the value that {@code getTagName} should return (may be {@code null})</li>
     *   <li>description – a human‑readable explanation of the case</li>
     * </ul>
     */
    private static Stream<Arguments> getTagNameCases() {
        // Helper to create a long string of 1000 'a' characters.
        StringBuilder sb = new StringBuilder(1000);
        for (int i = 0; i < 1000; i++) {
            sb.append('a');
        }
        String longAString = sb.toString();
        return Stream.of(// 1. localName is a non‑null, non‑empty string; qName is ignored.
        arguments("configuration", "config", "configuration", "localName is a non‑null, non‑empty string; the method should return it unchanged, ignoring qName."), // 2. localName is null; fallback to qName.
        arguments(null, "config", "config", "localName is null; the method should fall back to qName and return it."), // 3. localName is empty; fallback to qName.
        arguments("", "config", "config", "localName is an empty string (length < 1); the method should use qName as the tag name."), // 4. Both parameters null → result null.
        arguments(null, null, null, "Both localName and qName are null; after the null‑check the method assigns null to tagName and returns null."), // 5. Both parameters empty → result empty (fallback to qName which is empty).
        arguments("", "", "", "Both localName and qName are empty strings; localName triggers the fallback and the empty qName is returned."), // 6. localName non‑null, qName null → localName wins.
        arguments("config", null, "config", "localName is a non‑null, non‑empty string while qName is null; the method should return localName."), // 7. localName non‑null, qName empty → localName wins.
        arguments("config", "", "config", "localName is non‑null, non‑empty and qName is an empty string; the method should ignore qName and return localName."), // 8. localName null, qName empty → empty string returned.
        arguments(null, "", "", "localName is null and qName is an empty string; after the null‑check the method falls back to qName and returns the empty string."), // 9. localName empty, qName null → null returned.
        arguments("", null, null, "localName is empty, qName is null; the fallback uses qName which is null, so the method returns null."), // 10. localName is a single whitespace character; treated as valid.
        arguments(" ", "fallback", " ", "localName consists of a single whitespace character (length > 0); the method should treat it as a valid tag name and return it, ignoring qName."), // 11. localName whitespace, qName null.
        arguments(" ", null, " ", "localName is a whitespace string and qName is null; the method returns the whitespace localName."), // 12. localName contains non‑ASCII Unicode characters.
        arguments("配置", "config", "配置", "localName contains non‑ASCII Unicode characters; the method should return the Unicode string unchanged."), // 13. localName non‑null, qName null (duplicate of case 6 but kept for completeness).
        arguments("config", null, "config", "localName is a non‑null, non‑empty string while qName is null; the method should return localName."), // 14. Very long localName (1000 'a's) with a different short qName.
        arguments(longAString, "short", longAString, "localName is a long string (1000 'a's) and qName is a different short string; the method should return the long localName."));
    }

    @Test
    void whenLocalNameIsPresent_itIsReturned() {
        // Given
        String localName = "localTag";
        String qName = "qualifiedTag";
        // When
        String result = recorder.getTagName(localName, qName);
        // Then
        assertEquals(localName, result, "When localName is non‑null and non‑empty, it should be returned");
    }

    @Test
    void whenLocalNameIsNull_qNameIsReturned() {
        // Given
        String localName = null;
        String qName = "qualifiedTag";
        // When
        String result = recorder.getTagName(localName, qName);
        // Then
        assertEquals(qName, result, "When localName is null, the method should fall back to qName");
    }

    @Test
    void whenLocalNameIsEmpty_qNameIsReturned() {
        // Given
        String localName = "";
        String qName = "qualifiedTag";
        // When
        String result = recorder.getTagName(localName, qName);
        // Then
        assertEquals(qName, result, "When localName is empty, the method should fall back to qName");
    }

    /**
     * Parameterized test that iterates over all scenarios described in the
     * JSON test case list.  The {@code name} attribute of {@code @ParameterizedTest}
     * prints the description of each case, making the test report easy to read.
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("getTagNameCases")
    void testGetTagName(String localName, String qName, String expected, String description) {
        // When
        String result = recorder.getTagName(localName, qName);
        // Then
        assertEquals(expected, result, description);
    }
}
