package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import jakarta.mail.Session;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import java.util.Collections;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getFrom_Test {

    private TestSMTPAppender appender;

    /**
     * Simple concrete subclass used only for testing the getter/setter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // return a dummy layout – not used in these tests
            return new PatternLayoutBase<Object>() {

                @Override
                public String doLayout(Object event) {
                    return toPattern;
                }

                // Required abstract method from PatternLayoutBase – must stay public
                @Override
                public Map<String, String> getDefaultConverterMap() {
                    return Collections.emptyMap();
                }
            };
        }

//         @Override
//         protected Layout<Object> makeSubjectLayout(String subjectStr) {
//             // return a dummy layout – not used in these tests
//             return new Layout<Object>() {
// 
//                 @Override
//                 public String doLayout(Object event) {
//                     return subjectStr;
//                 }
// 
//                 @Override
//                 public void start() {
//                 }
// 
//                 @Override
//                 public void stop() {
//                 }
// 
//                 @Override
//                 public boolean isStarted() {
//                     return true;
//                 }
// 
//                 @Override
//                 public String getContentType() {
//                     return "text/plain";
//                 }
// 
//                 @Override
//                 public String getFileHeader() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getFileFooter() {
//                     return null;
//                 }
// 
//                 // New methods required by the Layout interface in recent Logback versions
//                 @Override
//                 public String getPresentationHeader() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getPresentationFooter() {
//                     return null;
//                 }
//             };
//         }

//         @Override
//         protected Layout<Object> makeSubjectLayout(String subjectStr) {
//             // This overload is already defined above – kept for completeness.
//             return makeSubjectLayout(subjectStr);
//         }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for this test
        }
    }

    /**
     * Represents a single invocation of {@code setFrom}. The {@code special}
     * field is used for pseudo‑actions like {@code "START"} and {@code "STOP"}
     * that are required for the lifecycle test case.
     */
    private static class SetFromAction {

        // the argument passed to setFrom (null allowed)
        final String value;

        // "START", "STOP", or null for a normal call
        final String special;

        SetFromAction(String value) {
            this.value = value;
            this.special = null;
        }

        // Constructor for pseudo‑actions (START / STOP)
        SetFromAction(String special, boolean isMarker) {
            this.value = null;
            this.special = special;
        }

        // Convenience factory for markers
        static SetFromAction start() {
            return new SetFromAction("START", true);
        }

        static SetFromAction stop() {
            return new SetFromAction("STOP", true);
        }

        @Override
        public String toString() {
            if (special != null) {
                return special;
            }
            return "setFrom(" + value + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects if future tests
        // extend this class.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Provides arguments for the basic {@code getFrom} scenarios, including
     * empty strings and normal e‑mail addresses.
     *
     * Each {@code Arguments} consists of:
     *   - an array of {@code SetFromAction} describing the sequence of setter calls,
     *   - the expected result of {@code getFrom()} after the sequence,
     *   - a short description (used only for readability in the test name).
     */
    private static Stream<Arguments> basicGetFromProvider() {
        return Stream.of(// No setFrom call – already covered by the explicit test, but kept for completeness
        Arguments.of(new SetFromAction[0], null, "no setFrom call"), // Single setFrom with a regular address
        Arguments.of(new SetFromAction[] { new SetFromAction("john.doe@example.com") }, "john.doe@example.com", "single regular address"), // Single setFrom with empty string
        Arguments.of(new SetFromAction[] { new SetFromAction("") }, "", "empty string"), // Single setFrom with null
        Arguments.of(new SetFromAction[] { new SetFromAction((String) null) }, null, "explicit null"));
    }

    /**
     * Provides arguments for the edge‑case scenarios from the JSON payload.
     */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// Whitespace only
        Arguments.of(new SetFromAction[] { new SetFromAction("   ") }, "   ", "whitespace‑only string is stored unchanged"), // Leading/trailing spaces
        Arguments.of(new SetFromAction[] { new SetFromAction("  alice@example.com  ") }, "  alice@example.com  ", "preserve surrounding spaces"), // Very long local‑part
        Arguments.of(new SetFromAction[] { new SetFromAction("a..................................................b@example.com") }, "a..................................................b@example.com", "very long local‑part is accepted"), // Plus‑tagged address with multi‑level domain
        Arguments.of(new SetFromAction[] { new SetFromAction("user+tag@example.co.uk") }, "user+tag@example.co.uk", "plus‑tagged multi‑level domain"), // Overwrite: two successive setFrom calls
        Arguments.of(new SetFromAction[] { new SetFromAction("first@example.com"), new SetFromAction("second@example.com") }, "second@example.com", "second call overwrites first"), // Overwrite with null after a value
        Arguments.of(new SetFromAction[] { new SetFromAction("temp@example.com"), new SetFromAction((String) null) }, null, "null overwrites previous non‑null value"), // Lifecycle test: setFrom, start, stop – value should survive
        Arguments.of(new SetFromAction[] { new SetFromAction("persist@example.com"), SetFromAction.start(), SetFromAction.stop() }, "persist@example.com", "value survives start/stop lifecycle"));
    }

    @Test
    void getFrom_ReturnsNullWhenNotSet() {
        // Given: a freshly created appender (no call to setFrom)
        // When:
        String result = appender.getFrom();
        // Then:
        assertNull(result, "Expected getFrom() to return null when no value has been set");
    }

    @Test
    void getFrom_ReturnsValueAfterSetFrom() {
        // Given:
        String expected = "no-reply@example.com";
        appender.setFrom(expected);
        // When:
        String actual = appender.getFrom();
        // Then:
        assertEquals(expected, actual, "getFrom() should return the value previously set via setFrom()");
    }

    @Test
    void getFrom_ReturnsNullAfterSettingNull() {
        // Given:
        appender.setFrom("user@example.org");
        // When:
        appender.setFrom(null);
        String result = appender.getFrom();
        // Then:
        assertNull(result, "Setting a null value should make getFrom() return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicGetFromProvider")
    void getFrom_BasicScenarios(SetFromAction[] actions, String expected, String description) {
        // Apply the sequence of setFrom calls
        for (SetFromAction act : actions) {
            appender.setFrom(act.value);
        }
        // Verify the getter reflects the last state
        assertEquals(expected, appender.getFrom(), () -> "After actions " + java.util.Arrays.toString(actions) + " expected getFrom() to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCaseProvider")
    void getFrom_EdgeCases(SetFromAction[] actions, String expected, String description) {
        for (SetFromAction act : actions) {
            if ("START".equals(act.special)) {
                // Provide a minimal layout so that start() does not fail due to missing layout.
                appender.setLayout(new LayoutBase<Object>() {

                    @Override
                    public String doLayout(Object event) {
                        return "";
                    }

                    @Override
                    public String getPresentationHeader() {
                        return null;
                    }

                    @Override
                    public String getPresentationFooter() {
                        return null;
                    }
                });
                appender.start();
            } else if ("STOP".equals(act.special)) {
                appender.stop();
            } else {
                appender.setFrom(act.value);
            }
        }
        assertEquals(expected, appender.getFrom(), () -> "After actions " + java.util.Arrays.toString(actions) + " expected getFrom() to be " + expected);
    }
}