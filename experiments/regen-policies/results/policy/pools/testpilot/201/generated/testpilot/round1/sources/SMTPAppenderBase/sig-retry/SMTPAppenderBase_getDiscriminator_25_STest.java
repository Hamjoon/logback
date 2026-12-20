package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests for {@link SMTPAppenderBase#getDiscriminator()}.
 */
public class SMTPAppenderBase_getDiscriminator_25_STest {

    @Test
    public void testGetDiscriminator() {
        // -------------------------------------------------
        // 1) When no discriminator is set, the getter returns null
        // -------------------------------------------------
        SMTPAppenderBase<Object> appenderWithoutDisc = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // not needed for this test – return null
                return null;
            }
        };
        assertNull("Discriminator should be null before it is set", appenderWithoutDisc.getDiscriminator());

        // -------------------------------------------------
        // 2) After setting a discriminator, the getter returns the same instance
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDisc = Mockito.mock(Discriminator.class);
        appenderWithoutDisc.setDiscriminator(mockDisc);
        assertSame("Getter should return the discriminator that was set", mockDisc, appenderWithoutDisc.getDiscriminator());

        // -------------------------------------------------
        // 3) Starting the appender must NOT replace an already set discriminator
        // -------------------------------------------------
        appenderWithoutDisc.start();
        assertSame("Discriminator must remain unchanged after start()", mockDisc, appenderWithoutDisc.getDiscriminator());

        // -------------------------------------------------
        // 4) When no discriminator is supplied, start() creates a DefaultDiscriminator
        // -------------------------------------------------
        SMTPAppenderBase<Object> appenderWithDefault = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // not needed for this test – return null
                return null;
            }
        };
        appenderWithDefault.start();
        Discriminator<Object> generatedDisc = appenderWithDefault.getDiscriminator();

        assertNotNull("A discriminator should be created after start()", generatedDisc);
        assertThat("The created discriminator should be a DefaultDiscriminator",
                generatedDisc, instanceOf(DefaultDiscriminator.class));
    }
}
