package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchList_getCopyOfFileWatchList_6_STest {

    @Test
    public void testGetCopyOfFileWatchList() throws Exception {
        // create temporary files to be watched
        File file1 = File.createTempFile("cwlTest1", ".tmp");
        File file2 = File.createTempFile("cwlTest2", ".tmp");
        file1.deleteOnExit();
        file2.deleteOnExit();

        // mock a Context (required by the class)
        Context mockContext = Mockito.mock(Context.class);

        // instantiate the class under test using the no‑arg constructor
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        // set the mocked context (ConfigurationWatchList extends ContextAwareBase)
        watchList.setContext(mockContext);

        // add the files to be watched – the public API uses add(File)
        watchList.add(file1);
        watchList.add(file2);

        // first copy – should contain the two files
        List<File> copy1 = watchList.getCopyOfFileWatchList();
        assertThat(copy1, hasSize(2));
        assertThat(copy1, containsInAnyOrder(file1, file2));

        // a second call must return a *different* list instance
        List<File> copy2 = watchList.getCopyOfFileWatchList();
        assertNotSame(copy1, copy2);

        // mutating the first copy must not affect the internal state
        copy1.clear();
        List<File> copyAfterMutation = watchList.getCopyOfFileWatchList();
        assertThat(copyAfterMutation, hasSize(2));
        assertThat(copyAfterMutation, containsInAnyOrder(file1, file2));
    }
}
