package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Test for {@link SaxEventRecorder#addWarn(String, Throwable)}.
 */
public class SaxEventRecorder_addWarn_23_STest {

    @Test
    public void testAddWarn() throws Exception {
        // Arrange: create a recorder with a dummy context
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        String warningMessage = "something went wrong";
        IllegalArgumentException cause = new IllegalArgumentException("root cause");

        // Act: invoke the method under test
        recorder.addWarn(warningMessage, cause);

        // Assert: the recorder must have stored a single WARN status with the given message and throwable
        // The internal list is defined in ContextAwareImpl (the superclass), so we obtain it via reflection.
        Class<?> superClass = SaxEventRecorder.class.getSuperclass(); // ContextAwareImpl
        Field statusListField = superClass.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(recorder);

        assertNotNull("status list should not be null", statusList);
        assertThat("exactly one status should have been recorded", statusList, Matchers.hasSize(1));

        Status recordedStatus = statusList.get(0);
        assertEquals("status level must be WARN", Status.WARN, recordedStatus.getLevel());
        assertEquals("status message must match", warningMessage, recordedStatus.getMessage());
        assertSame("status throwable must be the same instance passed in", cause, recordedStatus.getThrowable());
    }
}
