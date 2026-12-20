package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link DelayingListAppender#setDelay(int)}.
 */
public class DelayingListAppender_setDelay_1_SBTest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create the appender instance
        DelayingListAppender appender = new DelayingListAppender();

        // Act: set a specific delay
        int expectedDelay = 250; // milliseconds
        appender.setDelay(expectedDelay);

        // Assert: the private field "delay" must contain the value we set.
        // Use reflection because the field is not exposed publicly.
        Field delayField = DelayingListAppender.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        int actualDelay = (int) delayField.get(appender);

        assertEquals("The delay field should be set to the value passed to setDelay()", 
                     expectedDelay, actualDelay);
    }
}
