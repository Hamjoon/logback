package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusUtil_addInfo_4_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Create the StatusUtil instance (the constructor that accepts a Context exists in Logback)
        StatusUtil statusUtil = new StatusUtil(mockContext);

        Object caller = new Object();
        String msg = "sample info message";

        // Act: invoke the method under test
        statusUtil.addInfo(caller, msg);

        // Assert: verify that an InfoStatus with the correct message and origin was added
        Mockito.verify(mockManager).add(Mockito.<Status>argThat((Status status) -> {
            if (!(status instanceof InfoStatus)) {
                return false;
            }
            InfoStatus infoStatus = (InfoStatus) status;
            return msg.equals(infoStatus.getMessage()) && caller.equals(infoStatus.getOrigin());
        }));
    }
}
