package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchList_changeDetectedInURL_11_SBTest {

    @Test
    public void testChangeDetectedInURL() throws IOException, InterruptedException {
        // ----- 1. create a temporary file that will act as the watched resource -----
        File tempFile = File.createTempFile("watchlist-test", ".txt");
        tempFile.deleteOnExit();

        // write initial content
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("first");
        }

        // make sure the file system registers a distinct timestamp
        tempFile.setLastModified(System.currentTimeMillis());
        Thread.sleep(1100); // OS timestamp granularity (usually 1 s)

        URL fileUrl = tempFile.toURI().toURL();

        // ----- 2. set up ConfigurationWatchList and add the URL to the watch list -----
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.setContext(new ContextBase());
        watchList.addToWatchList(fileUrl);

        // ----- 3. First invocation: no previous hash (BUF_ZERO) → should return null -----
        URL firstResult = watchList.changeDetectedInURL();
        assertNull("When no previous hash is stored the method must return null", firstResult);

        // ----- 4. Change the file content to simulate a modification -----
        try (FileWriter fw = new FileWriter(tempFile, false)) {
            fw.write("second");
        }
        // force a new last‑modified time so the watch list can notice the change
        tempFile.setLastModified(System.currentTimeMillis());
        Thread.sleep(1100); // ensure the new timestamp is different from the previous one

        // ----- 5. Second invocation: hash differs from the stored one → should return the URL -----
        URL secondResult = watchList.changeDetectedInURL();
        assertNotNull("A change in the file must be detected and the URL returned", secondResult);
        assertEquals("The returned URL must be the one that was added to the watch list", fileUrl, secondResult);
    }
}
