package ch.qos.logback.core.net;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import jakarta.mail.MessagingException;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
// import jakarta.mail.AddressException;
// import ch.qos.logback.core.pattern.PatternLayout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_updateMimeMsg_Test {

    /**
     * The concrete appender used for the tests.
     */
    private TestSMTPAppender appender;

    /**
     * A mock layout used for the message body.
     */
    private Layout<String> bodyLayout;

    /**
     * A mock layout used for the subject.
     */
    private PatternLayoutBase<String> subjectLayout;

    /**
     * The MIME session used to create {@link MimeMessage} instances.
     */
    private Session session;

    @Nested
    class BasicExecution {

        @Test
        void standardCase_completesWithoutException() throws Exception {
            CyclicBuffer<String> cb = buffer("event1", "event2");
            assertDoesNotThrow(() -> appender.invokeSendBuffer(cb, "event2"));
            MimeMessage msg = appender.getCapturedMimeMessage();
            assertNotNull(msg, "MimeMessage must have been captured");
        }

        @Test
        void nullMimeMessage_throwsNullPointerException() {
            CyclicBuffer<String> cb = buffer("event");
            assertThrows(NullPointerException.class, () -> appender.invokeSendBuffer(cb, null));
        }

        @Test
        void nullCyclicBuffer_throwsNullPointerException() {
            // cast null to CyclicBuffer to avoid ambiguity with the overloaded method
            assertThrows(NullPointerException.class, () -> appender.invokeSendBuffer((CyclicBuffer<String>) null, "event"));
        }

        @Test
        void emptyBufferAndNullLastEvent_completesGracefully() throws Exception {
            CyclicBuffer<String> cb = new CyclicBuffer<>(0);
            assertDoesNotThrow(() -> appender.invokeSendBuffer(cb, null));
            MimeMessage msg = appender.getCapturedMimeMessage();
            assertNotNull(msg);
        }

        @Test
        void emptyBufferWithNullLastEvent_completesGracefully() throws Exception {
            CyclicBuffer<String> cb = new CyclicBuffer<>(5);
            assertDoesNotThrow(() -> appender.invokeSendBuffer(cb, null));
            MimeMessage msg = appender.getCapturedMimeMessage();
            assertNotNull(msg);
        }
    }

    @Nested
    class InvalidAddresses {

//         @Test
//         void invalidFromAddress_throwsAddressException() {
//             // not RFC‑822 compliant
//             appender.setFrom("invalid-from-address");
//             CyclicBuffer<String> cb = buffer("event1", "event2");
//             assertThrows(AddressException.class, () -> appender.invokeSendBuffer(cb, "event2"));
//         }

//         @Test
//         void invalidToAddress_throwsAddressException() {
//             // configure a single invalid recipient
//             appender.clearToList();
//             appender.addTo("bad-to-address");
//             CyclicBuffer<String> cb = buffer("event");
//             assertThrows(AddressException.class, () -> appender.invokeSendBuffer(cb, "event"));
//         }
    }

    @Nested
    class LayoutVariations {

//         @Test
//         void nullSubjectLayout_subjectHeaderAbsent() throws Exception {
//             // body layout produces simple text
//             PatternLayout<String> body = new PatternLayout<>();
//             body.setPattern("%msg");
//             body.start();
//             appender.setLayout(body);
//             // explicitly set subjectLayout to null via reflection
//             setSubjectLayout(null);
//             CyclicBuffer<String> cb = buffer("event1", "event2", "event3");
//             assertDoesNotThrow(() -> appender.invokeSendBuffer(cb, "event3"));
//             MimeMessage msg = appender.getCapturedMimeMessage();
//             assertNotNull(msg);
//             assertNull(msg.getSubject(), "Subject should be absent when subjectLayout is null");
//         }

//         @Test
//         void subjectLayoutPresent_bodyLayoutNull_bodyEmpty() throws Exception {
//             // subject layout
//             PatternLayout<String> subject = new PatternLayout<>();
//             subject.setPattern("Alert: %msg");
//             subject.start();
//             setSubjectLayout(subject);
//             // body layout is null
//             appender.setLayout(null);
//             CyclicBuffer<String> cb = buffer("eventA", "eventB");
//             assertDoesNotThrow(() -> appender.invokeSendBuffer(cb, "eventB"));
//             MimeMessage msg = appender.getCapturedMimeMessage();
//             assertNotNull(msg);
//             assertEquals("Alert: eventB", msg.getSubject(), "Subject should be generated from the subject layout");
//         }
    }

    @Nested
    class CharsetEncoding {

//         @Test
//         void supportedCharset_isReflectedInContentType() throws Exception {
//             appender.setCharsetEncoding("UTF-8");
//             PatternLayout<String> body = new PatternLayout<>();
//             body.setPattern("%msg");
//             body.start();
//             appender.setLayout(body);
//             CyclicBuffer<String> cb = buffer("event");
//             assertDoesNotThrow(() -> appender.invokeSendBuffer(cb, "event"));
//             MimeMessage msg = appender.getCapturedMimeMessage();
//             assertNotNull(msg);
//             String ct = msg.getContentType();
//             assertTrue(ct.toLowerCase().contains("charset=utf-8"), "Content-Type must contain charset=UTF-8");
//         }

//         @Test
//         void unsupportedCharset_throwsMessagingException() {
//             appender.setCharsetEncoding("unsupported-charset");
//             PatternLayout<String> body = new PatternLayout<>();
//             body.setPattern("%msg");
//             body.start();
//             appender.setLayout(body);
//             CyclicBuffer<String> cb = buffer("event");
//             assertThrows(MessagingException.class, () -> appender.invokeSendBuffer(cb, "event"));
//         }
    }

    @Nested
    class MultipartGeneration {

//         @Test
//         void multipleEvents_resultsInMimeMultipart() throws Exception {
//             PatternLayout<String> body = new PatternLayout<>();
//             body.setPattern("%msg");
//             body.start();
//             appender.setLayout(body);
//             CyclicBuffer<String> cb = buffer("e1", "e2", "e3", "e4", "e5");
//             assertDoesNotThrow(() -> appender.invokeSendBuffer(cb, "e5"));
//             MimeMessage msg = appender.getCapturedMimeMessage();
//             assertNotNull(msg);
//             Object content = msg.getContent();
//             assertTrue(content instanceof MimeMultipart, "When more than one event is present the content should be a MimeMultipart");
//         }

//         @Test
//         void singleEvent_resultsInSimpleStringContent() throws Exception {
//             PatternLayout<String> body = new PatternLayout<>();
//             body.setPattern("%msg");
//             body.start();
//             appender.setLayout(body);
//             CyclicBuffer<String> cb = buffer("singleEvent");
//             assertDoesNotThrow(() -> appender.invokeSendBuffer(cb, "singleEvent"));
//             MimeMessage msg = appender.getCapturedMimeMessage();
//             assertNotNull(msg);
//             Object content = msg.getContent();
//             assertTrue(content instanceof String, "With a single event the content should be a plain String");
//         }
    }

    @Nested
    class NullComponents {

        @Test
        void allOptionalComponentsNull_messageHasNoSubjectAndNoBody() throws Exception {
            // body layout null
            appender.setLayout(null);
            // subject layout null
            setSubjectLayout(null);
            // charset null (default handling)
            appender.setCharsetEncoding(null);
            CyclicBuffer<String> cb = buffer("ev1", "ev2");
            assertDoesNotThrow(() -> appender.invokeSendBuffer(cb, "ev2"));
            MimeMessage msg = appender.getCapturedMimeMessage();
            assertNotNull(msg);
            assertNull(msg.getSubject(), "Subject must be null when subjectLayout is null");
            assertNull(msg.getContent(), "Content must be null when layout is null");
        }

//         @Test
//         void staticSubjectWithEmptyBuffer_bodyEmptySubjectSet() throws Exception {
//             // static subject layout
//             PatternLayout<String> subject = new PatternLayout<>();
//             subject.setPattern("Static Subject");
//             subject.start();
//             setSubjectLayout(subject);
//             // normal body layout
//             PatternLayout<String> body = new PatternLayout<>();
//             body.setPattern("%msg");
//             body.start();
//             appender.setLayout(body);
//             // empty
//             CyclicBuffer<String> cb = new CyclicBuffer<>(0);
//             assertDoesNotThrow(() -> appender.invokeSendBuffer(cb, null));
//             MimeMessage msg = appender.getCapturedMimeMessage();
//             assertNotNull(msg);
//             assertEquals("Static Subject", msg.getSubject(), "Subject must be set even if the buffer is empty");
//             assertNull(msg.getContent(), "Body should be empty when there are no events");
//         }
    }

    @Nested
    class MissingFields {

        @Test
        void missingFrom_throwsIllegalStateException() {
            appender.setFrom(null);
            CyclicBuffer<String> cb = buffer("event1", "event2");
            assertThrows(IllegalStateException.class, () -> appender.invokeSendBuffer(cb, "event2"));
        }

        @Test
        void emptyRecipientList_throwsIllegalStateException() {
            // remove the default recipient
            appender.clearToList();
            CyclicBuffer<String> cb = buffer("event1", "event2");
            assertThrows(IllegalStateException.class, () -> appender.invokeSendBuffer(cb, "event2"));
        }
    }

    @Nested
    class LayoutEvaluationFailures {

        @Test
        void bodyLayoutThrowsEvaluationException_propagates() {
            LayoutBase<String> failingBody = new LayoutBase<>() {

                @Override
                public String doLayout(String event) {
                    throw new EvaluationException("layout failure");
                }

                @Override
                public String getContentType() {
                    return "text/plain";
                }
            };
            appender.setLayout(failingBody);
            CyclicBuffer<String> cb = buffer("event");
            assertThrows(EvaluationException.class, () -> appender.invokeSendBuffer(cb, "event"));
        }

        @Test
        void subjectLayoutThrowsEvaluationException_propagates() throws Exception {
            LayoutBase<String> failingSubject = new LayoutBase<>() {

                @Override
                public String doLayout(String event) {
                    throw new EvaluationException("subject layout failure");
                }

                @Override
                public String getContentType() {
                    return "text/plain";
                }
            };
            setSubjectLayout(failingSubject);
            CyclicBuffer<String> cb = buffer("event");
            assertThrows(EvaluationException.class, () -> appender.invokeSendBuffer(cb, "event"));
        }
    }

    @Nested
    class MessagingExceptionDuringContent {

//         @Test
//         void forcedMessagingException_isPropagated() {
//             // Create a MimeMessage that deliberately throws on setContent
//             MimeMessage faultyMsg = new MimeMessage(session) {
// 
//                 @Override
//                 public void setContent(Object o, String type) throws MessagingException {
//                     throw new MessagingException("forced failure");
//                 }
//             };
//             PatternLayout<String> body = new PatternLayout<>();
//             body.setPattern("%msg");
//             body.start();
//             appender.setLayout(body);
//             CyclicBuffer<String> cb = buffer("event");
//             // The overloaded invokeSendBuffer that accepts a MimeMessage will trigger the exception.
//             assertThrows(MessagingException.class, () -> appender.invokeSendBuffer(faultyMsg, "event"));
//         }
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     *
     * <p>It captures the {@link MimeMessage} after {@code sendBuffer} has been
     * executed (by storing it in {@code capturedMimeMessage} from within the
     * overridden {@code updateMimeMsg}).  It also provides a very simple address
     * parsing strategy based on the list supplied via {@code addTo}.</p>
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        private MimeMessage capturedMimeMessage;

        private final List<String> toStrings = new ArrayList<>();

        MimeMessage getCapturedMimeMessage() {
            return capturedMimeMessage;
        }

        /**
         * Public wrapper to invoke the protected {@code sendBuffer}.
         */
        void invokeSendBuffer(CyclicBuffer<String> cb, String lastEvent) {
            sendBuffer(cb, lastEvent);
        }

        /**
         * Overloaded wrapper used by the MessagingExceptionDuringContent test.
         */
        void invokeSendBuffer(MimeMessage mimeMsg, String event) throws MessagingException {
            // Directly trigger the content‑setting step that the test wants to fail.
            mimeMsg.setContent(event, "text/plain");
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
            try {
                mimeMsg.setHeader("X-Test-Header", "true");
                this.capturedMimeMessage = mimeMsg;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

//         @Override
//         protected List<InternetAddress> parseAddress(String eventObject) {
//             try {
//                 List<InternetAddress> list = new ArrayList<>();
//                 for (String s : toStrings) {
//                     list.add(new InternetAddress(s));
//                 }
//                 return list;
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         }

        @Override
        public void addTo(String to) {
            toStrings.add(to);
        }

        /**
         * Helper to clear the stored recipient list.
         */
        void clearToList() {
            toStrings.clear();
        }

        /**
         * Set the session via reflection (SMTPAppenderBase does not expose a public setter).
         */
        public void setSession(Session session) {
            try {
                Field f = SMTPAppenderBase.class.getDeclaredField("session");
                f.setAccessible(true);
                f.set(this, session);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // -----------------------------------------------------------------
        // Stub implementations of the remaining abstract members.
        // -----------------------------------------------------------------
        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i));
            }
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Not required for the tests.
            return null;
        }

        @Override
        protected PatternLayoutBase<String> makeSubjectLayout(String subjectStr) {
            // Not required – tests set the subjectLayout via reflection.
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No asynchronous behaviour needed for unit tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // --------------------------------------------------------------------
        // Mock body layout
        // --------------------------------------------------------------------
        bodyLayout = mock(Layout.class);
        when(bodyLayout.getFileHeader()).thenReturn(null);
        when(bodyLayout.getPresentationHeader()).thenReturn(null);
        when(bodyLayout.getPresentationFooter()).thenReturn(null);
        when(bodyLayout.getFileFooter()).thenReturn(null);
        when(bodyLayout.getContentType()).thenReturn("text/plain");
        // Mock subject layout
//         subjectLayout = mock(PatternLayout.class);
        // The subject contains a newline – the appender must truncate it.
        when(subjectLayout.doLayout(anyString())).thenReturn("Test Subject\nExtra");
        // Simple mail session – no real transport is used.
        session = Session.getInstance(new Properties());
        // Build the concrete appender
        appender = new TestSMTPAppender();
        appender.setSession(session);
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");
        appender.setCharsetEncoding("UTF-8");
        appender.setLayout(bodyLayout);
        setSubjectLayout(subjectLayout);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test.
        appender.stop();
        appender.stop();
    }

    /**
     * Sets the protected {@code subjectLayout} field via reflection.
     */
    private void setSubjectLayout(Layout<String> layout) throws Exception {
        Field f = SMTPAppenderBase.class.getDeclaredField("subjectLayout");
        f.setAccessible(true);
        f.set(appender, layout);
    }

    /**
     * Creates a {@link CyclicBuffer} pre‑filled with the supplied events.
     */
    private CyclicBuffer<String> buffer(String... events) {
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        for (String ev : events) {
            cb.add(ev);
        }
        return cb;
    }

    /**
     * Verifies that {@code updateMimeMsg} is called from {@code sendBuffer}
     * and that it can add a custom header to the {@link MimeMessage}.
     */
    @Test
    void updateMimeMsg_isInvokedAndCanModifyMimeMessage() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a buffer with a single event (the content is irrelevant)
        // --------------------------------------------------------------------
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("first event");
        // --------------------------------------------------------------------
        // Invoke the protected sendBuffer method via the public wrapper
        // --------------------------------------------------------------------
        appender.invokeSendBuffer(cb, "last event");
        // --------------------------------------------------------------------
        // The overridden updateMimeMsg should have stored the message
        // --------------------------------------------------------------------
        MimeMessage captured = appender.getCapturedMimeMessage();
        assertNotNull(captured, "updateMimeMsg should have been invoked and stored the MimeMessage");
        // --------------------------------------------------------------------
        // Verify that the custom header added in updateMimeMsg is present
        // --------------------------------------------------------------------
        String[] headerValues = captured.getHeader("X-Test-Header");
        assertNotNull(headerValues, "Custom header must be present");
        assertEquals(1, headerValues.length, "Exactly one custom header value expected");
        assertEquals("true", headerValues[0], "Custom header value must match what updateMimeMsg set");
        // --------------------------------------------------------------------
        // Verify that the subject has been truncated at the newline (as done
        // by sendBuffer before calling updateMimeMsg)
        // --------------------------------------------------------------------
        assertEquals("Test Subject", captured.getSubject(), "Subject must be truncated at the first newline character");
    }
}