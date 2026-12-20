package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#addTo(String)}.
 */
public class SMTPAppenderBase_addTo_29_STest {

    @Test
    public void testAddTo() {
        // Create a concrete instance of the abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for the test
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for the test
            }

            @Override
            public void start() {
                // no‑op for the test
            }

            @Override
            public void stop() {
                // no‑op for the test
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String address) {
                // The pattern layout is not needed for this test; return null.
                return null;
            }
        };

        // Spy on the instance so we can verify protected error handling.
        SMTPAppenderBase<Object> spyAppender = Mockito.spy(appender);

        // -----------------------------------------------------------------
        // 1. Normal usage – a non‑null address should be added to the internal list.
        // -----------------------------------------------------------------
        String goodAddress = "alice@example.com";
        spyAppender.addTo(goodAddress);

        // The internal list is exposed via the public getToList() method.
        assertThat("The address list should contain the added address",
                spyAppender.getToList(), hasItem(goodAddress));

        // -----------------------------------------------------------------
        // 2. Edge case – passing null should *not* add anything and should log an error.
        // -----------------------------------------------------------------
        spyAppender.addTo(null);

        // The size must remain unchanged (still only the first address).
        assertThat("The address list size must stay unchanged after a null add",
                spyAppender.getToList().size(), is(1));

        // Verify that the protected addError(String) method was invoked with a non‑empty message.
        Mockito.verify(spyAppender).addError(Mockito.argThat(msg -> msg != null && !msg.isEmpty()));
    }
}
