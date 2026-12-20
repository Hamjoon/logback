package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Fixed test for {@link SMTPAppenderBase#setSMTPHost(String)}.
 *
 * The original test failed because {@link SMTPAppenderBase} is abstract and
 * requires an implementation of {@code makeNewToPatternLayout(String)}.
 * The anonymous subclass now provides a minimal implementation that returns a
 * ready‑to‑use {@link PatternLayout}. This is sufficient for the test, which
 * only exercises the {@code setSMTPHost} method.
 */
public class SMTPAppenderBase_setSMTPHost_13_SBTest {

    @Test
    public void testSetSMTPHost() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a minimal concrete subclass of the abstract SMTPAppenderBase
        // --------------------------------------------------------------------
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the object to exist for the test
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Provide a simple PatternLayout implementation required by the
                // abstract base class. The layout is started so that it can be
                // used without further configuration.
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                layout.start();
                return layout;
            }
        };

        // --------------------------------------------------------------------
        // 2. Verify that a normal (non‑null) host value is stored correctly.
        // --------------------------------------------------------------------
        String expectedHost = "mail.example.com";
        appender.setSMTPHost(expectedHost);

        // Try to read the value via a public getter if it exists; otherwise,
        // fall back to reflective access of the private field.
        String actualHost;
        try {
            // Some Logback versions expose a getter named getSMTPHost()
            actualHost = (String) SMTPAppenderBase.class
                    .getMethod("getSMTPHost")
                    .invoke(appender);
        } catch (NoSuchMethodException nsme) {
            // No getter – access the private field directly.
            java.lang.reflect.Field field = SMTPAppenderBase.class
                    .getDeclaredField("smtpHost");
            field.setAccessible(true);
            actualHost = (String) field.get(appender);
        }
        assertEquals("SMTP host should be stored exactly as supplied", expectedHost, actualHost);

        // --------------------------------------------------------------------
        // 3. Verify that passing null clears the stored host.
        // --------------------------------------------------------------------
        appender.setSMTPHost(null);

        try {
            actualHost = (String) SMTPAppenderBase.class
                    .getMethod("getSMTPHost")
                    .invoke(appender);
        } catch (NoSuchMethodException nsme) {
            java.lang.reflect.Field field = SMTPAppenderBase.class
                    .getDeclaredField("smtpHost");
            field.setAccessible(true);
            actualHost = (String) field.get(appender);
        }
        assertNull("SMTP host should be null after setting null", actualHost);
    }
}
