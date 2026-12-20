package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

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

        // instantiate the watch list with a zero refresh period (we will invoke manually)
        ConfigurationWatchList watchList = new ConfigurationWatchList(mockContext, 0);
        watchList.addFile(tempFile);

        // ----- act & assert (no change yet) ----------------------------------
        File noChange = watchList.changeDetectedInFile();
        assertThat("No change should be reported before the file is modified", noChange, is(nullValue()));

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
        assertThat("After reporting the change, subsequent call should return null", afterReset, is(nullValue()));
    }
}
