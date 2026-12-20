package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(Appender)}.
 */
public class AppenderAttachableImpl_detachAppender_7_SDTest {

    @Test
    public void testDetachAppender() {
        // Arrange: create an attachable and two mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> attachedAppender = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> nonAttachedAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Add the first appender so it is attached
        attachable.addAppender(attachedAppender);

        // Act & Assert: detaching an attached appender should succeed
        boolean removed = attachable.detachAppender(attachedAppender);
        assertTrue("detachAppender should return true for an attached appender", removed);
        // The appender must no longer be reported as attached
        assertFalse("Appender should no longer be attached after detachment",
                attachable.isAttached(attachedAppender));

        // Act & Assert: detaching an appender that was never attached should fail
        boolean notRemoved = attachable.detachAppender(nonAttachedAppender);
        assertFalse("detachAppender should return false for a non‑attached appender", notRemoved);

        // The internal list should now be empty
        assertThat("No appenders should remain after removal",
                attachable.iteratorForAppenders().hasNext(),
                Matchers.is(false));
    }
}
