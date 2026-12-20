package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getMaxAppenderCount_5_STest {

    @Test
    public void testGetMaxAppenderCount() {
        // Create a minimal concrete subclass of SiftingAppenderBase
        SiftingAppenderBase<Object> sut = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // Return a no‑op appender; its behaviour is irrelevant for this test
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // For the purpose of this test we never consider an event to mark end‑of‑life
                return false;
            }
        };

        // By default the max appender count should be 0 (unlimited)
        assertEquals("Default maxAppenderCount should be 0", 0, sut.getMaxAppenderCount());

        // Change the value via the public setter and verify the getter reflects it
        sut.setMaxAppenderCount(7);
        assertEquals("After setting, maxAppenderCount should be 7", 7, sut.getMaxAppenderCount());

        // Setting to another value should also be reflected
        sut.setMaxAppenderCount(1);
        assertEquals("After resetting, maxAppenderCount should be 1", 1, sut.getMaxAppenderCount());
    }
}
