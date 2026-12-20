package ch.qos.logback.core.net;

import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.BiConsumer;

import static org.junit.Assert.*;

public class SMTPAppenderBase_isSessionViaJNDI_43_STest {

    @Test
    public void testIsSessionViaJNDI() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                pl.setContext(getContext());
                pl.start();
                return pl;
            }
        };

        // Helper that sets the (private) sessionJNDIName field via reflection.
        BiConsumer<SMTPAppenderBase<?>, String> setSessionJndiName = (a, name) -> {
            try {
                Field f = SMTPAppenderBase.class.getDeclaredField("sessionJNDIName");
                f.setAccessible(true);
                f.set(a, name);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // By default no JNDI name is set → should be false
        assertFalse("Expected isSessionViaJNDI() to be false when no JNDI name is configured",
                appender.isSessionViaJNDI());

        // Set an empty JNDI name → still false
        setSessionJndiName.accept(appender, "");
        assertFalse("Expected isSessionViaJNDI() to be false for empty JNDI name",
                appender.isSessionViaJNDI());

        // Set a non‑empty JNDI name → should be true
        setSessionJndiName.accept(appender, "java:comp/env/mail/Session");
        assertTrue("Expected isSessionViaJNDI() to be true when a JNDI name is configured",
                appender.isSessionViaJNDI());

        // Reset to null → false again
        setSessionJndiName.accept(appender, null);
        assertFalse("Expected isSessionViaJNDI() to be false after resetting JNDI name to null",
                appender.isSessionViaJNDI());
    }
}
