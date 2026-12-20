package ch.qos.logback.core.net;

import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import java.util.Collections;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSubject_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for the purpose of these tests.
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout – not used in the getSubject tests.
            return new PatternLayoutBase<Object>() {

                @Override
                public String doLayout(Object event) {
                    return toPattern;
                }

                /**
                 * Required abstract method from {@link PatternLayoutBase}.
                 */
                @Override
                public Map<String, String> getDefaultConverterMap() {
                    // No converters are needed for the test.
                    return Collections.emptyMap();
                }
            };
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Return a dummy layout – not used in the getSubject tests.
            return new Layout<Object>() {

                @Override
                public String doLayout(Object event) {
                    return subjectStr;
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }

                @Override
                public boolean isStarted() {
                    return true;
                }

                @Override
                public void setContext(ch.qos.logback.core.Context context) {
                }

                @Override
                public ch.qos.logback.core.Context getContext() {
                    return null;
                }

                @Override
                public void addError(String msg) {
                }

                @Override
                public void addError(String msg, Throwable ex) {
                }

                @Override
                public void addInfo(String msg) {
                }

                @Override
                public void addInfo(String msg, Throwable ex) {
                }

                @Override
                public void addWarn(String msg) {
                }

                @Override
                public void addWarn(String msg, Throwable ex) {
                }

                @Override
                public void addStatus(Status status) {
                }

                /**
                 * Required abstract method from {@link Layout}.
                 */
                @Override
                public String getContentType() {
                    // Simple content type suitable for tests.
                    return "text/plain";
                }

                // The Layout interface also defines file‑ and presentation‑header/footer methods.
                // For the purposes of these unit tests they can return {@code null}.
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
            // No‑op for the purpose of these tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case future tests add
        // behaviour that starts background threads.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("getSubject() returns null when no subject has been set")
    void getSubjectReturnsNullInitially() {
        // The default value of subjectStr is null.
        assertNull(appender.getSubject(), "Expected getSubject() to return null before any subject is set");
    }

    @Test
    @DisplayName("getSubject() returns the value set via setSubject(String)")
    void getSubjectReturnsValueAfterSet() {
        String expected = "Test Subject";
        appender.setSubject(expected);
        assertEquals(expected, appender.getSubject(), "getSubject() should return the value previously set with setSubject()");
    }

    @Test
    @DisplayName("setSubject(null) results in getSubject() returning null")
    void setSubjectToNull() {
        appender.setSubject(null);
        assertNull(appender.getSubject(), "After setting a null subject, getSubject() should return null");
    }
}
