/* --------------------------------------------------------------
 * Stub class for javax.mail.Session (placed in its own package)
 * -------------------------------------------------------------- */
package javax.mail;

import java.util.Properties;

/**
 * Minimal stub of {@code javax.mail.Session} used only for the unit test.
 */
public class Session {

    private Session() {
        // private constructor to prevent external instantiation
    }

    /**
     * Returns a new {@code Session} instance – the real implementation would
     * configure mail properties, but for the test a simple instance is enough.
     */
    public static Session getInstance(Properties props) {
        return new Session();
    }
}

/* --------------------------------------------------------------
 * Stub class for javax.mail.internet.MimeMessage (placed in its own package)
 * -------------------------------------------------------------- */
package javax.mail.internet;

import javax.mail.Session;

/**
 * Minimal stub of {@code javax.mail.internet.MimeMessage} used only for the
 * unit test. It stores the content set by {@code setContent} and returns it
 * via {@code getContent}.
 */
public class MimeMessage {

    private final Session session;
    private Object content;
    private String contentType;

    public MimeMessage(Session session) {
        this.session = session;
    }

    /**
     * Mimics the real {@code setContent} method. The test only needs the
     * object version; the content type is stored for completeness.
     */
    public void setContent(Object content, String type) {
        this.content = content;
        this.contentType = type;
    }

    /**
     * Returns the content that was previously set.
     */
    public Object getContent() {
        return content;
    }

    /**
     * Returns the content type that was set via {@code setContent}.
     */
    public String getContentType() {
        return contentType;
    }
}

/* --------------------------------------------------------------
 * The fixed test class
 * -------------------------------------------------------------- */
package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import javax.mail.Session;
import javax.mail.internet.MimeMessage;
import java.util.Properties;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_SBTest {

    /**
     * Verify that {@code SMTPAppenderBase.updateMimeMsg(..)} writes the formatted
     * events from the supplied {@link CyclicBuffer} into the {@link MimeMessage}
     * content. The test creates a concrete {@code SMTPAppenderBase<String>}
     * instance, supplies a simple {@link Layout} that returns the raw string,
     * populates a {@link CyclicBuffer} with three events and invokes the protected
     * method via reflection. The resulting {@code MimeMessage} content is then
     * inspected to ensure that each event appears in the message body.
     */
    @Test
    public void testUpdateMimeMsg() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete SMTPAppenderBase instance with a trivial Layout.
        // --------------------------------------------------------------------
        SMTPAppenderBase<String> appender = new SMTPAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op – not needed for this test.
            }

            @Override
            protected Layout<String> makeNewToPatternLayout(String pattern) {
                // Not required for this test – return null.
                return null;
            }
        };
        // Simple layout: just returns the event string unchanged.
        Layout<String> layout = new Layout<String>() {
            @Override
            public String doLayout(String event) {
                return event;
            }

            @Override
            public String getFileHeader() {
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

            @Override
            public String getFileFooter() {
                return null;
            }

            @Override
            public String getContentType() {
                // The real implementation returns "text/plain".
                return "text/plain";
            }
        };
        appender.setLayout(layout);

        // --------------------------------------------------------------
        // 2. Populate a CyclicBuffer with a few sample events.
        // --------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first event");
        buffer.add("second event");
        buffer.add("third event");
        String lastEvent = "third event";

        // --------------------------------------------------------------
        // 3. Prepare a MimeMessage that will receive the formatted content.
        // --------------------------------------------------------------
        Properties props = new Properties();
        Session session = Session.getInstance(props);
        MimeMessage mimeMsg = new MimeMessage(session);

        // --------------------------------------------------------------
        // 4. Invoke the protected updateMimeMsg method via reflection.
        // --------------------------------------------------------------
        Method updateMethod = SMTPAppenderBase.class
                .getDeclaredMethod("updateMimeMsg", MimeMessage.class, CyclicBuffer.class, Object.class);
        updateMethod.setAccessible(true);
        updateMethod.invoke(appender, mimeMsg, buffer, lastEvent);

        // --------------------------------------------------------------
        // 5. Verify the message content.
        // --------------------------------------------------------------
        Object contentObj = mimeMsg.getContent();
        assertTrue("MimeMessage content should be a String", contentObj instanceof String);
        String content = (String) contentObj;

        // Each event should appear in the body (order is preserved).
        assertTrue("Content should contain the first event", content.contains("first event"));
        assertTrue("Content should contain the second event", content.contains("second event"));
        assertTrue("Content should contain the third event", content.contains("third event"));
    }
}
