package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AppenderAttachableImpl_detachAppender_7_SDTest {

    @Test
    public void testDetachAppender() {
        // Create the attachable implementation for a generic type (Object)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders and add them
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Detach the first appender – should succeed and call stop()
        boolean removedFirst = attachable.detachAppender(appender1);
        assertTrue("Appender1 should be removed", removedFirst);
        Mockito.verify(appender1).stop();

        // Verify the internal state: appender1 is no longer attached, appender2 still is
        assertFalse("Appender1 should no longer be attached", attachable.isAttached(appender1));
        assertTrue("Appender2 should still be attached", attachable.isAttached(appender2));

        // Attempt to detach an appender that was never attached – should return false and not call stop()
        @SuppressWarnings("unchecked")
        Appender<Object> appender3 = (Appender<Object>) Mockito.mock(Appender.class);
        boolean removedThird = attachable.detachAppender(appender3);
        assertFalse("Non‑attached appender should not be removed", removedThird);
        Mockito.verify(appender3, Mockito.never()).stop();

        // Final sanity check: only one appender (appender2) remains attached
        int count = 0;
        for (Appender<Object> a : attachable) {
            count++;
        }
        assertEquals("Exactly one appender should remain attached", 1, count);
        assertThat("Iterator should still have elements", attachable.iterator().hasNext(),
                Matchers.is(true));
    }
}
