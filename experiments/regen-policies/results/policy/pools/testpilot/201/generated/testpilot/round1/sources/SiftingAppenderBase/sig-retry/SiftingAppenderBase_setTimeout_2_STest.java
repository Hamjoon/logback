package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SiftingAppenderBase#setTimeout(Duration)}.
 */
public class SiftingAppenderBase_setTimeout_2_STest {

    @Test
    public void testSetTimeout() {
        // Create a minimal concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<String> sut = new SiftingAppenderBase<String>() {
            @Override
            protected Appender<String> buildAppender(Object discriminatingValue) {
                // Return a no‑op appender – the implementation details are irrelevant for this test
                return new AppenderBase<String>() {
                    @Override
                    protected void append(String eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(String eventObject) {
                // For the purpose of this test the event never marks end‑of‑life
                return false;
            }
        };

        // Verify that a non‑null Duration is stored correctly
        Duration fiveSeconds = Duration.buildBySeconds(5);
        sut.setTimeout(fiveSeconds);
        assertThat("Timeout should be the same instance that was set", sut.getTimeout(),
                Matchers.sameInstance(fiveSeconds));

        // Verify that setting a null Duration clears the timeout
        sut.setTimeout(null);
        assertNull("Timeout should be null after setting null", sut.getTimeout());
    }
}
