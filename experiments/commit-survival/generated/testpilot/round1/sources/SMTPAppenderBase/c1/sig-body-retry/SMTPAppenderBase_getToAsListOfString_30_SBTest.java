package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToAsListOfString_30_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke {@code getToAsListOfString()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // no‑op for testing
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Return a very small concrete PatternLayoutBase implementation.
            return new PatternLayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    // For the purpose of this test the actual layout is irrelevant.
                    return toPattern;
                }
            };
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetToAsListOfString() throws Exception {
        // Create the appender instance
        TestSMTPAppender appender = new TestSMTPAppender();

        // --------------------------------------------------------------------
        // 1. Verify behaviour when the internal list is empty
        // --------------------------------------------------------------------
        List<String> emptyResult = appender.getToAsListOfString();
        assertNotNull("Result should never be null", emptyResult);
        assertTrue("Result should be empty when no 'to' patterns are configured", emptyResult.isEmpty());

        // --------------------------------------------------------------------
        // 2. Populate the protected toPatternLayoutList field with a mock
        // --------------------------------------------------------------------
        // Mock a PatternLayoutBase that returns a known pattern
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> mockLayout = (PatternLayoutBase<Object>) Mockito.mock(PatternLayoutBase.class);
        Mockito.when(mockLayout.getPattern()).thenReturn("alice@example.com");

        // Build a list containing the mock and inject it via reflection
        List<PatternLayoutBase<Object>> injectedList = new ArrayList<>();
        injectedList.add(mockLayout);

        Field toListField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        toListField.setAccessible(true);
        toListField.set(appender, injectedList);

        // --------------------------------------------------------------------
        // 3. Invoke the method under test and verify the returned list
        // --------------------------------------------------------------------
        List<String> result = appender.getToAsListOfString();

        assertNotNull("Result should not be null", result);
        assertEquals("Result should contain exactly one entry", 1, result.size());
        assertEquals("The entry should match the pattern supplied by the mock layout",
                "alice@example.com", result.get(0));
    }
}
