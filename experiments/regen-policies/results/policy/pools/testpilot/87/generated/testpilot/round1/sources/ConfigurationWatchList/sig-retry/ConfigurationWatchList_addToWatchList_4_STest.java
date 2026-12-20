package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchList_addToWatchList_4_STest {

    @Test
    public void testAddToWatchList() throws Exception {
        // create a temporary file that will be used as the configuration source
        File tempFile = File.createTempFile("cwl-test", ".xml");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();

        // instantiate the class under test and give it a mock Context (required for logging)
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        Context mockContext = Mockito.mock(Context.class);
        watchList.setContext(mockContext);

        // first addition – the list should contain exactly one watchdog pointing to the file
        watchList.addToWatchList(fileUrl);
        List<?> watchdogs = watchList.getCopyOfFileWatchList();
        assertEquals("Watch list should contain one entry after first add", 1, watchdogs.size());

        Object watchdog = watchdogs.get(0);
        // the watchdog class is package‑private; use reflection to obtain the file it watches
        Method getFileMethod = watchdog.getClass().getMethod("getFile");
        Object fileObj = getFileMethod.invoke(watchdog);
        assertTrue("The getFile() method should return a java.io.File", fileObj instanceof File);
        File watchedFile = (File) fileObj;
        assertEquals("The watchdog should watch the temporary file",
                tempFile.getAbsolutePath(),
                watchedFile.getAbsolutePath());

        // second addition of the same URL – the list must not grow (duplicates are ignored)
        watchList.addToWatchList(fileUrl);
        List<?> watchdogsAfterDuplicate = watchList.getCopyOfFileWatchList();
        assertEquals("Watch list should still contain one entry after adding the same URL again",
                1, watchdogsAfterDuplicate.size());
    }
}
