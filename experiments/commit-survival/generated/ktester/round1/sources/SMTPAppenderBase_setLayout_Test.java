package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setLayout_Test {

    private TestSMTPAppender appender;

    /**
     * A concrete subclass of the abstract {@link SMTPAppenderBase} used only for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to release for this simple test.
        appender = null;
    }

    @Test
    void setLayout_assignsLayoutCorrectly(@Mock Layout<String> mockLayout) {
        // GIVEN – the appender has no layout initially
        assertNull(appender.getLayout(), "Layout should be null before being set");
        // WHEN – setLayout is invoked
        appender.setLayout(mockLayout);
        // THEN – the layout field is updated and getLayout returns the same instance
        assertSame(mockLayout, appender.getLayout(), "Layout returned by getLayout() should be the same instance passed to setLayout()");
    }

    @Test
    void setLayout_canBeCalledMultipleTimes(@Mock Layout<String> firstLayout, @Mock Layout<String> secondLayout) {
        // GIVEN – first layout is set
        appender.setLayout(firstLayout);
        assertSame(firstLayout, appender.getLayout());
        // WHEN – a different layout is set later
        appender.setLayout(secondLayout);
        // THEN – the layout reference is replaced with the new one
        assertSame(secondLayout, appender.getLayout(), "Subsequent calls to setLayout should replace the previous layout");
    }

//     @Test
//     void setLayout_acceptsNullAndClearsLayout() {
//         // GIVEN – a non‑null layout is already set
//         Layout<String> first = new Layout<>() {
// 
//             @Override
//             public String doLayout(String event) {
//                 return null;
//             }
// 
//             @Override
//             public String getContentType() {
//                 // Simple content type for the test
//                 return "text/plain";
//             }
// 
//             // The Layout interface has several additional abstract methods.
//             // For the purpose of this test we can return null for all of them.
//             @Override
//             public String getFileHeader() {
//                 return null;
//             }
// 
//             @Override
//             public String getPresentationHeader() {
//                 return null;
//             }
// 
//             @Override
//             public String getPresentationFooter() {
//                 return null;
//             }
// 
//             @Override
//             public String getFileFooter() {
//                 return null;
//             }
//         };
//         appender.setLayout(first);
//         assertNotNull(appender.getLayout(), "Pre‑condition: layout must be set");
//         // WHEN – setLayout is called with null
//         appender.setLayout(null);
//         // THEN – the stored layout becomes null
//         assertNull(appender.getLayout(), "Layout should be null after setting null");
//     }

    @Test
    void setLayout_doesNotTouchSubjectLayout(@Mock Layout<String> mockLayout) throws Exception {
        // GIVEN – subjectLayout is null by default (protected field)
        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subjectLayout");
        subjectField.setAccessible(true);
        assertNull(subjectField.get(appender), "subjectLayout should start as null");
        // WHEN – we set the main layout
        appender.setLayout(mockLayout);
        // THEN – subjectLayout remains unchanged (still null)
        assertNull(subjectField.get(appender), "subjectLayout must remain unchanged after setLayout");
    }

    @Test
    void setLayout_doesNotModifyAsynchronousSendingFlag(@Mock Layout<String> mockLayout) {
        // GIVEN – default value is true
        assertTrue(appender.isAsynchronousSending(), "Default asynchronousSending flag should be true");
        // WHEN – setLayout is called
        appender.setLayout(mockLayout);
        // THEN – flag is still true
        assertTrue(appender.isAsynchronousSending(), "setLayout must not alter the asynchronousSending flag");
    }
}