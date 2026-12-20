package ch.qos.logback.core.net;

import ch.qos.logback.core.layout.PatternLayout;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setDiscriminator_26_STest {

    /**
     * Verifies that {@link SMTPAppenderBase#setDiscriminator(Discriminator)} correctly
     * stores the supplied discriminator (including a {@code null} value) in the
     * private {@code discriminator} field.
     */
    @Test
    public void testSetDiscriminator() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        SMTPAppenderBase<String> appender = new SMTPAppenderBase<String>() {
            @Override
            protected String makeSubject(String event) {
                return "subject";
            }

            @Override
            protected String makeBody(String event) {
                return "body";
            }

            @Override
            protected PatternLayout<String> makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return null.
                return null;
            }

            @Override
            public void start() {
                // no‑op for the test
            }

            @Override
            public void stop() {
                // no‑op for the test
            }
        };

        // --- 1. Set a non‑null discriminator and verify it is stored ---
        Discriminator<String> disc = new DefaultDiscriminator<>();
        appender.setDiscriminator(disc);

        Field discriminatorField = SMTPAppenderBase.class.getDeclaredField("discriminator");
        discriminatorField.setAccessible(true);
        Object stored = discriminatorField.get(appender);
        assertSame("The discriminator set via setDiscriminator should be stored unchanged",
                disc, stored);

        // --- 2. Set a null discriminator and verify the field becomes null ---
        appender.setDiscriminator(null);
        Object afterNull = discriminatorField.get(appender);
        assertNull("Setting a null discriminator should clear the stored discriminator", afterNull);
    }
}
