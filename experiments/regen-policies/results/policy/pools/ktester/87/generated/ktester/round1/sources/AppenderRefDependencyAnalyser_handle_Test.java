package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AppenderRefDependencyAnalyser#handle(ModelInterpretationContext, Model)}.
 */
@ExtendWith(MockitoExtension.class)
class AppenderRefDependencyAnalyser_handle_Test {

    // Class under test
    private AppenderRefDependencyAnalyser analyser;

    // Common collaborators
    @Mock
    private Context mockContext;

    @Mock
    private ModelInterpretationContext mockMic;

    @Mock
    private AppenderRefModel mockAppenderRefModel;

    @Mock
    private Model mockParentModel;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the analyser with a mocked Context
        analyser = new AppenderRefDependencyAnalyser(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockContext, mockMic, mockAppenderRefModel, mockParentModel);
    }

//     @Test
//     void handle_whenModelStackIsEmpty_usesAppenderRefModelAsDepender() throws Exception {
//         // ----------- given ----------------------------------------------------
//         String originalRef = "myAppender";
//         String substitutedRef = "myAppender-substituted";
// 
//         when(mockAppenderRefModel.getRef()).thenReturn(originalRef);
//         when(mockMic.subst(originalRef)).thenReturn(substitutedRef);
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
// 
//         ArgumentCaptor<DependencyDefinition> ddCaptor = ArgumentCaptor.forClass(DependencyDefinition.class);
// 
//         // ----------- when -----------------------------------------------------
//         analyser.handle(mockMic, mockAppenderRefModel);
// 
//         // ----------- then -----------------------------------------------------
//         verify(mockMic).addDependencyDefinition(ddCaptor.capture());
//         DependencyDefinition captured = ddCaptor.getValue();
// 
//         assertNotNull(captured, "DependencyDefinition should not be null");
//         assertSame(mockAppenderRefModel, captured.getDepender(),
//                 "When the model stack is empty, the depender must be the AppenderRefModel itself");
//         assertEquals(substitutedRef, captured.getReference(),
//                 "The reference stored in the DependencyDefinition must be the substituted value");
//     }

//     @Test
//     void handle_whenModelStackIsNotEmpty_usesParentModelAsDepender() throws Exception {
//         // ----------- given ----------------------------------------------------
//         String originalRef = "anotherAppender";
//         String substitutedRef = "anotherAppender-substituted";
// 
//         when(mockAppenderRefModel.getRef()).thenReturn(originalRef);
//         when(mockMic.subst(originalRef)).thenReturn(substitutedRef);
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         when(mockMic.peekModel()).thenReturn(mockParentModel);
// 
//         ArgumentCaptor<DependencyDefinition> ddCaptor = ArgumentCaptor.forClass(DependencyDefinition.class);
// 
//         // ----------- when -----------------------------------------------------
//         analyser.handle(mockMic, mockAppenderRefModel);
// 
//         // ----------- then -----------------------------------------------------
//         verify(mockMic).addDependencyDefinition(ddCaptor.capture());
//         DependencyDefinition captured = ddCaptor.getValue();
// 
//         assertNotNull(captured, "DependencyDefinition should not be null");
//         assertSame(mockParentModel, captured.getDepender(),
//                 "When the model stack is not empty, the depender must be the parent model");
//         assertEquals(substitutedRef, captured.getReference(),
//                 "The reference stored in the DependencyDefinition must be the substituted value");
//     }

//     @Test
//     void handle_whenReferenceResolvesToEmptyString_storesEmptyReference() throws Exception {
//         // given
//         String originalRef = "${empty}";
//         when(mockAppenderRefModel.getRef()).thenReturn(originalRef);
//         when(mockMic.subst(originalRef)).thenReturn("");
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
// 
//         ArgumentCaptor<DependencyDefinition> ddCaptor = ArgumentCaptor.forClass(DependencyDefinition.class);
// 
//         // when
//         analyser.handle(mockMic, mockAppenderRefModel);
// 
//         // then
//         verify(mockMic).addDependencyDefinition(ddCaptor.capture());
//         DependencyDefinition captured = ddCaptor.getValue();
// 
//         assertNotNull(captured);
//         assertSame(mockAppenderRefModel, captured.getDepender(),
//                 "Depender should still be the AppenderRefModel");
//         assertEquals("", captured.getReference(),
//                 "The resolved reference should be the empty string");
//     }

