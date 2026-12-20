package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchList_changeDetectedInFile_10_STest {

    @Test
    public void testChangeDetectedInFile() throws IOException {
        // ----- arrange -------------------------------------------------------
        // create a temporary file with some initial content
        File tempFile = File.createTempFile("cwl-test-", ".xml");
        tempFile.deleteOnExit();
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("initial content");
        }

        // mock a Logback Context (required by ConfigurationWatchList)
        Context mockContext = Mockito.mock(Context.class);

        // instantiate the watch list using the no‑arg constructor
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        // set the (mock) context and a zero refresh period so that we can invoke manually
        watchList.setContext(mockContext);
        watchList.setRefreshPeriod(0L);

        // add the temporary file to the watch list (API expects a String path)
        watchList.addFile(tempFile.getAbsolutePath());

        // ----- act & assert (no change yet) ----------------------------------
        File noChange = watchList.changeDetectedInFile();
        assertThat("No change should be reported before the file is modified",
                noChange, is(nullValue()));

        // ----- act (modify the file) -----------------------------------------
        // change the file's content – this also updates the last‑modified timestamp
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("modified content");
        }

        // ----- act & assert (change detected) --------------------------------
        File changed = watchList.changeDetectedInFile();
        assertThat("The changed file should be reported", changed, is(sameInstance(tempFile)));

        // ----- act & assert (subsequent call returns null) -------------------
        File afterReset = watchList.changeDetectedInFile();
        assertThat("After reporting the change, subsequent call should return null",
                afterReset, is(nullValue()));
    }
}
