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
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // give the mocks names – the implementation uses the name only for logging,
        // but stubbing it makes the mock more realistic
        Mockito.when(appender1.getName()).thenReturn("appender1");
        Mockito.when(appender2.getName()).thenReturn("appender2");

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Sanity‑check that the attachable really holds the two appenders
        assertTrue("Should have at least one attached appender before detaching",
                attachable.iteratorForAppenders().hasNext());

        // Act: detach and stop all attached appenders
        attachable.detachAndStopAllAppenders();

        // Assert: each appender's stop() method must have been called exactly once
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // And the internal list of appenders must now be empty
        assertFalse("All appenders should have been detached",
                attachable.iteratorForAppenders().hasNext());
    }
}