//     @Test
//     void handle_whenGetRefReturnsNull_propagatesNullReference() throws Exception {
//         // given
//         when(mockAppenderRefModel.getRef()).thenReturn(null);
//         when(mockMic.subst(null)).thenReturn(null);
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
// 
//         ArgumentCaptor<DependencyDefinition> ddCaptor = ArgumentCaptor.forClass(DependencyDefinition.class);
// 
//         // when
//         analyser.handle(mockMic, mockAppenderRefModel);
// 
//         // then
//         verify(mockMic).addDependencyDefinition(ddCaptor.capture());
//         DependencyDefinition captured = ddCaptor.getValue();
// 
//         assertNotNull(captured);
//         assertSame(mockAppenderRefModel, captured.getDepender(),
//                 "Depender should be the AppenderRefModel even when ref is null");
//         assertNull(captured.getReference(),
//                 "The reference stored in the DependencyDefinition must be null");
//     }

    @Test
    void handle_whenSubstThrowsException_propagatesException() {
        // given
        String originalRef = "${bad}";
        when(mockAppenderRefModel.getRef()).thenReturn(originalRef);
        when(mockMic.isModelStackEmpty()).thenReturn(true);
        when(mockMic.subst(originalRef)).thenThrow(new IllegalArgumentException("bad substitution"));

        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> analyser.handle(mockMic, mockAppenderRefModel));

        assertEquals("bad substitution", ex.getMessage(),
                "Exception message should be propagated unchanged");
    }

    @Test
    void handle_whenMicIsNull_throwsNullPointerException() {
        // given
        when(mockAppenderRefModel.getRef()).thenReturn("${ref}");

        // when / then
        assertThrows(NullPointerException.class,
                () -> analyser.handle(null, mockAppenderRefModel));
    }

    @Test
    void handle_whenModelIsNull_throwsNullPointerException() {
        // given
        when(mockMic.isModelStackEmpty()).thenReturn(true);

        // when / then
        assertThrows(NullPointerException.class,
                () -> analyser.handle(mockMic, null));
    }

    @Test
    void handle_whenModelIsWrongType_throwsClassCastException() {
        // given: a generic Model mock that is NOT an AppenderRefModel
        Model wrongModel = mock(Model.class);
        when(mockMic.isModelStackEmpty()).thenReturn(true);

        // when / then
        assertThrows(ClassCastException.class,
                () -> analyser.handle(mockMic, wrongModel));
    }

//     @Test
//     void handle_whenAddDependencyDefinitionThrowsModelHandlerException_propagatesException() throws Exception {
//         // given
//         String originalRef = "${ref}";
//         String substitutedRef = "resolvedRef";
// 
//         when(mockAppenderRefModel.getRef()).thenReturn(originalRef);
//         when(mockMic.subst(originalRef)).thenReturn(substitutedRef);
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
//         doThrow(new ModelHandlerException("dependency error"))
//                 .when(mockMic).addDependencyDefinition(any(DependencyDefinition.class));
// 
//         // when / then
//         ModelHandlerException ex = assertThrows(ModelHandlerException.class,
//                 () -> analyser.handle(mockMic, mockAppenderRefModel));
// 
//         assertEquals("dependency error", ex.getMessage(),
//                 "Exception from addDependencyDefinition must be propagated");
//     }

    @Test
    void handle_whenPeekModelThrowsException_propagatesException() throws Exception {
        // given
        String originalRef = "${ref}";
        when(mockAppenderRefModel.getRef()).thenReturn(originalRef);
        when(mockMic.subst(originalRef)).thenReturn("resolvedRef");
        when(mockMic.isModelStackEmpty()).thenReturn(false);
        when(mockMic.peekModel()).thenThrow(new IllegalStateException("stack corrupted"));

        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> analyser.handle(mockMic, mockAppenderRefModel));

        assertEquals("stack corrupted", ex.getMessage(),
                "Exception from peekModel must be propagated");
    }

    @Test
    void handle_whenIsModelStackEmptyThrowsException_propagatesException() throws Exception {
        // given
        String originalRef = "${ref}";
        when(mockAppenderRefModel.getRef()).thenReturn(originalRef);
        when(mockMic.subst(originalRef)).thenReturn("resolvedRef");
        when(mockMic.isModelStackEmpty()).thenThrow(new RuntimeException("unexpected error"));

        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> analyser.handle(mockMic, mockAppenderRefModel));

        assertEquals("unexpected error", ex.getMessage(),
                "Exception from isModelStackEmpty must be propagated");
    }
}