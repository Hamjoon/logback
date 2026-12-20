package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.AppenderRefDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.processor.ModelHandlerException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link AppenderRefDependencyAnalyser#handle(ModelInterpretationContext, Model)}.
 */
@ExtendWith(MockitoExtension.class)
class AppenderRefDependencyAnalyser_handle_Test {

    private AppenderRefDependencyAnalyser analyser;

    @Mock
    private ModelInterpretationContext mic;

    @Mock
    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // The analyser only needs a Context; we can safely use a mock.
        analyser = new AppenderRefDependencyAnalyser(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction leakage
        Mockito.reset(mic);
    }

//     @Test
//     void handle_WhenModelStackIsEmpty_UsesAppenderRefModelAsDepender() throws ModelHandlerException {
//         // GIVEN
//         AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
//         when(appenderRefModel.getRef()).thenReturn("myAppender");
//         // no substitution
//         when(mic.subst("myAppender")).thenReturn("myAppender");
//         when(mic.isModelStackEmpty()).thenReturn(true);
//         // Capture the DependencyDefinition passed to mic.addDependencyDefinition(...)
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         doNothing().when(mic).addDependencyDefinition(captor.capture());
//         // WHEN
//         analyser.handle(mic, appenderRefModel);
//         // THEN
//         DependencyDefinition captured = captor.getValue();
//         assertNotNull(captured, "DependencyDefinition should have been added");
//         assertSame(appenderRefModel, captured.getDepender(),
//                 "When the model stack is empty, the depender must be the AppenderRefModel itself");
//         assertEquals("myAppender", captured.getReference(),
//                 "The reference stored in DependencyDefinition must be the substituted ref value");
//     }

//     @Test
//     void handle_WhenModelStackIsNotEmpty_UsesParentModelAsDepender() throws ModelHandlerException {
//         // GIVEN
//         AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
//         Model parentModel = mock(Model.class);
//         when(appenderRefModel.getRef()).thenReturn("parentAppender");
//         when(mic.subst("parentAppender")).thenReturn("parentAppender");
//         when(mic.isModelStackEmpty()).thenReturn(false);
//         when(mic.peekModel()).thenReturn(parentModel);
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         doNothing().when(mic).addDependencyDefinition(captor.capture());
//         // WHEN
//         analyser.handle(mic, appenderRefModel);
//         // THEN
//         DependencyDefinition captured = captor.getValue();
//         assertNotNull(captured, "DependencyDefinition should have been added");
//         assertSame(parentModel, captured.getDepender(),
//                 "When the model stack is not empty, the depender must be the parent model");
//         assertEquals("parentAppender", captured.getReference(),
//                 "The reference stored in DependencyDefinition must be the substituted ref value");
//     }

//     @Test
//     void handle_SubstReturnsDifferentValue_ReferenceIsResolved() throws ModelHandlerException {
//         // GIVEN
//         AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
//         Model parentModel = mock(Model.class);
//         when(appenderRefModel.getRef()).thenReturn("appender-${env}");
//         when(mic.subst("appender-${env}")).thenReturn("appender-prod");
//         when(mic.isModelStackEmpty()).thenReturn(false);
//         when(mic.peekModel()).thenReturn(parentModel);
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         doNothing().when(mic).addDependencyDefinition(captor.capture());
//         // WHEN
//         analyser.handle(mic, appenderRefModel);
//         // THEN
//         DependencyDefinition captured = captor.getValue();
//         assertEquals("appender-prod", captured.getReference(),
//                 "Variable substitution result must be stored in the DependencyDefinition");
//         assertSame(parentModel, captured.getDepender(),
//                 "Parent model should be used as depender when stack is not empty");
//     }

//     @Test
//     void handle_NullRefFromModel_PropagatesNullReference() throws ModelHandlerException {
//         // GIVEN
//         AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
//         when(appenderRefModel.getRef()).thenReturn(null);
//         when(mic.subst(null)).thenReturn(null);
//         when(mic.isModelStackEmpty()).thenReturn(true);
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         doNothing().when(mic).addDependencyDefinition(captor.capture());
//         // WHEN
//         analyser.handle(mic, appenderRefModel);
//         // THEN
//         DependencyDefinition captured = captor.getValue();
//         assertNull(captured.getReference(), "Null reference from model should be retained");
//         assertSame(appenderRefModel, captured.getDepender(),
//                 "Depender should be the AppenderRefModel when stack is empty");
//     }

//     @Test
//     void handle_EmptyStringRef_StoresEmptyString() throws ModelHandlerException {
//         // GIVEN
//         AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
//         when(appenderRefModel.getRef()).thenReturn("");
//         when(mic.subst("")).thenReturn("");
//         when(mic.isModelStackEmpty()).thenReturn(true);
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         doNothing().when(mic).addDependencyDefinition(captor.capture());
//         // WHEN
//         analyser.handle(mic, appenderRefModel);
//         // THEN
//         DependencyDefinition captured = captor.getValue();
//         assertEquals("", captured.getReference(), "Empty string reference should be stored unchanged");
//         assertSame(appenderRefModel, captured.getDepender(),
//                 "Depender should be the AppenderRefModel when stack is empty");
//     }

