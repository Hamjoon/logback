package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchList_setMainURL_3_SBDTest {

    @Test
    public void testSetMainURL() throws Exception {
        // -----------------------------------------------------------------
        // 1. Passing null – should set mainURL to null and not add any file to watch
        // -----------------------------------------------------------------
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        watchList.setMainURL(null);

        // mainURL must be null
        assertThat(watchList.getMainURL(), is(nullValue()));

        // no files should have been added to the watch list
        List<File> filesAfterNull = watchList.getCopyOfFileWatchList();
        assertThat(filesAfterNull, is(empty()));

        // -----------------------------------------------------------------
        // 2. Passing a real URL – should set mainURL and add the file to watch
        // -----------------------------------------------------------------
        // create a temporary file and obtain its URL
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();

        // invoke the method under test
        watchList.setMainURL(fileUrl);

        // mainURL must now be the URL we supplied
        assertThat(watchList.getMainURL(), is(fileUrl));

        // the file represented by the URL must have been added to the watch list
        List<File> filesAfterUrl = watchList.getCopyOfFileWatchList();
        assertThat(filesAfterUrl, hasSize(1));
        assertThat(filesAfterUrl.get(0).toURI().toURL(), is(fileUrl));
    }
}
