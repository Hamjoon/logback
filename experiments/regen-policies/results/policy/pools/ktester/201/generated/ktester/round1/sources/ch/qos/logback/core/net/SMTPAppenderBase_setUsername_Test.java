package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.net.SMTPAppenderBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Map;
import java.util.Collections;
import java.util.function.Supplier;
import ch.qos.logback.core.pattern.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setUsername_Test {

    /**
     * Concrete instance used in the tests.
     */
    private SMTPAppenderBase<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        appender = new SMTPAppenderBase<Object>() {

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // Not relevant for the setUsername test.
                return false;
            }

            @Override
            protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
                // No buffering needed for this test.
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
                // Return a dummy layout; its behaviour is irrelevant here.
                return new PatternLayoutBase<Object>() {

                    @Override
                    public String doLayout(Object event) {
                        return toPattern;
                    }

                    /**
                     * In newer Logback versions {@code getDefaultConverterMap} is
                     * {@code public}.  We keep the same visibility to satisfy the
                     * compiler.
                     */
                    @Override
                    public Map<String, String> getDefaultConverterMap() {
                        // No converters are needed for the test.
                        return Collections.emptyMap();
                    }

                    /**
                     * Newer Logback versions also require a supplier‑based map.
                     */
                    @Override
                    public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                        return Collections.emptyMap();
                    }
                };
            }

            @Override
            protected Layout<Object> makeSubjectLayout(String subjectStr) {
                // Return a dummy layout; its behaviour is irrelevant here.
//                 return new Layout<Object>() {

                    @Override
                    public String doLayout(Object event) {
                        return subjectStr;
                    }

                    @Override
                    public void start() {
                        // no‑op
                    }

                    @Override
                    public void stop() {
                        // no‑op
                    }

                    @Override
                    public boolean isStarted() {
                        return true;
                    }

                    @Override
                    public String getContentType() {
                        // Simple content type for the test.
                        return "text/plain";
                    }

                    @Override
                    public String getFileHeader() {
                        return null;
                    }

                    @Override
                    public String getFileFooter() {
                        return null;
                    }

                    @Override
                    public String getPresentationHeader() {
                        return null;
                    }

                    @Override
                    public String getPresentationFooter() {
                        return null;
                    }
                };
            }

            @Override
            protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
                // No actual appending needed for this test.
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the appender if it was started.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Generates a string consisting of {@code ch} repeated {@code count} times.
     */
    private static String repeat(char ch, int count) {
        return new String(new char[count]).replace('\0', ch);
    }

    /**
     * Supplies the typical non‑empty, empty, whitespace, special‑char and Unicode cases.
     */
    private static Stream<Arguments> simpleUsernameProvider() {
        return Stream.of(Arguments.of("alice@example.com", "alice@example.com", "Assign a normal e‑mail address."), Arguments.of("", "", "Empty string must be stored verbatim."), Arguments.of("   ", "   ", "Whitespace only should be kept as‑is."), Arguments.of("!#$%&'*+/=?^_`{|}~@example.com", "!#$%&'*+/=?^_`{|}~@example.com", "Special characters must be preserved."), Arguments.of("用户@例子.测试", "用户@例子.测试", "Unicode characters should be accepted unchanged."));
    }

    /**
     * Supplies the very‑long string cases (10 000 and 20 000 characters).
     */
    private static Stream<Arguments> longUsernameProvider() {
        return Stream.of(Arguments.of(repeat('u', 10_000), repeat('u', 10_000), "Very long (10 000‑char) username must not be truncated."), Arguments.of(repeat('a', 20_000), repeat('a', 20_000), "Extremely long (20 000‑char) username must be stored correctly."));
    }

    /**
     * Supplies the control‑character case (newline and tab).
     */
    private static Stream<Arguments> controlCharProvider() {
        return Stream.of(Arguments.of("line1\nline2\tuser@example.com", "line1\nline2\tuser@example.com", "Control characters (newline, tab) must be preserved."));
    }

    @Test
    void setUsername_assignsValueCorrectly() {
        // GIVEN
        final String expectedUsername = "testUser@example.com";
        // WHEN
        appender.setUsername(expectedUsername);
        // THEN
        assertEquals(expectedUsername, appender.getUsername(), "The username set via setUsername should be returned by getUsername");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("simpleUsernameProvider")
    void setUsername_simpleValues(String input, String expected, String description) {
        // GIVEN – input value supplied by the test data
        // WHEN
        appender.setUsername(input);
        // THEN
        assertEquals(expected, appender.getUsername(), "The getter must return exactly the value passed to setUsername.");
    }

    @Test
    void setUsername_nullValue() {
        // GIVEN
        // ensure a previous value exists
        appender.setUsername("initial");
        // WHEN
        appender.setUsername(null);
        // THEN
        assertNull(appender.getUsername(), "Passing null should clear the username field without throwing.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("longUsernameProvider")
    void setUsername_longStrings(String input, String expected, String description) {
        // GIVEN – a very long string
        // WHEN
        appender.setUsername(input);
        // THEN
        assertEquals(expected, appender.getUsername(), "Long strings must be stored without truncation.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("controlCharProvider")
    void setUsername_controlCharacters(String input, String expected, String description) {
        // GIVEN – string containing newline and tab
        // WHEN
        appender.setUsername(input);
        // THEN
        assertEquals(expected, appender.getUsername(), "Control characters should be retained exactly.");
    }

    @Test
    void setUsername_multipleSuccessiveCalls() {
        // GIVEN two distinct usernames
        String first = "first@example.com";
        String second = "second@example.com";
        // WHEN
        appender.setUsername(first);
        appender.setUsername(second);
        // THEN
        assertEquals(second, appender.getUsername(), "The last call must overwrite any previous value.");
    }

    @Test
    void setUsername_idempotentSameValue() {
        // GIVEN
        String value = "repeat@example.com";
        // WHEN
        appender.setUsername(value);
        // same value again
        appender.setUsername(value);
        // THEN
        assertEquals(value, appender.getUsername(), "Setting the same value twice must leave the stored value unchanged.");
    }

    @Test
    void setUsername_independenceFromOtherFields() {
        // GIVEN other mutable fields set to known values
        appender.setPassword("secret");
        appender.setLocalhost("myhost.local");
        appender.setAsynchronousSending(false);
        // WHEN
        appender.setUsername("bob@example.com");
        // THEN – only username changes
        assertEquals("bob@example.com", appender.getUsername(), "Username must be set correctly.");
        assertEquals("secret", appender.getPassword(), "Password must remain untouched.");
        assertEquals("myhost.local", appender.getLocalhost(), "Localhost must remain untouched.");
        assertFalse(appender.isAsynchronousSending(), "Asynchronous flag must remain as previously set.");
    }

    @Test
    void setUsername_doesNotAffectOtherMutableFieldsWhenSetLater() {
        // GIVEN fields set before calling setUsername
        appender.setPassword("secret");
        appender.setLocalhost("myhost.local");
        appender.setAsynchronousSending(false);
        // WHEN setUsername is invoked
        appender.setUsername("newuser@example.com");
        // THEN verify all other fields are unchanged
        assertEquals("newuser@example.com", appender.getUsername(), "Username must be stored correctly.");
        assertEquals("secret", appender.getPassword(), "Password must stay unchanged.");
        assertEquals("myhost.local", appender.getLocalhost(), "Localhost must stay unchanged.");
        assertFalse(appender.isAsynchronousSending(), "Asynchronous flag must stay unchanged.");
    }

    @Test
    void setUsername_persistsAfterStartStopLifecycle() {
        // GIVEN a minimal configuration that allows start() to execute without
        // throwing an exception.  Only the SMTP host is required for the base
        // implementation; other fields are left at defaults.
        appender.setSMTPHost("localhost");
        appender.setUsername("lifecycle@example.com");
        // WHEN start is called, then username is changed, then stop.
        try {
            // may be a no‑op if conditions are not met
            appender.start();
        } catch (Exception e) {
            fail("Calling start() should not throw for this test configuration", e);
        }
        appender.setUsername("changed@example.com");
        try {
            // stop should be safe even if start did nothing
            appender.stop();
        } catch (Exception e) {
            fail("Calling stop() should not throw for this test configuration", e);
        }
        // THEN the last value set must be retained.
        assertEquals("changed@example.com", appender.getUsername(), "Username should retain the last value after start/stop lifecycle.");
    }
}