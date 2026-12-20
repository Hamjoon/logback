package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setLayout_Test {

    /**
     * Minimal concrete implementation of the abstract class for testing.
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
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for test
        }
    }

    /**
     * Very small {@link Layout} implementation used in the tests.
     */
    private static class SimpleLayout implements Layout<String> {

        private final String pattern;

        // required by {@link ContextAware}
        private Context context;

        SimpleLayout(String pattern) {
            this.pattern = pattern;
        }

        // --------------------------------------------------------------------
        // Layout methods
        // --------------------------------------------------------------------
        @Override
        public String doLayout(String event) {
            // For testing we simply return the pattern – the real implementation is irrelevant.
            return pattern;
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
            return "text/plain";
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String toString() {
            return "SimpleLayout{" + pattern + '}';
        }

        // --------------------------------------------------------------------
        // ContextAware methods (required by Layout)
        // --------------------------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for test
        }
    }

    /**
     * Custom user‑defined layout subclass to verify that overridden methods survive the setter.
     */
    private static class CustomLayout extends SimpleLayout {

        CustomLayout() {
            super("custom");
        }

        @Override
        public String toString() {
            return "CustomLayout";
        }
    }

    private static Stream<Layout<String>> nonNullLayoutProvider() {
        return Stream.of(new SimpleLayout("%msg%"), new SimpleLayout("%date% %msg%"));
    }

    @Test
    void setLayout_assignsProvidedLayout() {
        // given
        Layout<String> mockLayout = mock(Layout.class);
        TestSMTPAppender appender = new TestSMTPAppender();
        // when
        appender.setLayout(mockLayout);
        // then
        assertSame(mockLayout, appender.getLayout(), "The layout set via setLayout should be returned by getLayout");
    }

    @Test
    void setLayout_allowsNullAssignment() {
        // given
        TestSMTPAppender appender = new TestSMTPAppender();
        // set a non‑null first
        appender.setLayout(mock(Layout.class));
        // when
        appender.setLayout(null);
        // then
        assertNull(appender.getLayout(), "Calling setLayout(null) should reset the layout to null");
    }

    @ParameterizedTest
    @MethodSource("nonNullLayoutProvider")
    void setLayout_assignsNonNullLayout(Layout<String> layout) {
        // given
        TestSMTPAppender appender = new TestSMTPAppender();
        // when
        appender.setLayout(layout);
        // then
        assertSame(layout, appender.getLayout(), "setLayout should store the exact Layout instance supplied");
    }

    @Test
    void setLayout_acceptsNull() {
        // given
        TestSMTPAppender appender = new TestSMTPAppender();
        // initialise with non‑null
        appender.setLayout(new SimpleLayout("%msg%"));
        // when
        appender.setLayout(null);
        // then
        assertNull(appender.getLayout(), "setLayout should allow null without throwing");
    }

    @Test
    void setLayout_multipleCallsReplacePreviousReference() {
        // given
        SimpleLayout first = new SimpleLayout("%msg%");
        SimpleLayout second = new SimpleLayout("%date% %msg%");
        TestSMTPAppender appender = new TestSMTPAppender();
        // first assignment
        appender.setLayout(first);
        assertSame(first, appender.getLayout(), "First layout should be stored after first setLayout call");
        // second assignment
        appender.setLayout(second);
        assertSame(second, appender.getLayout(), "Second layout should replace the first one");
        assertNotSame(first, appender.getLayout(), "The first layout instance should no longer be referenced");
    }

    @Test
    void setLayout_storesCustomLayoutSubclassUnchanged() {
        // given
        CustomLayout custom = new CustomLayout();
        TestSMTPAppender appender = new TestSMTPAppender();
        // when
        appender.setLayout(custom);
        // then
        Layout<String> retrieved = appender.getLayout();
        assertSame(custom, retrieved, "CustomLayout instance should be stored unchanged");
        assertEquals("CustomLayout", retrieved.toString(), "toString() of the retrieved layout should reflect the overridden method");
    }

    @Test
    void setLayout_withMockitoMockDoesNotInteract() {
        // given
        Layout<String> mockLayout = mock(Layout.class);
        TestSMTPAppender appender = new TestSMTPAppender();
        // when
        appender.setLayout(mockLayout);
        // then
        assertSame(mockLayout, appender.getLayout(), "Getter should return the mock layout instance");
        verifyNoInteractions(mockLayout);
    }
}