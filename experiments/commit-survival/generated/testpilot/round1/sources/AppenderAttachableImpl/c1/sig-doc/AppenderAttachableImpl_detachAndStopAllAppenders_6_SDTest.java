package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderAttachableImpl_detachAndStopAllAppenders_6_SDTest {

    @Test
    public void testDetachAndStopAllAppenders() {
        // Create the attachable implementation (raw type is sufficient for the test)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders so we can verify that stop() is invoked on each
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // Attach the mock appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Sanity‑check that the appenders are indeed attached
        Iterator<Appender<Object>> beforeIter = attachable.iteratorForAppenders();
        assertThat(beforeIter.hasNext(), is(true));
        // consume the iterator to count elements
        int count = 0;
        while (beforeIter.hasNext()) {
            beforeIter.next();
            count++;
        }
        assertThat(count, is(2));

        // Invoke the method under test
        attachable.detachAndStopAllAppenders();

        // Verify that stop() was called exactly once on each appender
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // After detaching, the internal list must be empty
        Iterator<Appender<Object>> afterIter = attachable.iteratorForAppenders();
        assertThat(afterIter.hasNext(), is(false));

        // Calling the method again when no appenders are attached must be a no‑op and not throw
        attachable.detachAndStopAllAppenders(); // should not raise an exception
    }
}
