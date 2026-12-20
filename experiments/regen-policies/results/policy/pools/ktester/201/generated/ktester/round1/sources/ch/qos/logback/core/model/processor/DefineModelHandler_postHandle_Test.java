package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
class DefineModelHandler_postHandle_Test {

    private static ContextBase context;

    private ModelInterpretationContext mic;

    private DefineModelHandler handler;

    /**
     * The production {@code ModelInterpretationContext} class exposes {@code pushObject},
     * {@code peekObject} and a protected {@code objectStack}.  The test suite needs
     * only the public API, so we extend it with convenience methods.
     */
    static class ModelInterpretationContext extends ch.qos.logback.core.model.processor.ModelInterpretationContext {

        ModelInterpretationContext(ch.qos.logback.core.Context ctx) {
            // newer Logback versions provide a no‑arg constructor; the context is set
            // afterwards via the ContextAware API.
            super();
//             setContext(ctx);
        }

        void pushObject(Object o) {
            super.pushObject(o);
        }

        Object peekObject() {
            return super.peekObject();
        }

//         boolean objectStackIsEmpty() {
//             // protected field in the base class
//             return super.objectStack.isEmpty();
//         }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a concrete Context implementation used by the framework
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh interpretation context for each test (real implementation)
        mic = new ModelInterpretationContext(context);
        handler = new DefineModelHandler(context);
        // default values – individual tests can override them
        handler.inError = false;
        handler.propertyName = "testProp";
        handler.scope = Scope.LOCAL;
    }

    @AfterEach
    void teardownAfterEach() {
        // clear the context properties so tests stay independent
        context.reset();
    }

    @Test
    void whenInError_thenMethodReturnsImmediately() throws Exception {
        // arrange
        handler.inError = true;
        // push something on the stack to ensure it is *not* touched
        Object dummy = new Object();
        mic.pushObject(dummy);
        // act
        handler.postHandle(mic, mock(Model.class));
        // assert – the stack still contains the dummy object
        assertSame(dummy, mic.peekObject(), "When inError is true the stack must remain untouched");
    }

    @Test
    void whenTopOfStackIsNotDefiner_thenWarnAndLeaveStackIntact() throws Exception {
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        // different instance
        Object notDefiner = new Object();
        mic.pushObject(notDefiner);
        // spy the handler to capture the warning
        DefineModelHandler spy = spy(handler);
        spy.postHandle(mic, mock(Model.class));
        verify(spy).addWarn(contains("The object at the of the stack is not the property definer for property named"));
        assertSame(notDefiner, mic.peekObject(), "If the object on the stack is not the definer, it must stay there");
    }

    @Test
    void whenDefinerMatchesAndHasNoValue_thenPopOnly() throws Exception {
        // arrange
        PropertyDefiner definer = mock(PropertyDefiner.class);
        when(definer.getPropertyValue()).thenReturn(null);
        handler.definer = definer;
        // correct object on the stack
        mic.pushObject(definer);
        // act
        handler.postHandle(mic, mock(Model.class));
        // assert – stack is empty and no property is set
        assertTrue(mic.objectStackIsEmpty(), "The matching definer should be popped from the stack");
        assertNull(context.getProperty(handler.propertyName), "No property should be added when the definer returns null");
    }

//     @Test
//     void whenDefinerMatchesAndIsLifeCycleWithValue_thenStartAndSetProperty() throws Exception {
//         PropertyDefiner definer = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
//         when(definer.getPropertyValue()).thenReturn("myValue");
//         handler.definer = definer;
//         handler.propertyName = "myProp";
//         handler.scope = Scope.LOCAL;
//         // correct object on the stack
//         mic.pushObject(definer);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             handler.postHandle(mic, mock(Model.class));
//             // LifeCycle.start() must be invoked
//             verify((LifeCycle) definer).start();
//             // ActionUtil.setProperty must be called with the right arguments
//             utilMock.verify(() -> ActionUtil.setProperty(mic, "myProp", "myValue", Scope.LOCAL));
//         }
//         assertEquals("myValue", context.getProperty("myProp"), "The property value returned by the definer must be stored in the context");
//         assertTrue(mic.objectStackIsEmpty(), "After successful handling the definer should be popped from the stack");
//     }

//     @Test
//     void whenDefinerMatchesAndPropertyNameIsNull_thenInfoAndSetPropertyWithNullName() throws Exception {
//         // arrange
//         PropertyDefiner definer = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
//         when(definer.getPropertyValue()).thenReturn("value");
//         handler.definer = definer;
//         // null property name
//         handler.propertyName = null;
//         handler.scope = Scope.LOCAL;
//         mic.pushObject(definer);
//         // spy to capture the info message
//         DefineModelHandler spy = spy(handler);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             spy.postHandle(mic, mock(Model.class));
//             // verify lifecycle start
//             verify((LifeCycle) definer).start();
//             // verify info logging contains "null" as property name
//             verify(spy).addInfo(contains("Setting property null="));
//             // verify ActionUtil.setProperty called with null name
//             utilMock.verify(() -> ActionUtil.setProperty(mic, null, "value", Scope.LOCAL));
//         }
//         assertTrue(mic.objectStackIsEmpty(), "Definer must be popped even when property name is null");
//     }

//     @Test
//     void whenDefinerMatchesAndScopeIsNull_thenInfoAndSetPropertyWithNullScope() throws Exception {
//         // arrange
//         PropertyDefiner definer = mock(PropertyDefiner.class);
//         when(definer.getPropertyValue()).thenReturn("val");
//         handler.definer = definer;
//         handler.propertyName = "prop";
//         // null scope
//         handler.scope = null;
//         mic.pushObject(definer);
//         // spy to capture info
//         DefineModelHandler spy = spy(handler);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             spy.postHandle(mic, mock(Model.class));
//             // no lifecycle start because definer does not implement LifeCycle
//             verifyNoInteractions((LifeCycle) definer);
//             // info message must contain "scope null"
//             verify(spy).addInfo(contains("in scope null"));
//             // ActionUtil.setProperty called with null scope
//             utilMock.verify(() -> ActionUtil.setProperty(mic, "prop", "val", null));
//         }
//         assertTrue(mic.objectStackIsEmpty(), "Definer must be popped when scope is null");
//     }

