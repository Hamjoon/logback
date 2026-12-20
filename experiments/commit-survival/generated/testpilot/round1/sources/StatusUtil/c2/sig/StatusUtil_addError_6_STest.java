package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StatusUtil_addError_6_STest {

    @Test
    public void testAddError() {
        // Arrange – a mock Context and a mock ContextAware that returns it
        Context mockContext = mock(Context.class);
        ContextAware mockAware = mock(ContextAware.class);
        when(mockAware.getContext()).thenReturn(mockContext);

        // The throwable we will pass
        RuntimeException cause = new RuntimeException("boom");

        // Act – invoke the method under test
        StatusUtil.addError(mockAware, "something went wrong", cause);

        // Assert – verify that the context received exactly one ErrorStatus with the right data
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockContext, times(1)).addStatus(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(ErrorStatus.class));
        assertThat(captured.getMessage(), is("something went wrong"));
        assertThat(captured.getThrowable(), sameInstance(cause));

        // Also verify that the ContextAware itself was not used to add the status directly
        verify(mockAware, never()).addStatus(any(Status.class));
    }
}
