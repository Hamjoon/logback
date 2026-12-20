import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Properties;
import java.util.stream.Stream;
// import javax.mail.Session;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
// import ch.qos.logback.core.layout.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSMTPPort_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete subclass used only for testing the base‑class behaviour.
     */
//     private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /**
         * Simple {@link PatternLayoutBase} implementation that does nothing.
         */
//         private static class SimplePatternLayout extends PatternLayoutBase<Object> {

//             @Override
//             public void start() {
//                 // no‑op – we do not need any real formatting for the tests
//             }

//             @Override
//             public String doLayout(Object event) {
//                 return "";
//             }
        }

//         @Override
//         protected boolean eventMarksEndOfLife(Object eventObject) {
//             return false;
//         }

//         @Override
//         protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
//             // no‑op
//         }

//         @Override
//         protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
//             // Return a non‑null layout so that the base class does not hit NPE.
//             return new SimplePatternLayout();
//         }

//         @Override
//         protected Layout<Object> makeSubjectLayout(String subjectStr) {
//             // Return a non‑null layout for the same reason as above.
//             return new SimplePatternLayout();
//         }

//         @Override
//         protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
//             // no‑op
//         }
    }

    /**
     * Simple {@link PatternLayoutBase} implementation that does nothing.
     */
//     private static class SimplePatternLayout extends PatternLayoutBase<Object> {

//         @Override
//         public void start() {
//             // no‑op – we do not need any real formatting for the tests
//         }

//         @Override
//         public String doLayout(Object event) {
//             return "";
//         }
    }

    /**
     * Simple {@link PatternLayoutBase} implementation that does nothing.
     */
//     private static class SimplePatternLayout extends PatternLayoutBase<Object> {

        @Override
        public void start() {
            // no‑op – we do not need any real formatting for the tests
        }

        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    /* --------------------------------------------------------------
       Helper class to hold parameterised arguments together with a
       readable description.
    -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final int port;

        final String description;

        ArgumentsHolder(int port, String description) {
            this.port = port;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " (port=" + port + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // Minimal configuration required for start().
//         appender.setSMTPHost("localhost");
//         appender.setFrom("from@example.com");
//         appender.addTo("to@example.com");
//         appender.setSubject("test");
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
//             appender.stop();
        }
    }

    /* --------------------------------------------------------------
    Parameterised tests for the various port values defined in the
    JSON test specification.
    --------------------------------------------------------------
     */
//     private static Stream<ArgumentsHolder> portValuesProvider() {
//         return Stream.of(new ArgumentsHolder(25, "Standard SMTP port"), new ArgumentsHolder(0, "Zero port value"), new ArgumentsHolder(-1, "Negative port value"), new ArgumentsHolder(65535, "Maximum 16‑bit port"), new ArgumentsHolder(123456, "Port beyond typical range"), new ArgumentsHolder(1, "Minimum positive non‑zero port"), new ArgumentsHolder(65534, "Just below the maximum 16‑bit port"), new ArgumentsHolder(587, "Common submission port"), new ArgumentsHolder(465, "SMTPS port"), new ArgumentsHolder(Integer.MAX_VALUE, "Integer.MAX_VALUE"), new ArgumentsHolder(Integer.MIN_VALUE, "Integer.MIN_VALUE"));
//     }

//     @Test
//     void setSMTPPort_ShouldStoreGivenPort() {
//         int expectedPort = 587;
//         appender.setSMTPPort(expectedPort);
//         assertEquals(expectedPort, appender.getSMTPPort(), "SMTP port set via setSMTPPort should be retrievable via getSMTPPort");
//         assertEquals(expectedPort, appender.getSmtpPort(), "SMTP port set via setSMTPPort should be retrievable via getSmtpPort");
//     }

//     @Test
//     void setSMTPPort_WithZero_ShouldStoreZero() {
//         int expectedPort = 0;
//         appender.setSMTPPort(expectedPort);
//         assertEquals(expectedPort, appender.getSMTPPort(), "Zero is a valid integer value for the SMTP port");
//     }

//     @Test
//     void setSMTPPort_WithNegativeValue_ShouldStoreNegative() {
//         int expectedPort = -25;
//         appender.setSMTPPort(expectedPort);
//         assertEquals(expectedPort, appender.getSMTPPort(), "Negative values are stored as‑is; validation (if any) is performed elsewhere");
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("portValuesProvider")
//     void setSMTPPort_StoresValueCorrectly(ArgumentsHolder holder) {
//         int expectedPort = holder.port;
//         appender.setSMTPPort(expectedPort);
//         assertEquals(expectedPort, appender.getSMTPPort(), "getSMTPPort() must return the value supplied to setSMTPPort()");
//         assertEquals(expectedPort, appender.getSmtpPort(), "Alias getter getSmtpPort() must return the same value");
//     }

    /* --------------------------------------------------------------
    Repeated‑call scenario – the latest value wins.
    --------------------------------------------------------------
     */
//     @Test
//     void setSMTPPort_RepeatedCalls_LastValueIsRetained() {
//         appender.setSMTPPort(25);
//         assertEquals(25, appender.getSMTPPort());
//         appender.setSMTPPort(2525);
//         assertEquals(2525, appender.getSMTPPort(), "The most recent call to setSMTPPort should overwrite the previous value");
//     }

//     @Test
//     void setSMTPPort_MultipleSequentialCalls_FinalValueIsStored() {
//         appender.setSMTPPort(-1);
//         appender.setSMTPPort(0);
//         appender.setSMTPPort(65535);
//         assertEquals(65535, appender.getSMTPPort(), "After several updates the final port value must be stored");
//     }

    /* --------------------------------------------------------------
    Verify that setSMTPPort does NOT touch other configuration fields.
    --------------------------------------------------------------
     */
//     @Test
//     void setSMTPPort_DoesNotAffectOtherProperties() {
//         appender.setUsername("alice");
//         appender.setPassword("secret");
//         appender.setLocalhost("myhost");
//         appender.setSMTPPort(2525);
//         assertEquals("alice", appender.getUsername(), "Username must remain unchanged after setSMTPPort");
//         assertEquals("secret", appender.getPassword(), "Password must remain unchanged after setSMTPPort");
//         assertEquals("myhost", appender.getLocalhost(), "Localhost must remain unchanged after setSMTPPort");
//     }

    /* --------------------------------------------------------------
    Verify that the port value propagates to the JavaMail Session
    after the appender is started.
    --------------------------------------------------------------
     */
//     @Test
//     void setSMTPPort_PropagatesToJavaMailProperties_OnStart() throws Exception {
//         int port = 2525;
//         appender.setSMTPPort(port);
//         // creates the Session
//         appender.start();
//         Field sessionField = SMTPAppenderBase.class.getDeclaredField("session");
//         sessionField.setAccessible(true);
//         Session session = (Session) sessionField.get(appender);
//         assertNotNull(session, "Session should be created after start()");
//         Properties props = session.getProperties();
//         String propValue = props.getProperty(SMTPAppenderBase.MAIL_SMTP_PORT_PK);
//         assertEquals(String.valueOf(port), propValue, "JavaMail property '" + SMTPAppenderBase.MAIL_SMTP_PORT_PK + "' must reflect the port set via setSMTPPort");
//     }
}