package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchList_setMainURL_3_SBDTest {

    @Test
    public void testSetMainURL() throws Exception {
        // create a spy so we can verify internal calls
        ConfigurationWatchList watchList = Mockito.spy(new ConfigurationWatchList());

        // -------------------------------------------------
        // 1. Passing null – should set mainURL to null and NOT call addAsFileToWatch
        // -------------------------------------------------
        watchList.setMainURL(null);

        // mainURL must be null
        assertThat(watchList.getMainURL(), is(nullValue()));

        // addAsFileToWatch must never have been invoked
        Mockito.verify(watchList, Mockito.never()).addAsFileToWatch(Mockito.any(URL.class));

        // -------------------------------------------------
        // 2. Passing a real URL – should set mainURL and invoke addAsFileToWatch once
        // -------------------------------------------------
        // reset previous interactions to isolate the second part
        Mockito.clearInvocations(watchList);

        // create a temporary file and obtain its URL
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();

        // invoke the method under test
        watchList.setMainURL(fileUrl);

        // mainURL must now be the URL we supplied
        assertThat(watchList.getMainURL(), is(fileUrl));

        // addAsFileToWatch must have been called exactly once with the same URL
        Mockito.verify(watchList, Mockito.times(1)).addAsFileToWatch(fileUrl);
    }
}
