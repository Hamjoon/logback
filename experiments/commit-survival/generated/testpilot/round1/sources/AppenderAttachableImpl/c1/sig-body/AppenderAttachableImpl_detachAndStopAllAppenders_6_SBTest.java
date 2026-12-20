package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAndStopAllAppenders()}.
 */
public class AppenderAttachableImpl_detachAndStopAllAppenders_6_SBTest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Arrange: create an attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = Mockito.mock(Appender.class);

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Pre‑condition checks
        assertTrue("Appender1 should be attached before detach", attachable.isAttached(appender1));
        assertTrue("Appender2 should be attached before detach", attachable.isAttached(appender2));
        assertThat("There should be two appenders attached", 
                   attachable.iteratorForAppenders(), iterableWithSize(2));

        // Act: detach and stop all appenders
        attachable.detachAndStopAllAppenders();

        // Assert: each appender's stop() method was invoked exactly once
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // Assert: the attachable no longer reports the appenders as attached
        assertFalse("Appender1 should no longer be attached", attachable.isAttached(appender1));
        assertFalse("Appender2 should no longer be attached", attachable.isAttached(appender2));

        // Assert: the internal list is cleared (iterator has no elements)
        assertThat("Appender list should be empty after detachAndStopAllAppenders",
                   attachable.iteratorForAppenders(), iterableWithSize(0));
    }
}
