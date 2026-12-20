package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

/**
 * Tests for {@link SMTPAppenderBase#getToList()}.
 */
public class SMTPAppenderBase_getToList_6_SBDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that supplies the
     * abstract members required for instantiation.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        private Layout<Object> layout;
        private Layout<Object> subjectLayout;

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        @Override
        public Layout<Object> getLayout() {
            return layout;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            this.layout = layout;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return subjectLayout;
        }

        @Override
        public void setSubjectLayout(Layout<Object> layout) {
            this.subjectLayout = layout;
        }
    }

    @Test
    public void testGetToList() {
        // Arrange: create appender and inject a known list
        TestSMTPAppender appender = new TestSMTPAppender();

        List<PatternLayoutBase<Object>> expectedList = new ArrayList<>();
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> mockPattern = (PatternLayoutBase<Object>) Mockito.mock(PatternLayoutBase.class);
        expectedList.add(mockPattern);

        // Directly set the protected field (allowed because we are in a subclass)
        appender.toPatternLayoutList = expectedList;

        // Act: retrieve the list via the public getter
        List<PatternLayoutBase<Object>> actualList = appender.getToList();

        // Assert: the returned list is the same instance and contains the mock element
        assertSame("getToList should return the exact list stored in the appender", expectedList, actualList);
        assertEquals("List size should match the injected list size", expectedList.size(), actualList.size());
        assertThat("List contents should match the injected mock", actualList, contains(mockPattern));
    }
}
