package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_detachAppender_8_STest {

    @Test
    public void testDetachAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock an appender with a known name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Attach the mock appender
        attachable.addAppender(mockAppender);
        assertTrue("Appender should be attached before detach", attachable.iteratorForAppenders().hasNext());

        // Detach using the correct name – should succeed
        boolean firstDetachResult = attachable.detachAppender("myAppender");
        assertTrue("detachAppender should return true for an existing appender", firstDetachResult);
        assertFalse("Appender list should be empty after successful detach",
                attachable.iteratorForAppenders().hasNext());

        // Detach the same name again – should fail because it's already removed
        boolean secondDetachResult = attachable.detachAppender("myAppender");
        assertFalse("detachAppender should return false when the appender is no longer present", secondDetachResult);

        // Detach a name that never existed – should also fail
        boolean unknownDetachResult = attachable.detachAppender("unknownAppender");
        assertFalse("detachAppender should return false for a never‑added appender name", unknownDetachResult);
    }
}
