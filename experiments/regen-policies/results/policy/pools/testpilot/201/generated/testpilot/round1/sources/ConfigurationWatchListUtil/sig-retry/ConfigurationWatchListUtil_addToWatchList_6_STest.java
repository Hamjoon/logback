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

import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchListUtil_addToWatchList_6_STest {

    @Test
    public void testAddToWatchList() throws Exception {
        // --------------------------------------------------------------------
        // Scenario 1 : createCWL == true and no existing watch list
        // --------------------------------------------------------------------
        URL url = new URL("file:/tmp/test.xml");

        // Mock Context and its StatusManager
        Context ctxCreate = Mockito.mock(Context.class);
        StatusManager smCreate = Mockito.mock(StatusManager.class);
        Mockito.when(ctxCreate.getStatusManager()).thenReturn(smCreate);
        // No watch list present initially
        Mockito.when(ctxCreate.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);

        // Call the method under test
        ConfigurationWatchListUtil.addToWatchList(ctxCreate, url, true);

        // Verify that a new ConfigurationWatchList was put into the context
        ArgumentCaptor<Object> cwlCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(ctxCreate).putObject(Mockito.eq(CoreConstants.CONFIGURATION_WATCH_LIST), cwlCaptor.capture());
        assertTrue("Object stored in context must be a ConfigurationWatchList",
                cwlCaptor.getValue() instanceof ConfigurationWatchList);
        ConfigurationWatchList createdCwl = (ConfigurationWatchList) cwlCaptor.getValue();

        // The newly created watch list must contain the URL.
        // Use reflection because getCopyOfWatchList() is not publicly available in the current version.
        Field watchListField = ConfigurationWatchList.class.getDeclaredField("watchList");
        watchListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> watchList = (List<URL>) watchListField.get(createdCwl);
        assertThat("Watch list should contain the supplied URL", watchList, hasItem(url));

        // Verify that an InfoStatus was added to the StatusManager with the correct message
        ArgumentCaptor<Status> statusCaptorInfo = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(smCreate).add(statusCaptorInfo.capture());
        Status infoStatus = statusCaptorInfo.getValue();
        assertTrue("Status should be an InfoStatus", infoStatus instanceof InfoStatus);
        assertThat(infoStatus.getMessage(), containsString(url.toString()));

        // --------------------------------------------------------------------
        // Scenario 2 : createCWL == false and no existing watch list
        // --------------------------------------------------------------------
        Context ctxNoCreate = Mockito.mock(Context.class);
        StatusManager smNoCreate = Mockito.mock(StatusManager.class);
        Mockito.when(ctxNoCreate.getStatusManager()).thenReturn(smNoCreate);
        Mockito.when(ctxNoCreate.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);

        // Call the method under test with createCWL = false
        ConfigurationWatchListUtil.addToWatchList(ctxNoCreate, url, false);

        // No putObject should have been invoked because we asked not to create a watch list
        Mockito.verify(ctxNoCreate, Mockito.never()).putObject(Mockito.anyString(), Mockito.any());

        // Verify that a WarnStatus was added to the StatusManager with the correct message
        ArgumentCaptor<Status> statusCaptorWarn = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(smNoCreate).add(statusCaptorWarn.capture());
        Status warnStatus = statusCaptorWarn.getValue();
        assertTrue("Status should be a WarnStatus", warnStatus instanceof WarnStatus);
        assertThat(warnStatus.getMessage(), containsString(url.toString()));
    }
}
