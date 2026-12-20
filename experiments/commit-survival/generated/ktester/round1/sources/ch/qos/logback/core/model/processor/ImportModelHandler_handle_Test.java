package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ImportModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_handle_Test {

    /**
     * System under test
     */
    private ImportModelHandler handler;

    /**
     * Real context required by the handler (used for warning handling)
     */
    private Context context;

    @Mock
    private ModelInterpretationContext // the interpretation context passed to handle()
    mic;

    @Mock
    private ImportModel // the model supplied to handle()
    importModel;

    @BeforeEach
    void setupBeforeEach() {
        // A cheap ContextBase is sufficient for the warning mechanism.
        context = new ContextBase();
        // Create a spy so that we can verify protected calls to addWarn(...).
        handler = spy(new ImportModelHandler(context));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset references – MockitoExtension already resets the mocks.
        handler = null;
        context = null;
    }

    @Test
    void handle_whenClassNameIsNull_addsWarningAndDoesNotImport() throws ModelHandlerException {
        // given
        when(importModel.getClassName()).thenReturn(null);
        // when
        handler.handle(mic, importModel);
        // then
        verify(handler).addWarn("Empty className not allowed");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_whenClassNameIsEmpty_addsWarningAndDoesNotImport() throws ModelHandlerException {
        // given
        when(importModel.getClassName()).thenReturn("");
        // when
        handler.handle(mic, importModel);
        // then
        verify(handler).addWarn("Empty className not allowed");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_whenClassNameHasWrongFormat_addsWarningAndDoesNotImport() throws ModelHandlerException {
        // given an invalid class name that yields a null stem
        String badClassName = "bla.";
        when(importModel.getClassName()).thenReturn(badClassName);
        // make sure extractStem returns null for this input (the real implementation does)
        assertNull(handler.extractStem(badClassName));
        // when
        handler.handle(mic, importModel);
        // then
        verify(handler).addWarn("[" + badClassName + "] could not be imported due to incorrect format");
        verifyNoInteractions(mic);
    }

    @Test
    void handle_whenClassNameIsValid_addsImportAndNoWarning() throws ModelHandlerException {
        // given a well‑formed class name
        String className = "com.example.project.Foo";
        String expectedStem = "Foo";
        when(importModel.getClassName()).thenReturn(className);
        // sanity check of the helper method
        assertEquals(expectedStem, handler.extractStem(className));
        // when
        handler.handle(mic, importModel);
        // then
        // the interpretation context should receive the import
        verify(mic).addImport(expectedStem, className);
        // no warning should be emitted
        verify(handler, never()).addWarn(anyString());
    }

    /**
     * When the supplied class name is {@code null} or an empty string the handler
     * must emit a warning and must not forward any import to the {@link ModelInterpretationContext}.
     */
    @ParameterizedTest
    @NullAndEmptySource
    void handle_whenClassNameIsNullOrEmpty_addsWarningAndDoesNotImport(String className) throws ModelHandlerException {
        // Arrange
        when(importModel.getClassName()).thenReturn(className);
        // Act
        handler.handle(mic, importModel);
        // Assert
        verify(handler).addWarn("Empty className not allowed");
        verifyNoInteractions(mic);
    }

    /**
     * Passing {@code null} as the model argument leads to a {@link NullPointerException}
     * because the handler casts the argument to {@link ImportModel} and then dereferences it.
     */
    @Test
    void handle_whenModelIsNull_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> handler.handle(mic, null), "Calling handle with a null model should throw NullPointerException");
        // No interaction with the interpretation context should have happened.
        verifyNoInteractions(mic);
    }
}