    @Test
    void whenDefinerLifecycleStartThrows_thenExceptionPropagates() throws Exception {
        // arrange
        PropertyDefiner definer = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
        // make start() throw
        doThrow(new RuntimeException("start error")).when((LifeCycle) definer).start();
        // not reached but harmless
        when(definer.getPropertyValue()).thenReturn("v");
        handler.definer = definer;
        mic.pushObject(definer);
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mock(Model.class)), "Exception from LifeCycle.start() must propagate");
        assertEquals("start error", ex.getMessage());
    }

    @Test
    void whenDefinerGetPropertyValueThrows_thenExceptionPropagates() throws Exception {
        // arrange
        PropertyDefiner definer = mock(PropertyDefiner.class);
        when(definer.getPropertyValue()).thenThrow(new RuntimeException("value error"));
        handler.definer = definer;
        mic.pushObject(definer);
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mock(Model.class)), "Exception from getPropertyValue() must propagate");
        assertEquals("value error", ex.getMessage());
    }

//     @Test
//     void whenDefinerReturnsEmptyString_thenInfoAndSetPropertyWithEmptyValue() throws Exception {
//         // arrange
//         PropertyDefiner definer = mock(PropertyDefiner.class);
//         when(definer.getPropertyValue()).thenReturn("");
//         handler.definer = definer;
//         handler.propertyName = "emptyProp";
//         handler.scope = Scope.LOCAL;
//         mic.pushObject(definer);
//         DefineModelHandler spy = spy(handler);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             spy.postHandle(mic, mock(Model.class));
//             // verify info contains empty value after '='
//             verify(spy).addInfo(contains("Setting property emptyProp="));
//             // setProperty must be called with empty string
//             utilMock.verify(() -> ActionUtil.setProperty(mic, "emptyProp", "", Scope.LOCAL));
//         }
//         assertTrue(mic.objectStackIsEmpty(), "Definer should be popped after handling empty string value");
//     }

    @Test
    void whenDefinerAndStackObjectAreNull_thenNullPointerException() {
        // arrange
        // explicit null
        handler.definer = null;
        // push null onto the stack – ModelInterpretationContext allows null objects
        mic.pushObject(null);
        DefineModelHandler spy = spy(handler);
        // act & assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> spy.postHandle(mic, mock(Model.class)), "Calling getPropertyValue() on a null definer should NPE");
        assertNotNull(npe);
    }

    @Test
    void whenPeekObjectThrows_thenExceptionPropagates() throws Exception {
        // arrange
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.peekObject()).thenThrow(new RuntimeException("peek error"));
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockMic, mock(Model.class)), "Exception from peekObject() must propagate");
        assertEquals("peek error", ex.getMessage());
    }

