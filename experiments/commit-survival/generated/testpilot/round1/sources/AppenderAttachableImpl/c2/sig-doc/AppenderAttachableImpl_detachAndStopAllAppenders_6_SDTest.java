package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAndStopAllAppenders()}.
 */
public class AppenderAttachableImpl_detachAndStopAllAppenders_6_SDTest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Create the attachable implementation (raw type is fine for the test)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = Mockito.mock(Appender.class);

        // Give the mocks names – the implementation uses the name when detaching by name
        Mockito.when(appender1.getName()).thenReturn("appender1");
        Mockito.when(appender2.getName()).thenReturn("appender2");

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Verify that they are attached before the operation
        assertTrue(attachable.isAttached(appender1));
        assertTrue(attachable.isAttached(appender2));

        // Invoke the method under test
        attachable.detachAndStopAllAppenders();

        // Each appender must have been stopped exactly once
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // After detaching, the internal list must be empty
        assertFalse("Appender list should be empty after detachAndStopAllAppenders",
                attachable.iteratorForAppenders().hasNext());

        // A second call must not cause any further interactions with the appenders
        attachable.detachAndStopAllAppenders();
        Mockito.verifyNoMoreInteractions(appender1, appender2);
    }
}
