package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSubject_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete test implementation of the abstract class
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for the purpose of these tests
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for getSubject tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for getSubject tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for the purpose of these tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        appender = null;
    }

    @Test
    void getSubject_ShouldReturnNull_WhenNotSet() {
        // No subject has been supplied yet – the default should be null.
        assertNull(appender.getSubject(), "Subject should be null before any call to setSubject()");
    }

    @Test
    void getSubject_ShouldReturnValue_AfterSetSubject() {
        String expected = "Build completed successfully";
        appender.setSubject(expected);
        assertEquals(expected, appender.getSubject(), "getSubject() must return the exact string supplied to setSubject()");
    }

    @Test
    void getSubject_ShouldReturnNull_AfterSettingNull() {
        appender.setSubject("temporary");
        appender.setSubject(null);
        assertNull(appender.getSubject(), "Setting a null subject should make getSubject() return null");
    }

    /* -------------------------------------------------------------
     *  Group: Set subject to an empty string
     * ------------------------------------------------------------- */
    @Test
    void getSubject_ShouldReturnEmptyString_AfterSetEmptySubject() {
        String expected = "";
        appender.setSubject(expected);
        assertEquals(expected, appender.getSubject(), "An empty string is a valid subject; getSubject() should return it unchanged");
    }

    /* -------------------------------------------------------------
     *  Group: Set subject to null after a non‑null value
     * ------------------------------------------------------------- */
    @Test
    void getSubject_ShouldReturnNull_AfterSettingNullFollowingNonNull() {
        // First set a non‑null value
        appender.setSubject("Temporary subject");
        // Then clear it
        appender.setSubject(null);
        assertNull(appender.getSubject(), "Setting a null subject should reset the internal field to null");
    }

    /* -------------------------------------------------------------
     *  Group: Subject remains unchanged after lifecycle operations
     * ------------------------------------------------------------- */
    @Test
    void getSubject_ShouldRemainUnchanged_AfterStartAndStop() {
        String expected = "Lifecycle test";
        appender.setSubject(expected);
        // Invoke lifecycle methods – they should not tamper with the subject.
        appender.start();
        appender.stop();
        assertEquals(expected, appender.getSubject(), "Subject must stay unchanged after start() and stop() calls");
    }
}
