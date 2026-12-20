package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getLayout_Test {

    private TestSMTPAppender appender;

    @Mock
    private Layout<String> mockLayout;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No‑op for this test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects if future tests add start/stop logic.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void getLayout_ReturnsNull_WhenNotSet() {
        // Given: a freshly created appender with no layout set
        // When
        Layout<String> result = appender.getLayout();
        // Then
        assertNull(result, "Layout should be null before it is set");
    }

    @Test
    void getLayout_ReturnsSameInstance_AfterSetLayout() {
        // Given
        appender.setLayout(mockLayout);
        // When
        Layout<String> result = appender.getLayout();
        // Then
        assertSame(mockLayout, result, "getLayout should return the Layout instance that was set");
        // Verify that no unexpected interactions occurred with the mock
        verifyNoInteractions(mockLayout);
    }
}