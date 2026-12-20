package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_handle_Test {

    // -------------------------------------------------------------------------
    private Context context;

    // mocked
    private ModelInterpretationContext mic;

    // real instance
    private ImportModelHandler realHandler;

    // spy to verify protected addWarn
    private ImportModelHandler handlerSpy;

    @BeforeEach
    void setupBeforeEach() {
        // real Context (lightweight)
        context = new ContextBase();
        // mock the interpretation context – we only need to verify addImport()
        mic = mock(ModelInterpretationContext.class);
        // real handler (uses the context)
        realHandler = new ImportModelHandler(context);
        // spy so we can verify calls to the protected addWarn() method
        handlerSpy = spy(realHandler);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction bleed‑over
        reset(mic);
        clearInvocations(handlerSpy);
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideValidClassNames() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("com.example.MyClass", "com.example"), org.junit.jupiter.params.provider.Arguments.of("org.MyClass", "org"), org.junit.jupiter.params.provider.Arguments.of("com.example.deep.inner.Class", "com.example.deep.inner"));
    }

    @Test
    void handle_ShouldWarnAndDoNothing_WhenClassNameIsNullOrEmpty() throws Exception {
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getClassName()).thenReturn(null);
        handlerSpy.handle(mic, importModel);
        verify(handlerSpy).addWarn("Empty className not allowed");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_ShouldWarnAndDoNothing_WhenClassNameIsBlank() throws Exception {
        ImportModel importModel = mock(ImportModel.class);
        // all spaces
        when(importModel.getClassName()).thenReturn("   ");
        handlerSpy.handle(mic, importModel);
        verify(handlerSpy).addWarn("Empty className not allowed");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_ShouldWarnAndDoNothing_WhenStemCannotBeExtracted() throws Exception {
        // "bla." leads to a null stem (see extractStem implementation)
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getClassName()).thenReturn("bla.");
        handlerSpy.handle(mic, importModel);
        verify(handlerSpy).addWarn("[bla.] could not be imported due to incorrect format");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_ShouldAddImport_WhenClassNameIsValid() throws Exception {
        String className = "com.example.project.FooBar";
        String expectedStem = "FooBar";
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getClassName()).thenReturn(className);
        handlerSpy.handle(mic, importModel);
        // No warning should be emitted
        verify(handlerSpy, never()).addWarn(anyString());
        // Verify that the interpretation context receives the correct import
        verify(mic, times(1)).addImport(expectedStem, className);
    }

    @Test
    void handle_ShouldWarnAndDoNothing_WhenClassNameIsNull() throws Exception {
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getClassName()).thenReturn(null);
        handlerSpy.handle(mic, importModel);
        verify(handlerSpy).addWarn("Empty className not allowed");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_ShouldWarnAndDoNothing_WhenClassNameIsEmptyString() throws Exception {
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getClassName()).thenReturn("");
        handlerSpy.handle(mic, importModel);
        verify(handlerSpy).addWarn("Empty className not allowed");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_ShouldWarnAndDoNothing_WhenStemCannotBeExtracted_DueToTrailingDot() throws Exception {
        // "bla." leads to a null stem (see extractStem implementation)
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getClassName()).thenReturn("bla.");
        handlerSpy.handle(mic, importModel);
        verify(handlerSpy).addWarn("[bla.] could not be imported due to incorrect format");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_ShouldWarnAndDoNothing_WhenStemCannotBeExtracted_NoPackageSeparator() throws Exception {
        // No dot at all – extractStem should return null
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getClassName()).thenReturn("InvalidClassName");
        handlerSpy.handle(mic, importModel);
        verify(handlerSpy).addWarn("[InvalidClassName] could not be imported due to incorrect format");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_ShouldWarnAndDoNothing_WhenStemCannotBeExtracted_DoubleDot() throws Exception {
        // Double dot creates an empty segment, resulting in null stem
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getClassName()).thenReturn("com.example..MyClass");
        handlerSpy.handle(mic, importModel);
        verify(handlerSpy).addWarn("[com.example..MyClass] could not be imported due to incorrect format");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_ShouldThrowNullPointerException_WhenModelInterpretationContextIsNull() {
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getClassName()).thenReturn("com.example.MyClass");
        // The method should attempt to call addImport on a null reference -> NPE
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(null, importModel));
    }

    @Test
    void handle_ShouldThrowNullPointerException_WhenModelIsNull() {
        // The cast (ImportModel) null triggers NPE before any other logic
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(mic, null));
    }

    @Test
    void handle_ShouldThrowClassCastException_WhenModelIsNotImportModel() {
        // Create a generic Model mock that is NOT an ImportModel
        Model otherModel = mock(Model.class);
        assertThrows(ClassCastException.class, () -> handlerSpy.handle(mic, otherModel));
    }

    @Test
    void handle_ShouldPropagateRuntimeException_FromExtractStem() throws Exception {
        // Stub extractStem to throw an unexpected RuntimeException
        doThrow(new RuntimeException("unexpected error")).when(handlerSpy).extractStem(anyString());
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getClassName()).thenReturn("com.example.MyClass");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> handlerSpy.handle(mic, importModel));
        assertEquals("unexpected error", thrown.getMessage());
        // No warning should be logged because the exception occurs before addWarn()
        verify(handlerSpy, never()).addWarn(anyString());
        // No interaction with the interpretation context
        verifyNoInteractions(mic);
    }
}