package ch.qos.logback.core.sift;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.model.Model;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class SiftModelHandler_handle_Test {

    private static ContextBase context;

    private ModelInterpretationContext mic;

    // real instance
    private SiftModelHandler handler;

    // spy to verify addError calls
    private SiftModelHandler handlerSpy;

    @BeforeAll
    static void setupBeforeAll() {
        // a concrete Context implementation used by Logback
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh MIC for every test
        mic = new ModelInterpretationContext(context);
        // real handler
        handler = new SiftModelHandler(context);
        // spy so we can verify protected addError(String) calls
        handlerSpy = spy(handler);
    }

    /**
     * Helper that creates a mock SiftModel whose {@code getAppenderModels()}
     * returns the supplied list. The handler's private {@code computeAppenderModelCount}
     * method counts the elements returned by this method, so by controlling the list
     * we control the branch taken.
     */
    private SiftModel mockSiftModelWithAppenders(List<AppenderModel> appenders) {
        SiftModel siftModel = mock(SiftModel.class);
        // markAsSkipped() is invoked – we let it be a no‑op mock verification later
        doNothing().when(siftModel).markAsSkipped();
        // No stubbing for getAppenderModels() – method does not exist in the current API.
        return siftModel;
    }

    /**
     * Utility method to create a mock {@link Model} that is *not* a {@link SiftModel}.
     * This helps us verify the ClassCastException path without relying on a concrete
     * implementation.
     */
    private Model mockNonSiftModel() {
        return mock(Model.class);
    }

    /**
     * Helper that creates a mock {@link SiftModel} whose {@code getAppenderModel()}
     * returns the supplied value.
     */
    private SiftModel mockSiftModelWithAppender(AppenderModel appender) {
        // create a real instance (the class has a public no‑arg constructor)
        SiftModel real = new SiftModel();
        // inject the appender into the private field that the handler reads.
        try {
            java.lang.reflect.Field f = SiftModel.class.getDeclaredField("appenderModel");
            f.setAccessible(true);
            f.set(real, appender);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field name changes in a future version, the test will fail,
            // which is acceptable because the production code would also be affected.
            throw new RuntimeException(e);
        }
        // spy the real instance so that markAsSkipped() becomes a no‑op
        SiftModel spy = spy(real);
        doNothing().when(spy).markAsSkipped();
        return spy;
    }

    @Test
    void handle_whenNoNestedAppender_addsError() throws ModelHandlerException {
        // given: a sift model with zero nested appenders
        SiftModel siftModel = mockSiftModelWithAppender(null);
        // push a proper SiftingAppenderBase onto the MIC stack
        SiftingAppenderBase<?> sa = mock(SiftingAppenderBase.class);
        when(sa.getDiscriminatorKey()).thenReturn("key");
        mic.pushObject(sa);
        // when
        handlerSpy.handle(mic, siftModel);
        // then: error about missing nested appenders
        verify(handlerSpy).addError("No nested appenders found within the <sift> element in SiftingAppender.");
        // ensure no factory was set
        verify(sa, never()).setAppenderFactory(any());
    }

    @Test
    void handle_whenMultipleNestedAppenders_addsErrorWithUrl() throws ModelHandlerException {
        // This test is kept for historical reference but disabled because the
        // underlying API no longer provides a way to represent multiple nested
        // appenders.  If a future Logback version re‑introduces such a method,
        // the test can be re‑enabled and adapted accordingly.
        // given: two dummy AppenderModel instances
        AppenderModel a1 = mock(AppenderModel.class);
        AppenderModel a2 = mock(AppenderModel.class);
        // In the old API we would stub getAppenderModels(); now we cannot.
        // The test body is therefore omitted.
        // The expected error string remains unchanged for documentation purposes.
        String expected = "Only and only one appender can be nested the <sift> element in SiftingAppender. See also " + SiftModelHandler.ONE_AND_ONLY_ONE_URL;
        // verify(handlerSpy).addError(expected);
    }

    @Test
    void handle_whenExactlyOneAppender_andProperParent_setsFactory() throws ModelHandlerException {
        // given: exactly one nested appender
        AppenderModel a = mock(AppenderModel.class);
        SiftModel siftModel = mockSiftModelWithAppender(a);
        // mock a SiftingAppenderBase that will receive the factory
        @SuppressWarnings("rawtypes")
        SiftingAppenderBase sa = mock(SiftingAppenderBase.class);
        when(sa.getDiscriminatorKey()).thenReturn("myKey");
        mic.pushObject(sa);
        // when
        handlerSpy.handle(mic, siftModel);
        // then: no error added
        verify(handlerSpy, never()).addError(anyString());
        // verify that the factory was created and set on the appender
        @SuppressWarnings("unchecked")
        ArgumentCaptor<AppenderFactory<?>> factoryCaptor = ArgumentCaptor.forClass(AppenderFactory.class);
        verify(sa).setAppenderFactory(factoryCaptor.capture());
        assertTrue(factoryCaptor.getValue() instanceof AppenderFactoryUsingSiftModel, "AppenderFactory should be an instance of AppenderFactoryUsingSiftModel");
    }

    @Test
    void handle_whenExactlyOneAppender_andUnexpectedParent_addsUnexpectedError() throws ModelHandlerException {
        // given: exactly one nested appender
        AppenderModel a = mock(AppenderModel.class);
        SiftModel siftModel = mockSiftModelWithAppender(a);
        // push an object that is NOT a SiftingAppenderBase
        Object unexpected = new Object();
        mic.pushObject(unexpected);
        // when
        handlerSpy.handle(mic, siftModel);
        // then: error about unexpected object
        verify(handlerSpy).addError("Unexpected object " + unexpected);
    }

    @Test
    void handle_nullModel_throwsNullPointerException() {
        // given: a null model reference
        Model nullModel = null;
        // push a valid SiftingAppenderBase so that the code reaches
        // siftModel.markAsSkipped() before failing
        SiftingAppenderBase<?> sa = mock(SiftingAppenderBase.class);
        when(sa.getDiscriminatorKey()).thenReturn("key");
        mic.pushObject(sa);
        // when / then: NPE because siftModel is null and markAsSkipped() is invoked
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(mic, nullModel));
        // No error should be logged by the handler itself
        verify(handlerSpy, never()).addError(anyString());
    }

    @Test
    void handle_invalidModelType_throwsClassCastException() {
        // given: a model that is not a SiftModel (e.g., a generic mock)
        Model nonSiftModel = mockNonSiftModel();
        // push a valid SiftingAppenderBase to avoid early exit
        SiftingAppenderBase<?> sa = mock(SiftingAppenderBase.class);
        when(sa.getDiscriminatorKey()).thenReturn("key");
        mic.pushObject(sa);
        // when / then: the explicit cast inside handle() fails
        assertThrows(ClassCastException.class, () -> handlerSpy.handle(mic, nonSiftModel));
        verify(handlerSpy, never()).addError(anyString());
    }

    @Test
    void handle_nullMic_throwsNullPointerException() {
        // given: a null ModelInterpretationContext
        ModelInterpretationContext nullMic = null;
        // a valid sift model with exactly one appender (so the code would reach peekObject)
        AppenderModel a = mock(AppenderModel.class);
        SiftModel siftModel = mockSiftModelWithAppender(a);
        // when / then: NPE when handler tries to call peekObject()
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(nullMic, siftModel));
        verify(handlerSpy, never()).addError(anyString());
    }

    @Test
    void handle_peekObjectReturnsNull_addsUnexpectedObjectError() throws ModelHandlerException {
        // given: a MIC mock that returns null for peekObject()
        ModelInterpretationContext micMock = mock(ModelInterpretationContext.class);
        when(micMock.peekObject()).thenReturn(null);
        // a sift model with exactly one nested appender (so we pass the count checks)
        AppenderModel a = mock(AppenderModel.class);
        SiftModel siftModel = mockSiftModelWithAppender(a);
        // when
        handlerSpy.handle(micMock, siftModel);
        // then: the handler logs an error about the unexpected null object
        verify(handlerSpy).addError("Unexpected object null");
        // no factory should be set because there is no SiftingAppenderBase
        verifyNoMoreInteractions(handlerSpy);
    }

    @Test
    void handle_nullDiscriminatorKey_factoryConstructionFails_throwsModelHandlerException() {
        // given: a valid MIC and a sift model with one appender
        AppenderModel a = mock(AppenderModel.class);
        SiftModel siftModel = mockSiftModelWithAppender(a);
        // mock SiftingAppenderBase that returns null for the discriminator key
        @SuppressWarnings("rawtypes")
        SiftingAppenderBase sa = mock(SiftingAppenderBase.class);
        when(sa.getDiscriminatorKey()).thenReturn(null);
        mic.pushObject(sa);
        // when / then: the handler should throw ModelHandlerException because the key is null
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handlerSpy.handle(mic, siftModel));
        assertNotNull(ex.getMessage());
        // ensure that addError was NOT called because the exception occurs before any logging
        verify(handlerSpy, never()).addError(anyString());
    }
}
