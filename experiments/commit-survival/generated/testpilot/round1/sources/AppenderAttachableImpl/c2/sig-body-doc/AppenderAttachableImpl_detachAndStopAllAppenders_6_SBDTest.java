package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderAttachableImpl_detachAndStopAllAppenders_6_SBDTest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Arrange: create an attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // The attachable uses the appender's name for some operations; give them distinct names
        Mockito.when(appender1.getName()).thenReturn("appender1");
        Mockito.when(appender2.getName()).thenReturn("appender2");

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Pre‑condition checks
        assertTrue(attachable.isAttached(appender1));
        assertTrue(attachable.isAttached(appender2));
        assertThat(attachable.iteratorForAppenders().hasNext(), is(true));

        // Act: detach and stop all appenders
        attachable.detachAndStopAllAppenders();

        // Assert: each appender's stop() method was invoked exactly once
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // Assert: the attachable no longer reports the appenders as attached
        assertFalse(attachable.isAttached(appender1));
        assertFalse(attachable.isAttached(appender2));

        // Assert: the internal list is now empty
        assertThat(attachable.iteratorForAppenders().hasNext(), is(false));
    }
}
