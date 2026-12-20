package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.xml.sax.helpers.AttributesImpl;

import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.net.URL;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IncludeAction_getInputStream_8_SBTest {

    @Test
    public void testGetInputStream() throws Exception {
        // ----- set‑up common objects -------------------------------------------------
        Context mockContext = mock(Context.class);
        IncludeAction action = new IncludeAction();
        action.setContext(mockContext);

        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);

        // ----- scenario 1 : a valid file attribute ------------------------------------
        // create a temporary file that will be included
        File tempFile = File.createTempFile("include-test", ".txt");
        tempFile.deleteOnExit();
        String fileContent = "logback‑include‑test";
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write(fileContent);
        }

        // use a real Attributes implementation instead of a mock – this avoids
        // subtle stubbing problems with Mockito and guarantees that the attribute
        // lookup works exactly as the IncludeAction expects.
        AttributesImpl fileAttrs = new AttributesImpl();
        fileAttrs.addAttribute("", "", "file", "CDATA", tempFile.getAbsolutePath());

        // mock the static method that registers the URL with the watch list
        try (MockedStatic<ConfigurationWatchListUtil> mockedWatchList = mockStatic(ConfigurationWatchListUtil.class)) {
            InputStream is = action.getInputStream(mockEc, fileAttrs);
            assertNotNull("InputStream should not be null when a valid file is supplied", is);

            // verify the content of the stream matches the file content
            byte[] readBytes = new byte[fileContent.length()];
            int read = is.read(readBytes);
            assertEquals("Number of bytes read should match file content length", fileContent.length(), read);
            assertEquals("Stream content should equal file content", fileContent, new String(readBytes));

            // verify that the URL was added to the watch list
            URL expectedUrl = tempFile.toURI().toURL();
            mockedWatchList.verify(() -> ConfigurationWatchListUtil.addToWatchList(mockContext, expectedUrl));
        }

        // ----- scenario 2 : no recognised attribute (getInputURL returns null) -----
        AttributesImpl emptyAttrs = new AttributesImpl(); // no attributes at all

        try (MockedStatic<ConfigurationWatchListUtil> mockedWatchList = mockStatic(ConfigurationWatchListUtil.class)) {
            InputStream isNull = action.getInputStream(mockEc, emptyAttrs);
            assertNull("InputStream should be null when no input URL can be resolved", isNull);
            // no interaction with the watch‑list utility should have happened
            mockedWatchList.verifyNoInteractions();
        }
    }
}
