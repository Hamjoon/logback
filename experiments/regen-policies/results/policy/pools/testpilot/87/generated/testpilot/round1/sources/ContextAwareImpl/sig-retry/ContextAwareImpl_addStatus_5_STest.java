package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareImpl_addStatus_5_STest {

    @Test
    public void testAddStatus() throws Exception {
        // ----- Scenario 1: Context provides a StatusManager -----
        // Mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the ContextAwareImpl with the mocked Context (origin can be any object)
        ContextAwareImpl aware = new ContextAwareImpl(mockContext, new Object());

        // Create a status and add it
        Status infoStatus = new InfoStatus("info message", aware);
        aware.addStatus(infoStatus);

        // Verify that the status was delegated to the StatusManager obtained from the Context
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(infoStatus);

        // ----- Scenario 2: Directly set a StatusManager (no Context) -----
        // Mock a standalone StatusManager
        StatusManager directStatusManager = Mockito.mock(StatusManager.class);

        // Create another ContextAwareImpl without a Context
        ContextAwareImpl awareDirect = new ContextAwareImpl(null, new Object());

        // Use reflection to inject the mocked StatusManager directly (the setter is not public in this version)
        Field smField = ContextAwareImpl.class.getDeclaredField("statusManager");
        smField.setAccessible(true);
        smField.set(awareDirect, directStatusManager);

        // Create a different status and add it
        Status warnStatus = new WarnStatus("warning message", awareDirect);
        awareDirect.addStatus(warnStatus);

        // Verify that the status was delegated to the directly set StatusManager
        Mockito.verify(directStatusManager, Mockito.times(1)).add(warnStatus);
    }
}
