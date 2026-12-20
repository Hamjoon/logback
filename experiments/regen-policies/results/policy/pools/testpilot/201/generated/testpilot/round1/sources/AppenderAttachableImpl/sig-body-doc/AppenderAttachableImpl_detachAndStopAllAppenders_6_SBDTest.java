package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderAttachableImpl_detachAndStopAllAppenders_6_SBDTest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Logback's addAppender requires a non‑null name
        Mockito.when(appender1.getName()).thenReturn("APP1");
        Mockito.when(appender2.getName()).thenReturn("APP2");

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Act: detach and stop all attached appenders
        attachable.detachAndStopAllAppenders();

        // Assert: each appender's stop() method was invoked exactly once
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // Assert: the internal appender list is now empty
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertThat("Appender list should be empty after detachAndStopAllAppenders", it.hasNext(), is(false));
    }
}
