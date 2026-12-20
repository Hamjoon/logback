package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;

import static org.junit.Assert.*;

public class IncludeAction_getInputURL_7_SBTest {

    // attribute names used by IncludeAction – they are private in the class,
    // so we refer to them directly as literals.
    private static final String FILE_ATTR = "file";
    private static final String URL_ATTR = "url";
    private static final String RESOURCE_ATTR = "resource";

    @Test
    public void testGetInputURL() throws Exception {
        // --------------------------------------------------------------------
        // Common test fixtures
        // --------------------------------------------------------------------
        IncludeAction action = new IncludeAction();

        // Mock the interpretation context – subst() just returns the input string
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ec.subst(Mockito.anyString()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Helper to read the private field 'attributeInUse' after each call
        Field attributeInUseField = IncludeAction.class.getDeclaredField("attributeInUse");
        attributeInUseField.setAccessible(true);

        // --------------------------------------------------------------------
        // 1. File attribute – should be turned into a file:// URL
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("include-action-test", ".txt");
        tempFile.deleteOnExit();
        String filePath = tempFile.getAbsolutePath();

        Attributes fileAttrs = Mockito.mock(Attributes.class);
        Mockito.when(fileAttrs.getValue(FILE_ATTR)).thenReturn(filePath);
        Mockito.when(fileAttrs.getValue(URL_ATTR)).thenReturn(null);
        Mockito.when(fileAttrs.getValue(RESOURCE_ATTR)).thenReturn(null);

        URL fileUrl = action.getInputURL(ec, fileAttrs);
        assertNotNull("File URL must not be null", fileUrl);
        assertEquals("file", fileUrl.getProtocol());
        assertEquals(new File(filePath).getAbsoluteFile().toURI().toURL(), fileUrl);
        assertEquals("attributeInUse must be the file path", filePath,
                (String) attributeInUseField.get(action));

        // --------------------------------------------------------------------
        // 2. URL attribute – should be returned unchanged as a URL
        // --------------------------------------------------------------------
        String httpString = "http://example.com/some/path";
        Attributes urlAttrs = Mockito.mock(Attributes.class);
        Mockito.when(urlAttrs.getValue(FILE_ATTR)).thenReturn(null);
        Mockito.when(urlAttrs.getValue(URL_ATTR)).thenReturn(httpString);
        Mockito.when(urlAttrs.getValue(RESOURCE_ATTR)).thenReturn(null);

        URL httpUrl = action.getInputURL(ec, urlAttrs);
        assertNotNull("HTTP URL must not be null", httpUrl);
        assertEquals("http", httpUrl.getProtocol());
        assertEquals(new URL(httpString), httpUrl);
        assertEquals("attributeInUse must be the URL string", httpString,
                (String) attributeInUseField.get(action));

        // --------------------------------------------------------------------
        // 3. Resource attribute – should be resolved via the classloader
        // --------------------------------------------------------------------
        // Use a well‑known JDK class resource that is guaranteed to exist.
        String resourceName = "java/lang/String.class";
        Attributes resAttrs = Mockito.mock(Attributes.class);
        Mockito.when(resAttrs.getValue(FILE_ATTR)).thenReturn(null);
        Mockito.when(resAttrs.getValue(URL_ATTR)).thenReturn(null);
        Mockito.when(resAttrs.getValue(RESOURCE_ATTR)).thenReturn(resourceName);

        URL resUrl = action.getInputURL(ec, resAttrs);
        assertNotNull("Resource URL must not be null", resUrl);
        // The exact protocol may be "jrt", "jar" or "file" depending on the JDK.
        // We only assert that the URL points to the requested resource.
        assertTrue("Resource URL should contain the resource name",
                resUrl.toString().endsWith(resourceName));
        assertEquals("attributeInUse must be the resource name", resourceName,
                (String) attributeInUseField.get(action));
    }
}
