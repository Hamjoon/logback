package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSSL_34_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSSL} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /**
         * The {@code SMTPAppenderBase} class requires concrete implementations of
         * three {@code PatternLayout} factories.  For the purpose of this test we
         * can return simple layouts that are never actually used.
         */
        @Override
        protected PatternLayout makeSubjectLayout() {
            PatternLayout pl = new PatternLayout();
            pl.setPattern("%msg");
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        @Override
        protected PatternLayout makeMessageLayout() {
            PatternLayout pl = new PatternLayout();
            pl.setPattern("%msg");
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String to) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(to);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        // No need to override getSubject, getBody, getFrom, getTo for this test.
        // The default implementations provided by {@link SMTPAppenderBase}
        // (or its super‑classes) are sufficient.
    }

    @Test
    public void testSetSSL() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access the private/protected 'ssl' field via reflection.
        Field sslField = SMTPAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);

        // Default value should be false.
        assertFalse("SSL should be false by default", (Boolean) sslField.get(appender));

        // Set to true and verify.
        appender.setSSL(true);
        assertTrue("SSL should be true after setSSL(true)", (Boolean) sslField.get(appender));

        // Set back to false and verify again.
        appender.setSSL(false);
        assertFalse("SSL should be false after setSSL(false)", (Boolean) sslField.get(appender));
    }
}
