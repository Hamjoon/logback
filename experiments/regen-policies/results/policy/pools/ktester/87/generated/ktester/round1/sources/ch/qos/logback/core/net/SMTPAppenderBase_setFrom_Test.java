package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Map;
import java.util.Collections;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.LayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setFrom_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // No life‑cycle handling needed for this test.
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No buffer filling needed for this test.
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout – its behaviour is irrelevant for the test.
            return new PatternLayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return toPattern;
                }

                @Override
                public Map<String, String> getDefaultConverterMap() {
                    // No converters are required for the dummy implementation.
                    return Collections.emptyMap();
                }
            };
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Return a dummy layout – its behaviour is irrelevant for the test.
            return new LayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return subjectStr;
                }
            };
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No actual appending needed for this test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // The base class expects start() to be called before use in a real scenario,
        // but for the purpose of testing setFrom / getFrom it is not mandatory.
        // Still, calling start() makes the object behave like a normal appender.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the test data for {@link #setFromHandlesVariousInputs(String, String)}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideFromValues() {
        return Stream.of(// Empty string – should be stored as‑is.
        Arguments.of("", ""), // Whitespace‑preserving case.
        Arguments.of("  user@example.com  ", "  user@example.com  "));
    }

    @Test
    void setFromShouldStoreProvidedValue() {
        // given
        String expectedFrom = "tester@example.com";
        // when
        appender.setFrom(expectedFrom);
        // then
        assertEquals(expectedFrom, appender.getFrom(), "The value set via setFrom should be returned by getFrom");
    }

    @Test
    void setFromShouldAcceptNull() {
        // given
        String nullFrom = null;
        // when
        appender.setFrom(nullFrom);
        // then
        assertNull(appender.getFrom(), "getFrom should return null when setFrom is called with null");
    }

    /**
     * Parameterized test covering edge‑case inputs defined in the JSON test data:
     * <ul>
     *   <li>empty string</li>
     *   <li>string with surrounding whitespace</li>
     * </ul>
     * The method under test must store the value verbatim – no trimming or defaulting.
     */
    @ParameterizedTest(name = "[{index}] setFrom(''{0}'') → getFrom() = ''{1}''")
    @MethodSource("provideFromValues")
    void setFromHandlesVariousInputs(String input, String expected) {
        // when
        appender.setFrom(input);
        // then
        assertEquals(expected, appender.getFrom(), () -> "Expected getFrom() to return the exact value that was set");
    }
}
