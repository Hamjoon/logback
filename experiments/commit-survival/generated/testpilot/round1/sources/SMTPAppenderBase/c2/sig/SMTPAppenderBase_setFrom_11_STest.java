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

/**
 * Test for {@link SMTPAppenderBase#setFrom(String)}.
 */
public class SMTPAppenderBase_setFrom_11_STest {

    @Test
    public void testSetFrom() {
        // Create a real‑method mock of the abstract class so we can invoke the concrete setter/getter.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify default state (should be null before any call).
        assertNull("Initial 'from' value should be null", appender.getFrom());

        // Set a normal e‑mail address and verify it is stored correctly.
        String address = "tester@example.com";
        appender.setFrom(address);
        assertEquals("The 'from' field should contain the value set via setFrom()", address, appender.getFrom());

        // Setting a different value should overwrite the previous one.
        String newAddress = "new@example.org";
        appender.setFrom(newAddress);
        assertEquals("The 'from' field should be updated to the new value", newAddress, appender.getFrom());

        // Setting null should clear the field (behaviour defined by the setter – it simply assigns the argument).
        appender.setFrom(null);
        assertNull("Setting null should result in a null 'from' value", appender.getFrom());
    }
}
