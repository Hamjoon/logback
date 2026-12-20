import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.InOrder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
// import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.sift.SiftModelHandler;
// import ch.qos.logback.core.sift.SiftModel;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel;

@ExtendWith(MockitoExtension.class)
class SiftModelHandler_handle_Test {

    /**
     * Shared context for all tests – created once.
     */
    private static Context sharedContext;

    /**
     * The handler under test – a spy so that we can stub the private helper.
     */
    private SiftModelHandler handlerSpy;

    /**
     * Mic that will be passed to {@code handle}.
     */
    @Mock
//     private ModelInterpretationContext micMock;

    /**
     * A concrete {@code SiftModel} instance – we do not need to inspect its internals
     *  because the count is stubbed.
     */
//     private SiftModel siftModel;

//     class MySiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        public String getDiscriminatorKey() {
            return "subKey";
        }
    }

//     class MySiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        public String getDiscriminatorKey() {
            return "subKey";
        }
    }

//     class MySiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        public String getDiscriminatorKey() {
            return "subKey";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Context class has a public no‑arg constructor.
//         sharedContext = new Context();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Real handler → spy (allows stubbing private methods)
        SiftModelHandler realHandler = new SiftModelHandler(sharedContext);
        handlerSpy = spy(realHandler);
        // Fresh SiftModel for each test; we will wrap it with a spy when needed.
//         siftModel = new SiftModel();
        // Default MIC behaviour – overridden per test.
        when(micMock.peekObject()).thenReturn(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock interactions after each test.
        clearInvocations(micMock);
    }

    /**
     * Helper that forces {@code computeAppenderModelCount} to return the supplied value.
     * The method is private, therefore we use the inline mock maker to stub it.
     */
//     private void stubAppenderModelCount(long count) {
//         try {
//             // Using Mockito's ability to stub private methods via the inline mock maker.
//             // This works because the spy is created with the inline mock maker on the class‑path.
//             // If the project does not use the inline mock maker, this line will throw
//             // an {@link org.mockito.exceptions.base.MockitoException}; in that case the test
//             // suite should be executed with the appropriate Mockito configuration.
//             doReturn(count).when(handlerSpy, "computeAppenderModelCount", any(SiftModel.class));
//         } catch (Exception e) {
//             fail("Failed to stub private method computeAppenderModelCount – ensure Mockito inline mock maker is enabled.", e);
//         }
//     }

    @Test
    void handle_whenNoAppenderFound_addsErrorAndReturns() throws Exception {
        // Arrange
        stubAppenderModelCount(0L);
        when(micMock.peekObject()).thenReturn(mock(SiftingAppenderBase.class));
        // Act
        handlerSpy.handle(micMock, siftModel);
        // Assert
        verify(handlerSpy).addError("No nested appenders found within the <sift> element in SiftingAppender.");
        verifyNoMoreInteractions(micMock);
    }

    @Test
    void handle_whenMultipleAppendersFound_addsErrorAndReturns() throws Exception {
        // Arrange
        stubAppenderModelCount(2L);
        when(micMock.peekObject()).thenReturn(mock(SiftingAppenderBase.class));
        // Act
        handlerSpy.handle(micMock, siftModel);
        // Assert
        verify(handlerSpy).addError(startsWith("Only and only one appender can be nested the <sift> element in SiftingAppender. See also "));
        verifyNoMoreInteractions(micMock);
    }

    @Test
    void handle_whenExactlyOneAppenderAndCorrectStackObject_configuresAppenderFactory() throws Exception {
        // Arrange
        stubAppenderModelCount(1L);
        // Create a mock SiftingAppenderBase – we need to stub getDiscriminatorKey()
        // and capture the AppenderFactoryUsingSiftModel that is set.
        SiftingAppenderBase<?> siftingAppenderMock = mock(SiftingAppenderBase.class);
        when(siftingAppenderMock.getDiscriminatorKey()).thenReturn("myKey");
        when(micMock.peekObject()).thenReturn(siftingAppenderMock);
        // Act
        handlerSpy.handle(micMock, siftModel);
        // Assert
        ArgumentCaptor<AppenderFactoryUsingSiftModel> factoryCaptor = ArgumentCaptor.forClass(AppenderFactoryUsingSiftModel.class);
        verify(siftingAppenderMock).setAppenderFactory(factoryCaptor.capture());
        AppenderFactoryUsingSiftModel capturedFactory = factoryCaptor.getValue();
        assertNotNull(capturedFactory, "AppenderFactoryUsingSiftModel should not be null");
        // The captured factory must have been constructed with the same MIC, sift model,
        // and discriminator key.
        assertSame(micMock, getField(capturedFactory, "mic"));
        assertSame(siftModel, getField(capturedFactory, "siftModel"));
        assertEquals("myKey", getField(capturedFactory, "discriminatorKey"));
    }

    @Test
    void handle_whenStackObjectIsNotSiftingAppenderBase_addsUnexpectedObjectError() throws Exception {
        // Arrange
        stubAppenderModelCount(1L);
        Object unexpected = new Object();
        when(micMock.peekObject()).thenReturn(unexpected);
        // Act
        handlerSpy.handle(micMock, siftModel);
        // Assert
        verify(handlerSpy).addError("Unexpected object " + unexpected);
    }

    /**
     * Utility to read a private field via reflection – used only in the happy‑path test
     * to verify the contents of the {@link AppenderFactoryUsingSiftModel} instance.
     */
    @SuppressWarnings("unchecked")
    private <T> T getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /**
     * Returns the value of a private field via reflection.
     */
    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return (T) f.get(target);
    }

