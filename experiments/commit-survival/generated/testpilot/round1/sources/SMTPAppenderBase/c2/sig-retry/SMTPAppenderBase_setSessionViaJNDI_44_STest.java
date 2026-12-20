package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it. The abstract {@code makeSubjectLayout()} and
     * {@code makeNewToPatternLayout(String)} methods are not used by the test,
     * therefore they simply return {@code null}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access the private field that stores the flag.
        Field flagField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        flagField.setAccessible(true);

        // Default value should be false.
        assertThat("Default sessionViaJNDI should be false",
                (Boolean) flagField.get(appender), is(false));

        // Set to true and verify.
        appender.setSessionViaJNDI(true);
        assertThat("sessionViaJNDI should be true after setSessionViaJNDI(true)",
                (Boolean) flagField.get(appender), is(true));

        // Set back to false and verify.
        appender.setSessionViaJNDI(false);
        assertThat("sessionViaJNDI should be false after setSessionViaJNDI(false)",
                (Boolean) flagField.get(appender), is(false));
    }
}
