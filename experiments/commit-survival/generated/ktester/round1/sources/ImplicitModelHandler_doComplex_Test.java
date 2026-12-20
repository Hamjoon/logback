package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.ContextAware;
import java.lang.reflect.InvocationTargetException;
import org.mockito.junit.jupiter.MockitoExtension;
// corrected typo
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_doComplex_Test {

    /**
     * System under test
     */
    private ImplicitModelHandler handler;

    /**
     * Common objects used by many tests
     */
    private Context context;

    private BeanDescriptionCache beanCache;

    private ModelInterpretationContext mic;

    /**
     * A class without a public no‑arg constructor – used to provoke an exception
     * when the handler tries to instantiate it via reflection.
     */
    public static class NoDefaultCtorComponent extends ContextAwareBase {

        private final String dummy = "nope";

        public NoDefaultCtorComponent(String arg) {
            /* intentionally no default ctor */
        }
    }

    /**
     * Simple component that implements {@link ContextAware}. Used for the happy‑path.
     */
    public static class DummyComponent extends ContextAwareBase {
        // inherits ContextAware behaviour from ContextAwareBase
    }

    /**
     * Component whose public no‑arg constructor is private – leads to IllegalAccessException.
     */
    public static class PrivateCtorComponent extends ContextAwareBase {

        private PrivateCtorComponent() {
        }
    }

    /**
     * Component whose constructor throws a RuntimeException – wrapped in InvocationTargetException.
     */
    public static class FailingCtorComponent extends ContextAwareBase {

        public FailingCtorComponent() {
            throw new RuntimeException("constructor failure");
        }
    }

    /**
     * A ContextAware component whose {@code setContext} itself throws an exception.
     */
    public static class BadContextAwareComponent extends ContextAwareBase {

        @Override
        public void setContext(Context context) {
            throw new IllegalStateException("bad context");
        }
    }

    /**
     * Simple component that does NOT implement ContextAware – used to verify that
     * no context injection is attempted.
     */
    public static class PlainComponent {

        public PlainComponent() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a real (light‑weight) Context implementation
        context = new ContextBase();
        beanCache = new BeanDescriptionCache(context);
        handler = new ImplicitModelHandler(context, beanCache);
        // a real MIC – we only need its stubbed behaviour (subst, getImport, pushObject, etc.)
        mic = spy(new ModelInterpretationContext(context));
    }

    @Test
    void doComplex_withImport_resolvesAndPushesComponent() {
        // -----------------------------------------------------------------
        // GIVEN
        // -----------------------------------------------------------------
        String className = "my.DummyComponent";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(className);
        when(componentModel.getTag()).thenReturn("dummyTag");
        // interpreter will substitute the name unchanged and return a fully qualified name
        when(mic.subst(className)).thenReturn(className);
        when(mic.getImport(className)).thenReturn(DummyComponent.class.getName());
        // mock the static Loader.loadClass to return our DummyComponent class
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.loadClass(DummyComponent.class.getName(), context)).thenReturn(DummyComponent.class);
            // the action data – parentBean is irrelevant for this path
            PropertySetter parentBean = mock(PropertySetter.class);
            ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "dummyProp");
            // -----------------------------------------------------------------
            // WHEN
            // -----------------------------------------------------------------
            handler.doComplex(mic, componentModel, actionData);
            // -----------------------------------------------------------------
            // THEN
            // -----------------------------------------------------------------
            // no error flag should be set
            assertFalse(actionData.inError, "actionData should not be in error");
            // the created component must have been pushed onto the MIC stack
            verify(mic).pushObject(actionData.getNestedComplexProperty());
            // the component must be a ContextAware and have received the handler's context
            assertTrue(actionData.getNestedComplexProperty() instanceof DummyComponent, "Created component should be a DummyComponent");
            DummyComponent created = (DummyComponent) actionData.getNestedComplexProperty();
            assertSame(context, created.getContext(), "Context must be injected");
        }
    }