//     @Test
//     void handle_marksModelAsSkipped_beforeAnyOtherProcessing() throws Exception {
//         stubAppenderModelCount(1L);
//         // spy the model to verify markAsSkipped()
//         SiftModel spyModel = spy(siftModel);
//         @SuppressWarnings("rawtypes")
//         SiftingAppenderBase siftingAppenderMock = mock(SiftingAppenderBase.class);
//         when(siftingAppenderMock.getDiscriminatorKey()).thenReturn("key");
//         when(micMock.peekObject()).thenReturn(siftingAppenderMock);
//         // use the spy instead of the plain instance
//         handlerSpy.handle(micMock, spyModel);
//         InOrder inOrder = inOrder(spyModel, siftingAppenderMock);
//         // first
//         inOrder.verify(spyModel).markAsSkipped();
//         // later
//         inOrder.verify(siftingAppenderMock).setAppenderFactory(any());
//     }

    @Test
    void handle_whenPeekObjectReturnsNull_addsUnexpectedObjectError() throws Exception {
        stubAppenderModelCount(1L);
        when(micMock.peekObject()).thenReturn(null);
        handlerSpy.handle(micMock, siftModel);
        verify(handlerSpy).addError("Unexpected object null");
    }

//     @Test
//     void handle_whenParentIsSubclassOfSiftingAppenderBase_happyPath() throws Exception {
//         stubAppenderModelCount(1L);
//         // concrete subclass
//         class MySiftingAppender extends SiftingAppenderBase<Object> {
// 
//             @Override
//             public String getDiscriminatorKey() {
//                 return "subKey";
//             }
//         }
//         MySiftingAppender subclassInstance = spy(new MySiftingAppender());
//         when(micMock.peekObject()).thenReturn(subclassInstance);
//         handlerSpy.handle(micMock, siftModel);
//         verify(subclassInstance).setAppenderFactory(any(AppenderFactoryUsingSiftModel.class));
//         verify(handlerSpy, never()).addError(anyString());
//     }

    @Test
    void handle_whenNegativeAppenderCount_treatedAsSingleAppender() throws Exception {
        // edge case
        stubAppenderModelCount(-1L);
        @SuppressWarnings("rawtypes")
        SiftingAppenderBase siftingAppenderMock = mock(SiftingAppenderBase.class);
        when(siftingAppenderMock.getDiscriminatorKey()).thenReturn("negKey");
        when(micMock.peekObject()).thenReturn(siftingAppenderMock);
        handlerSpy.handle(micMock, siftModel);
        // No error should be logged and factory should be set.
        verify(handlerSpy, never()).addError(anyString());
        verify(siftingAppenderMock).setAppenderFactory(any(AppenderFactoryUsingSiftModel.class));
    }

    @Test
    void handle_whenModelIsNull_throwsNullPointerException() {
        // stub not used because NPE occurs earlier
        stubAppenderModelCount(1L);
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(micMock, null));
    }

//     @Test
//     void handle_whenModelIsWrongType_throwsClassCastException() {
//         stubAppenderModelCount(1L);
//         // Pass an AppenderModel (which does NOT extend SiftModel)
//         ModelInterpretationContext dummyMic = mock(ModelInterpretationContext.class);
//         assertThrows(ClassCastException.class, () -> handlerSpy.handle(dummyMic, mock(AppenderModel.class)));
//     }

    @Test
    void handle_whenMicIsNull_throwsNullPointerException() {
        stubAppenderModelCount(1L);
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(null, siftModel));
    }

    @Test
    void handle_whenPeekObjectThrowsUncheckedException_propagates() {
        stubAppenderModelCount(1L);
        when(micMock.peekObject()).thenThrow(new IllegalStateException("peek failed"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handlerSpy.handle(micMock, siftModel));
        assertEquals("peek failed", ex.getMessage());
    }

//     @Test
//     void handle_whenMarkAsSkippedThrowsUncheckedException_propagates() throws Exception {
//         stubAppenderModelCount(1L);
//         // spy the model and make markAsSkipped() throw
//         SiftModel spyModel = spy(siftModel);
//         doThrow(new IllegalStateException("skip failed")).when(spyModel).markAsSkipped();
//         @SuppressWarnings("rawtypes")
//         SiftingAppenderBase siftingAppenderMock = mock(SiftingAppenderBase.class);
//         when(siftingAppenderMock.getDiscriminatorKey()).thenReturn("key");
//         when(micMock.peekObject()).thenReturn(siftingAppenderMock);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handlerSpy.handle(micMock, spyModel));
//         assertEquals("skip failed", ex.getMessage());
//     }
}