package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_detachAppender_7_STest {

    @Test
    public void testDetachAppender() {
        // Create the attachable implementation and two mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // Stub getName() to avoid potential NPEs inside the implementation
        Mockito.when(appender1.getName()).thenReturn("appender1");
        Mockito.when(appender2.getName()).thenReturn("appender2");

        // Attach the first appender
        attachable.addAppender(appender1);
        assertTrue("Appender1 should be attached after addAppender()", containsAppender(attachable, appender1));

        // Detach the attached appender – expect true and removal from the list
        boolean removed = attachable.detachAppender(appender1);
        assertTrue("detachAppender should return true for an attached appender", removed);
        assertFalse("Appender1 should no longer be attached after detach", containsAppender(attachable, appender1));

        // Attempt to detach an appender that was never attached – expect false
        boolean notRemoved = attachable.detachAppender(appender2);
        assertFalse("detachAppender should return false for a non‑attached appender", notRemoved);
    }

    /**
     * Helper that checks whether the given appender is present in the attachable's internal list.
     */
    private boolean containsAppender(AppenderAttachableImpl<Object> attachable, Appender<Object> appender) {
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            if (it.next() == appender) {
                return true;
            }
        }
        return false;
    }
}
