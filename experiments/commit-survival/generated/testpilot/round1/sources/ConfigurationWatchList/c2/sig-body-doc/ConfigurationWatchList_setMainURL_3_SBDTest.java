package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(java.net.URL)}.
 */
public class ConfigurationWatchList_setMainURL_3_SBDTest {

    @Test
    public void testSetMainURL() throws Exception {
        // ---------- non‑null URL ----------
        ConfigurationWatchList watchList = Mockito.spy(new ConfigurationWatchList());

        URL url = new URL("file:/tmp/config.xml");
        watchList.setMainURL(url);

        // verify that the protected addAsFileToWatch(URL) method was invoked exactly once
        Mockito.verify(watchList, Mockito.times(1)).addAsFileToWatch(url);

        // verify that the internal field mainURL was set correctly
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        assertSame("mainURL field should contain the URL passed to setMainURL", url, mainURLField.get(watchList));

        // ---------- null URL ----------
        ConfigurationWatchList watchListNull = Mockito.spy(new ConfigurationWatchList());

        watchListNull.setMainURL(null);

        // addAsFileToWatch must NOT be called for a null argument
        Mockito.verify(watchListNull, Mockito.never()).addAsFileToWatch(Mockito.any(URL.class));

        // the internal field mainURL must be null
        Field mainURLFieldNull = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLFieldNull.setAccessible(true);
        assertNull("mainURL field should be null after setMainURL(null)", mainURLFieldNull.get(watchListNull));
    }
}
