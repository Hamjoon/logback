package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setJndiLocation(String)}.
 */
public class SMTPAppenderBase_setJndiLocation_42_SDTest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the real setter.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Access the protected jndiLocation field via reflection.
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);

        // 1. Verify the default value (should be null according to Logback's implementation).
        assertNull("Default jndiLocation should be null", jndiField.get(appender));

        // 2. Setting a null value should result in a null field.
        appender.setJndiLocation(null);
        assertNull("jndiLocation should remain null after setting null", jndiField.get(appender));

        // 3. Setting an empty string should also result in a null field (OptionHelper treats empty as null).
        appender.setJndiLocation("");
        assertNull("jndiLocation should be null after setting empty string", jndiField.get(appender));

        // 4. Setting a non‑empty string should store that exact value.
        String customLocation = "java:global/mail/MySession";
        appender.setJndiLocation(customLocation);
        assertEquals("jndiLocation should match the custom value set", customLocation, jndiField.get(appender));
    }
}
