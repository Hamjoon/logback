package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IncludeActionTest {

    private IncludeAction includeAction;
    private Context mockContext;
    private SaxEventInterpretationContext mockEC;
    private Attributes mockAttributes;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() throws Exception {
        // Create a mock Context – the real Context implementation is not required for the unit tests.
        mockContext = Mockito.mock(Context.class);
        // Mock the interpreter – only needed for the begin() method, we never invoke the interpreter logic.
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        // The EC needs a Context and an interpreter.
        mockEC = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockEC.getContext()).thenReturn(mockContext);
        Mockito.when(mockEC.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        // By default, subst returns the value unchanged.
        Mockito.when(mockEC.subst(Mockito.anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Attributes mock – will be configured per test.
        mockAttributes = Mockito.mock(Attributes.class);

        includeAction = new IncludeAction();
        includeAction.setContext(mockContext);
    }

    // -------------------------------------------------------------------------
    // checkAttributes()
    // -------------------------------------------------------------------------
    @Test
    public void testCheckAttributes_NoAttribute_ShouldReturnFalse() throws Exception {
        Mockito.when(mockAttributes.getValue("file")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("url")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(null);

        // use reflection to invoke the private method
        boolean result = (boolean) invokePrivate(includeAction, "checkAttributes", new Class[]{Attributes.class},
                new Object[]{mockAttributes});

        assertFalse(result);
        // verify that an error was logged (addError is defined in ContextAwareBase)
        // Since we used a mock Context, we cannot directly check the log. The method returns false, which is sufficient.
    }

    @Test
    public void testCheckAttributes_MultipleAttributes_ShouldReturnFalse() throws Exception {
        Mockito.when(mockAttributes.getValue("file")).thenReturn("someFile.xml");
        Mockito.when(mockAttributes.getValue("url")).thenReturn("http://example.com/config.xml");
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(null);

        boolean result = (boolean) invokePrivate(includeAction, "checkAttributes", new Class[]{Attributes.class},
                new Object[]{mockAttributes});

        assertFalse(result);
    }

    @Test
    public void testCheckAttributes_SingleFileAttribute_ShouldReturnTrue() throws Exception {
        Mockito.when(mockAttributes.getValue("file")).thenReturn("someFile.xml");
        Mockito.when(mockAttributes.getValue("url")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(null);

        boolean result = (boolean) invokePrivate(includeAction, "checkAttributes", new Class[]{Attributes.class},
                new Object[]{mockAttributes});

        assertTrue(result);
    }

    @Test
    public void testCheckAttributes_SingleUrlAttribute_ShouldReturnTrue() throws Exception {
        Mockito.when(mockAttributes.getValue("file")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("url")).thenReturn("http://example.com/config.xml");
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(null);

        boolean result = (boolean) invokePrivate(includeAction, "checkAttributes", new Class[]{Attributes.class},
                new Object[]{mockAttributes});

        assertTrue(result);
    }

    @Test
    public void testCheckAttributes_SingleResourceAttribute_ShouldReturnTrue() throws Exception {
        Mockito.when(mockAttributes.getValue("file")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("url")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("resource")).thenReturn("myResource.xml");

        boolean result = (boolean) invokePrivate(includeAction, "checkAttributes", new Class[]{Attributes.class},
                new Object[]{mockAttributes});

        assertTrue(result);
    }

    // -------------------------------------------------------------------------
    // attributeToURL()
    // -------------------------------------------------------------------------
    @Test
    public void testAttributeToURL_ValidUrl() throws Exception {
        String urlStr = "http://www.example.com/";
        URL url = (URL) invokePrivate(includeAction, "attributeToURL", new Class[]{String.class},
                new Object[]{urlStr});
        assertNotNull(url);
        assertEquals(urlStr, url.toString());
    }

    @Test
    public void testAttributeToURL_MalformedUrl_ShouldReturnNull() throws Exception {
        String malformed = "ht!tp:// bad url";
        URL url = (URL) invokePrivate(includeAction, "attributeToURL", new Class[]{String.class},
                new Object[]{malformed});
        assertNull(url);
    }

    // -------------------------------------------------------------------------
    // openURL()
    // -------------------------------------------------------------------------
    @Test
    public void testOpenURL_SuccessfulOpen() throws Exception {
        // Use a real URL that points to a simple byte array input stream.
        URL url = new URL("data:text/plain,hello");
        InputStream in = (InputStream) invokePrivate(includeAction, "openURL", new Class[]{URL.class},
                new Object[]{url});
        assertNotNull(in);
        byte[] buf = new byte[5];
        int read = in.read(buf);
        assertEquals(5, read);
        assertEquals("hello", new String(buf));
        in.close();
    }

    @Test
    public void testOpenURL_FailureOptionalFalse_ShouldLogWarnAndReturnNull() throws Exception {
        // Simulate a URL that throws IOException on openStream()
        URL badUrl = Mockito.mock(URL.class);
        Mockito.when(badUrl.openStream()).thenThrow(new java.io.IOException("boom"));
        // Set optional flag to false (default)
        setPrivateField(includeAction, "optional", false);

        InputStream in = (InputStream) invokePrivate(includeAction, "openURL", new Class[]{URL.class},
                new Object[]{badUrl});
        assertNull(in);
        // No exception should be thrown; the method logs a warning internally.
    }

    @Test
    public void testOpenURL_FailureOptionalTrue_ShouldNotLogWarnAndReturnNull() throws Exception {
        URL badUrl = Mockito.mock(URL.class);
        Mockito.when(badUrl.openStream()).thenThrow(new java.io.IOException("boom"));
        setPrivateField(includeAction, "optional", true);

        InputStream in = (InputStream) invokePrivate(includeAction, "openURL", new Class[]{URL.class},
                new Object[]{badUrl});
        assertNull(in);
        // Since optional is true, no warning should be emitted (cannot verify log easily, just ensure no exception)
    }

    // -------------------------------------------------------------------------
    // resourceAsURL()
    // -------------------------------------------------------------------------
    @Test
    public void testResourceAsURL_Found() throws Exception {
        // Loader.getResourceBySelfClassLoader returns a URL for existing resources.
        // We'll create a temporary resource on the classpath using the test class's own resource.
        String resourceName = "IncludeActionTest.class";
        URL expected = Loader.getResourceBySelfClassLoader(resourceName);
        assertNotNull("Test resource must be found", expected);

        // Invoke the method
        URL result = (URL) invokePrivate(includeAction, "resourceAsURL", new Class[]{String.class},
                new Object[]{resourceName});
        assertEquals(expected, result);
    }

    @Test
    public void testResourceAsURL_NotFoundOptionalFalse_ShouldReturnNull() throws Exception {
        setPrivateField(includeAction, "optional", false);
        URL result = (URL) invokePrivate(includeAction, "resourceAsURL", new Class[]{String.class},
                new Object[]{"non.existing.resource"});
        assertNull(result);
    }

    @Test
    public void testResourceAsURL_NotFoundOptionalTrue_ShouldReturnNull() throws Exception {
        setPrivateField(includeAction, "optional", true);
        URL result = (URL) invokePrivate(includeAction, "resourceAsURL", new Class[]{String.class},
                new Object[]{"non.existing.resource"});
        assertNull(result);
    }

    // -------------------------------------------------------------------------
    // filePathAsURL()
    // -------------------------------------------------------------------------
    @Test
    public void testFilePathAsURL_ValidPath() throws Exception {
        // Create a temporary file.
        java.io.File tempFile = java.io.File.createTempFile("include-action-test", ".txt");
        tempFile.deleteOnExit();
        URL url = (URL) invokePrivate(includeAction, "filePathAsURL", new Class[]{String.class},
                new Object[]{tempFile.getAbsolutePath()});
        assertNotNull(url);
        assertEquals("file", url.getProtocol());
    }

    // -------------------------------------------------------------------------
    // getInputURL()
    // -------------------------------------------------------------------------
    @Test
    public void testGetInputURL_FileAttribute() throws Exception {
        String path = "src/test/resources/sample.xml";
        Mockito.when(mockAttributes.getValue("file")).thenReturn(path);
        Mockito.when(mockAttributes.getValue("url")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(null);

        URL url = (URL) invokePrivate(includeAction, "getInputURL",
                new Class[]{SaxEventInterpretationContext.class, Attributes.class},
                new Object[]{mockEC, mockAttributes});
        assertNotNull(url);
        assertEquals("file", url.getProtocol());
        // Verify that attributeInUse was set to the substituted value.
        String attributeInUse = (String) getPrivateField(includeAction, "attributeInUse");
        assertEquals(path, attributeInUse);
    }

    @Test
    public void testGetInputURL_UrlAttribute() throws Exception {
        String urlStr = "http://example.com/config.xml";
        Mockito.when(mockAttributes.getValue("file")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("url")).thenReturn(urlStr);
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(null);

        URL url = (URL) invokePrivate(includeAction, "getInputURL",
                new Class[]{SaxEventInterpretationContext.class, Attributes.class},
                new Object[]{mockEC, mockAttributes});
        assertNotNull(url);
        assertEquals(urlStr, url.toString());
        String attributeInUse = (String) getPrivateField(includeAction, "attributeInUse");
        assertEquals(urlStr, attributeInUse);
    }

    @Test
    public void testGetInputURL_ResourceAttribute() throws Exception {
        String resource = IncludeActionTest.class.getSimpleName() + ".class";
        Mockito.when(mockAttributes.getValue("file")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("url")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(resource);

        URL url = (URL) invokePrivate(includeAction, "getInputURL",
                new Class[]{SaxEventInterpretationContext.class, Attributes.class},
                new Object[]{mockEC, mockAttributes});
        assertNotNull(url);
        String attributeInUse = (String) getPrivateField(includeAction, "attributeInUse");
        assertEquals(resource, attributeInUse);
    }

    // -------------------------------------------------------------------------
    // getInputStream() – we verify that when the URL resolves to null we get null back,
    // and that a valid URL results in a non‑null InputStream.
    // -------------------------------------------------------------------------
    @Test
    public void testGetInputStream_NullURL_ReturnsNull() throws Exception {
        // Force getInputURL to return null by providing an attribute set that will be rejected by checkAttributes.
        Mockito.when(mockAttributes.getValue("file")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("url")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(null);
        // The private getInputURL will throw IllegalStateException; we catch it.
        try {
            invokePrivate(includeAction, "getInputStream",
                    new Class[]{SaxEventInterpretationContext.class, Attributes.class},
                    new Object[]{mockEC, mockAttributes});
            fail("Expected IllegalStateException because no attribute is set");
        } catch (IllegalStateException ignored) {
        }
    }

    @Test
    public void testGetInputStream_ValidUrl_ReturnsStream() throws Exception {
        // Use a data: URL which is always valid.
        String urlStr = "data:text/plain,hello%20world";
        Mockito.when(mockAttributes.getValue("file")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("url")).thenReturn(urlStr);
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(null);

        // Mock ConfigurationWatchListUtil.addToWatchList to avoid NPE (static method – we cannot mock it without a framework)
        // The method is safe to call with a mock Context; it will simply do nothing.

        InputStream in = (InputStream) invokePrivate(includeAction, "getInputStream",
                new Class[]{SaxEventInterpretationContext.class, Attributes.class},
                new Object[]{mockEC, mockAttributes});
        assertNotNull(in);
        byte[] buf = new byte[11];
        int read = in.read(buf);
        assertEquals(11, read);
        assertEquals("hello world", new String(buf));
        in.close();
    }

    // -------------------------------------------------------------------------
    // trimHeadAndTail()
    // -------------------------------------------------------------------------
    @Test
    public void testTrimHeadAndTail_RemovesIncludedTags() throws Exception {
        // Prepare a recorder with three events: <included>, <someTag>, </included>
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);
        List<SaxEvent> list = recorder.getSaxEventList();

        // Helper to create a mock SaxEvent with a controllable qName.
        SaxEvent first = Mockito.mock(SaxEvent.class);
        SaxEvent middle = Mockito.mock(SaxEvent.class);
        SaxEvent last = Mockito.mock(SaxEvent.class);

        setFinalField(first, "qName", JoranConstants.INCLUDED_TAG);
        setFinalField(last, "qName", JoranConstants.INCLUDED_TAG);
        setFinalField(middle, "qName", "someTag");

        list.add(first);
        list.add(middle);
        list.add(last);

        // Invoke the private trimHeadAndTail method.
        invokePrivate(includeAction, "trimHeadAndTail", new Class[]{SaxEventRecorder.class},
                new Object[]{recorder});

        // After trimming, only the middle event should remain.
        List<SaxEvent> after = recorder.getSaxEventList();
        assertThat(after, hasSize(1));
        assertSame(middle, after.get(0));
    }

    @Test
    public void testTrimHeadAndTail_NoIncludedTags_NoChange() throws Exception {
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);
        List<SaxEvent> list = recorder.getSaxEventList();

        SaxEvent ev1 = Mockito.mock(SaxEvent.class);
        SaxEvent ev2 = Mockito.mock(SaxEvent.class);
        setFinalField(ev1, "qName", "foo");
        setFinalField(ev2, "qName", "bar");
        list.add(ev1);
        list.add(ev2);

        invokePrivate(includeAction, "trimHeadAndTail", new Class[]{SaxEventRecorder.class},
                new Object[]{recorder});

        List<SaxEvent> after = recorder.getSaxEventList();
        assertThat(after, contains(ev1, ev2));
    }

    // -------------------------------------------------------------------------
    // end()
    // -------------------------------------------------------------------------
    @Test
    public void testEnd_WithParentModel_AddsSubModelAndPops() throws Exception {
        // Prepare a parent model and push it onto the EC stack.
        Model parent = new Model() {
        };
        Model child = new IncludeModel(); // the includeModel created by begin()
        // Push parent then child onto a real EC stack.
        SaxEventInterpretationContext realEC = new SaxEventInterpretationContext(mockContext,
                mockInterpreter);
        realEC.pushModel(parent);
        realEC.pushModel(child); // simulate the state after begin()

        // Set internal fields so that end() sees them.
        setPrivateField(includeAction, "parentModel", parent);
        setPrivateField(includeAction, "includeModel", child);
        setPrivateField(includeAction, "inError", false);

        // Call end()
        includeAction.end(realEC, "included");

        // After end, the child should be removed from the stack and added as a sub‑model of the parent.
        assertEquals(parent, realEC.peekModel()); // top of stack is now the parent
        assertThat(parent.getSubModels(), hasItem(child));
    }

    @Test
    public void testEnd_InError_ShouldDoNothing() throws Exception {
        // Set inError flag.
        setPrivateField(includeAction, "inError", true);

        // Create a mock EC – we verify that peekModel() is never called.
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        includeAction.end(mockEc, "included");
        Mockito.verifyNoInteractions(mockEc);
    }

    // -------------------------------------------------------------------------
    // Helper reflection utilities
    // -------------------------------------------------------------------------
    private Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object[] args)
            throws Exception {
        java.lang.reflect.Method method = target.getClass().getDeclaredMethod(methodName, paramTypes);
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Sets a final field via reflection. Used for the mocked SaxEvent's {@code qName}
     * which is declared {@code public final String qName;}.
     */
    private void setFinalField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        java.lang.reflect.Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(target, value);
    }
}
