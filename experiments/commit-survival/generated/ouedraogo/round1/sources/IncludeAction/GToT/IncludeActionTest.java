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
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class IncludeActionTest {

    /*** Helper to create Attributes with specific values ***/
    private Attributes createAttributes(String file, String url, String resource, String optional) {
        AttributesImpl attrs = new AttributesImpl();
        if (file != null) attrs.addAttribute("", "", "file", "CDATA", file);
        if (url != null) attrs.addAttribute("", "", "url", "CDATA", url);
        if (resource != null) attrs.addAttribute("", "", "resource", "CDATA", resource);
        if (optional != null) attrs.addAttribute("", "", "optional", "CDATA", optional);
        return attrs;
    }

    /*** 1. attributeToURL – happy path ***/
    @Test
    public void testAttributeToURL_Valid() throws Exception {
        IncludeAction action = new IncludeAction();
        URL url = action.attributeToURL("http://www.example.com/");
        assertNotNull(url);
        assertEquals("http://www.example.com/", url.toString());
    }

    /*** 2. attributeToURL – malformed URL ***/
    @Test
    public void testAttributeToURL_Malformed() throws Exception {
        IncludeAction action = new IncludeAction();
        URL url = action.attributeToURL("ht!tp://%%bad_url");
        assertNull(url);
        // the method logs an error internally – we just verify the return value
    }

    /*** 3. openURL – successful stream ***/
    @Test
    public void testOpenURL_Success() throws Exception {
        // create a temporary file and obtain its URL
        File tmp = File.createTempFile("includeaction-test", ".txt");
        tmp.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write("test".getBytes());
        }
        URL fileUrl = tmp.toURI().toURL();

        IncludeAction action = new IncludeAction();
        InputStream in = action.openURL(fileUrl);
        assertNotNull(in);
        in.close();
    }

    /*** 4. openURL – failure (IO exception) ***/
    @Test
    public void testOpenURL_Failure() throws Exception {
        // use a file URL that points to a non‑existent file
        File nonExisting = new File("nonexistent.file");
        URL fileUrl = nonExisting.toURI().toURL();

        IncludeAction action = new IncludeAction();
        // make the action non‑optional to see that it still returns null without throwing
        InputStream in = action.openURL(fileUrl);
        assertNull(in);
    }

    /*** 5. resourceAsURL – existing resource ***/
    @Test
    public void testResourceAsURL_Existing() throws Exception {
        // The class loader always contains this class file as a resource
        String resource = "ch/qos/logback/core/joran/action/IncludeAction.class";
        IncludeAction action = new IncludeAction();
        URL url = action.resourceAsURL(resource);
        assertNotNull(url);
        assertTrue(url.toString().endsWith(resource));
    }

    /*** 6. resourceAsURL – missing resource ***/
    @Test
    public void testResourceAsURL_Missing() throws Exception {
        IncludeAction action = new IncludeAction();
        URL url = action.resourceAsURL("does/not/exist/XYZ.class");
        assertNull(url);
    }

    /*** 7. filePathAsURL – valid file path ***/
    @Test
    public void testFilePathAsURL_Valid() throws Exception {
        File tmp = File.createTempFile("includeaction-test2", ".txt");
        tmp.deleteOnExit();
        IncludeAction action = new IncludeAction();
        URL url = action.filePathAsURL(tmp.getAbsolutePath());
        assertNotNull(url);
        assertEquals(tmp.toURI().toURL(), url);
    }

    /*** 8. getInputURL – file attribute with substitution ***/
    @Test
    public void testGetInputURL_FileAttribute() throws Exception {
        // mock SaxEventInterpretationContext to return the same string on subst()
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.subst("myfile.xml")).thenReturn("myfile.xml");
        // also stub the model‑stack methods used in createModelForAlternateUse()
        when(ec.isModelStackEmpty()).thenReturn(true);
        when(ec.getCopyOfModelStack()).thenReturn(new java.util.Stack<>());

        IncludeAction action = new IncludeAction();

        Attributes attrs = createAttributes("myfile.xml", null, null, null);
        URL url = action.getInputURL(ec, attrs);
        assertNotNull(url);
        // the URL should be a file URL pointing to "myfile.xml" in the current working directory
        assertEquals(new File("myfile.xml").toURI().toURL(), url);
    }

    /*** 9. getInputURL – url attribute ***/
    @Test
    public void testGetInputURL_UrlAttribute() throws Exception {
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.subst("http://www.example.com/")).thenReturn("http://www.example.com/");
        when(ec.isModelStackEmpty()).thenReturn(true);
        when(ec.getCopyOfModelStack()).thenReturn(new java.util.Stack<>());

        IncludeAction action = new IncludeAction();

        Attributes attrs = createAttributes(null, "http://www.example.com/", null, null);
        URL url = action.getInputURL(ec, attrs);
        assertNotNull(url);
        assertEquals("http://www.example.com/", url.toString());
    }

    /*** 10. getInputURL – resource attribute ***/
    @Test
    public void testGetInputURL_ResourceAttribute() throws Exception {
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        String resource = "ch/qos/logback/core/joran/action/IncludeAction.class";
        when(ec.subst(resource)).thenReturn(resource);
        when(ec.isModelStackEmpty()).thenReturn(true);
        when(ec.getCopyOfModelStack()).thenReturn(new java.util.Stack<>());

        IncludeAction action = new IncludeAction();

        Attributes attrs = createAttributes(null, null, resource, null);
        URL url = action.getInputURL(ec, attrs);
        assertNotNull(url);
        assertTrue(url.toString().endsWith(resource));
    }

    /*** 11. begin – missing required attribute sets inError ***/
    @Test
    public void testBegin_MissingAttributesSetsError() throws Exception {
        // mock the interpretation context – only the minimal methods used before the early return are needed
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.isModelStackEmpty()).thenReturn(true);
        when(ec.getCopyOfModelStack()).thenReturn(new java.util.Stack<>());

        IncludeAction action = new IncludeAction();

        // attributes with none of file/url/resource set
        Attributes attrs = createAttributes(null, null, null, null);
        action.begin(ec, "include", attrs);

        // use reflection to read the private field 'inError'
        java.lang.reflect.Field f = IncludeAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        boolean inError = (boolean) f.get(action);
        assertTrue("inError should be true when no attributes are supplied", inError);
    }

    /*** 12. end – when there is a parent model the include model is added ***/
    @Test
    public void testEnd_WithParentModelAddsSubModel() throws Exception {
        // Prepare a real parent model and an include model
        Model parent = new Model();
        IncludeModel include = new IncludeModel();

        // Prepare the action and inject the models via reflection
        IncludeAction action = new IncludeAction();

        java.lang.reflect.Field parentField = IncludeAction.class.getDeclaredField("parentModel");
        parentField.setAccessible(true);
        parentField.set(action, parent);

        java.lang.reflect.Field includeField = IncludeAction.class.getDeclaredField("includeModel");
        includeField.setAccessible(true);
        includeField.set(action, include);

        // Ensure inError is false
        java.lang.reflect.Field errorField = IncludeAction.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        errorField.setBoolean(action, false);

        // Mock the interpretation context – the end() method only uses peekModel() and popModel()
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.peekModel()).thenReturn(include);
        when(ec.popModel()).thenReturn(include);

        // Call end()
        action.end(ec, "include");

        // Verify that the include model was added as a sub‑model of the parent
        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(1));
        assertSame(include, subs.get(0));
    }

    /*** 13. end – when there is no parent model nothing is added ***/
    @Test
    public void testEnd_WithoutParentModelDoesNothing() throws Exception {
        IncludeAction action = new IncludeAction();

        // inject includeModel only
        IncludeModel include = new IncludeModel();
        java.lang.reflect.Field includeField = IncludeAction.class.getDeclaredField("includeModel");
        includeField.setAccessible(true);
        includeField.set(action, include);

        // parentModel stays null
        java.lang.reflect.Field errorField = IncludeAction.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        errorField.setBoolean(action, false);

        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.peekModel()).thenReturn(include);

        // invoke end()
        action.end(ec, "include");

        // Since parentModel is null, there is nothing to verify – just ensure no exception is thrown
    }

    /*** 14. optionalWarning – when optional is false a warning is logged ***/
    @Test
    public void testOptionalWarning_WhenNotOptionalAddsWarn() throws Exception {
        IncludeAction action = new IncludeAction();

        // make the action non‑optional
        java.lang.reflect.Field optionalField = IncludeAction.class.getDeclaredField("optional");
        optionalField.setAccessible(true);
        optionalField.setBoolean(action, false);

        // spy on the action to capture the call to addWarn
        IncludeAction spy = Mockito.spy(action);
        spy.optionalWarning("test warning");
        verify(spy, times(1)).addWarn("test warning");
    }

    /*** 15. optionalWarning – when optional is true no warning is logged ***/
    @Test
    public void testOptionalWarning_WhenOptionalSuppressesWarn() throws Exception {
        IncludeAction action = new IncludeAction();

        // set optional = true
        java.lang.reflect.Field optionalField = IncludeAction.class.getDeclaredField("optional");
        optionalField.setAccessible(true);
        optionalField.setBoolean(action, true);

        IncludeAction spy = Mockito.spy(action);
        spy.optionalWarning("should not appear");
        verify(spy, never()).addWarn(anyString());
    }
}
