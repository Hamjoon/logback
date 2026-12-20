package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getMaxAppenderCount_5_STest {

    @Test
    public void testGetMaxAppenderCount() {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> sut = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Return a no‑op appender; its behaviour is irrelevant for this test
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            public Discriminator<Object> getDiscriminator() {
                // Discriminator is not needed for this particular test
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // For the purpose of this test we can simply return false
                return false;
            }
        };

        // Verify the default value (the implementation uses 0 to indicate “no limit”)
        assertEquals("Default maxAppenderCount should be 0", 0, sut.getMaxAppenderCount());

        // Change the value and verify the getter reflects the change
        sut.setMaxAppenderCount(7);
        assertEquals("maxAppenderCount should reflect the value set via setter", 7, sut.getMaxAppenderCount());
    }
}
