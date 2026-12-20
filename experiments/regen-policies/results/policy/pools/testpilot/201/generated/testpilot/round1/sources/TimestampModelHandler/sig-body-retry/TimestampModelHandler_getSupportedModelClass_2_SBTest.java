package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TimestampModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create the handler instance with a concrete Context implementation
        TimestampModelHandler handler = new TimestampModelHandler(new ContextBase());

        // Act: invoke the method under test
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: it should return TimestampModel.class
        assertEquals(TimestampModel.class, supportedClass);
        // Additional Hamcrest assertion for completeness
        assertThat(supportedClass, Matchers.sameInstance(TimestampModel.class));
    }
}
