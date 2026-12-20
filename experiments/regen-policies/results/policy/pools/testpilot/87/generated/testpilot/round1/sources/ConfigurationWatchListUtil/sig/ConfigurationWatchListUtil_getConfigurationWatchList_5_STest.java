package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchListUtil_getConfigurationWatchList_5_STest {

    @Test
    public void testGetConfigurationWatchList() {
        // ----- Arrange -------------------------------------------------------
        // a simple mutable context stub backed by a map
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Map<String, Object> store = new HashMap<>();

        // getObject / putObject delegate to the map
        Mockito.when(context.getObject(Mockito.anyString()))
               .thenAnswer(invocation -> store.get(invocation.getArgument(0)));
        Mockito.doAnswer(invocation -> {
            store.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(context).putObject(Mockito.anyString(), Mockito.any());

        // status manager is always available
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // ----- Act & Assert – first call creates a new watch list -------------
        ConfigurationWatchList cwl1 = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertNotNull("A ConfigurationWatchList should be created on first call", cwl1);
        assertSame("The stored object must be the same instance returned", cwl1,
                store.get(CoreConstants.CONFIGURATION_WATCH_LIST));

        // verify that an InfoStatus was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(statusManager, Mockito.times(1)).add(statusCaptor.capture());
        Status firstStatus = statusCaptor.getValue();
        assertThat(firstStatus, instanceOf(InfoStatus.class));
        assertThat(firstStatus.getMessage(), containsString("Created new ConfigurationWatchList"));

        // ----- Act & Assert – second call returns the same instance -----------
        ConfigurationWatchList cwl2 = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertSame("Subsequent calls must return the same ConfigurationWatchList instance", cwl1, cwl2);
        // no additional status should be added
        Mockito.verify(statusManager, Mockito.times(1)).add(Mockito.any(Status.class));

        // ----- Arrange – put a wrong‑type object under the key -----------------
        store.put(CoreConstants.CONFIGURATION_WATCH_LIST, "I am not a watch list");

        // ----- Act – call method with wrong type --------------------------------
        ConfigurationWatchList cwlWrong = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertNull("When the stored object is of the wrong type the method should return null", cwlWrong);

        // verify that a WarnStatus was added for the type mismatch
        Mockito.verify(statusManager, Mockito.times(2)).add(statusCaptor.capture());
        Status secondStatus = statusCaptor.getAllValues().get(1);
        assertThat(secondStatus, instanceOf(WarnStatus.class));
        assertThat(secondStatus.getMessage(), containsString("is not a ConfigurationWatchList"));
    }
}