//     @Test
//     void whenPopObjectThrows_thenExceptionPropagatesAndNoFurtherProcessing() throws Exception {
//         // arrange
//         PropertyDefiner definer = mock(PropertyDefiner.class);
//         when(definer.getPropertyValue()).thenReturn("val");
//         handler.definer = definer;
//         ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
//         when(mockMic.peekObject()).thenReturn(definer);
//         doThrow(new RuntimeException("pop error")).when(mockMic).popObject();
//         // act & assert
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockMic, mock(Model.class)), "Exception from popObject() must propagate");
//         assertEquals("pop error", ex.getMessage());
//         // verify that start() and setProperty() were never called
//         verifyNoInteractions((LifeCycle) definer);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             utilMock.verifyNoInteractions();
//         }
//     }

//     @Test
//     void whenActionUtilSetPropertyThrows_thenExceptionPropagates() throws Exception {
//         // arrange
//         PropertyDefiner definer = mock(PropertyDefiner.class);
//         when(definer.getPropertyValue()).thenReturn("someValue");
//         handler.definer = definer;
//         handler.propertyName = "prop";
//         handler.scope = Scope.LOCAL;
//         mic.pushObject(definer);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             utilMock.when(() -> ActionUtil.setProperty(mic, "prop", "someValue", Scope.LOCAL)).thenThrow(new RuntimeException("setProperty error"));
//             // act & assert
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mock(Model.class)), "Exception from ActionUtil.setProperty() must propagate");
//             assertEquals("setProperty error", ex.getMessage());
//             // verify lifecycle start not called (definer does not implement LifeCycle)
//             verifyNoInteractions((LifeCycle) definer);
//         }
//     }

    @Test
    void whenInErrorTrueAndInterpretationContextIsNull_thenMethodReturnsSilently() throws Exception {
        // arrange
        handler.inError = true;
        // act – should not throw NPE
        assertDoesNotThrow(() -> handler.postHandle(null, mock(Model.class)), "When inError is true the method must return before dereferencing the context");
    }

    @Test
    void whenInErrorFalseAndInterpretationContextIsNull_thenNullPointerException() {
        // arrange
        handler.inError = false;
        // act & assert
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, mock(Model.class)), "With inError false a null interpretationContext must cause NPE");
    }
}

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext {

    private static ContextBase context;

    private TestModelInterpretationContext mic;

    private DefineModelHandler handler;

    /**
     * Test‑specific subclass that exposes the needed helpers.
     */
    static class TestModelInterpretationContext extends ch.qos.logback.core.model.processor.ModelInterpretationContext {

        TestModelInterpretationContext(ch.qos.logback.core.Context context) {
            // the real class has a no‑arg constructor
            super();
            // set the context afterwards
//             setContext(context);
        }

        void pushObject(Object o) {
            super.pushObject(o);
        }

        Object peekObject() {
            return super.peekObject();
        }

//         boolean objectStackIsEmpty() {
//             return super.objectStack.isEmpty();
//         }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a concrete Context implementation used by the framework
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh interpretation context for each test (real implementation)
        mic = new TestModelInterpretationContext(context);
        handler = new DefineModelHandler(context);
        // default values – individual tests can override them
        handler.inError = false;
        handler.propertyName = "testProp";
        handler.scope = Scope.LOCAL;
    }

    @AfterEach
    void teardownAfterEach() {
        // clear the context properties so tests stay independent
        context.reset();
    }

//     void pushObject(Object o) {
//         // the original class provides a public pushObject method
//         super.pushObject(o);
//     }

//     Object peekObject() {
//         return super.peekObject();
//     }

//     boolean objectStackIsEmpty() {
//         // objectStack is protected in the original class
//         return super.objectStack.isEmpty();
//     }

    @Test
    void whenInError_thenMethodReturnsImmediately() throws Exception {
        // arrange
        handler.inError = true;
        // push something on the stack to ensure it is *not* touched
        Object dummy = new Object();
        mic.pushObject(dummy);
        // act
        handler.postHandle(mic, mock(Model.class));
        // assert – the stack still contains the dummy object
        assertSame(dummy, mic.peekObject(), "When inError is true the stack must remain untouched");
    }

    @Test
    void whenTopOfStackIsNotDefiner_thenWarnAndLeaveStackIntact() throws Exception {
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        // different instance
        Object notDefiner = new Object();
        mic.pushObject(notDefiner);
        // spy the handler to capture the warning
        DefineModelHandler spy = spy(handler);
        spy.postHandle(mic, mock(Model.class));
        verify(spy).addWarn(contains("The object at the of the stack is not the property definer for property named"));
        assertSame(notDefiner, mic.peekObject(), "If the object on the stack is not the definer, it must stay there");
    }

    @Test
    void whenDefinerMatchesAndHasNoValue_thenPopOnly() throws Exception {
        // arrange
        PropertyDefiner definer = mock(PropertyDefiner.class);
        when(definer.getPropertyValue()).thenReturn(null);
        handler.definer = definer;
        // correct object on the stack
        mic.pushObject(definer);
        // act
        handler.postHandle(mic, mock(Model.class));
        // assert – stack is empty and no property is set
        assertTrue(mic.objectStackIsEmpty(), "The matching definer should be popped from the stack");
        assertNull(context.getProperty(handler.propertyName), "No property should be added when the definer returns null");
    }

//     @Test
//     void whenDefinerMatchesAndIsLifeCycleWithValue_thenStartAndSetProperty() throws Exception {
//         PropertyDefiner definer = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
//         when(definer.getPropertyValue()).thenReturn("myValue");
//         handler.definer = definer;
//         handler.propertyName = "myProp";
//         handler.scope = Scope.LOCAL;
//         // correct object on the stack
//         mic.pushObject(definer);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             handler.postHandle(mic, mock(Model.class));
//             // LifeCycle.start() must be invoked
//             verify((LifeCycle) definer).start();
//             // ActionUtil.setProperty must be called with the right arguments
//             utilMock.verify(() -> ActionUtil.setProperty(mic, "myProp", "myValue", Scope.LOCAL));
//         }
//         assertEquals("myValue", context.getProperty("myProp"), "The property value returned by the definer must be stored in the context");
//         assertTrue(mic.objectStackIsEmpty(), "After successful handling the definer should be popped from the stack");
//     }

//     @Test
//     void whenDefinerMatchesAndPropertyNameIsNull_thenInfoAndSetPropertyWithNullName() throws Exception {
//         // arrange
//         PropertyDefiner definer = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
//         when(definer.getPropertyValue()).thenReturn("value");
//         handler.definer = definer;
//         // null property name
//         handler.propertyName = null;
//         handler.scope = Scope.LOCAL;
//         mic.pushObject(definer);
//         // spy to capture the info message
//         DefineModelHandler spy = spy(handler);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             spy.postHandle(mic, mock(Model.class));
//             // verify lifecycle start
//             verify((LifeCycle) definer).start();
//             // verify info logging contains "null" as property name
//             verify(spy).addInfo(contains("Setting property null="));
//             // verify ActionUtil.setProperty called with null name
//             utilMock.verify(() -> ActionUtil.setProperty(mic, null, "value", Scope.LOCAL));
//         }
//         assertTrue(mic.objectStackIsEmpty(), "Definer must be popped even when property name is null");
//     }

//     @Test
//     void whenDefinerMatchesAndScopeIsNull_thenInfoAndSetPropertyWithNullScope() throws Exception {
//         // arrange
//         PropertyDefiner definer = mock(PropertyDefiner.class);
//         when(definer.getPropertyValue()).thenReturn("val");
//         handler.definer = definer;
//         handler.propertyName = "prop";
//         // null scope
//         handler.scope = null;
//         mic.pushObject(definer);
//         // spy to capture info
//         DefineModelHandler spy = spy(handler);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             spy.postHandle(mic, mock(Model.class));
//             // no lifecycle start because definer does not implement LifeCycle
//             verifyNoInteractions((LifeCycle) definer);
//             // info message must contain "scope null"
//             verify(spy).addInfo(contains("in scope null"));
//             // ActionUtil.setProperty called with null scope
//             utilMock.verify(() -> ActionUtil.setProperty(mic, "prop", "val", null));
//         }
//         assertTrue(mic.objectStackIsEmpty(), "Definer must be popped when scope is null");
//     }

    @Test
    void whenDefinerLifecycleStartThrows_thenExceptionPropagates() throws Exception {
        // arrange
        PropertyDefiner definer = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
        // make start() throw
        doThrow(new RuntimeException("start error")).when((LifeCycle) definer).start();
        // not reached but harmless
        when(definer.getPropertyValue()).thenReturn("v");
        handler.definer = definer;
        mic.pushObject(definer);
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mock(Model.class)), "Exception from LifeCycle.start() must propagate");
        assertEquals("start error", ex.getMessage());
    }

    @Test
    void whenDefinerGetPropertyValueThrows_thenExceptionPropagates() throws Exception {
        // arrange
        PropertyDefiner definer = mock(PropertyDefiner.class);
        when(definer.getPropertyValue()).thenThrow(new RuntimeException("value error"));
        handler.definer = definer;
        mic.pushObject(definer);
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mock(Model.class)), "Exception from getPropertyValue() must propagate");
        assertEquals("value error", ex.getMessage());
    }

