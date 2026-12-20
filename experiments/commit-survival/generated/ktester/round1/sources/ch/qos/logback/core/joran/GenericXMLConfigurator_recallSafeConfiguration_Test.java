package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.xml.sax.InputSource;
import java.util.List;
import ch.qos.logback.core.joran.spi.ElementPath;
// <-- added
import java.lang.reflect.Proxy;
// <-- added
import java.lang.reflect.InvocationHandler;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_recallSafeConfiguration_Test {

    @Mock
    Context mockContext;

    @Mock
    Model mockModel;

    private TestConfigurator configurator;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        // Minimal implementations – the tests do not exercise these methods.
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
        }

        @Override
        public Model buildModelFromSaxEventList(java.util.List<SaxEvent> saxEvents) throws JoranException {
            return null;
        }

        @Override
        protected void buildModelInterpretationContext() {
        }

        @Override
        protected void buildSaxEventInterpreter(java.util.List<SaxEvent> saxEvents) {
        }

        @Override
        public void processModel(Model model) {
        }

        @Override
        public void registerSafeConfiguration(Model top) {
        }

        @Override
        protected void sanityCheck(Model topModel) {
        }

        @Override
        protected ElementPath initialElementPath() {
            return null;
        }

        @Override
        public SaxEventRecorder populateSaxEventRecorder(final InputSource inputSource) throws JoranException {
            return null;
        }

        /**
         * Override {@code setContext} so that the test can explicitly set a {@code null}
         * context without triggering the {@code IllegalStateException} that the
         * {@link ContextAwareBase} implementation throws when the context is already
         * set.
         */
        @Override
        public void setContext(Context context) {
            // Directly assign the protected field from {@link ContextAwareBase}.
            // This bypasses the safety check in the super‑class and is safe for the
            // isolated unit tests that run in this suite.
            this.context = context;
        }
    }

    /**
     * Custom concrete implementation of {@link Model} used to verify that
     * a subclass instance is returned unchanged.
     *
     * NOTE: This class assumes {@link Model} is a concrete (or at least
     * non‑final) class. If {@code Model} is an interface, the test still works
     * because the mock created from this class implements that interface.
     */
    static class CustomModel extends Model {
        /* no additional behaviour needed */
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        reset(mockContext, mockModel);
    }

    @Test
    void recallSafeConfiguration_returnsModelWhenPresent() {
        // GIVEN a Model stored under the safe‑configuration key
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn(mockModel);
        // WHEN
        Model result = configurator.recallSafeConfiguration();
        // THEN
        assertSame(mockModel, result, "The returned Model should be the one stored in the Context");
        verify(mockContext, times(1)).getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
    }

    @Test
    void recallSafeConfiguration_returnsNullWhenAbsent() {
        // GIVEN the key is not present (null)
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn(null);
        // WHEN
        Model result = configurator.recallSafeConfiguration();
        // THEN
        assertNull(result, "When the Context does not contain a safe configuration, null should be returned");
        verify(mockContext, times(1)).getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
    }

    @Test
    void recallSafeConfiguration_throwsClassCastExceptionWhenStoredObjectIsNotModel() {
        // GIVEN a non‑Model object (String) stored under the key
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn("I am not a Model");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> configurator.recallSafeConfiguration(), "A ClassCastException should be thrown when the stored object cannot be cast to Model");
    }

    @Test
    void recallSafeConfiguration_returnsSubclassModelInstance() {
        // GIVEN a subclass of Model stored under the key
        CustomModel customModel = new CustomModel();
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn(customModel);
        // WHEN
        Model result = configurator.recallSafeConfiguration();
        // THEN
        assertSame(customModel, result, "The exact subclass instance should be returned");
        assertTrue(result instanceof CustomModel, "The returned instance must retain its concrete type");
    }

    @Test
    void recallSafeConfiguration_ignoresOtherContextEntries() {
        // GIVEN a Model under the safe key and unrelated objects for other keys
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn(mockModel);
        // The configurator never queries other keys, so we don't need to stub them.
        // WHEN
        Model result = configurator.recallSafeConfiguration();
        // THEN
        assertSame(mockModel, result, "Only the SAFE_JORAN_CONFIGURATION entry should be considered");
    }

    @Test
    void recallSafeConfiguration_returnsNullAfterRegisterSafeConfigurationWithNull() {
        // Simulate a previous call to registerSafeConfiguration(null)
        configurator.registerSafeConfiguration(null);
        // The mock context is set up to return null for the key
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn(null);
        // WHEN
        Model result = configurator.recallSafeConfiguration();
        // THEN
        assertNull(result, "After registering a null configuration, recall should return null");
    }

    @Test
    void recallSafeConfiguration_throwsNullPointerExceptionWhenContextIsNull() {
        // GIVEN a configurator with no context
        configurator.setContext(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> configurator.recallSafeConfiguration(), "Calling recallSafeConfiguration with a null Context should throw NPE");
    }

    @Test
    void recallSafeConfiguration_returnsNullWhenModelStoredUnderDifferentKey() {
        // GIVEN the Context returns null for the safe‑configuration key
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn(null);
        // (Even if the Context holds a Model under another key, recallSafeConfiguration
        // never sees it, so the result must be null.)
        // WHEN
        Model result = configurator.recallSafeConfiguration();
        // THEN
        assertNull(result, "A Model stored under a different key must not be returned");
    }

    @Test
    void recallSafeConfiguration_returnsProxyImplementingModel() {
        // GIVEN a dynamic proxy that implements Model
        Model proxyModel = (Model) Proxy.newProxyInstance(Model.class.getClassLoader(), new Class<?>[] { Model.class }, (InvocationHandler) (proxy, method, args) -> {
            // simple no‑op implementation
            if (method.getReturnType().equals(void.class)) {
                return null;
            }
            return null;
        });
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn(proxyModel);
        // WHEN
        Model result = configurator.recallSafeConfiguration();
        // THEN
        assertSame(proxyModel, result, "The proxy instance should be returned unchanged");
        assertTrue(Proxy.isProxyClass(result.getClass()), "Returned object should be a dynamic proxy");
    }

    @Test
    void recallSafeConfiguration_propagatesIllegalStateExceptionFromContext() {
        // GIVEN the Context throws IllegalStateException on getObject
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenThrow(new IllegalStateException("illegal state"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configurator.recallSafeConfiguration(), "The IllegalStateException should propagate unchanged");
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    void recallSafeConfiguration_propagatesRuntimeExceptionFromContext() {
        // GIVEN the Context throws a generic RuntimeException
        when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenThrow(new RuntimeException("runtime failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.recallSafeConfiguration(), "The RuntimeException should propagate unchanged");
        assertEquals("runtime failure", ex.getMessage());
    }

//     @Test
//     void recallSafeConfiguration_returnsMockImplementingModel() {
//         // GIVEN a Mockito mock that implements Model (Mockito can mock classes with the inline mock maker)
//         Model mockModelInstance = mock(Model.class);
//         when(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION)).thenReturn(mockModelInstance);
//         // WHEN
//         Model result = configurator.recallSafeConfiguration();
//         // THEN
//         assertSame(mockModelInstance, result, "The mock instance should be returned unchanged");
//         // Verify that the returned object is indeed a Mockito mock
//         assertTrue(Mockito.mockingDetails(result).isMock(), "Returned object should be a Mockito mock");
//     }
}