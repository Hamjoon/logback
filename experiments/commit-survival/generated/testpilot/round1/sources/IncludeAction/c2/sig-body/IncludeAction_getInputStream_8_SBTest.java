package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.xml.sax.Attributes;

import java.io.File;
import java.io.FileInputStream;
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
        try (java.io.FileWriter fw = new java.io.FileWriter(tempFile)) {
            fw.write(fileContent);
        }

        // mock Attributes to return the file path for the "file" attribute
        Attributes fileAttrs = mock(Attributes.class);
        when(fileAttrs.getValue("file")).thenReturn(tempFile.getAbsolutePath());
        // any other attribute name should return null
        when(fileAttrs.getValue(anyString())).thenAnswer(invocation -> {
            String name = invocation.getArgument(0);
            return "file".equals(name) ? tempFile.getAbsolutePath() : null;
        });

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
        Attributes emptyAttrs = mock(Attributes.class);
        when(emptyAttrs.getValue(anyString())).thenReturn(null);

        try (MockedStatic<ConfigurationWatchListUtil> mockedWatchList = mockStatic(ConfigurationWatchListUtil.class)) {
            InputStream isNull = action.getInputStream(mockEc, emptyAttrs);
            assertNull("InputStream should be null when no input URL can be resolved", isNull);
            // no interaction with the watch‑list utility should have happened
            mockedWatchList.verifyNoInteractions();
        }
    }
}
