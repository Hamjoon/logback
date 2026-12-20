package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToAsListOfString_30_SBTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} so that we can instantiate it.
     */
    public static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected PatternLayoutBase<Object> makeSubjectLayout() {
            return null; // not needed for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeBodyLayout() {
            return null; // not needed for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String to) {
            // Not needed for this test – return null or a simple mock if desired.
            return null;
        }
    }

    @Test
    public void testGetToAsListOfString() throws Exception {
        // Arrange – create the appender and inject a mocked toPatternLayoutList
        TestSMTPAppender appender = new TestSMTPAppender();

        // Mock two PatternLayoutBase instances that will return predefined patterns
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> pl1 = (PatternLayoutBase<Object>) Mockito.mock(PatternLayoutBase.class);
        Mockito.when(pl1.getPattern()).thenReturn("alice@example.com");

        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> pl2 = (PatternLayoutBase<Object>) Mockito.mock(PatternLayoutBase.class);
        Mockito.when(pl2.getPattern()).thenReturn("bob@example.com");

        List<PatternLayoutBase<Object>> mockedList = new ArrayList<>();
        mockedList.add(pl1);
        mockedList.add(pl2);

        // Use reflection to set the protected field `toPatternLayoutList`
        Field toListField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        toListField.setAccessible(true);
        toListField.set(appender, mockedList);

        // Act – invoke the method under test
        List<String> result = appender.getToAsListOfString();

        // Assert – verify that the returned list contains the patterns in order
        assertNotNull("Result should not be null", result);
        assertEquals("Result size should match mocked list size", 2, result.size());
        assertEquals("First element should be the first pattern", "alice@example.com", result.get(0));
        assertEquals("Second element should be the second pattern", "bob@example.com", result.get(1));
    }
}
