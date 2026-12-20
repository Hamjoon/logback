package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.model.ComponentModel;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_postHandle_Test {

    /**
     * Shared mocks / objects for all tests
     */
    private static Context mockContext;

    private static BeanDescriptionCache beanDescriptionCache;

    /**
     * Instance under test
     */
    private ImplicitModelHandler handler;

    private ModelInterpretationContext mic;

    private Model model;

    /**
     * Instance under test – a spy so we can verify calls to {@code doComplex}.
     */
    private ImplicitModelHandler handlerSpy;

    @BeforeAll
    static void setupBeforeAll() {
        // Mockito creates a mock Context that does not need any real behaviour
        mockContext = mock(Context.class);
        // BeanDescriptionCache has a public constructor that only needs a Context
        beanDescriptionCache = new BeanDescriptionCache(mockContext);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test – the default state has
        // inError = false and implicitModelData = null
        handler = new ImplicitModelHandler(mockContext, beanDescriptionCache);
        // create a spy so we can verify internal calls
        handlerSpy = spy(handler);
        mic = new ModelInterpretationContext(mockContext);
        model = mock(Model.class);
    }

    /**
     * Helper that uses reflection to set the private {@code implicitModelData}
     * field on an {@link ImplicitModelHandler} instance.
     */
    private static void setImplicitModelData(ImplicitModelHandler target, ImplicitModelData data) {
        try {
            Field f = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
            f.setAccessible(true);
            f.set(target, data);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("postHandle returns early when handler is already in error")
    void postHandle_ShouldReturnWhenInError() {
        // GIVEN: the handler is marked as being in error
        // package‑private field, accessible from same package
        handler.inError = true;
        // WHEN: postHandle is invoked
        handler.postHandle(mic, model);
        // THEN: nothing should happen – no exception is thrown and the flag stays true
        assertTrue(handler.inError, "Handler should remain in error state");
    }

    @Test
    @DisplayName("postHandle returns early when implicitModelData is null")
    void postHandle_ShouldReturnWhenImplicitModelDataIsNull() {
        // GIVEN: a freshly constructed handler (implicitModelData defaults to null)
        // WHEN: postHandle is invoked
        // No exception should be thrown even though implicitModelData is null
        assertDoesNotThrow(() -> handler.postHandle(mic, model));
    }

    @Test
    @DisplayName("postHandle returns early when implicitModelData.inError is true")
    void postHandle_ShouldReturnWhenImplicitModelDataInError() {
        // Arrange: a complex‑property data object whose own `inError` flag is true
        ImplicitModelDataForComplexProperty complexData = mock(ImplicitModelDataForComplexProperty.class);
        // Directly set the public field instead of trying to stub it with Mockito
        complexData.inError = true;
        // Use reflection to inject the data
        setImplicitModelData(handlerSpy, complexData);
        // Act
        handlerSpy.postHandle(mic, model);
        // Assert: doComplex must NOT be invoked
        verify(handlerSpy, never()).doComplex(any(), any(), any());
    }

    @Test
    @DisplayName("postHandle does not invoke complex handling for non‑complex data")
    void postHandle_ShouldIgnoreNonComplexImplicitModelData() {
        // Arrange: a generic ImplicitModelData (not a complex‑property subclass)
        ImplicitModelData genericData = mock(ImplicitModelData.class);
        // Directly set the flag
        genericData.inError = false;
        setImplicitModelData(handlerSpy, genericData);
        // Act
        handlerSpy.postHandle(mic, model);
        // Assert: no call to doComplex
        verify(handlerSpy, never()).doComplex(any(), any(), any());
    }

    @Test
    @DisplayName("postHandle invokes doComplex exactly once for valid complex data")
    void postHandle_ShouldCallDoComplexForValidComplexData() {
        // Arrange: a well‑formed complex data object (no error flag)
        ImplicitModelDataForComplexProperty complexData = mock(ImplicitModelDataForComplexProperty.class);
        complexData.inError = false;
        setImplicitModelData(handlerSpy, complexData);
        // Act
        handlerSpy.postHandle(mic, model);
        // Assert: doComplex should be called once with the supplied mic, any ComponentModel,
        // and the exact complexData instance.
        verify(handlerSpy, times(1)).doComplex(eq(mic), any(ComponentModel.class), eq(complexData));
    }

    @Test
    @DisplayName("postHandle respects handler's own inError flag even with valid complex data")
    void postHandle_HandlerErrorHasPriorityOverComplexData() {
        // Arrange
        handlerSpy.inError = true;
        ImplicitModelDataForComplexProperty complexData = mock(ImplicitModelDataForComplexProperty.class);
        complexData.inError = false;
        setImplicitModelData(handlerSpy, complexData);
        // Act
        handlerSpy.postHandle(mic, model);
        // Assert: doComplex must NOT be invoked because the handler is already in error.
        verify(handlerSpy, never()).doComplex(any(), any(), any());
    }

    @Test
    @DisplayName("postHandle propagates RuntimeException thrown by doComplex")
    void postHandle_ShouldPropagateExceptionFromDoComplex() {
        // Arrange
        ImplicitModelDataForComplexProperty complexData = mock(ImplicitModelDataForComplexProperty.class);
        complexData.inError = false;
        setImplicitModelData(handlerSpy, complexData);
        // Force doComplex to throw
        doThrow(new IllegalStateException("boom")).when(handlerSpy).doComplex(any(), any(), eq(complexData));
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> handlerSpy.postHandle(mic, model));
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    @DisplayName("postHandle forwards a null ModelInterpretationContext to doComplex")
    void postHandle_AllowsNullMic() {
        // Arrange
        ImplicitModelDataForComplexProperty complexData = mock(ImplicitModelDataForComplexProperty.class);
        complexData.inError = false;
        setImplicitModelData(handlerSpy, complexData);
        // Act
        handlerSpy.postHandle(null, model);
        // Assert: doComplex should still be called (mic argument is null)
        verify(handlerSpy, times(1)).doComplex(isNull(), any(ComponentModel.class), eq(complexData));
    }

    @Test
    @DisplayName("postHandle forwards a null Model to doComplex")
    void postHandle_AllowsNullModel() {
        // Arrange
        ImplicitModelDataForComplexProperty complexData = mock(ImplicitModelDataForComplexProperty.class);
        complexData.inError = false;
        setImplicitModelData(handlerSpy, complexData);
        // Act
        handlerSpy.postHandle(mic, null);
        // Assert: doComplex should still be called (model argument is null)
        verify(handlerSpy, times(1)).doComplex(eq(mic), any(ComponentModel.class), eq(complexData));
        // The null model is not directly passed to doComplex, but the method is still invoked.
    }
}
