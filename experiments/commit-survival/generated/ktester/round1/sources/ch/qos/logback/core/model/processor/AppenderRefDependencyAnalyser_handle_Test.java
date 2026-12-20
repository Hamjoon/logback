package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderRefDependencyAnalyser_handle_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    Model mockParentModel;

    @Mock
    AppenderRefModel mockAppenderRefModel;

    AppenderRefDependencyAnalyser analyser;

    private final String ref;

    private final Model depender;

    @BeforeEach
    void setupBeforeEach() {
        // Create the analyser instance with a mocked Context
        analyser = new AppenderRefDependencyAnalyser(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        clearInvocations(mockMic, mockAppenderRefModel, mockParentModel);
    }

    /**
     * Returns the reference that was resolved (or {@code null}/{@code ""} if the
     * substitution yielded such a value).
     */
    public String getRef() {
        return ref;
    }

    /**
     * Returns the model that depends on the reference. May be {@code null}
     * when the surrounding model stack is empty or {@code peekModel()} returns {@code null}.
     */
    public Model getDepender() {
        return depender;
    }

//     @Test
//     void handle_whenModelStackIsEmpty_usesAppenderRefModelAsDepender() throws Exception {
//         // ----- given -----
//         when(mockAppenderRefModel.getRef()).thenReturn("myRef");
//         when(mockMic.subst("myRef")).thenReturn("resolvedRef");
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
//         // ----- when -----
//         analyser.handle(mockMic, mockAppenderRefModel);
//         // ----- then -----
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         verify(mockMic, times(1)).addDependencyDefinition(captor.capture());
//         DependencyDefinition dd = captor.getValue();
//         assertEquals("resolvedRef", dd.getRef(), "The reference should be the substituted value");
//         assertSame(mockAppenderRefModel, dd.getDepender(), "When the model stack is empty the depender must be the AppenderRefModel itself");
//     }

//     @Test
//     void handle_whenModelStackIsNotEmpty_usesParentModelAsDepender() throws Exception {
//         // ----- given -----
//         when(mockAppenderRefModel.getRef()).thenReturn("anotherRef");
//         when(mockMic.subst("anotherRef")).thenReturn("resolvedAnotherRef");
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         when(mockMic.peekModel()).thenReturn(mockParentModel);
//         // ----- when -----
//         analyser.handle(mockMic, mockAppenderRefModel);
//         // ----- then -----
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         verify(mockMic, times(1)).addDependencyDefinition(captor.capture());
//         DependencyDefinition dd = captor.getValue();
//         assertEquals("resolvedAnotherRef", dd.getRef(), "The reference should be the substituted value");
//         assertSame(mockParentModel, dd.getDepender(), "When the model stack is not empty the depender must be the parent model");
//     }

//     @Test
//     void handle_nullReferenceAfterSubstitution_createsDefinitionWithNullRef() throws Exception {
//         // given
//         when(mockAppenderRefModel.getRef()).thenReturn("${missing.ref}");
//         when(mockMic.subst("${missing.ref}")).thenReturn(null);
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
//         // when
//         analyser.handle(mockMic, mockAppenderRefModel);
//         // then
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         verify(mockMic).addDependencyDefinition(captor.capture());
//         DependencyDefinition dd = captor.getValue();
//         assertNull(dd.getRef(), "Reference should be null when substitution returns null");
//         assertSame(mockAppenderRefModel, dd.getDepender(), "Depender should still be the AppenderRefModel");
//     }

    @Test
    void handle_classCastFailure_throwsClassCastException() {
        // given a generic Model that is NOT an AppenderRefModel
        Model nonAppenderModel = mock(Model.class);
        // mic behavior is irrelevant because the cast fails first
        when(mockMic.isModelStackEmpty()).thenReturn(true);
        // when / then
        assertThrows(ClassCastException.class, () -> analyser.handle(mockMic, nonAppenderModel), "Casting a non‑AppenderRefModel should raise ClassCastException");
    }

//     @Test
//     void handle_substitutionYieldsEmptyString_createsDefinitionWithEmptyRef() throws Exception {
//         // given
//         when(mockAppenderRefModel.getRef()).thenReturn("${empty.ref}");
//         when(mockMic.subst("${empty.ref}")).thenReturn("");
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
//         // when
//         analyser.handle(mockMic, mockAppenderRefModel);
//         // then
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         verify(mockMic).addDependencyDefinition(captor.capture());
//         DependencyDefinition dd = captor.getValue();
//         assertEquals("", dd.getRef(), "Reference should be the empty string");
//         assertSame(mockAppenderRefModel, dd.getDepender(), "Depender should be the AppenderRefModel");
//     }

    @Test
    void handle_substitutionThrowsUnchecked_exceptionPropagates() {
        // given
        when(mockAppenderRefModel.getRef()).thenReturn("${bad.ref}");
        when(mockMic.isModelStackEmpty()).thenReturn(true);
        when(mockMic.subst("${bad.ref}")).thenThrow(new IllegalArgumentException("bad substitution"));
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> analyser.handle(mockMic, mockAppenderRefModel));
        assertEquals("bad substitution", ex.getMessage());
        verify(mockMic, never()).addDependencyDefinition(any());
    }

//     @Test
//     void handle_addDependencyDefinitionThrowsChecked_exceptionPropagates() throws Exception {
//         // given
//         when(mockAppenderRefModel.getRef()).thenReturn("${parent.ref}");
//         when(mockMic.subst("${parent.ref}")).thenReturn("parentApp");
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         when(mockMic.peekModel()).thenReturn(mockParentModel);
//         doThrow(new ModelHandlerException("cannot add")).when(mockMic).addDependencyDefinition(any());
//         // when / then
//         ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> analyser.handle(mockMic, mockAppenderRefModel));
//         assertEquals("cannot add", ex.getMessage());
//     }

