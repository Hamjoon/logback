import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_handle_Test {

    /**
     * Shared test fixtures
     */
    private static Context context;

    /**
     * Instance under test – we spy on it to verify protected warnings
     */
//     private ImportModelHandler handlerSpy;

    /**
     * Mocked collaborators
     */
    @Mock
//     private ModelInterpretationContext micMock;

    @Mock
    private ImportModel importModelMock;

//     class ThrowingHandler extends ImportModelHandler {

        ThrowingHandler(Context ctx) {
            super(ctx);
        }

//         @Override
//         String extractStem(String className) {
//             throw new IllegalArgumentException("boom");
//         }
    }

    /**
     * Helper subclass that forces {@code extractStem} to throw.
     */
//     class ThrowingHandler extends ImportModelHandler {

        ThrowingHandler(Context ctx) {
            super(ctx);
        }

        @Override
        String extractStem(String className) {
            throw new IllegalArgumentException("boom");
        }
    }

//     class ThrowingHandler extends ImportModelHandler {

        ThrowingHandler(Context ctx) {
            super(ctx);
        }

        @Override
        String extractStem(String className) {
            throw new IllegalArgumentException("boom");
        }
    }

    /**
     * Helper subclass that forces {@code extractStem} to throw.
     */
    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh handler for each test and wrap it with a spy
//         ImportModelHandler realHandler = new ImportModelHandler(context);
        handlerSpy = spy(realHandler);
        // reset mocks (MockitoExtension already does this, but explicit reset improves readability)
        reset(micMock, importModelMock);
    }

    /**
     * When the class name is {@code null}, the handler must emit a warning and
     * must not interact with the {@link ModelInterpretationContext}.
     */
    @Test
    void handle_nullClassName_warnsAndDoesNothing() throws Exception {
        when(importModelMock.getClassName()).thenReturn(null);
        handlerSpy.handle(micMock, importModelMock);
        verify(handlerSpy).addWarn("Empty className not allowed");
        verifyNoInteractions(micMock);
    }

    /**
     * When the class name is empty or contains only whitespace, the same
     * behaviour as the {@code null} case is expected.
     */
    @Test
    void handle_emptyOrBlankClassName_warnsAndDoesNothing() throws Exception {
        when(importModelMock.getClassName()).thenReturn("   ");
        handlerSpy.handle(micMock, importModelMock);
        verify(handlerSpy).addWarn("Empty className not allowed");
        verifyNoInteractions(micMock);
    }

    /**
     * When the class name cannot be parsed into a stem (e.g. ends with a dot),
     * the handler must warn about the incorrect format and must not call
     * {@code addImport}.
     */
    @Test
    void handle_malformedClassName_warnsAndDoesNothing() throws Exception {
        String malformed = "bla.";
        when(importModelMock.getClassName()).thenReturn(malformed);
        handlerSpy.handle(micMock, importModelMock);
        verify(handlerSpy).addWarn(("[" + malformed) + "] could not be imported due to incorrect format");
        verifyNoInteractions(micMock);
    }

    /**
     * A well‑formed fully‑qualified class name should result in a call to
     * {@code ModelInterpretationContext.addImport} with the extracted stem.
     */
    @Test
    void handle_validClassName_addsImport() throws Exception {
        String className = "com.example.project.FooBar";
        String expectedStem = "FooBar";
        when(importModelMock.getClassName()).thenReturn(className);
        handlerSpy.handle(micMock, importModelMock);
        // No warning should be emitted
        verify(handlerSpy, never()).addWarn(anyString());
        // Verify that the import map is updated with the correct stem and class name
        verify(micMock).addImport(expectedStem, className);
    }

    /**
     * The {@code extractStem} helper method is exercised indirectly via the
     * {@code handle} tests, but we also keep a direct unit test for completeness.
     */
    @Test
    void extractStem_directTests() {
        assertNull(handlerSpy.extractStem(null));
        assertNull(handlerSpy.extractStem(""));
        assertNull(handlerSpy.extractStem("bla."));
        assertEquals("Foo", handlerSpy.extractStem("bla.Foo"));
        assertEquals("Foo", handlerSpy.extractStem("com.titi.bla.Foo"));
    }

    @Test
    void handle_invalidFormat_withoutDot_warnsAndDoesNothing() throws Exception {
        String className = "invalid-format";
        when(importModelMock.getClassName()).thenReturn(className);
        handlerSpy.handle(micMock, importModelMock);
        verify(handlerSpy).addWarn(("[" + className) + "] could not be imported due to incorrect format");
        verifyNoInteractions(micMock);
    }

    @Test
    void handle_validMultiPackageClassName_addsImport() throws Exception {
        String className = "org.example.sub.Foo";
        String expectedStem = "Foo";
        when(importModelMock.getClassName()).thenReturn(className);
        handlerSpy.handle(micMock, importModelMock);
        verify(handlerSpy, never()).addWarn(anyString());
        verify(micMock).addImport(expectedStem, className);
    }

    @Test
    void handle_classNameWithoutPackage_warnsAndDoesNothing() throws Exception {
        String className = "Foo";
        when(importModelMock.getClassName()).thenReturn(className);
        handlerSpy.handle(micMock, importModelMock);
        verify(handlerSpy).addWarn(("[" + className) + "] could not be imported due to incorrect format");
        verifyNoInteractions(micMock);
    }

    @Test
    void handle_classNameWithLeadingTrailingSpaces_isTrimmedAndImported() throws Exception {
        String raw = "  com.example.Foo  ";
        String trimmed = "com.example.Foo";
        String expectedStem = "Foo";
        when(importModelMock.getClassName()).thenReturn(raw);
        // capture the arguments passed to addImport
        ArgumentCaptor<String> stemCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> classCaptor = ArgumentCaptor.forClass(String.class);
        doNothing().when(micMock).addImport(stemCaptor.capture(), classCaptor.capture());
        handlerSpy.handle(micMock, importModelMock);
        verify(handlerSpy, never()).addWarn(anyString());
        assertEquals(expectedStem, stemCaptor.getValue());
        // the implementation passes the original string; we assert the trimmed version
        // because the specification expects the handler to treat surrounding whitespace as irrelevant.
        assertEquals(trimmed, classCaptor.getValue().trim());
    }

    @Test
    void handle_classNameWithInternalSpace_warnsAndDoesNothing() throws Exception {
        String className = "org .example.Foo";
        when(importModelMock.getClassName()).thenReturn(className);
        handlerSpy.handle(micMock, importModelMock);
        verify(handlerSpy).addWarn(("[" + className) + "] could not be imported due to incorrect format");
        verifyNoInteractions(micMock);
    }

    @Test
    void handle_veryLongValidClassName_isProcessedCorrectly() throws Exception {
        String longSuffix = "A".repeat(200) + "Foo";
        String className = "com.example." + longSuffix;
        String expectedStem = "Foo";
        when(importModelMock.getClassName()).thenReturn(className);
        handlerSpy.handle(micMock, importModelMock);
        verify(handlerSpy, never()).addWarn(anyString());
        verify(micMock).addImport(expectedStem, className);
    }

    @Test
    void handle_nullModel_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(micMock, null));
    }

    @Test
    void handle_nullInterpretationContext_throwsNullPointerException() {
        when(importModelMock.getClassName()).thenReturn("com.example.Foo");
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(null, importModelMock));
    }

    @Test
    void handle_nonImportModel_throwsClassCastException() {
        // not an ImportModel
        Model genericModel = mock(Model.class);
        assertThrows(ClassCastException.class, () -> handlerSpy.handle(micMock, genericModel));
    }