//     @Test
//     void doComplex_withoutImport_usesImplicitRules() {
//         // -----------------------------------------------------------------
//         // GIVEN
//         // -----------------------------------------------------------------
//         String className = "my.Unknown";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("unknownTag");
//         // No import entry – getImport returns null/empty
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(null);
//         // Mock parent bean to return the DummyComponent class via implicit rules
//         PropertySetter parentBean = mock(PropertySetter.class);
//         when(parentBean.getClassNameViaImplicitRules(eq("unknownTag"), any(AggregationType.class), any(DefaultNestedComponentRegistry.class))).thenReturn(DummyComponent.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "unknownTag");
//         // -----------------------------------------------------------------
//         // WHEN
//         // -----------------------------------------------------------------
//         handler.doComplex(mic, componentModel, actionData);
//         // -----------------------------------------------------------------
//         // THEN
//         // -----------------------------------------------------------------
//         assertFalse(actionData.inError, "actionData should not be in error");
//         verify(mic).pushObject(actionData.getNestedComplexProperty());
//         assertTrue(actionData.getNestedComplexProperty() instanceof DummyComponent, "Created component should be a DummyComponent");
//         DummyComponent created = (DummyComponent) actionData.getNestedComplexProperty();
//         assertSame(context, created.getContext(), "Context must be injected");
//     }

    @Test
    void doComplex_whenNoClassFound_setsErrorFlag() {
        // -----------------------------------------------------------------
        // GIVEN
        // -----------------------------------------------------------------
        String className = "missing.Class";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(className);
        when(componentModel.getTag()).thenReturn("missingTag");
        // No import entry
        when(mic.subst(className)).thenReturn(className);
        when(mic.getImport(className)).thenReturn(null);
        // Parent bean returns null – simulating that implicit rules cannot resolve a class
        PropertySetter parentBean = mock(PropertySetter.class);
        when(parentBean.getClassNameViaImplicitRules(eq("missingTag"), any(AggregationType.class), any(DefaultNestedComponentRegistry.class))).thenReturn(null);
        ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "missingTag");
        // -----------------------------------------------------------------
        // WHEN
        // -----------------------------------------------------------------
        handler.doComplex(mic, componentModel, actionData);
        // -----------------------------------------------------------------
        // THEN
        // -----------------------------------------------------------------
        assertTrue(actionData.inError, "actionData should be marked in error");
        // No push should happen because the component could not be created
        verify(mic, never()).pushObject(any());
    }

    @Test
    void doComplex_whenInstantiationFails_setsErrorFlag() {
        // -----------------------------------------------------------------
        // GIVEN
        // -----------------------------------------------------------------
        String className = "bad.Component";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(className);
        when(componentModel.getTag()).thenReturn("badTag");
        // Import resolves to a class without a no‑arg constructor
        when(mic.subst(className)).thenReturn(className);
        when(mic.getImport(className)).thenReturn(NoDefaultCtorComponent.class.getName());
        // Mock Loader to return the problematic class
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.loadClass(NoDefaultCtorComponent.class.getName(), context)).thenReturn(NoDefaultCtorComponent.class);
            PropertySetter parentBean = mock(PropertySetter.class);
            ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "badTag");
            // -----------------------------------------------------------------
            // WHEN
            // -----------------------------------------------------------------
            handler.doComplex(mic, componentModel, actionData);
            // -----------------------------------------------------------------
            // THEN
            // -----------------------------------------------------------------
            assertTrue(actionData.inError, "actionData should be marked in error due to instantiation exception");
            // pushObject must not be called because creation failed
            verify(mic, never()).pushObject(any());
        }
    }

    @Test
    void doComplex_loaderThrowsClassNotFoundException_setsErrorFlag() {
        // GIVEN
        String className = "com.missing.Missing";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(className);
        when(componentModel.getTag()).thenReturn("missing");
        when(mic.subst(className)).thenReturn(className);
        // import points to same name
        when(mic.getImport(className)).thenReturn(className);
        // Loader throws ClassNotFoundException
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.loadClass(className, context)).thenThrow(new ClassNotFoundException("not found"));
            PropertySetter parentBean = mock(PropertySetter.class);
            ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "missing");
            // spy the handler to verify addError invocation
            ImplicitModelHandler spyHandler = spy(handler);
            // WHEN
            spyHandler.doComplex(mic, componentModel, actionData);
            // THEN
            assertTrue(actionData.inError, "error flag must be set");
            verify(mic, never()).pushObject(any());
            verify(spyHandler).addError(contains("Could not create component [missing] of type [com.missing.Missing]"), any(ClassNotFoundException.class));
        }
    }

    @Test
    void doComplex_loaderThrowsSecurityException_setsErrorFlag() {
        // GIVEN
        String className = "com.secure.SecureClass";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(className);
        when(componentModel.getTag()).thenReturn("secure");
        when(mic.subst(className)).thenReturn(className);
        when(mic.getImport(className)).thenReturn(className);
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.loadClass(className, context)).thenThrow(new SecurityException("access denied"));
            PropertySetter parentBean = mock(PropertySetter.class);
            ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "secure");
            ImplicitModelHandler spyHandler = spy(handler);
            // WHEN
            spyHandler.doComplex(mic, componentModel, actionData);
            // THEN
            assertTrue(actionData.inError, "error flag must be set");
            verify(mic, never()).pushObject(any());
            verify(spyHandler).addError(contains("Could not create component [secure] of type [com.secure.SecureClass]"), any(SecurityException.class));
        }
    }

    @Test
    void doComplex_parentBeanImplicitRuleThrowsException_setsErrorFlag() {
        // GIVEN
        String className = "";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(className);
        when(componentModel.getTag()).thenReturn("parentError");
        when(mic.subst(className)).thenReturn(className);
        when(mic.getImport(className)).thenReturn(null);
        PropertySetter parentBean = mock(PropertySetter.class);
        when(parentBean.getClassNameViaImplicitRules(eq("parentError"), any(AggregationType.class), any(DefaultNestedComponentRegistry.class))).thenThrow(new RuntimeException("implicit rule failure"));
        ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "parentError");
        ImplicitModelHandler spyHandler = spy(handler);
        // WHEN
        spyHandler.doComplex(mic, componentModel, actionData);
        // THEN
        assertTrue(actionData.inError, "error flag must be set");
        verify(mic, never()).pushObject(any());
        verify(spyHandler).addError(contains("Could not create component [parentError] of type []"), any(RuntimeException.class));
    }

    @Test
    void doComplex_privateConstructorLeadsToIllegalAccessException_setsErrorFlag() {
        // GIVEN
        String className = "private.Ctor";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(className);
        when(componentModel.getTag()).thenReturn("privateCtor");
        when(mic.subst(className)).thenReturn(className);
        when(mic.getImport(className)).thenReturn(PrivateCtorComponent.class.getName());
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.loadClass(PrivateCtorComponent.class.getName(), context)).thenReturn(PrivateCtorComponent.class);
            PropertySetter parentBean = mock(PropertySetter.class);
            ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "privateCtor");
            ImplicitModelHandler spyHandler = spy(handler);
            // WHEN
            spyHandler.doComplex(mic, componentModel, actionData);
            // THEN
            assertTrue(actionData.inError, "error flag must be set");
            verify(mic, never()).pushObject(any());
            verify(spyHandler).addError(contains("Could not create component [privateCtor] of type ["), any(IllegalAccessException.class));
        }
    }

    @Test
    void doComplex_constructorThrowsInvocationTargetException_setsErrorFlag() {
        // GIVEN
        String className = "failing.Ctor";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(className);
        when(componentModel.getTag()).thenReturn("failingCtor");
        when(mic.subst(className)).thenReturn(className);
        when(mic.getImport(className)).thenReturn(FailingCtorComponent.class.getName());
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.loadClass(FailingCtorComponent.class.getName(), context)).thenReturn(FailingCtorComponent.class);
            PropertySetter parentBean = mock(PropertySetter.class);
            ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "failingCtor");
            ImplicitModelHandler spyHandler = spy(handler);
            // WHEN
            spyHandler.doComplex(mic, componentModel, actionData);
            // THEN
            assertTrue(actionData.inError, "error flag must be set");
            verify(mic, never()).pushObject(any());
            verify(spyHandler).addError(contains("Could not create component [failingCtor] of type ["), any(InvocationTargetException.class));
        }
    }

    @Test
    void doComplex_contextAwareSetContextThrowsException_setsErrorFlag() {
        // GIVEN
        String className = "bad.ContextAware";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(className);
        when(componentModel.getTag()).thenReturn("badContext");
        when(mic.subst(className)).thenReturn(className);
        when(mic.getImport(className)).thenReturn(BadContextAwareComponent.class.getName());
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.loadClass(BadContextAwareComponent.class.getName(), context)).thenReturn(BadContextAwareComponent.class);
            PropertySetter parentBean = mock(PropertySetter.class);
            ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "badContext");
            ImplicitModelHandler spyHandler = spy(handler);
            // WHEN
            spyHandler.doComplex(mic, componentModel, actionData);
            // THEN
            assertTrue(actionData.inError, "error flag must be set");
            verify(mic, never()).pushObject(any());
            verify(spyHandler).addError(contains("Could not create component [badContext] of type ["), any(IllegalStateException.class));
        }
    }

    @Test
    void doComplex_pushObjectThrowsException_setsErrorFlag() {
        // GIVEN
        String className = "good.Component";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(className);
        when(componentModel.getTag()).thenReturn("good");
        when(mic.subst(className)).thenReturn(className);
        when(mic.getImport(className)).thenReturn(PlainComponent.class.getName());
        // Stub pushObject to throw
        doThrow(new IllegalStateException("stack overflow")).when(mic).pushObject(any());
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.loadClass(PlainComponent.class.getName(), context)).thenReturn(PlainComponent.class);
            PropertySetter parentBean = mock(PropertySetter.class);
            ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "good");
            ImplicitModelHandler spyHandler = spy(handler);
            // WHEN
            spyHandler.doComplex(mic, componentModel, actionData);
            // THEN
            assertTrue(actionData.inError, "error flag must be set");
            verify(spyHandler).addError(contains("Could not create component [good] of type ["), any(IllegalStateException.class));
        }
    }

    @Test
    void doComplex_variableSubstitutionAffectsImportLookup() {
        // GIVEN
        String rawClassName = "${myClass}";
        String substituted = "com.example.Substituted";
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn(rawClassName);
        when(componentModel.getTag()).thenReturn("substituted");
        when(mic.subst(rawClassName)).thenReturn(substituted);
        when(mic.getImport(substituted)).thenReturn(DummyComponent.class.getName());
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.loadClass(DummyComponent.class.getName(), context)).thenReturn(DummyComponent.class);
            PropertySetter parentBean = mock(PropertySetter.class);
            ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "substituted");
            // WHEN
            handler.doComplex(mic, componentModel, actionData);
            // THEN
            assertFalse(actionData.inError, "no error expected");
            verify(mic).pushObject(actionData.getNestedComplexProperty());
            assertTrue(actionData.getNestedComplexProperty() instanceof DummyComponent);
            DummyComponent created = (DummyComponent) actionData.getNestedComplexProperty();
            assertSame(context, created.getContext(), "Context must be injected");
        }
    }

