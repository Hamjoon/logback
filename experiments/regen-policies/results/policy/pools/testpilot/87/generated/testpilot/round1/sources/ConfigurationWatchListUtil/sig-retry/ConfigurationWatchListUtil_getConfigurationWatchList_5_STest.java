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

        // delegate getObject / putObject to the map
        Mockito.when(context.getObject(Mockito.anyString()))
               .thenAnswer(invocation -> store.get(invocation.getArgument(0)));
        Mockito.doAnswer(invocation -> {
            store.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(context).putObject(Mockito.anyString(), Mockito.any());

        // status manager is always available
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // ----- Act & Assert – first call returns null (no watch list present) -----
        ConfigurationWatchList cwl1 = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertNull("When no ConfigurationWatchList is stored the method should return null", cwl1);
        // no status should be added on a simple miss
        Mockito.verify(statusManager, Mockito.never()).add(Mockito.any(Status.class));

        // ----- Arrange – put a proper ConfigurationWatchList into the context -----
        ConfigurationWatchList created = new ConfigurationWatchList(context);
        store.put(CoreConstants.CONFIGURATION_WATCH_LIST, created);

        // ----- Act & Assert – now the method returns the stored instance ----------
        ConfigurationWatchList cwl2 = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertNotNull("A stored ConfigurationWatchList should be returned", cwl2);
        assertSame("The returned instance must be the same as the stored one", created, cwl2);
        // still no status should be added because the object is already present
        Mockito.verify(statusManager, Mockito.never()).add(Mockito.any(Status.class));

        // ----- Arrange – replace the stored object with a wrong‑type value ----------
        store.put(CoreConstants.CONFIGURATION_WATCH_LIST, "I am not a watch list");

        // ----- Act – call method with wrong type ---------------------------------
        ConfigurationWatchList cwlWrong = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertNull("When the stored object is of the wrong type the method should return null", cwlWrong);

        // verify that a WarnStatus was added for the type mismatch
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(statusManager, Mockito.times(1)).add(statusCaptor.capture());
        Status warning = statusCaptor.getValue();
        assertThat(warning, instanceOf(WarnStatus.class));
        assertThat(warning.getMessage(), containsString("is not a ConfigurationWatchList"));
    }
}
