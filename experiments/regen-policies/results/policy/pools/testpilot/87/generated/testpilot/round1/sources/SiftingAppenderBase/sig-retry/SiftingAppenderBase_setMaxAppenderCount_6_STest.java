package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SiftingAppenderBase#setMaxAppenderCount(int)}.
 */
public class SiftingAppenderBase_setMaxAppenderCount_6_STest {

    @Test
    public void testSetMaxAppenderCount() throws Exception {
        // Create a minimal concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> sut = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // a no‑op appender sufficient for the test
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no operation
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // For the purpose of this test the event never marks end‑of‑life
                return false;
            }
        };

        // Verify the default value (the source code defines it as 0)
        assertEquals("Default maxAppenderCount should be 0", 0, getMaxAppenderCount(sut));

        // Set a new value and verify that the internal field is updated
        int newLimit = 7;
        sut.setMaxAppenderCount(newLimit);
        assertEquals("maxAppenderCount should be updated to the value passed to the setter",
                newLimit, getMaxAppenderCount(sut));
    }

    /**
     * Uses reflection to read the private {@code maxAppenderCount} field from
     * {@link SiftingAppenderBase}. This avoids depending on a public getter that
     * may not exist in all Logback versions.
     */
    private int getMaxAppenderCount(SiftingAppenderBase<?> instance) throws Exception {
        Field field = SiftingAppenderBase.class.getDeclaredField("maxAppenderCount");
        field.setAccessible(true);
        return field.getInt(instance);
    }
}
