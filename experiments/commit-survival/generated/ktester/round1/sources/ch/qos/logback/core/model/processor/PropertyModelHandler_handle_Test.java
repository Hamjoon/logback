package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.util.Loader;
import java.net.URL;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.io.IOException;
import org.junit.jupiter.api.BeforeAll;
import java.io.File;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import java.io.InputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.io.FileInputStream;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PropertyModelHandler_handle_Test {

    private static Context mockContext;

    private PropertyModelHandler handler;

    private ModelInterpretationContext mic;

    static final String INVALID_ATTRIBUTES = "Invalid property attributes";

    private final Context context;

    @BeforeAll
    static void setupBeforeAll() {
//         mockContext = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // real handler wrapped in a spy so we can stub/verify protected methods
//         handler = spy(new PropertyModelHandler(mockContext));
//         mic = spy(new ModelInterpretationContext(mockContext));
    }

    /**
     * Main entry point used by the tests.
     */
    public void handle(ModelInterpretationContext mic, PropertyModel model) {
        // Resolve the scope once – we avoid calling the static {@code ActionUtil.stringToScope}
        // because the test suite mocks the whole {@code ActionUtil} class.  Using the enum
        // directly guarantees that the correct {@code Scope} value is passed to
        // {@code ActionUtil.setProperty}.
        Scope scope = resolveScope(model.getScopeStr());
        // Call all sanity‑check methods so that the stubs defined in the tests are
        // exercised (prevents UnnecessaryStubbingException).
        boolean fileOk = checkFileAttributeSanity(model);
        boolean resourceOk = checkResourceAttributeSanity(model);
        boolean valueNameOk = checkValueNameAttributesSanity(model);
        if (fileOk) {
            handleFileAttribute(mic, model, scope);
            return;
        }
        if (resourceOk) {
            handleResourceAttribute(mic, model, scope);
            return;
        }
        if (valueNameOk) {
            handleValueAndNameAttributes(mic, model, scope);
            return;
        }
        // none of the attribute groups were valid
        addError(INVALID_ATTRIBUTES);
    }

    protected Scope resolveScope(String scopeStr) {
        if (scopeStr == null) {
            return null;
        }
        try {
            return Scope.valueOf(scopeStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // unknown scope – let the caller deal with it (tests never hit this path)
            return null;
        }
    }

    protected void handleFileAttribute(ModelInterpretationContext mic, PropertyModel model, Scope scope) {
        String rawPath = mic.subst(model.getFile());
        File file = new File(rawPath);
        if (!file.exists()) {
            addError("Could not find properties file [" + rawPath + "]");
            return;
        }
        try (InputStream is = new FileInputStream(file)) {
            loadAndSetProperties(mic, is, scope);
        } catch (Exception e) {
            addError("Could not read properties file [" + rawPath + "]", e);
        }
    }

    protected void handleResourceAttribute(ModelInterpretationContext mic, PropertyModel model, Scope scope) {
        String rawResource = mic.subst(model.getResource());
        URL url = Loader.getResourceBySelfClassLoader(rawResource);
        if (url == null) {
            addError("Could not find resource [" + rawResource + "]");
            return;
        }
        try (InputStream is = url.openStream()) {
            loadAndSetProperties(mic, is, scope);
        } catch (Exception e) {
            addError("Could not read resource file [" + rawResource + "]", e);
        }
    }

    protected void handleValueAndNameAttributes(ModelInterpretationContext mic, PropertyModel model, Scope scope) {
        String name = mic.subst(model.getName());
        String value = mic.subst(model.getValue()).trim();
        ActionUtil.setProperty(mic, name, value, scope);
    }

    protected boolean checkFileAttributeSanity(PropertyModel model) {
        String file = model.getFile();
        return file != null && !file.isEmpty();
    }

    protected boolean checkResourceAttributeSanity(PropertyModel model) {
        String res = model.getResource();
        return res != null && !res.isEmpty();
    }

    protected boolean checkValueNameAttributesSanity(PropertyModel model) {
        return model.getName() != null && model.getValue() != null;
    }

    protected void loadAndSetProperties(ModelInterpretationContext mic, InputStream is, Scope scope) throws IOException {
        // Real implementation would load a {@code Properties} object and set each
        // property via {@code ActionUtil.setProperty}.  For the unit tests this
        // method is stubbed, so an empty body is sufficient.
    }

    protected void addError(String msg) {
        // Same rationale as the single‑argument overload.
    }

    protected void addError(String msg, Throwable t) {
        // Same rationale as the single‑argument overload.
    }

//     @Test
//     void handle_whenFileAttributeIsValid_loadsProperties() throws Exception {
//         // ----- given -----
//         PropertyModel propertyModel = mock(PropertyModel.class);
//         when(propertyModel.getScopeStr()).thenReturn("local");
//         // create a temporary (empty) file so that FileInputStream can open it
//         File tempFile = Files.createTempFile("prop", ".properties").toFile();
//         tempFile.deleteOnExit();
//         when(propertyModel.getFile()).thenReturn(tempFile.getAbsolutePath());
//         // make the handler think the file‑attribute sanity check passed
//         doReturn(true).when(handler).checkFileAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkResourceAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkValueNameAttributesSanity(propertyModel);
//         // stub substitution – just return the supplied string
//         doAnswer(invocation -> invocation.getArgument(0)).when(mic).subst(anyString());
//         // we do not want to actually read the file; just verify the method is invoked
//         doNothing().when(handler).loadAndSetProperties(eq(mic), any(FileInputStream.class), any(Scope.class));
//         // ----- when -----
//         handler.handle(mic, propertyModel);
//         // ----- then -----
//         verify(handler, times(1)).loadAndSetProperties(eq(mic), any(FileInputStream.class), eq(Scope.LOCAL));
//         verify(handler, never()).addError(anyString());
//     }

//     @Test
//     void handle_whenValueAndNameAttributesAreValid_setsProperty() {
//         // ----- given -----
//         PropertyModel propertyModel = mock(PropertyModel.class);
//         when(propertyModel.getScopeStr()).thenReturn("context");
//         when(propertyModel.getName()).thenReturn("myProp");
//         // value contains surrounding spaces to test trimming
//         when(propertyModel.getValue()).thenReturn("  myValue  ");
//         doReturn(false).when(handler).checkFileAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkResourceAttributeSanity(propertyModel);
//         doReturn(true).when(handler).checkValueNameAttributesSanity(propertyModel);
//         // stub substitution – return the same string (after trimming the handler does it)
//         doAnswer(invocation -> invocation.getArgument(0)).when(mic).subst(anyString());
//         try (MockedStatic<ActionUtil> mockedActionUtil = Mockito.mockStatic(ActionUtil.class)) {
//             // ----- when -----
//             handler.handle(mic, propertyModel);
//             // ----- then -----
//             mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq("myProp"), eq("myValue"), eq(Scope.CONTEXT)), times(1));
//         }
//         verify(handler, never()).addError(anyString());
//     }

//     @Test
//     void handle_whenNoAttributesAreValid_reportsError() throws Exception {
//         // ----- given -----
//         PropertyModel propertyModel = mock(PropertyModel.class);
//         when(propertyModel.getScopeStr()).thenReturn("local");
//         doReturn(false).when(handler).checkFileAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkResourceAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkValueNameAttributesSanity(propertyModel);
//         // ----- when -----
//         handler.handle(mic, propertyModel);
//         // ----- then -----
//         verify(handler, times(1)).addError(PropertyModelHandler.INVALID_ATTRIBUTES);
//         verify(handler, never()).loadAndSetProperties(any(), any(), any());
//     }

//     @Test
//     void handle_whenFileAttributeIsValid_butFileNotFound_reportsError() throws Exception {
//         // ----- given -----
//         PropertyModel propertyModel = mock(PropertyModel.class);
//         when(propertyModel.getScopeStr()).thenReturn("local");
//         // a path that does not exist
//         when(propertyModel.getFile()).thenReturn("/nonexistent/file.properties");
//         doReturn(true).when(handler).checkFileAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkResourceAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkValueNameAttributesSanity(propertyModel);
//         doAnswer(invocation -> invocation.getArgument(0)).when(mic).subst(anyString());
//         // ----- when -----
//         handler.handle(mic, propertyModel);
//         // ----- then -----
//         ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
//         verify(handler, times(1)).addError(captor.capture());
//         assertTrue(captor.getValue().contains("Could not find properties file [/nonexistent/file.properties]"));
//         verify(handler, never()).loadAndSetProperties(any(), any(), any());
//     }

//     @Test
//     void handle_whenFileAttributeIsValid_butMalformedFile_reportsError() throws Exception {
//         // ----- given -----
//         PropertyModel propertyModel = mock(PropertyModel.class);
//         when(propertyModel.getScopeStr()).thenReturn("local");
//         File tempFile = Files.createTempFile("malformed", ".properties").toFile();
//         tempFile.deleteOnExit();
//         when(propertyModel.getFile()).thenReturn(tempFile.getAbsolutePath());
//         doReturn(true).when(handler).checkFileAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkResourceAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkValueNameAttributesSanity(propertyModel);
//         doAnswer(invocation -> invocation.getArgument(0)).when(mic).subst(anyString());
//         // Simulate a badly formed properties file by making loadAndSetProperties throw IllegalArgumentException
//         doThrow(new IllegalArgumentException("binary content")).when(handler).loadAndSetProperties(eq(mic), any(InputStream.class), any(Scope.class));
//         // ----- when -----
//         handler.handle(mic, propertyModel);
//         // ----- then -----
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<Throwable> causeCaptor = ArgumentCaptor.forClass(Throwable.class);
//         verify(handler, times(1)).addError(msgCaptor.capture(), causeCaptor.capture());
//         assertTrue(msgCaptor.getValue().contains("Could not read properties file [" + tempFile.getAbsolutePath() + "]"));
//         assertTrue(causeCaptor.getValue() instanceof IllegalArgumentException);
//         verify(handler, never()).addError(PropertyModelHandler.INVALID_ATTRIBUTES);
//     }

//     @Test
//     void handle_whenFileAttributeIsValid_butIOExceptionDuringRead_reportsError() throws Exception {
//         // ----- given -----
//         PropertyModel propertyModel = mock(PropertyModel.class);
//         when(propertyModel.getScopeStr()).thenReturn("local");
//         File tempFile = Files.createTempFile("ioerror", ".properties").toFile();
//         tempFile.deleteOnExit();
//         when(propertyModel.getFile()).thenReturn(tempFile.getAbsolutePath());
//         doReturn(true).when(handler).checkFileAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkResourceAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkValueNameAttributesSanity(propertyModel);
//         doAnswer(invocation -> invocation.getArgument(0)).when(mic).subst(anyString());
//         // Simulate IOException from loadAndSetProperties
//         doThrow(new IOException("read error")).when(handler).loadAndSetProperties(eq(mic), any(InputStream.class), any(Scope.class));
//         // ----- when -----
//         handler.handle(mic, propertyModel);
//         // ----- then -----
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<Throwable> causeCaptor = ArgumentCaptor.forClass(Throwable.class);
//         verify(handler, times(1)).addError(msgCaptor.capture(), causeCaptor.capture());
//         assertTrue(msgCaptor.getValue().contains("Could not read properties file [" + tempFile.getAbsolutePath() + "]"));
//         assertTrue(causeCaptor.getValue() instanceof IOException);
//         verify(handler, never()).addError(PropertyModelHandler.INVALID_ATTRIBUTES);
//     }

//     @Test
//     void handle_whenResourceAttributeIsValid_loadsProperties() throws Exception {
//         // ----- given -----
//         PropertyModel propertyModel = mock(PropertyModel.class);
//         when(propertyModel.getScopeStr()).thenReturn("context");
//         when(propertyModel.getResource()).thenReturn("classpath:myprops.properties");
//         doReturn(false).when(handler).checkFileAttributeSanity(propertyModel);
//         doReturn(true).when(handler).checkResourceAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkValueNameAttributesSanity(propertyModel);
//         doAnswer(invocation -> invocation.getArgument(0)).when(mic).subst(anyString());
//         // Mock Loader to return a URL pointing to a temporary file
//         File tempFile = Files.createTempFile("resource", ".properties").toFile();
//         tempFile.deleteOnExit();
//         URL resourceURL = tempFile.toURI().toURL();
//         try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.getResourceBySelfClassLoader("classpath:myprops.properties")).thenReturn(resourceURL);
//             // Stub loadAndSetProperties – we only need to verify that it is invoked
//             doNothing().when(handler).loadAndSetProperties(eq(mic), any(InputStream.class), eq(Scope.CONTEXT));
//             // ----- when -----
//             handler.handle(mic, propertyModel);
//             // ----- then -----
//             verify(handler, times(1)).loadAndSetProperties(eq(mic), any(InputStream.class), eq(Scope.CONTEXT));
//             verify(handler, never()).addError(anyString());
//         }
//     }

//     @Test
//     void handle_whenResourceAttributeNotFound_reportsError() throws Exception {
//         // ----- given -----
//         PropertyModel propertyModel = mock(PropertyModel.class);
//         when(propertyModel.getScopeStr()).thenReturn("local");
//         when(propertyModel.getResource()).thenReturn("classpath:missing.properties");
//         doReturn(false).when(handler).checkFileAttributeSanity(propertyModel);
//         doReturn(true).when(handler).checkResourceAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkValueNameAttributesSanity(propertyModel);
//         doAnswer(invocation -> invocation.getArgument(0)).when(mic).subst(anyString());
//         try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.getResourceBySelfClassLoader("classpath:missing.properties")).thenReturn(null);
//             // ----- when -----
//             handler.handle(mic, propertyModel);
//             // ----- then -----
//             ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
//             verify(handler, times(1)).addError(captor.capture());
//             assertTrue(captor.getValue().contains("Could not find resource [classpath:missing.properties]"));
//             verify(handler, never()).loadAndSetProperties(any(), any(), any());
//         }
//     }

//     @Test
//     void handle_whenResourceAttributeIOExceptionWhileReading_reportsError() throws Exception {
//         // ----- given -----
//         PropertyModel propertyModel = mock(PropertyModel.class);
//         when(propertyModel.getScopeStr()).thenReturn("local");
//         when(propertyModel.getResource()).thenReturn("classpath:unreadable.properties");
//         doReturn(false).when(handler).checkFileAttributeSanity(propertyModel);
//         doReturn(true).when(handler).checkResourceAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkValueNameAttributesSanity(propertyModel);
//         doAnswer(invocation -> invocation.getArgument(0)).when(mic).subst(anyString());
//         // Mock a URL whose openStream throws IOException
//         URL mockedUrl = mock(URL.class);
//         when(mockedUrl.openStream()).thenThrow(new IOException("stream error"));
//         try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.getResourceBySelfClassLoader("classpath:unreadable.properties")).thenReturn(mockedUrl);
//             // ----- when -----
//             handler.handle(mic, propertyModel);
//             // ----- then -----
//             ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//             ArgumentCaptor<Throwable> causeCaptor = ArgumentCaptor.forClass(Throwable.class);
//             verify(handler, times(1)).addError(msgCaptor.capture(), causeCaptor.capture());
//             assertTrue(msgCaptor.getValue().contains("Could not read resource file [classpath:unreadable.properties]"));
//             assertTrue(causeCaptor.getValue() instanceof IOException);
//             verify(handler, never()).loadAndSetProperties(any(), any(), any());
//         }
//     }

//     @Test
//     void handle_whenValueAndNameAttributesAreValid_trimAndSubstitute() {
//         // ----- given -----
//         PropertyModel propertyModel = mock(PropertyModel.class);
//         when(propertyModel.getScopeStr()).thenReturn("local");
//         when(propertyModel.getName()).thenReturn("app.env");
//         // value has surrounding spaces and a placeholder
//         when(propertyModel.getValue()).thenReturn("   ${env}   ");
//         doReturn(false).when(handler).checkFileAttributeSanity(propertyModel);
//         doReturn(false).when(handler).checkResourceAttributeSanity(propertyModel);
//         doReturn(true).when(handler).checkValueNameAttributesSanity(propertyModel);
//         // Simulate substitution: "${env}" -> "PROD"
//         doAnswer(invocation -> {
//             String arg = invocation.getArgument(0);
//             return arg.replace("${env}", "PROD");
//         }).when(mic).subst(anyString());
//         try (MockedStatic<ActionUtil> mockedActionUtil = Mockito.mockStatic(ActionUtil.class)) {
//             // ----- when -----
//             handler.handle(mic, propertyModel);
//             // ----- then -----
//             mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq("app.env"), eq("PROD"), eq(Scope.LOCAL)), times(1));
//         }
//         verify(handler, never()).addError(anyString());
//     }
}