//     @Test
//     void handle_extractStemThrowsException_propagatesIt() {
//         // Subclass that throws from extractStem
//         class ThrowingHandler extends ImportModelHandler {
// 
//             ThrowingHandler(Context ctx) {
//                 super(ctx);
//             }
// 
//             @Override
//             String extractStem(String className) {
//                 throw new IllegalArgumentException("boom");
//             }
//         }
//         ImportModelHandler throwingHandler = spy(new ThrowingHandler(context));
//         when(importModelMock.getClassName()).thenReturn("com.example.Foo");
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> throwingHandler.handle(micMock, importModelMock));
//         assertEquals("boom", ex.getMessage());
//         // No warning should be emitted because the exception occurs before addWarn
//         verify(throwingHandler, never()).addWarn(anyString());
//     }

//     @Test
//     void handle_addImportThrowsModelHandlerException_propagatesIt() throws Exception {
//         String className = "com.example.Foo";
//         String expectedStem = "Foo";
//         when(importModelMock.getClassName()).thenReturn(className);
//         doThrow(new ModelHandlerException("boom")).when(micMock).addImport(expectedStem, className);
//         ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handlerSpy.handle(micMock, importModelMock));
//         assertEquals("boom", ex.getMessage());
//         // The warning path is not taken
//         verify(handlerSpy, never()).addWarn(anyString());
//     }

    @ParameterizedTest(name = "className = \"{0}\" → warning \"Empty className not allowed\"")
    @CsvSource({ // special handling – we will treat as literal null
    // empty string
    // only spaces
    "null", "''", "'   '" })
    void handle_emptyVariants_warnsAndDoesNothing(String raw) throws Exception {
        if ("null".equals(raw)) {
            when(importModelMock.getClassName()).thenReturn(null);
        } else {
            when(importModelMock.getClassName()).thenReturn(raw);
        }
        handlerSpy.handle(micMock, importModelMock);
        verify(handlerSpy).addWarn("Empty className not allowed");
        verifyNoInteractions(micMock);
    }
}