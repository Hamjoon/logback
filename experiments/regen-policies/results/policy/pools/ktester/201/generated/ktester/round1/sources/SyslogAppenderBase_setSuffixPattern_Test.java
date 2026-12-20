package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import ch.qos.logback.core.Layout;
import java.util.stream.Stream;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setSuffixPattern_Test {

    private SyslogAppenderBase<String> appender;

    @Mock
    Layout<String> // Mockito mock – satisfies start() pre‑conditions
    dummyLayout;

    /**
     * Concrete implementation of the abstract {@link SyslogAppenderBase}
     *  used exclusively for testing {@code setSuffixPattern}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public Layout<String> buildLayout() {
            // not required for these tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // not required for these tests
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // dummy implementation
            return 0;
        }
    }

    /**
     * Simple DTO that mirrors a test case from the JSON description.
     */
    private static class SuffixPatternCase {

        // values passed to setSuffixPattern in order
        final List<String> inputs;

        // value that should be returned by getSuffixPattern()
        final String expected;

        // human‑readable description for the test display name
        final String description;

        SuffixPatternCase(List<String> inputs, String expected, String description) {
            this.inputs = inputs;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental reuse.
        appender = null;
    }

    /**
     * Supplies all basic‑functionality cases (including the multi‑call scenario).
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        List<SuffixPatternCase> cases = new ArrayList<>();
        // 1. typical non‑empty pattern
        cases.add(new SuffixPatternCase(Collections.singletonList("mySuffixPattern"), "mySuffixPattern", "Typical non‑empty pattern"));
        // 2. empty string
        cases.add(new SuffixPatternCase(Collections.singletonList(""), "", "Empty string should be stored unchanged"));
        // 3. null value
        cases.add(new SuffixPatternCase(Collections.singletonList(null), null, "Null suffix pattern should be accepted"));
        // 4. leading/trailing spaces
        cases.add(new SuffixPatternCase(Collections.singletonList("   leading and trailing spaces   "), "   leading and trailing spaces   ", "Whitespace must be preserved"));
        // 5. Unicode / special characters
        cases.add(new SuffixPatternCase(Collections.singletonList("特殊字符-ß-Ω-😀"), "特殊字符-ß-Ω-😀", "Unicode and emoji characters must survive unchanged"));
        // 6. single‑character pattern
        cases.add(new SuffixPatternCase(Collections.singletonList("a"), "a", "Single‑character pattern"));
        // 7. multiple calls – second value overwrites the first
        cases.add(new SuffixPatternCase(List.of("a", "b"), "b", "Second call overwrites the first"));
        // 8. very long pattern (10 000 characters) – no length restriction
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        String longPattern = sb.toString();
        cases.add(new SuffixPatternCase(Collections.singletonList(longPattern), longPattern, "Very long pattern (10 000 chars)"));
        // Convert to JUnit Arguments, using the description as the display name.
        return cases.stream().map(c -> Arguments.of(c.inputs, c.expected, c.description));
    }

    @Test
    void shouldStoreProvidedSuffixPattern() {
        // given
        String expectedPattern = "%msg%n";
        // when
        appender.setSuffixPattern(expectedPattern);
        // then
        assertEquals(expectedPattern, appender.getSuffixPattern(), "The suffix pattern set via setSuffixPattern should be returned by getSuffixPattern");
    }

    @Test
    void shouldAllowNullSuffixPattern() {
        // given
        String expectedPattern = null;
        // when
        appender.setSuffixPattern(expectedPattern);
        // then
        assertNull(appender.getSuffixPattern(), "When a null suffix pattern is set, getSuffixPattern should return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicFunctionalityProvider")
    void shouldStoreSuffixPatternCorrectly(List<String> inputs, String expected, String _description) {
        // Apply each input in the order supplied (covers the multi‑call case).
        for (String value : inputs) {
            appender.setSuffixPattern(value);
        }
        // Verify that the getter returns the expected final value.
        assertEquals(expected, appender.getSuffixPattern(), "After setSuffixPattern calls, getSuffixPattern should return the last value supplied");
    }

    @Test
    void startShouldNotAlterSuffixPattern() {
        // given
        String pattern = "patternBeforeStart";
        appender.setSuffixPattern(pattern);
        // start() in AppenderBase checks for a non‑null layout.
        appender.setLayout(dummyLayout);
        // when
        appender.start();
        // then
        assertEquals(pattern, appender.getSuffixPattern(), "Calling start() must not modify the stored suffixPattern");
    }

    @Test
    void stopShouldNotAlterSuffixPattern() {
        // given
        String pattern = "patternBeforeStop";
        appender.setSuffixPattern(pattern);
        // stop() may also rely on layout – set it to be safe.
        appender.setLayout(dummyLayout);
        // when
        appender.stop();
        // then
        assertEquals(pattern, appender.getSuffixPattern(), "Calling stop() must not modify the stored suffixPattern");
    }
}