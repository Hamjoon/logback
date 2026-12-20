package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_addToWatchList_6_SBTest {

    /**
     * Helper that extracts the internal {@code watchList} from a {@link ConfigurationWatchList}
     * via reflection. This is required because the public {@code getCopyOfWatchList()}
     * method is not available in the version of Logback used for the test.
     */
    @SuppressWarnings("unchecked")
    private List<URL> getWatchList(ConfigurationWatchList cwl) throws Exception {
        Field field = ConfigurationWatchList.class.getDeclaredField("watchList");
        field.setAccessible(true);
        return (List<URL>) field.get(cwl);
    }

    @Test
    public void testAddToWatchList() throws Exception {
        // ------------------------------------------------------------
        // 1. happy path – watchable protocol, createCWL = true
        // ------------------------------------------------------------
        Context context = new ContextBase();
        URL fileUrl = new URL("file:/tmp/test.xml");

        // invoke the method under test
        ConfigurationWatchListUtil.addToWatchList(context, fileUrl, true);

        // a) a ConfigurationWatchList must have been created and stored in the context
        Object obj = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should be registered in the context", obj);
        assertTrue("Object stored under CONFIGURATION_WATCH_LIST must be a ConfigurationWatchList",
                obj instanceof ConfigurationWatchList);
        ConfigurationWatchList cwl = (ConfigurationWatchList) obj;

        // b) the URL must be present in the watch list
        List<URL> watched = getWatchList(cwl);
        assertTrue("Watch list should contain the file URL", watched.contains(fileUrl));

        // c) an INFO status about adding the URL must have been recorded
        StatusManager sm = context.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();
        boolean hasAddInfo = statuses.stream()
                .filter(s -> s instanceof InfoStatus)
                .anyMatch(s -> s.getMessage().contains("Will add [" + fileUrl + "]"));
        assertTrue("An InfoStatus announcing the addition must be present", hasAddInfo);

        // ------------------------------------------------------------
        // 2. non‑watchable protocol – createCWL = false (no new CWL should be created)
        // ------------------------------------------------------------
        URL ftpUrl = new URL("ftp://example.com/config.xml");
        ConfigurationWatchListUtil.addToWatchList(context, ftpUrl, false);

        // a) the watch list must remain unchanged (ftp URL not added)
        watched = getWatchList(cwl);
        assertFalse("Watch list must not contain the non‑watchable FTP URL", watched.contains(ftpUrl));

        // b) an INFO status explaining why the URL is not added must be present
        statuses = sm.getCopyOfStatusList(); // re‑fetch after second call
        boolean hasNotAddInfo = statuses.stream()
                .filter(s -> s instanceof InfoStatus)
                .anyMatch(s -> s.getMessage().contains("will not add configuration file [" + ftpUrl + "]"));
        assertTrue("An InfoStatus explaining the non‑watchable protocol must be present", hasNotAddInfo);

        // c) no WARN status should have been emitted for either call
        boolean hasWarn = statuses.stream().anyMatch(s -> s instanceof WarnStatus);
        assertFalse("No WarnStatus should be emitted for the tested scenarios", hasWarn);
    }
}