//     @Test
//     void whenDefinerReturnsEmptyString_thenInfoAndSetPropertyWithEmptyValue() throws Exception {
//         // arrange
//         PropertyDefiner definer = mock(PropertyDefiner.class);
//         when(definer.getPropertyValue()).thenReturn("");
//         handler.definer = definer;
//         handler.propertyName = "emptyProp";
//         handler.scope = Scope.LOCAL;
//         mic.pushObject(definer);
//         DefineModelHandler spy = spy(handler);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             spy.postHandle(mic, mock(Model.class));
//             // verify info contains empty value after '='
//             verify(spy).addInfo(contains("Setting property emptyProp="));
//             // setProperty must be called with empty string
//             utilMock.verify(() -> ActionUtil.setProperty(mic, "emptyProp", "", Scope.LOCAL));
//         }
//         assertTrue(mic.objectStackIsEmpty(), "Definer should be popped after handling empty string value");
//     }

    @Test
    void whenDefinerAndStackObjectAreNull_thenNullPointerException() {
        // arrange
        handler.definer = null;
        // push null onto the stack – ModelInterpretationContext allows null objects
        mic.pushObject(null);
        DefineModelHandler spy = spy(handler);
        // act & assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> spy.postHandle(mic, mock(Model.class)), "Calling getPropertyValue() on a null definer should NPE");
        assertNotNull(npe);
    }

    @Test
    void whenPeekObjectThrows_thenExceptionPropagates() throws Exception {
        // arrange
        TestModelInterpretationContext mockMic = mock(TestModelInterpretationContext.class);
        when(mockMic.peekObject()).thenThrow(new RuntimeException("peek error"));
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockMic, mock(Model.class)), "Exception from peekObject() must propagate");
        assertEquals("peek error", ex.getMessage());
    }

