package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getMaxAppenderCount_5_STest {

    @Test
    public void testGetMaxAppenderCount() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> sut = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Minimal no‑op appender implementation
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // For the purpose of this test the event never marks end‑of‑life
                return false;
            }
        };

        // By default the max appender count should be 0 (no limit)
        assertEquals("Default maxAppenderCount should be 0", 0, sut.getMaxAppenderCount());

        // Change the max appender count and verify the getter reflects the change
        sut.setMaxAppenderCount(5);
        assertEquals("maxAppenderCount should reflect the value set via setter", 5, sut.getMaxAppenderCount());
    }
}
