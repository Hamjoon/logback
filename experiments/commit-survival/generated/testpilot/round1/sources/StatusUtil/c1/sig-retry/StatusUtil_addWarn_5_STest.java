package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusUtil_addWarn_5_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create mocks for ContextAware, Context and StatusManager
        ContextAware caller = Mockito.mock(ContextAware.class);
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);

        // Stub the interactions so that StatusUtil can retrieve the StatusManager
        Mockito.when(caller.getContext()).thenReturn(context);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        String testMessage = "Something went wrong";

        // Act: invoke the method under test using an instance of StatusUtil
        StatusUtil statusUtil = new StatusUtil();
        statusUtil.addWarn(caller, testMessage);

        // Assert: verify that a WarnStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(statusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(WarnStatus.class));
        assertThat(capturedStatus.getMessage(), is(testMessage));
        assertThat(capturedStatus.getOrigin(), sameInstance(caller));
    }
}
