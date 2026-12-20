package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderAttachableImpl_detachAndStopAllAppenders_6_STest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Arrange: create an attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        Mockito.when(appender1.getName()).thenReturn("app1");
        Mockito.when(appender2.getName()).thenReturn("app2");

        // Add the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Pre‑condition checks: the appenders are attached
        assertNotNull("appender1 should be attached before detach", attachable.getAppender("app1"));
        assertNotNull("appender2 should be attached before detach", attachable.getAppender("app2"));
        assertThat("there should be two appenders attached", attachable.iteratorForAppenders().hasNext(), is(true));

        // Act: detach and stop all appenders
        attachable.detachAndStopAllAppenders();

        // Assert: each appender's stop() method was invoked exactly once
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // Assert: no appenders remain attached
        assertNull("appender1 should be detached after detachAndStopAllAppenders", attachable.getAppender("app1"));
        assertNull("appender2 should be detached after detachAndStopAllAppenders", attachable.getAppender("app2"));
        assertThat("iterator should be empty after detachAndStopAllAppenders",
                attachable.iteratorForAppenders().hasNext(), is(false));
    }
}
