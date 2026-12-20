package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getMaxAppenderCount_5_SBTest {

    @Test
    public void testGetMaxAppenderCount() {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> sut = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> createAppender(String discriminatingValue) {
                // Not needed for this test
                return null;
            }

            @Override
            public String getDiscriminatorKey() {
                // Not needed for this test
                return "dummyKey";
            }

            @Override
            public String getDiscriminatorValue() {
                // Not needed for this test
                return "dummyValue";
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // Not needed for this test
                return false;
            }
        };

        // Verify the default value (the implementation uses 0 to mean “no limit”)
        assertEquals("Default maxAppenderCount should be 0", 0, sut.getMaxAppenderCount());

        // Change the value and verify the getter reflects the change
        sut.setMaxAppenderCount(7);
        assertEquals("After setting, maxAppenderCount should be 7", 7, sut.getMaxAppenderCount());
    }
}
