package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigurationWatchListUtil_watchPredicateFulfilled_3_STest {

    @Test
    public void testWatchPredicateFulfilled() {
        // ----------- non‑empty watch list (should return true and log InfoStatus ----------
        Context ctxNonEmpty = Mockito.mock(Context.class);
        ConfigurationWatchList cwlNonEmpty = Mockito.mock(ConfigurationWatchList.class);
        StatusManager smNonEmpty = Mockito.mock(StatusManager.class);

        Mockito.when(ctxNonEmpty.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(cwlNonEmpty);
        Mockito.when(ctxNonEmpty.getStatusManager())
               .thenReturn(smNonEmpty);
        // ConfigurationWatchList uses isEmpty() to indicate an empty watch list
        Mockito.when(cwlNonEmpty.isEmpty())
               .thenReturn(false);

        boolean resultNonEmpty = ConfigurationWatchListUtil.watchPredicateFulfilled(ctxNonEmpty);
        assertTrue("Predicate should be fulfilled when watch list is not empty", resultNonEmpty);
        Mockito.verify(smNonEmpty).add(Mockito.argThat(
                (Status s) -> s instanceof InfoStatus));

        // ----------- empty watch list (should return false and log WarnStatus ----------
        Context ctxEmpty = Mockito.mock(Context.class);
        ConfigurationWatchList cwlEmpty = Mockito.mock(ConfigurationWatchList.class);
        StatusManager smEmpty = Mockito.mock(StatusManager.class);

        Mockito.when(ctxEmpty.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(cwlEmpty);
        Mockito.when(ctxEmpty.getStatusManager())
               .thenReturn(smEmpty);
        Mockito.when(cwlEmpty.isEmpty())
               .thenReturn(true);

        boolean resultEmpty = ConfigurationWatchListUtil.watchPredicateFulfilled(ctxEmpty);
        assertFalse("Predicate should not be fulfilled when watch list is empty", resultEmpty);
        Mockito.verify(smEmpty).add(Mockito.argThat(
                (Status s) -> s instanceof WarnStatus));
    }
}
