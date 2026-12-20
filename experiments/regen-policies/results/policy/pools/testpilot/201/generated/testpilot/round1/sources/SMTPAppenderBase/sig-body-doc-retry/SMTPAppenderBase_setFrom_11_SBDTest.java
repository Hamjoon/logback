package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_SBDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} so that we can
     * instantiate it. The only abstract methods are implemented to return
     * {@code null} because they are not needed for the {@code setFrom}
     * test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null;
        }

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
    }

    @Test
    public void testSetFrom() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify that a normal e‑mail address is stored correctly.
        String address = "sender@example.com";
        appender.setFrom(address);

        Field fromField = SMTPAppenderBase.class.getDeclaredField("from");
        fromField.setAccessible(true);
        assertEquals(
                "The 'from' field should contain the address set via setFrom()",
                address,
                fromField.get(appender));

        // Verify that setting the value to {@code null} clears the field.
        appender.setFrom(null);
        assertNull(
                "The 'from' field should be null after setFrom(null)",
                fromField.get(appender));
    }
}
