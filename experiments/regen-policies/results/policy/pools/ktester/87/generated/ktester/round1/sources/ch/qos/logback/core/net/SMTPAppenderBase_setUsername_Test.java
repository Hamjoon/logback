package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import java.util.Properties;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Map;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setUsername_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for exercising the {@code setUsername} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // No life‑cycle handling needed for this test.
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No buffer filling needed for this test.
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout – the actual layout is irrelevant for the test.
            return new PatternLayoutBase<Object>() {

                @Override
                public String doLayout(Object event) {
                    return toPattern;
                }

                // Required abstract method from PatternLayoutBase
                @Override
                public Map<String, String> getDefaultConverterMap() {
                    // An empty map is sufficient for the test scenario.
                    return Collections.emptyMap();
                }
            };
        }

//         @Override
//         protected Layout<Object> makeSubjectLayout(String subjectStr) {
//             // Return a dummy layout – the actual layout is irrelevant for the test.
//             return new Layout<Object>() {
// 
//                 @Override
//                 public String doLayout(Object event) {
//                     return subjectStr;
//                 }
// 
//                 @Override
//                 public void start() {
//                     // No-op
//                 }
// 
//                 @Override
//                 public void stop() {
//                     // No-op
//                 }
// 
//                 @Override
//                 public boolean isStarted() {
//                     return true;
//                 }
// 
//                 // Required abstract methods from Layout
//                 @Override
//                 public String getContentType() {
//                     // Plain text is adequate for the test.
//                     return "text/plain";
//                 }
// 
//                 @Override
//                 public String getFileHeader() {
//                     // No header needed for the test.
//                     return null;
//                 }
// 
//                 @Override
//                 public String getFileFooter() {
//                     // No footer needed for the test.
//                     return null;
//                 }
// 
//                 @Override
//                 public String getPresentationHeader() {
//                     // Not needed for the test.
//                     return null;
//                 }
// 
//                 @Override
//                 public String getPresentationFooter() {
//                     // Not needed for the test.
//                     return null;
//                 }
//             };
//         }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No actual appending required for this test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSMTPAppender();
        // Initialise a minimal Session object because the base class expects it
        // when start() is eventually called (not needed for setUsername, but it
        // keeps the object in a consistent state).
        Properties props = new Properties();
        props.put(SMTPAppenderBase.MAIL_SMTP_HOST_PK, "localhost");
        Session session = Session.getInstance(props);
        appender.session = session;
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender if it was started – safe even if start()
        // was never invoked.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Supplies the test data extracted from the supplied JSON description.
     */
    private static Stream<Arguments> usernameProvider() {
        return Stream.of(// regular non‑empty username
        Arguments.of("user1", "user1"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // relatively long username
        Arguments.of("aVeryLongUsername_", "aVeryLongUsername_"), // whitespace‑only string
        Arguments.of("    ", "    "), // special characters
        Arguments.of("!@#$%^&*()_+|~=`{}[]:\";'<>?,./", "!@#$%^&*()_+|~=`{}[]:\";'<>?,./"), // Unicode characters
        Arguments.of("用户", "用户"), // newline and carriage‑return characters
        Arguments.of("line1\nline2\r\nline3", "line1\nline2\r\nline3"), // leading and trailing spaces (should be preserved)
        Arguments.of("  trimmedUser  ", "  trimmedUser  "));
    }

    @Test
    void setUsername_shouldStoreProvidedValue() {
        // GIVEN
        String expectedUser = "testUser";
        // WHEN
        appender.setUsername(expectedUser);
        // THEN
        assertEquals(expectedUser, appender.getUsername(), "The username stored by setUsername should be returned by getUsername");
    }

    @Test
    void setUsername_shouldAcceptNullValue() {
        // GIVEN
        String expectedUser = null;
        // WHEN
        appender.setUsername(expectedUser);
        // THEN
        assertNull(appender.getUsername(), "getUsername should return null when setUsername is called with null");
    }

    /**
     * Parameterized test that covers the majority of the JSON‑defined cases.
     *
     * <p>Each argument consists of the username to set and the expected value
     * returned by {@link SMTPAppenderBase#getUsername()} afterwards.</p>
     */
    @ParameterizedTest(name = "[{index}] setUsername(''{0}'') → expected ''{1}''")
    @MethodSource("usernameProvider")
    void setUsername_variousInputs_shouldStoreExactValue(String inputUsername, String expectedUsername) {
        // WHEN
        appender.setUsername(inputUsername);
        // THEN
        assertEquals(expectedUsername, appender.getUsername(), () -> "Expected getUsername() to return the exact value that was set.");
    }

    /**
     * Specific test for the scenario where {@code setUsername} is called
     * multiple times. The last call must overwrite the previous value.
     */
    @Test
    void setUsername_multipleCalls_lastValueWins() {
        // GIVEN two distinct usernames
        String first = "firstUser";
        String second = "secondUser";
        // WHEN called sequentially
        appender.setUsername(first);
        appender.setUsername(second);
        // THEN the getter should reflect the most recent value
        assertEquals(second, appender.getUsername(), "The username should be overwritten by the second call to setUsername.");
    }
}