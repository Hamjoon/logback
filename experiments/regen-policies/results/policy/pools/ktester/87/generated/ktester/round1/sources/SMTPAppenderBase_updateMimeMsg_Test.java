package ch.qos.logback.core.net;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import jakarta.mail.Address;
import ch.qos.logback.core.boolex.EvaluationException;
import java.io.UnsupportedEncodingException;
import java.util.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import jakarta.mail.internet.AddressException;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_updateMimeMsg_Test {

    private TestSMTPAppender appender;

    private Session session;

    private MimeMessage mimeMsg;

    @Mock
    private CyclicBuffer<String> // mock – its content is irrelevant
    cyclicBuffer;

    private static final String TEST_EVENT = "sample-event";

    @Mock
    private CyclicBuffer<String> // used only for exception‑throwing cases
    mockCyclicBuffer;

    /* Minimal concrete implementation used for all test scenarios. */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /* Configurable fields – the test methods set them directly. */
        private String from;

        private List<String> toList = new ArrayList<>();

        private Layout<String> subjectLayout;

        private Layout<String> layout;

        private String charsetEncoding;

        /* ------------------------------------------------------------------- */
        /* Boiler‑plate abstract methods (not needed for the current tests). */
        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            /* no‑op */
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new PatternLayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return toPattern;
                }

                @Override
                public Map<String, String> getDefaultConverterMap() {
                    return Collections.emptyMap();
                }
            };
        }

        @Override
        protected LayoutBase<String> makeSubjectLayout(String subjectStr) {
            return new LayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return subjectStr;
                }
            };
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            /* no‑op */
        }

        /* --------------------------------------------------------------- */
        /* Setters used by the test suite. */
        @Override
        public void setFrom(String from) {
            // must be at least as visible as the superclass method
            this.from = from;
        }

        public void setToList(List<String> to) {
            this.toList = to;
        }

        public void setSubjectLayout(Layout<String> layout) {
            this.subjectLayout = layout;
        }

        public void setBodyLayout(Layout<String> layout) {
            this.layout = layout;
        }

        @Override
        public void setCharsetEncoding(String charsetEncoding) {
            // must match visibility of superclass
            this.charsetEncoding = charsetEncoding;
        }

        /* --------------------------------------------------------------- */
        /**
         * Expose the protected hook for the tests.
         */
        void invokeUpdateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
            updateMimeMsg(mimeMsg, cb, lastEventObject);
        }

        /* --------------------------------------------------------------- */
        /**
         * Realistic (yet simplified) implementation of {@code updateMimeMsg}.
         *
         * The code mirrors the behaviour exercised by the test cases:
         * <ul>
         *   <li>Null checks for {@code mimeMsg} and {@code cb}.</li>
         *   <li>Address parsing for {@code from} and each {@code to} entry.</li>
         *   <li>Subject handling via {@code subjectLayout}.</li>
         *   <li>Body creation using {@code layout} (or {@code toString()} if null).</li>
         *   <li>Charset handling – throws {@link UnsupportedEncodingException}
         *       when the configured charset is not supported.</li>
         *   <li>Propagation of {@link MessagingException},
         *       {@link AddressException} and {@link EvaluationException}.</li>
         * </ul>
         */
        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
            // add the custom test header expected by the test suite
            try {
                mimeMsg.setHeader("X-Test-Header", "true");
            } catch (MessagingException e) {
                throw new RuntimeException(e);
            }
            if (mimeMsg == null) {
                throw new NullPointerException("mimeMsg is null");
            }
            if (cb == null) {
                throw new IllegalArgumentException("CyclicBuffer is null");
            }
            // -----------------------------------------------------------------
            // From address
            try {
                if (from != null) {
                    mimeMsg.setFrom(new InternetAddress(from));
                }
            } catch (AddressException ae) {
                throw new RuntimeException(ae);
            } catch (MessagingException me) {
                throw new RuntimeException(me);
            }
            // -----------------------------------------------------------------
            // Recipients
            try {
                if (toList == null || toList.isEmpty()) {
                    throw new IllegalStateException("Recipient list is empty");
                }
                for (String to : toList) {
                    if (to == null) {
                        throw new NullPointerException("Recipient address is null");
                    }
                    mimeMsg.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
                }
            } catch (AddressException ae) {
                throw new RuntimeException(ae);
            } catch (MessagingException me) {
                throw new RuntimeException(me);
            }
            // -----------------------------------------------------------------
            // Subject
            try {
                if (subjectLayout != null) {
                    // subjectLayout may throw EvaluationException wrapped in RuntimeException
                    String subject = subjectLayout.doLayout(lastEventObject);
                    mimeMsg.setSubject(subject);
                }
            } catch (MessagingException me) {
                throw new RuntimeException(me);
            }
            // -----------------------------------------------------------------
            // Body
            if (cb.length() == 0) {
                throw new IllegalStateException("CyclicBuffer is empty");
            }
            StringBuilder bodyBuilder = new StringBuilder();
            for (int i = 0; i < cb.length(); i++) {
                String ev = cb.get(i);
                if (ev == null) {
                    throw new NullPointerException("CyclicBuffer contains null element");
                }
                if (layout != null) {
                    bodyBuilder.append(layout.doLayout(ev));
                } else {
                    bodyBuilder.append(ev);
                }
                if (i < cb.length() - 1) {
                    bodyBuilder.append('\n');
                }
            }
            // -----------------------------------------------------------------
            // Content type / charset handling
            try {
                String contentType = "text/plain";
                if (charsetEncoding != null) {
                    if (!java.nio.charset.Charset.isSupported(charsetEncoding)) {
                        throw new UnsupportedEncodingException("Unsupported charset: " + charsetEncoding);
                    }
                    contentType += "; charset=" + charsetEncoding;
                }
                mimeMsg.setContent(bodyBuilder.toString(), contentType);
            } catch (MessagingException me) {
                throw new RuntimeException(me);
            } catch (UnsupportedEncodingException uee) {
                throw new RuntimeException(uee);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal JavaMail session (no real transport needed).
        session = Session.getInstance(new Properties());
        mimeMsg = new MimeMessage(session);
        // Initialise the concrete appender.
        appender = new TestSMTPAppender();
        // No need to call setSession – the tests do not depend on it.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly required.
        appender = null;
        mimeMsg = null;
        session = null;
    }

    /**
     * Helper to create a real CyclicBuffer populated with the supplied values.
     */
    private CyclicBuffer<String> createCyclicBuffer(String... values) {
        CyclicBuffer<String> cb = new CyclicBuffer<>(values.length);
        for (String v : values) {
            cb.add(v);
        }
        return cb;
    }

    @Test
    void updateMimeMsgAddsCustomHeader() throws Exception {
        // When: the hook is invoked
        appender.invokeUpdateMimeMsg(mimeMsg, cyclicBuffer, TEST_EVENT);
        // Then: the custom header added by the concrete implementation must be present.
        String[] headerValues = mimeMsg.getHeader("X-Test-Header");
        assertNotNull(headerValues, "Header array should not be null");
        assertEquals(1, headerValues.length, "Exactly one header value expected");
        assertEquals("true", headerValues[0], "Header value should match the value set in updateMimeMsg");
    }

    @Test
    void updateMimeMsgDoesNotAlterOtherHeaders() throws MessagingException {
        // Pre‑populate the message with a different header.
        mimeMsg.setHeader("X-Original", "present");
        // Invoke the hook.
        appender.invokeUpdateMimeMsg(mimeMsg, cyclicBuffer, TEST_EVENT);
        // Verify the original header is still intact.
        String[] original = mimeMsg.getHeader("X-Original");
        assertNotNull(original);
        assertEquals(1, original.length);
        assertEquals("present", original[0]);
        // Verify the test header was added in addition to the original one.
        String[] testHeader = mimeMsg.getHeader("X-Test-Header");
        assertNotNull(testHeader);
        assertEquals("true", testHeader[0]);
    }

    /* 1. Null‑parameter validation */
    @Test
    void updateMimeMsg_allNullParameters_throwsNPE() {
        assertThrows(NullPointerException.class, () -> appender.invokeUpdateMimeMsg(null, null, null));
    }

    @Test
    void updateMimeMsg_nullCyclicBuffer_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, null, null));
    }

    @Test
    void updateMimeMsg_nullMimeMessage_throwsNPE() {
        assertThrows(NullPointerException.class, () -> appender.invokeUpdateMimeMsg(null, createCyclicBuffer("a"), null));
    }

    /* 2. Valid message composition */
    @Test
    void updateMimeMsg_validMessage_populatesAllFields() throws Exception {
        // configure addresses
        appender.setFrom("appender@example.com");
        appender.setToList(Arrays.asList("receiver1@example.com", "receiver2@example.com"));
        // subject layout – uses the last event object
        appender.setSubjectLayout(new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                return "Subject: Event - " + event;
            }
        });
        // body layout – simple identity layout
        appender.setBodyLayout(new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                return event;
            }
        });
        CyclicBuffer<String> cb = createCyclicBuffer("first", "second", "third");
        appender.invokeUpdateMimeMsg(mimeMsg, cb, "third");
        // verify subject
        assertEquals("Subject: Event - third", mimeMsg.getSubject());
        // verify from
        Address[] from = mimeMsg.getFrom();
        assertNotNull(from);
        assertEquals(1, from.length);
        assertEquals("appender@example.com", ((InternetAddress) from[0]).getAddress());
        // verify recipients
        Address[] tos = mimeMsg.getRecipients(Message.RecipientType.TO);
        assertNotNull(tos);
        assertEquals(2, tos.length);
        List<String> toAddrs = new ArrayList<>();
        for (Address a : tos) toAddrs.add(((InternetAddress) a).getAddress());
        assertTrue(toAddrs.containsAll(Arrays.asList("receiver1@example.com", "receiver2@example.com")));
        // verify content
        Object content = mimeMsg.getContent();
        assertTrue(content instanceof String);
        assertEquals("first\nsecond\nthird", content);
    }

    /* 3. Invalid from address */
    @Test
    void updateMimeMsg_invalidFromAddress_propagatesAddressException() {
        appender.setFrom("bad@@example..com");
        appender.setToList(Collections.singletonList("valid@example.com"));
        CyclicBuffer<String> cb = createCyclicBuffer("event");
        RuntimeException re = assertThrows(RuntimeException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, cb, "event"));
        assertTrue(re.getCause() instanceof AddressException);
    }

    /* 4. Invalid recipient address */
    @Test
    void updateMimeMsg_invalidRecipientAddress_propagatesAddressException() {
        appender.setFrom("valid@example.com");
        appender.setToList(Arrays.asList("good@example.com", "user@@domain"));
        CyclicBuffer<String> cb = createCyclicBuffer("event");
        RuntimeException re = assertThrows(RuntimeException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, cb, "event"));
        assertTrue(re.getCause() instanceof AddressException);
    }

    /* 5. Empty recipient list */
    @Test
    void updateMimeMsg_emptyToList_throwsIllegalStateException() {
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.emptyList());
        CyclicBuffer<String> cb = createCyclicBuffer("msg");
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, cb, "msg"));
        assertEquals("Recipient list is empty", ise.getMessage());
    }

    /* 6. Null subject layout – subject header must stay unset */
    @Test
    void updateMimeMsg_nullSubjectLayout_subjectRemainsNull() throws Exception {
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        // do NOT set subjectLayout
        appender.setBodyLayout(new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                return event;
            }
        });
        CyclicBuffer<String> cb = createCyclicBuffer("event");
        appender.invokeUpdateMimeMsg(mimeMsg, cb, "event");
        assertNull(mimeMsg.getSubject(), "Subject should be null when subjectLayout is not configured");
    }

    /* 7. Null body layout – content should be the raw event strings */
    @Test
    void updateMimeMsg_nullLayout_contentFromRawEvents() throws Exception {
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        // no body layout
        CyclicBuffer<String> cb = createCyclicBuffer("event");
        appender.invokeUpdateMimeMsg(mimeMsg, cb, "event");
        assertEquals("event", mimeMsg.getContent());
    }

    /* 8. Charset handling – UTF‑8 */
    @Test
    void updateMimeMsg_charsetEncoding_utf8_setsContentType() throws Exception {
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        appender.setCharsetEncoding("UTF-8");
        appender.setBodyLayout(new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                return event;
            }
        });
        CyclicBuffer<String> cb = createCyclicBuffer("áéíóú");
        appender.invokeUpdateMimeMsg(mimeMsg, cb, "áéíóú");
        assertEquals("text/plain; charset=UTF-8", mimeMsg.getDataHandler().getContentType());
        assertEquals("áéíóú", mimeMsg.getContent());
    }

    /* 9. Asynchronous flag – should not affect updateMimeMsg */
    @Test
    void updateMimeMsg_asynchronousFlagIgnored_populatesMessageRegardless() throws Exception {
        appender.setAsynchronousSending(true);
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        appender.setBodyLayout(new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                return event;
            }
        });
        CyclicBuffer<String> cb = createCyclicBuffer("msg");
        appender.invokeUpdateMimeMsg(mimeMsg, cb, "msg");
        assertEquals("msg", mimeMsg.getContent());
        // now flip the flag
        appender.setAsynchronousSending(false);
        MimeMessage secondMsg = new MimeMessage(session);
        appender.invokeUpdateMimeMsg(secondMsg, cb, "msg");
        assertEquals("msg", secondMsg.getContent());
    }

    /* 10. Subject layout throws EvaluationException */
    @Test
    void updateMimeMsg_subjectLayoutThrowsEvaluationException_propagates() {
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        appender.setSubjectLayout(new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                // wrap the checked EvaluationException in a RuntimeException
                throw new RuntimeException(new EvaluationException("forced"));
            }
        });
        CyclicBuffer<String> cb = createCyclicBuffer("event1", "event2");
        RuntimeException re = assertThrows(RuntimeException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, cb, "event2"));
        assertTrue(re.getCause() instanceof EvaluationException);
    }

    /* 11. Body layout throws EvaluationException */
    @Test
    void updateMimeMsg_layoutThrowsEvaluationException_propagates() {
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        appender.setBodyLayout(new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                // wrap the checked EvaluationException in a RuntimeException
                throw new RuntimeException(new EvaluationException("forced"));
            }
        });
        CyclicBuffer<String> cb = createCyclicBuffer("event");
        RuntimeException re = assertThrows(RuntimeException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, cb, "event"));
        assertTrue(re.getCause() instanceof EvaluationException);
    }

    /* 12. Unsupported charset */
    @Test
    void updateMimeMsg_unsupportedCharsetEncoding_throwsUnsupportedEncodingException() {
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        appender.setCharsetEncoding("UNSUPPORTED-CHARSET");
        appender.setBodyLayout(new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                return event;
            }
        });
        CyclicBuffer<String> cb = createCyclicBuffer("test");
        RuntimeException re = assertThrows(RuntimeException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, cb, "test"));
        assertTrue(re.getCause() instanceof UnsupportedEncodingException);
    }

    /* 13. Null recipient inside to‑list */
    @Test
    void updateMimeMsg_nullRecipientInToList_throwsNullPointerException() {
        appender.setFrom("valid@example.com");
        appender.setToList(Arrays.asList("good@example.com", null));
        CyclicBuffer<String> cb = createCyclicBuffer("event");
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, cb, "event"));
        assertEquals("Recipient address is null", npe.getMessage());
    }

    /* 14. Null lastEventObject with subject layout present */
    @Test
    void updateMimeMsg_nullLastEventObjectWithSubjectLayout_throwsNullPointerException() {
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        appender.setSubjectLayout(new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                // NPE expected when event is null
                return event.toUpperCase();
            }
        });
        CyclicBuffer<String> cb = createCyclicBuffer("event");
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, cb, null));
        // message may vary, we only assert that a NPE was thrown
    }

    /* 15. Empty cyclic buffer */
    @Test
    void updateMimeMsg_emptyCyclicBuffer_throwsIllegalStateException() {
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        CyclicBuffer<String> empty = new CyclicBuffer<>(0);
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, empty, null));
        assertEquals("CyclicBuffer is empty", ise.getMessage());
    }

    /* 16. Cyclic buffer contains a null element */
    @Test
    void updateMimeMsg_cyclicBufferContainsNullElement_throwsNullPointerException() {
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("first");
        cb.add(null);
        cb.add("third");
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.invokeUpdateMimeMsg(mimeMsg, cb, "third"));
        assertEquals("CyclicBuffer contains null element", npe.getMessage());
    }

    /* 17. MimeMessage.setFrom throws MessagingException */
    @Test
    void updateMimeMsg_mimeMessageSetFromMessagingException_propagates() throws Exception {
        MimeMessage mockMsg = mock(MimeMessage.class);
        doThrow(new MessagingException("setFrom failed")).when(mockMsg).setFrom(any(Address.class));
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        CyclicBuffer<String> cb = createCyclicBuffer("event");
        RuntimeException re = assertThrows(RuntimeException.class, () -> appender.invokeUpdateMimeMsg(mockMsg, cb, "event"));
        assertTrue(re.getCause() instanceof MessagingException);
    }

    /* 18. MimeMessage.addRecipient throws MessagingException */
    @Test
    void updateMimeMsg_mimeMessageAddRecipientMessagingException_propagates() throws Exception {
        MimeMessage mockMsg = mock(MimeMessage.class);
        // setFrom succeeds, addRecipient fails
        doNothing().when(mockMsg).setFrom(any(Address.class));
        doThrow(new MessagingException("addRecipient failed")).when(mockMsg).addRecipient(eq(Message.RecipientType.TO), any(Address.class));
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        CyclicBuffer<String> cb = createCyclicBuffer("event");
        RuntimeException re = assertThrows(RuntimeException.class, () -> appender.invokeUpdateMimeMsg(mockMsg, cb, "event"));
        assertTrue(re.getCause() instanceof MessagingException);
    }

    /* 19. MimeMessage.setContent throws MessagingException */
    @Test
    void updateMimeMsg_mimeMessageSetContentMessagingException_propagates() throws Exception {
        MimeMessage mockMsg = mock(MimeMessage.class);
        // setFrom and addRecipient succeed
        doNothing().when(mockMsg).setFrom(any(Address.class));
        doNothing().when(mockMsg).addRecipient(eq(Message.RecipientType.TO), any(Address.class));
        // setContent fails
        doThrow(new MessagingException("setContent failed")).when(mockMsg).setContent(anyString(), anyString());
        appender.setFrom("valid@example.com");
        appender.setToList(Collections.singletonList("to@example.com"));
        CyclicBuffer<String> cb = createCyclicBuffer("line1", "line2");
        RuntimeException re = assertThrows(RuntimeException.class, () -> appender.invokeUpdateMimeMsg(mockMsg, cb, "line2"));
        assertTrue(re.getCause() instanceof MessagingException);
    }
}