    @Test
    void handle_MicSubstThrowsRuntimeException_PropagatesUncheckedException() {
        // GIVEN
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        when(appenderRefModel.getRef()).thenReturn("badRef");
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(mock(Model.class));
        when(mic.subst("badRef")).thenThrow(new RuntimeException("substitution failed"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> analyser.handle(mic, appenderRefModel),
                "RuntimeException from mic.subst should propagate");
        assertEquals("substitution failed", ex.getMessage());
    }

    @Test
    void handle_MicIsModelStackEmptyThrowsRuntimeException_PropagatesUncheckedException() {
        // GIVEN
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        when(appenderRefModel.getRef()).thenReturn("ref");
        when(mic.isModelStackEmpty()).thenThrow(new RuntimeException("stack check failed"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> analyser.handle(mic, appenderRefModel),
                "RuntimeException from mic.isModelStackEmpty should propagate");
        assertEquals("stack check failed", ex.getMessage());
    }

    @Test
    void handle_MicPeekModelThrowsRuntimeException_PropagatesUncheckedException() {
        // GIVEN
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        when(appenderRefModel.getRef()).thenReturn("ref");
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.subst("ref")).thenReturn("ref");
        when(mic.peekModel()).thenThrow(new RuntimeException("peek failed"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> analyser.handle(mic, appenderRefModel),
                "RuntimeException from mic.peekModel should propagate");
        assertEquals("peek failed", ex.getMessage());
    }

//     @Test
//     void handle_AddDependencyDefinitionThrowsModelHandlerException_PropagatesCheckedException() {
//         // GIVEN
//         AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
//         when(appenderRefModel.getRef()).thenReturn("ref");
//         when(mic.subst("ref")).thenReturn("ref");
//         when(mic.isModelStackEmpty()).thenReturn(true);
//         doThrow(new ModelHandlerException("cannot add")).when(mic).addDependencyDefinition(any());
//         // WHEN / THEN
//         ModelHandlerException ex = assertThrows(ModelHandlerException.class,
//                 () -> analyser.handle(mic, appenderRefModel),
//                 "ModelHandlerException from addDependencyDefinition should be propagated");
//         assertEquals("cannot add", ex.getMessage());
//     }

    @Test
    void handle_AddDependencyDefinitionThrowsRuntimeException_PropagatesUncheckedException() {
        // GIVEN
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        when(appenderRefModel.getRef()).thenReturn("ref");
        when(mic.subst("ref")).thenReturn("ref");
        when(mic.isModelStackEmpty()).thenReturn(true);
        doThrow(new RuntimeException("unexpected")).when(mic).addDependencyDefinition(any());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> analyser.handle(mic, appenderRefModel),
                "RuntimeException from addDependencyDefinition should propagate");
        assertEquals("unexpected", ex.getMessage());
    }

    @Test
    void handle_NullModelInterpretationContext_ThrowsNullPointerException() {
        // GIVEN
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        when(appenderRefModel.getRef()).thenReturn("any");
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> analyser.handle(null, appenderRefModel),
                "Passing a null ModelInterpretationContext should result in NPE");
    }

    @Test
    void handle_NullModel_ThrowsNullPointerException() {
        // GIVEN
        when(mic.isModelStackEmpty()).thenReturn(true);
        // mic.subst will not be called because the NPE occurs earlier
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> analyser.handle(mic, null),
                "Passing a null model should result in NPE when getRef() is invoked");
    }

    @Test
    void handle_ModelNotAppenderRefModel_ThrowsClassCastException() {
        // GIVEN
        // does NOT implement AppenderRefModel
        Model otherModel = mock(Model.class);
        when(mic.isModelStackEmpty()).thenReturn(true);
        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> analyser.handle(mic, otherModel),
                "Passing a Model that is not an AppenderRefModel should cause ClassCastException");
    }
}