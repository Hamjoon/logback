package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link StatusUtil#addStatus(Status)}.
 */
public class StatusUtil_addStatus_3_STest {

    @Test
    public void testAddStatus() {
        // Arrange: mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Create a concrete Status instance whose origin is the mocked Context
        InfoStatus status = new InfoStatus("test message", mockContext);

        // Act: invoke the method under test
        StatusUtil.addStatus(status);

        // Assert: the status should have been added to the context's StatusManager exactly once
        Mockito.verify(mockManager, Mockito.times(1)).add(status);
    }
}
