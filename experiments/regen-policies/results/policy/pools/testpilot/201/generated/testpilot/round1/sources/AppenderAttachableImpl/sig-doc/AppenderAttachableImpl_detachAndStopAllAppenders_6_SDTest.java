package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Iterator;

/**
 * Tests for {@link AppenderAttachableImpl#detachAndStopAllAppenders()}.
 */
public class AppenderAttachableImpl_detachAndStopAllAppenders_6_SDTest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Create two mock appenders
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = Mockito.mock(Appender.class);

        // Give them distinct names (used by getAppender(name))
        Mockito.when(appender1.getName()).thenReturn("appender1");
        Mockito.when(appender2.getName()).thenReturn("appender2");

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Verify they are attached before the operation
        assertNotNull(attachable.getAppender("appender1"));
        assertNotNull(attachable.getAppender("appender2"));
        Iterator<Appender<Object>> beforeIter = attachable.iteratorForAppenders();
        assertTrue(beforeIter.hasNext());

        // Invoke the method under test
        attachable.detachAndStopAllAppenders();

        // Verify that stop() was called exactly once on each appender
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // After detaching, the appenders should no longer be reachable
        assertNull(attachable.getAppender("appender1"));
        assertNull(attachable.getAppender("appender2"));

        // The internal collection should be empty
        Iterator<Appender<Object>> afterIter = attachable.iteratorForAppenders();
        assertFalse(afterIter.hasNext());

        // Additionally, using a Hamcrest matcher for clarity
        assertThat("All appenders should be detached", attachable.iteratorForAppenders().hasNext(), is(false));
    }
}
