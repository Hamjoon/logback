package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AppenderAttachableImpl_detachAppender_8_SBDTest {

    @Test
    public void testDetachAppender() {
        // Create the attachable instance (raw type is fine for the test)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders with distinct names
        @SuppressWarnings("unchecked")
        Appender<Object> firstAppender = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> secondAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(firstAppender.getName()).thenReturn("first");
        Mockito.when(secondAppender.getName()).thenReturn("second");

        // Add both appenders
        attachable.addAppender(firstAppender);
        attachable.addAppender(secondAppender);

        // 1. Detach an existing appender – should return true and remove it
        assertTrue("Existing appender should be detached", attachable.detachAppender("first"));
        // Verify that only the second appender remains
        assertThat("One appender should remain after first removal",
                attachable.iteratorForAppenders().hasNext(), Matchers.is(true));

        // 2. Attempt to detach a non‑existent appender – should return false and leave list unchanged
        assertFalse("Non‑existent appender should not be detached", attachable.detachAppender("missing"));
        // Still only one appender present
        assertThat("Appender list size should stay unchanged after failed detach",
                attachable.iteratorForAppenders().hasNext(), Matchers.is(true));

        // 3. Pass a null name – should return false and not affect the list
        assertFalse("Null name should not detach any appender", attachable.detachAppender((String) null));
        assertThat("Appender list should remain unchanged after null detach",
                attachable.iteratorForAppenders().hasNext(), Matchers.is(true));

        // 4. Detach the remaining appender – list should become empty
        assertTrue("Second appender should be detached", attachable.detachAppender("second"));
        assertFalse("Appender list should be empty after removing all appenders",
                attachable.iteratorForAppenders().hasNext());
    }
}
