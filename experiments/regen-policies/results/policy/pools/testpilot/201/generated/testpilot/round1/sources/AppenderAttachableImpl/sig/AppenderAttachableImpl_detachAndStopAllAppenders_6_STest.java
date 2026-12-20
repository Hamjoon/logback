package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAndStopAllAppenders()}.
 */
public class AppenderAttachableImpl_detachAndStopAllAppenders_6_STest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // Attach them
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Verify that the attachable reports having appenders before the call
        assertThat(attachable.iteratorForAppenders().hasNext(), Matchers.is(true));

        // Invoke the method under test
        attachable.detachAndStopAllAppenders();

        // Each attached appender must have been stopped exactly once
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // After detaching and stopping, the internal list must be empty
        assertThat(attachable.iteratorForAppenders().hasNext(), Matchers.is(false));
    }
}