//     @Test
//     void whenPopObjectThrows_thenExceptionPropagatesAndNoFurtherProcessing() throws Exception {
//         // arrange
//         PropertyDefiner definer = mock(PropertyDefiner.class);
//         when(definer.getPropertyValue()).thenReturn("val");
//         handler.definer = definer;
//         TestModelInterpretationContext mockMic = mock(TestModelInterpretationContext.class);
//         when(mockMic.peekObject()).thenReturn(definer);
//         doThrow(new RuntimeException("pop error")).when(mockMic).popObject();
//         // act & assert
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockMic, mock(Model.class)), "Exception from popObject() must propagate");
//         assertEquals("pop error", ex.getMessage());
//         // verify that start() and setProperty() were never called
//         verifyNoInteractions((LifeCycle) definer);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             utilMock.verifyNoInteractions();
//         }
//     }

//     @Test
//     void whenActionUtilSetPropertyThrows_thenExceptionPropagates() throws Exception {
//         // arrange
//         PropertyDefiner definer = mock(PropertyDefiner.class);
//         when(definer.getPropertyValue()).thenReturn("someValue");
//         handler.definer = definer;
//         handler.propertyName = "prop";
//         handler.scope = Scope.LOCAL;
//         mic.pushObject(definer);
//         try (MockedStatic<ActionUtil> utilMock = mockStatic(ActionUtil.class)) {
//             utilMock.when(() -> ActionUtil.setProperty(mic, "prop", "someValue", Scope.LOCAL)).thenThrow(new RuntimeException("setProperty error"));
//             // act & assert
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mock(Model.class)), "Exception from ActionUtil.setProperty() must propagate");
//             assertEquals("setProperty error", ex.getMessage());
//             // verify lifecycle start not called (definer does not implement LifeCycle)
//             verifyNoInteractions((LifeCycle) definer);
//         }
//     }

    @Test
    void whenInErrorTrueAndInterpretationContextIsNull_thenMethodReturnsSilently() throws Exception {
        // arrange
        handler.inError = true;
        // act – should not throw NPE
        assertDoesNotThrow(() -> handler.postHandle(null, mock(Model.class)), "When inError is true the method must return before dereferencing the context");
    }

    @Test
    void whenInErrorFalseAndInterpretationContextIsNull_thenNullPointerException() {
        // arrange
        handler.inError = false;
        // act & assert
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, mock(Model.class)), "With inError false a null interpretationContext must cause NPE");
    }
}