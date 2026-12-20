/* -------------------------------------------------------------------------
 * Stub implementations for the missing JavaMail classes.
 * They provide just enough functionality for the SMTPAppenderBase test.
 * -------------------------------------------------------------------------
 */
package javax.mail;

import java.util.Properties;

/**
 * Very small stub of {@code javax.mail.Session}.
 */
public class Session {
    private final Properties properties;

    private Session(Properties properties) {
        this.properties = properties;
    }

    public static Session getInstance(Properties properties) {
        return new Session(properties);
    }

    public Properties getProperties() {
        return properties;
    }
}

/* -------------------------------------------------------------------------
 * Stub implementation of {@code javax.mail.internet.MimeMessage}.
 * -------------------------------------------------------------------------
 */
package javax.mail.internet;

import javax.mail.Session;

/**
 * Minimal stub of {@code javax.mail.internet.MimeMessage}.
 * Only the methods used by {@code SMTPAppenderBase.updateMimeMsg} are provided.
 */
public class MimeMessage {
    private final Session session;
    private String subject;
    private Object content;

    public MimeMessage(Session session) {
        this.session = session;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getSubject() {
        return subject;
    }

    /**
     * Used by {@code SMTPAppenderBase.updateMimeMsg} – the second argument
     * (the MIME type) is ignored in this stub.
     */
    public void setContent(Object content, String mimeType) {
        this.content = content;
    }

    /**
     * Fallback method – some code paths call the single‑argument version.
     */
    public void setContent(Object content) {
        this.content = content;
    }

    public Object getContent() {
        return content;
    }

    /**
     * No‑op placeholder for {@code MimeMessage.saveChanges()}.
     */
    public void saveChanges() {
        // nothing to do in the stub
    }
}

/* -------------------------------------------------------------------------
 * The actual test class, now compiling against the stubs above.
 * -------------------------------------------------------------------------
 */
package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_STest {

    /**
     * A tiny concrete subclass that simply exposes the protected {@code updateMimeMsg}
     * method for testing.
     */
    private static class TestAppender extends SMTPAppenderBase<String> {

        // expose the protected method
        void invokeUpdateMimeMsg(javax.mail.internet.MimeMessage mimeMsg,
                                 CyclicBuffer<String> cb,
                                 String lastEvent) {
            super.updateMimeMsg(mimeMsg, cb, lastEvent);
        }

        // -----------------------------------------------------------------
        // Required abstract members from SMTPAppenderBase
        // -----------------------------------------------------------------
        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we never use the returned layout.
            return null;
        }

        // -----------------------------------------------------------------
        // Required abstract members from AppenderBase
        // -----------------------------------------------------------------
        @Override
        protected void append(String eventObject) {
            // not used in this test
        }
    }

    /**
     * A very small layout that simply prefixes the event string.
     */
    private static class SimpleLayout extends PatternLayoutBase<String> implements Layout<String> {

        @Override
        public String doLayout(String event) {
            return "formatted:" + event + System.lineSeparator();
        }

        @Override
        public void start() {
            // nothing to initialise
        }

        @Override
        public void stop() {
            // nothing to clean up
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No converters are needed for this simple layout.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the appender with a layout and a fixed subject
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();
        SimpleLayout layout = new SimpleLayout();
        layout.start();                     // required by the contract
        appender.setLayout(layout);
        appender.setSubject("TestSubject");
        appender.start();                   // initialise internal state

        // -----------------------------------------------------------------
        // 2. Build a MimeMessage that will be populated by updateMimeMsg
        // -----------------------------------------------------------------
        javax.mail.Session session = javax.mail.Session.getInstance(new Properties());
        javax.mail.internet.MimeMessage mimeMsg = new javax.mail.internet.MimeMessage(session);

        // -----------------------------------------------------------------
        // 3. Create a CyclicBuffer with a few events
        // -----------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("event1");
        buffer.add("event2");
        buffer.add("event3");               // this will also be the lastEvent

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        appender.invokeUpdateMimeMsg(mimeMsg, buffer, "event3");

        // -----------------------------------------------------------------
        // 5. Verify that the subject was set
        // -----------------------------------------------------------------
        assertEquals("TestSubject", mimeMsg.getSubject());

        // -----------------------------------------------------------------
        // 6. Verify that the content of the message is the concatenation of
        //    the layout output for each buffered event (in order)
        // -----------------------------------------------------------------
        String expectedContent = ""
                + layout.doLayout("event1")
                + layout.doLayout("event2")
                + layout.doLayout("event3");

        Object contentObj = mimeMsg.getContent();
        assertTrue("MimeMessage content should be a String", contentObj instanceof String);
        assertEquals(expectedContent, contentObj);
    }
}
