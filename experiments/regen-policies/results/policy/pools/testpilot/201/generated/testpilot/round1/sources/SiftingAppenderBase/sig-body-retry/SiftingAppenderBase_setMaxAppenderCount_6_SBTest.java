package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SiftingAppenderBase#setMaxAppenderCount(int)}.
 */
public class SiftingAppenderBase_setMaxAppenderCount_6_SBTest {

    /**
     * Verifies that the {@code maxAppenderCount} field is updated by the setter.
     */
    @Test
    public void testSetMaxAppenderCount() throws Exception {
        // Create a minimal concrete instance of the abstract SiftingAppenderBase.
        SiftingAppenderBase<Object> sut = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // A no‑op appender is sufficient for this test.
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no operation
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // For the purpose of this test the lifecycle of events is irrelevant.
                // Returning false means the event does not mark the end of life.
                return false;
            }
        };

        // The value we want to set.
        int expected = 7;

        // Invoke the method under test.
        sut.setMaxAppenderCount(expected);

        // Use reflection to read the private field and verify the setter worked.
        Field maxAppenderCountField = SiftingAppenderBase.class.getDeclaredField("maxAppenderCount");
        maxAppenderCountField.setAccessible(true);
        int actual = (int) maxAppenderCountField.get(sut);

        assertEquals("maxAppenderCount should be set to the value passed to setMaxAppenderCount",
                expected, actual);
    }
}