//     @Test
//     void handle_peekModelReturnsNull_dependerIsNull() throws Exception {
//         // given
//         when(mockAppenderRefModel.getRef()).thenReturn("${some.ref}");
//         when(mockMic.subst("${some.ref}")).thenReturn("someAppender");
//         when(mockMic.isModelStackEmpty()).thenReturn(false);
//         when(mockMic.peekModel()).thenReturn(null);
//         // when
//         analyser.handle(mockMic, mockAppenderRefModel);
//         // then
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         verify(mockMic).addDependencyDefinition(captor.capture());
//         DependencyDefinition dd = captor.getValue();
//         assertEquals("someAppender", dd.getRef());
//         assertNull(dd.getDepender(), "Depender should be null when peekModel returns null");
//     }

//     @Test
//     void handle_appenderRefGetRefReturnsNull_substReceivesNull() throws Exception {
//         // given
//         when(mockAppenderRefModel.getRef()).thenReturn(null);
//         when(mockMic.subst(null)).thenReturn(null);
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
//         // when
//         analyser.handle(mockMic, mockAppenderRefModel);
//         // then
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         verify(mockMic).addDependencyDefinition(captor.capture());
//         DependencyDefinition dd = captor.getValue();
//         assertNull(dd.getRef(), "Reference should be null when getRef() returns null");
//         assertSame(mockAppenderRefModel, dd.getDepender(), "Depender must still be the AppenderRefModel");
//     }

    @Test
    void handle_nullModelArgument_throwsNullPointerException() {
        // given
        when(mockMic.isModelStackEmpty()).thenReturn(true);
        // when / then
        assertThrows(NullPointerException.class, () -> analyser.handle(mockMic, null), "Casting null to AppenderRefModel should raise NullPointerException");
    }

    @Test
    void handle_nullMicArgument_throwsNullPointerException() {
        // given
        when(mockAppenderRefModel.getRef()).thenReturn("${any.ref}");
        // when / then
        assertThrows(NullPointerException.class, () -> analyser.handle(null, mockAppenderRefModel), "Calling methods on a null ModelInterpretationContext should raise NullPointerException");
    }

    @Test
    void handle_isModelStackEmptyThrowsUnchecked_exceptionPropagates() {
        // given
        when(mockAppenderRefModel.getRef()).thenReturn("${any.ref}");
        when(mockMic.isModelStackEmpty()).thenThrow(new IllegalStateException("stack check failed"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> analyser.handle(mockMic, mockAppenderRefModel));
        assertEquals("stack check failed", ex.getMessage());
        verify(mockMic, never()).addDependencyDefinition(any());
    }

    @Test
    void handle_peekModelThrowsUnchecked_exceptionPropagates() {
        // given
        when(mockAppenderRefModel.getRef()).thenReturn("${some.ref}");
        when(mockMic.isModelStackEmpty()).thenReturn(false);
        when(mockMic.peekModel()).thenThrow(new IllegalStateException("peek failed"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> analyser.handle(mockMic, mockAppenderRefModel));
        assertEquals("peek failed", ex.getMessage());
        verify(mockMic, never()).addDependencyDefinition(any());
    }

    @Test
    void handle_substThrowsNullPointerException_exceptionPropagates() {
        // given
        when(mockAppenderRefModel.getRef()).thenReturn("${null.ref}");
        when(mockMic.isModelStackEmpty()).thenReturn(true);
        when(mockMic.subst("${null.ref}")).thenThrow(new NullPointerException("null substitution"));
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> analyser.handle(mockMic, mockAppenderRefModel));
        assertEquals("null substitution", ex.getMessage());
        verify(mockMic, never()).addDependencyDefinition(any());
    }

    @Test
    void handle_addDependencyDefinitionThrowsUnchecked_exceptionPropagates() {
        // given
        when(mockAppenderRefModel.getRef()).thenReturn("${appender.ref}");
        when(mockMic.subst("${appender.ref}")).thenReturn("appenderA");
        when(mockMic.isModelStackEmpty()).thenReturn(true);
        doThrow(new IllegalStateException("add failed")).when(mockMic).addDependencyDefinition(any());
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> analyser.handle(mockMic, mockAppenderRefModel));
        assertEquals("add failed", ex.getMessage());
    }

//     @ParameterizedTest
//     @CsvSource({ // empty string after substitution
//     // null after substitution (empty column => null)
//     // normal case for sanity check
//     "'${empty.ref}', '', true", "'${null.ref}', , true", "'${app.ref}', appResolved, false" })
//     void handle_variousSubstitutionResults(String rawRef, String substitutedRef, boolean expectEmptyOrNull) throws Exception {
//         // given
//         when(mockAppenderRefModel.getRef()).thenReturn(rawRef);
//         when(mockMic.subst(rawRef)).thenReturn(substitutedRef);
//         when(mockMic.isModelStackEmpty()).thenReturn(true);
//         // when
//         analyser.handle(mockMic, mockAppenderRefModel);
//         // then
//         ArgumentCaptor<DependencyDefinition> captor = ArgumentCaptor.forClass(DependencyDefinition.class);
//         verify(mockMic).addDependencyDefinition(captor.capture());
//         DependencyDefinition dd = captor.getValue();
//         if (expectEmptyOrNull) {
//             assertEquals(substitutedRef, dd.getRef(), "Reference should match the (possibly empty or null) substitution result");
//         } else {
//             assertEquals("appResolved", dd.getRef(), "Reference should be the substituted value for the normal case");
//         }
//         assertSame(mockAppenderRefModel, dd.getDepender(), "Depender must be the AppenderRefModel");
//     }
}