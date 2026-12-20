package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class DefineModelHandler_postHandle_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mic;

    @Mock
    Model mockModel;

    DefineModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for every test.
        handler = new DefineModelHandler(mockContext);
        // The fields we need to manipulate are package‑private, therefore we can set them directly.
        handler.inError = false;
        handler.propertyName = "testProperty";
        handler.scope = Scope.CONTEXT;
        // Default values – individual tests can override them.
        handler.inError = false;
        // `definer` will be set in each individual test.
        handler.propertyName = "testProperty";
        handler.scope = Scope.CONTEXT;
    }

    @Test
    void whenInError_thenMethodReturnsImmediately() throws Exception {
        // Arrange
        handler.inError = true;
        // Act
        handler.postHandle(mic, mockModel);
        // Assert – the MIC should not be touched at all.
        verifyNoInteractions(mic);
    }

    @Test
    void whenStackObjectIsNotDefiner_thenWarnIsLogged() throws Exception {
        // Arrange
        PropertyDefiner mockDefiner = mock(PropertyDefiner.class);
        handler.definer = mockDefiner;
        // The object on the stack is *different* from the definer.
        Object otherObject = new Object();
        when(mic.peekObject()).thenReturn(otherObject);
        // Spy on the handler to capture the protected addWarn call.
        DefineModelHandler spyHandler = spy(handler);
        // Act
        spyHandler.postHandle(mic, mockModel);
        // Assert
        verify(mic, never()).popObject();
        verify(spyHandler, times(1)).addWarn(anyString());
        // No property should be set.
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void whenDefinerMatchesButNoPropertyValue_thenNothingIsAdded() throws Exception {
        // Arrange
        PropertyDefiner mockDefiner = mock(PropertyDefiner.class);
        handler.definer = mockDefiner;
        when(mic.peekObject()).thenReturn(mockDefiner);
        when(mockDefiner.getPropertyValue()).thenReturn(null);
        // Act
        handler.postHandle(mic, mockModel);
        // Assert
        verify(mic, times(1)).popObject();
        // No lifecycle start because the definer does not implement LifeCycle.
        verifyNoMoreInteractions(mic);
        // No property is set.
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void whenDefinerMatchesAndProvidesValue_thenLifecycleStartedAndPropertySet() throws Exception {
        // Arrange
        // Create a mock that implements both PropertyDefiner and LifeCycle.
        PropertyDefiner mockDefiner = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
        handler.definer = mockDefiner;
        handler.propertyName = "myProp";
        handler.scope = Scope.CONTEXT;
        when(mic.peekObject()).thenReturn(mockDefiner);
        when(mockDefiner.getPropertyValue()).thenReturn("myValue");
        // Mock static ActionUtil#setProperty.
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            // Act
            handler.postHandle(mic, mockModel);
            // Assert
            verify(mic, times(1)).popObject();
            // Verify that the LifeCycle.start() method was invoked.
            LifeCycle lc = (LifeCycle) mockDefiner;
            verify(lc, times(1)).start();
            // Verify that an informational message was logged.
            DefineModelHandler spyHandler = spy(handler);
            spyHandler.postHandle(mic, mockModel);
            verify(spyHandler, atLeastOnce()).addInfo(contains("Setting property myProp=myValue"));
            // Verify that the property was set via ActionUtil.
            mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq("myProp"), eq("myValue"), eq(Scope.CONTEXT)), times(1));
        }
    }

    @Test
    void whenStackObjectIsNull_andDefinerIsNonNull_thenWarnIsLogged() throws Exception {
        PropertyDefiner storedDefiner = mock(PropertyDefiner.class);
        handler.definer = storedDefiner;
        when(mic.peekObject()).thenReturn(null);
        DefineModelHandler spy = spy(handler);
        spy.postHandle(mic, mockModel);
        verify(mic, never()).popObject();
        verify(spy, times(1)).addWarn(contains("The object at the of the stack is not the property definer for property named"));
    }

    @Test
    void whenDefinerMatchesAndProvidesEmptyValue_thenPropertySet() throws Exception {
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        handler.propertyName = "emptyProp";
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenReturn("");
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            handler.postHandle(mic, mockModel);
            verify(mic).popObject();
            // No lifecycle start because definer does not implement LifeCycle.
            mocked.verify(() -> ActionUtil.setProperty(eq(mic), eq("emptyProp"), eq(""), eq(handler.scope)), times(1));
        }
    }

    @Test
    void whenDefinerIsLifeCycleAndValueNonNull_thenLifecycleStartedAndPropertySet() throws Exception {
        // Create a mock that implements both PropertyDefiner and LifeCycle.
        PropertyDefiner definer = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
        handler.definer = definer;
        handler.propertyName = "myProp";
        handler.scope = Scope.CONTEXT;
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenReturn("myValue");
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            handler.postHandle(mic, mockModel);
            verify(mic).popObject();
            // Verify lifecycle start was invoked.
            LifeCycle lc = (LifeCycle) definer;
            verify(lc, times(1)).start();
            // Verify property registration.
            mocked.verify(() -> ActionUtil.setProperty(eq(mic), eq("myProp"), eq("myValue"), eq(Scope.CONTEXT)), times(1));
        }
    }

    @Test
    void whenDefinerIsLifeCycleAndValueNull_thenLifecycleStartedButNoPropertySet() throws Exception {
        PropertyDefiner definer = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
        handler.definer = definer;
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenReturn(null);
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            handler.postHandle(mic, mockModel);
            verify(mic).popObject();
            LifeCycle lc = (LifeCycle) definer;
            verify(lc, times(1)).start();
            // no property set
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void whenDefinerIsNotLifeCycleAndValueNonNull_thenPropertySetWithoutLifecycle() throws Exception {
        // plain definer
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        handler.propertyName = "plainProp";
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenReturn("plainValue");
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            handler.postHandle(mic, mockModel);
            verify(mic).popObject();
            // No start() because it does not implement LifeCycle.
            verifyNoMoreInteractions(mic);
            mocked.verify(() -> ActionUtil.setProperty(eq(mic), eq("plainProp"), eq("plainValue"), eq(handler.scope)), times(1));
        }
    }

    @Test
    void whenDefinerIsNotLifeCycleAndValueNull_thenOnlyStackPopped() throws Exception {
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenReturn(null);
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            handler.postHandle(mic, mockModel);
            verify(mic).popObject();
            mocked.verifyNoInteractions();
        }
    }

    @ParameterizedTest
    @EnumSource(value = Scope.class, names = { "LOCAL", "CONTEXT", "SYSTEM" })
    void whenScopeIsSet_thenPropertySetWithCorrectScope(Scope testScope) throws Exception {
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        handler.scope = testScope;
        handler.propertyName = "scopedProp";
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenReturn("someValue");
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            handler.postHandle(mic, mockModel);
            mocked.verify(() -> ActionUtil.setProperty(eq(mic), eq("scopedProp"), eq("someValue"), eq(testScope)), times(1));
        }
    }

    @Test
    void whenDefinerIsNull_andStackObjectIsNull_thenNPEOnGetPropertyValue() {
        handler.definer = null;
        // both null → match branch
        when(mic.peekObject()).thenReturn(null);
        // The method will attempt definer.getPropertyValue() → NPE.
        assertThrows(NullPointerException.class, () -> handler.postHandle(mic, mockModel));
    }

    @Test
    void whenPropertyNameIsNull_thenActionUtilThrows() {
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        // invalid
        handler.propertyName = null;
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenReturn("value");
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            // ActionUtil#setProperty will receive a null name → we expect it to throw.
            mocked.when(() -> ActionUtil.setProperty(any(), isNull(), anyString(), any())).thenThrow(new IllegalArgumentException("propertyName is null"));
            assertThrows(IllegalArgumentException.class, () -> handler.postHandle(mic, mockModel));
            // Verify that the stack was still popped before the exception.
            verify(mic).popObject();
        }
    }

    @Test
    void whenScopeIsNull_thenActionUtilThrows() {
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        // invalid
        handler.scope = null;
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenReturn("value");
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            mocked.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), isNull())).thenThrow(new IllegalArgumentException("scope is null"));
            assertThrows(IllegalArgumentException.class, () -> handler.postHandle(mic, mockModel));
            verify(mic).popObject();
        }
    }

    @Test
    void whenInterpretationContextIsNull_thenNPE() {
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, mockModel));
    }

    @Test
    void whenPeekObjectThrows_thenExceptionPropagates() {
        when(mic.peekObject()).thenThrow(new RuntimeException("peek failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mockModel));
        assertEquals("peek failed", ex.getMessage());
    }

    @Test
    void whenPopObjectThrows_thenExceptionPropagates() {
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        when(mic.peekObject()).thenReturn(definer);
        doThrow(new RuntimeException("pop failed")).when(mic).popObject();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mockModel));
        assertEquals("pop failed", ex.getMessage());
    }

    @Test
    void whenDefinerStartThrows_thenExceptionPropagates() {
        PropertyDefiner definer = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
        // corrected variable name
        handler.definer = definer;
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenReturn("value");
        // make start() throw
        LifeCycle lc = (LifeCycle) definer;
        doThrow(new RuntimeException("start failed")).when(lc).start();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mockModel));
        assertEquals("start failed", ex.getMessage());
    }

    @Test
    void whenGetPropertyValueThrows_thenExceptionPropagates() {
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenThrow(new RuntimeException("getter failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mockModel));
        assertEquals("getter failed", ex.getMessage());
    }

    @Test
    void whenActionUtilSetPropertyThrows_thenExceptionPropagates() {
        PropertyDefiner definer = mock(PropertyDefiner.class);
        handler.definer = definer;
        handler.propertyName = "prop";
        handler.scope = Scope.CONTEXT;
        when(mic.peekObject()).thenReturn(definer);
        when(definer.getPropertyValue()).thenReturn("val");
        try (MockedStatic<ActionUtil> mocked = mockStatic(ActionUtil.class)) {
            mocked.when(() -> ActionUtil.setProperty(eq(mic), eq("prop"), eq("val"), eq(Scope.CONTEXT))).thenThrow(new RuntimeException("actionUtil failed"));
            RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mockModel));
            assertEquals("actionUtil failed", ex.getMessage());
        }
    }
}
