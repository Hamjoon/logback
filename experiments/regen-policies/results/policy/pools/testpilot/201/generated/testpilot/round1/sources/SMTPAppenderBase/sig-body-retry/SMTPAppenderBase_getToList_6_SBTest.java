package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SBTest {

    @Test
    public void testGetToList() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public Layout<Object> getLayout() {
                return null;
            }

            @Override
            public PatternLayoutBase<Object> getSubjectLayout() {
                return null;
            }

            @Override
            public EventEvaluator<Object> getEvaluator() {
                return null;
            }

            // The abstract method that was missing in the original test
            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String to) {
                // For the purpose of this test we can simply return null
                return null;
            }
        };

        // Prepare a mock PatternLayoutBase and a list containing it
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> mockLayout = Mockito.mock(PatternLayoutBase.class);
        List<PatternLayoutBase<Object>> expectedList = new ArrayList<>();
        expectedList.add(mockLayout);

        // Inject the list into the private/protected field using reflection
        Field toListField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        toListField.setAccessible(true);
        toListField.set(appender, expectedList);

        // Invoke the method under test
        List<PatternLayoutBase<Object>> actualList = appender.getToList();

        // Verify that the returned list is exactly the one we set
        assertSame("getToList should return the same list instance that was set", expectedList, actualList);
        assertEquals("List size should match the injected list size", expectedList.size(), actualList.size());
        assertSame("List element should be the mock layout we added", mockLayout, actualList.get(0));
    }
}
