package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class SMTPAppenderBase_setFrom_11_SBTest {

    @Test
    public void testSetFrom() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                return null;
            }

            @Override
            protected Layout<Object> makeBodyLayout() {
                return null;
            }

            // The abstract class also defines a few pattern‑layout factory methods.
            // They are not needed for this test, so we simply return null.
            @Override
            protected PatternLayout makeNewToPatternLayout(String toPattern) {
                return null;
            }

            @Override
            protected PatternLayout makeNewCcPatternLayout(String ccPattern) {
                return null;
            }

            @Override
            protected PatternLayout makeNewBccPatternLayout(String bccPattern) {
                return null;
            }
        };

        String expectedFrom = "sender@example.com";

        // Invoke the method under test
        appender.setFrom(expectedFrom);

        // Try to read the value via a public getter if it exists,
        // otherwise fall back to reflection on the private field.
        String actualFrom;
        try {
            Method getFromMethod = appender.getClass().getMethod("getFrom");
            actualFrom = (String) getFromMethod.invoke(appender);
        } catch (NoSuchMethodException nsme) {
            Field fromField = SMTPAppenderBase.class.getDeclaredField("from");
            fromField.setAccessible(true);
            actualFrom = (String) fromField.get(appender);
        }

        assertEquals("The from address should be set correctly by setFrom()", expectedFrom, actualFrom);
    }
}