//     @Test
//     void doComplex_emptySubstitutionFallsBackToImplicitRules() {
//         // GIVEN
//         String rawClassName = "${myClass}";
//         // empty after substitution
//         String substituted = "";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(rawClassName);
//         when(componentModel.getTag()).thenReturn("implicitFromSubst");
//         when(mic.subst(rawClassName)).thenReturn(substituted);
//         when(mic.getImport(substituted)).thenReturn(null);
//         // mock default nested component registry – not used directly, just passed through
//         DefaultNestedComponentRegistry registryMock = mock(DefaultNestedComponentRegistry.class);
//         when(mic.getDefaultNestedComponentRegistry()).thenReturn(registryMock);
//         PropertySetter parentBean = mock(PropertySetter.class);
//         when(parentBean.getClassNameViaImplicitRules(eq("implicitFromSubst"), any(AggregationType.class), eq(registryMock))).thenReturn(DummyComponent.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "implicitFromSubst");
//         // WHEN
//         handler.doComplex(mic, componentModel, actionData);
//         // THEN
//         assertFalse(actionData.inError, "no error expected");
//         verify(mic).pushObject(actionData.getNestedComplexProperty());
//         assertTrue(actionData.getNestedComplexProperty() instanceof DummyComponent);
//         DummyComponent created = (DummyComponent) actionData.getNestedComplexProperty();
//         assertSame(context, created.getContext(), "Context must be injected");
//     }
}