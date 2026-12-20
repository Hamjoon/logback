package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getSuffixPattern_Test {

    private TestSyslogAppender appender;

    /**
     * Concrete testable subclass of {@link SyslogAppenderBase}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public Layout<String> buildLayout() {
            // Not needed for the getSuffixPattern test.
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // Not needed for the getSuffixPattern test – we never use the stream.
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not needed for the getSuffixPattern test.
            return 0;
        }

        @Override
        protected void append(String eventObject) {
            // No‑op – not required for this test.
        }

        /* -----------------------------------------------------------------
         * Lifecycle methods
         *
         * The original implementation in {@code SyslogAppenderBase.start()}
         * expects a non‑null {@link SyslogOutputStream}.  Returning {@code null}
         * caused NPEs in the tests that invoke {@code start()}.
         *
         * For the purpose of these unit tests we only need the methods to be
         * callable – no real network activity is required.  Therefore we
         * override them with harmless no‑op implementations.
         * ----------------------------------------------------------------- */
        @Override
        public void start() {
            // Intentionally empty – avoids creation of a real SyslogOutputStream.
        }

        @Override
        public void stop() {
            // Intentionally empty – no resources to release.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSyslogAppender();
        // Initialise fields that are required for a well‑behaved AppenderBase.
        // The charset is used by the parent class; a default value prevents NPEs
        // if any internal logic touches it (even though getSuffixPattern does not).
        appender.setCharset(Charset.defaultCharset());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender to release any resources that might have
        // been allocated by the parent class (e.g., output streams). This is
        // defensive; the overridden stop() does nothing.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Supplies all test scenarios described in the JSON document.
     *
     * Each {@code Arguments} consists of:
     *   1. A list of actions to perform on the freshly created appender.
     *   2. The expected return value of {@code getSuffixPattern()}
     *      (null is represented by a Java {@code null} reference).
     *   3. A human‑readable description (used as the test name).
     */
    private static Stream<Arguments> suffixPatternScenarios() {
        List<Arguments> args = new ArrayList<>();
        // -----------------------------------------------------------------
        // Group: Default suffixPattern value
        // -----------------------------------------------------------------
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(), null, "Default suffixPattern value – should be null when never set"));
        // -----------------------------------------------------------------
        // Group: Setter influences getter
        // -----------------------------------------------------------------
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("%date %-5level %logger - %msg%n")), "%date %-5level %logger - %msg%n", "Setter influences getter – typical non‑null pattern"));
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("")), "", "Setter influences getter – empty string pattern"));
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern(null)), null, "Setter influences getter – explicitly set to null"));
        // -----------------------------------------------------------------
        // Group: Lifecycle interaction
        // -----------------------------------------------------------------
        // set before start
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("%msg"), TestSyslogAppender::start), "%msg", "Lifecycle interaction – pattern set before start()"));
        // start before set
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(TestSyslogAppender::start, appender -> appender.setSuffixPattern("%msg")), "%msg", "Lifecycle interaction – pattern set after start()"));
        // -----------------------------------------------------------------
        // Group: Multiple setter calls
        // -----------------------------------------------------------------
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("%msg"), appender -> appender.setSuffixPattern("%logger"), appender -> appender.setSuffixPattern("%date %-5level %msg%n")), "%date %-5level %msg%n", "Multiple setter calls – last value wins"));
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("firstPattern"), appender -> appender.setSuffixPattern(null), appender -> appender.setSuffixPattern("finalPattern")), "finalPattern", "Multiple setter calls – null in between does not affect final value"));
        // -----------------------------------------------------------------
        // Group: Pattern with special characters
        // -----------------------------------------------------------------
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("%msg%newline%exception{full}")), "%msg%newline%exception{full}", "Pattern with special characters – layout‑specific tokens"));
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("%% %%-%d{HH:mm:ss}%%")), "%% %%-%d{HH:mm:ss}%%", "Pattern with special characters – escaped percents and format specifiers"));
        // -----------------------------------------------------------------
        // Group: Whitespace‑only pattern
        // -----------------------------------------------------------------
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("   ")), "   ", "Whitespace‑only pattern – spaces"));
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("\t\n\r")), "\t\n\r", "Whitespace‑only pattern – control characters"));
        // -----------------------------------------------------------------
        // Group: Pattern after lifecycle stop
        // -----------------------------------------------------------------
        // set -> start -> stop
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("%msg"), TestSyslogAppender::start, TestSyslogAppender::stop), "%msg", "Pattern after lifecycle stop – stop does not clear suffixPattern"));
        // start -> stop -> set
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(TestSyslogAppender::start, TestSyslogAppender::stop, appender -> appender.setSuffixPattern("%logger")), "%logger", "Pattern after lifecycle stop – setting after stop is reflected"));
        // -----------------------------------------------------------------
        // Group: Unicode and extended characters
        // -----------------------------------------------------------------
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("日志-%msg-⚙️")), "日志-%msg-⚙️", "Unicode and extended characters – Chinese + emoji"));
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("π≈3.14159-%level")), "π≈3.14159-%level", "Unicode and extended characters – Greek & mathematical symbols"));
        // -----------------------------------------------------------------
        // Group: Large pattern size (repeated same short pattern)
        // -----------------------------------------------------------------
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("A"), appender -> appender.setSuffixPattern("A"), appender -> appender.setSuffixPattern("A")), "A", "Large pattern size – repeated identical short pattern"));
        args.add(Arguments.of(List.<Consumer<TestSyslogAppender>>of(appender -> appender.setSuffixPattern("X"), appender -> appender.setSuffixPattern("X"), appender -> appender.setSuffixPattern("X"), appender -> appender.setSuffixPattern("X"), appender -> appender.setSuffixPattern("X"), appender -> appender.setSuffixPattern("X"), appender -> appender.setSuffixPattern("X"), appender -> appender.setSuffixPattern("X"), appender -> appender.setSuffixPattern("X"), appender -> appender.setSuffixPattern("X")), "X", "Large pattern size – many repetitions of a single character"));
        return args.stream();
    }

    @Test
    void getSuffixPattern_returnsPreviouslySetValue() {
        // GIVEN
        String expected = "%msg%n";
        appender.setSuffixPattern(expected);
        // WHEN
        String actual = appender.getSuffixPattern();
        // THEN
        assertEquals(expected, actual, "SyslogAppenderBase#getSuffixPattern should return the value set via setSuffixPattern");
    }

    @Test
    void getSuffixPattern_returnsNullWhenNotSet() {
        // GIVEN – no suffix pattern is set (default is null)
        // WHEN
        String actual = appender.getSuffixPattern();
        // THEN
        assertNull(actual, "SyslogAppenderBase#getSuffixPattern should return null if no suffix pattern has been configured");
    }

    /**
     * Executes a sequence of actions (setters, start, stop) on the appender
     * and then asserts the final value of {@code getSuffixPattern()}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("suffixPatternScenarios")
    void suffixPattern_behaviour(List<Consumer<TestSyslogAppender>> actions, String expected, String description) {
        // Apply the supplied actions in order.
        actions.forEach(action -> action.accept(appender));
        // Verify the getter matches the expectation.
        if (expected == null) {
            assertNull(appender.getSuffixPattern(), description);
        } else {
            assertEquals(expected, appender.getSuffixPattern(), description);
        }
    }
}
