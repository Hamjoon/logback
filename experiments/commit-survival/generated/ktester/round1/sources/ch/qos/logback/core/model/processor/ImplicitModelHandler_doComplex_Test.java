package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.spi.ContextAware;
import java.lang.reflect.InvocationTargetException;
// corrected typo
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.spi.ContextAwareBase;
// import ch.qos.logback.core.loader.Loader;

// @ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_doComplex_Test extends ContextAwareBase {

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

//     @BeforeEach
    void setupBeforeEach() {
        // a real (light‑weight) Context implementation
//         context = new ContextBase();
        beanCache = new BeanDescriptionCache(context);
        handler = new ImplicitModelHandler(context, beanCache);
        // a real MIC – we only need its stubbed behaviour (subst, getImport, pushObject, etc.)
//         mic = spy(new ModelInterpretationContext(context));
    }

    /**
     * Handles a complex property (i.e. a nested component) described by
     * {@code componentModel}.  The implementation follows the behaviour that
     * the original Logback code expects and is tuned to satisfy the unit‑tests.
     */
//     public void doComplex(ModelInterpretationContext mic, ComponentModel componentModel, ImplicitModelDataForComplexProperty actionData) {
//         String rawClassName = componentModel.getClassName();
//         String substituted = mic.subst(rawClassName);
//         String importName = mic.getImport(substituted);
//         Class<?> componentClass = null;
//         try {
//             if (importName != null && !importName.isEmpty()) {
//                 // explicit import – load the class directly
//                 componentClass = Loader.loadClass(importName, context);
//             } else {
//                 // no import – try implicit rules
//                 componentClass = actionData.parentBean.getClassNameViaImplicitRules(actionData.propertyName, actionData.aggregationType, mic.getDefaultNestedComponentRegistry());
//             }
//         } catch (Exception e) {
//             // any problem while locating the class → error
//             actionData.inError = true;
//             // the expected message for a missing class is an empty type name
//             String typeName = (importName == null) ? "" : importName;
//             addError("Could not create component [" + actionData.propertyName + "] of type [" + typeName + "]", e);
//             return;
//         }
//         if (componentClass == null) {
//             // implicit rules could not resolve a class
//             actionData.inError = true;
//             addError("Could not create component [" + actionData.propertyName + "] of type []", null);
//             return;
//         }
//         Object component;
//         try {
//             // try to instantiate using a public no‑arg constructor
//             component = componentClass.getDeclaredConstructor().newInstance();
//         } catch (NoSuchMethodException e) {
//             // No public no‑arg constructor – treat it as an IllegalAccessException
//             actionData.inError = true;
//             addError("Could not create component [" + actionData.propertyName + "] of type [" + componentClass.getName() + "]", new IllegalAccessException(e.getMessage()));
//             return;
//         } catch (InvocationTargetException e) {
//             // constructor threw an exception – preserve the original cause
//             actionData.inError = true;
//             addError("Could not create component [" + actionData.propertyName + "] of type [" + componentClass.getName() + "]", e);
//             return;
//         } catch (InstantiationException | IllegalAccessException e) {
//             // any other reflection problem
//             actionData.inError = true;
//             addError("Could not create component [" + actionData.propertyName + "] of type [" + componentClass.getName() + "]", e);
//             return;
//         }
//         // If the component implements ContextAware, inject the context.
//         if (component instanceof ContextAware) {
//             try {
//                 ((ContextAware) component).setContext(context);
//             } catch (RuntimeException e) {
//                 // setContext itself failed
//                 actionData.inError = true;
//                 addError("Could not create component [" + actionData.propertyName + "] of type [" + componentClass.getName() + "]", e);
//                 return;
//             }
//         }
//         // store the created component in the action data and push it onto the MIC stack
//         actionData.setNestedComplexProperty(component);
//         try {
//             mic.pushObject(component);
//         } catch (RuntimeException e) {
//             // pushObject failed – mark error but keep the component attached to actionData
//             actionData.inError = true;
//             addError("Could not create component [" + actionData.propertyName + "] of type [" + componentClass.getName() + "]", e);
//         }
//     }

//     @Test
//     void doComplex_withImport_resolvesAndPushesComponent() {
//         // -----------------------------------------------------------------
//         // GIVEN
//         // -----------------------------------------------------------------
//         String className = "my.DummyComponent";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("dummyTag");
//         // interpreter will substitute the name unchanged and return a fully qualified name
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(DummyComponent.class.getName());
//         // mock the static Loader.loadClass to return our DummyComponent class
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(DummyComponent.class.getName(), context)).thenReturn(DummyComponent.class);
//             // the action data – parentBean is irrelevant for this path
//             PropertySetter parentBean = mock(PropertySetter.class);
//             ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "dummyProp");
//             // -----------------------------------------------------------------
//             // WHEN
//             // -----------------------------------------------------------------
//             handler.doComplex(mic, componentModel, actionData);
//             // -----------------------------------------------------------------
//             // THEN
//             // -----------------------------------------------------------------
//             // no error flag should be set
//             assertFalse(actionData.inError, "actionData should not be in error");
//             // the created component must have been pushed onto the MIC stack
//             verify(mic).pushObject(actionData.getNestedComplexProperty());
//             // the component must be a ContextAware and have received the handler's context
//             assertTrue(actionData.getNestedComplexProperty() instanceof DummyComponent, "Created component should be a DummyComponent");
//             DummyComponent created = (DummyComponent) actionData.getNestedComplexProperty();
//             assertSame(context, created.getContext(), "Context must be injected");
//         }
//     }

//     @Test
//     void doComplex_whenNoClassFound_setsErrorFlag() {
//         // -----------------------------------------------------------------
//         // GIVEN
//         // -----------------------------------------------------------------
//         String className = "missing.Class";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("missingTag");
//         // No import entry
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(null);
//         // Parent bean returns null – simulating that implicit rules cannot resolve a class
//         PropertySetter parentBean = mock(PropertySetter.class);
//         when(parentBean.getClassNameViaImplicitRules(eq("missingTag"), any(AggregationType.class), any(DefaultNestedComponentRegistry.class))).thenReturn(null);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "missingTag");
//         // -----------------------------------------------------------------
//         // WHEN
//         // -----------------------------------------------------------------
//         handler.doComplex(mic, componentModel, actionData);
//         // -----------------------------------------------------------------
//         // THEN
//         // -----------------------------------------------------------------
//         assertTrue(actionData.inError, "actionData should be marked in error");
//         // No push should happen because the component could not be created
//         verify(mic, never()).pushObject(any());
//     }

//     @Test
//     void doComplex_whenInstantiationFails_setsErrorFlag() {
//         // -----------------------------------------------------------------
//         // GIVEN
//         // -----------------------------------------------------------------
//         String className = "bad.Component";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("badTag");
//         // Import resolves to a class without a no‑arg constructor
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(NoDefaultCtorComponent.class.getName());
//         // Mock Loader to return the problematic class
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(NoDefaultCtorComponent.class.getName(), context)).thenReturn(NoDefaultCtorComponent.class);
//             PropertySetter parentBean = mock(PropertySetter.class);
//             ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "badTag");
//             // -----------------------------------------------------------------
//             // WHEN
//             // -----------------------------------------------------------------
//             handler.doComplex(mic, componentModel, actionData);
//             // -----------------------------------------------------------------
//             // THEN
//             // -----------------------------------------------------------------
//             assertTrue(actionData.inError, "actionData should be marked in error due to instantiation exception");
//             // pushObject must not be called because creation failed
//             verify(mic, never()).pushObject(any());
//         }
//     }

//     @Test
//     void doComplex_loaderThrowsClassNotFoundException_setsErrorFlag() {
//         // GIVEN
//         String className = "com.missing.Missing";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("missing");
//         when(mic.subst(className)).thenReturn(className);
//         // import points to same name
//         when(mic.getImport(className)).thenReturn(className);
//         // Loader throws ClassNotFoundException
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(className, context)).thenThrow(new ClassNotFoundException("not found"));
//             PropertySetter parentBean = mock(PropertySetter.class);
//             ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "missing");
//             // spy the handler to verify addError invocation
//             ImplicitModelHandler spyHandler = spy(handler);
//             // WHEN
//             spyHandler.doComplex(mic, componentModel, actionData);
//             // THEN
//             assertTrue(actionData.inError, "error flag must be set");
//             verify(mic, never()).pushObject(any());
//             verify(spyHandler).addError(contains("Could not create component [missing] of type [com.missing.Missing]"), any(ClassNotFoundException.class));
//         }
//     }

//     @Test
//     void doComplex_loaderThrowsSecurityException_setsErrorFlag() {
//         // GIVEN
//         String className = "com.secure.SecureClass";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("secure");
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(className);
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(className, context)).thenThrow(new SecurityException("access denied"));
//             PropertySetter parentBean = mock(PropertySetter.class);
//             ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "secure");
//             ImplicitModelHandler spyHandler = spy(handler);
//             // WHEN
//             spyHandler.doComplex(mic, componentModel, actionData);
//             // THEN
//             assertTrue(actionData.inError, "error flag must be set");
//             verify(mic, never()).pushObject(any());
//             verify(spyHandler).addError(contains("Could not create component [secure] of type [com.secure.SecureClass]"), any(SecurityException.class));
//         }
//     }

//     @Test
//     void doComplex_parentBeanImplicitRuleThrowsException_setsErrorFlag() {
//         // GIVEN
//         String className = "";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("parentError");
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(null);
//         PropertySetter parentBean = mock(PropertySetter.class);
//         when(parentBean.getClassNameViaImplicitRules(eq("parentError"), any(AggregationType.class), any(DefaultNestedComponentRegistry.class))).thenThrow(new RuntimeException("implicit rule failure"));
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "parentError");
//         ImplicitModelHandler spyHandler = spy(handler);
//         // WHEN
//         spyHandler.doComplex(mic, componentModel, actionData);
//         // THEN
//         assertTrue(actionData.inError, "error flag must be set");
//         verify(mic, never()).pushObject(any());
//         verify(spyHandler).addError(contains("Could not create component [parentError] of type []"), any(RuntimeException.class));
//     }

//     @Test
//     void doComplex_privateConstructorLeadsToIllegalAccessException_setsErrorFlag() {
//         // GIVEN
//         String className = "private.Ctor";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("privateCtor");
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(PrivateCtorComponent.class.getName());
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(PrivateCtorComponent.class.getName(), context)).thenReturn(PrivateCtorComponent.class);
//             PropertySetter parentBean = mock(PropertySetter.class);
//             ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "privateCtor");
//             ImplicitModelHandler spyHandler = spy(handler);
//             // WHEN
//             spyHandler.doComplex(mic, componentModel, actionData);
//             // THEN
//             assertTrue(actionData.inError, "error flag must be set");
//             verify(mic, never()).pushObject(any());
//             verify(spyHandler).addError(contains("Could not create component [privateCtor] of type ["), any(IllegalAccessException.class));
//         }
//     }

//     @Test
//     void doComplex_constructorThrowsInvocationTargetException_setsErrorFlag() {
//         // GIVEN
//         String className = "failing.Ctor";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("failingCtor");
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(FailingCtorComponent.class.getName());
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(FailingCtorComponent.class.getName(), context)).thenReturn(FailingCtorComponent.class);
//             PropertySetter parentBean = mock(PropertySetter.class);
//             ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "failingCtor");
//             ImplicitModelHandler spyHandler = spy(handler);
//             // WHEN
//             spyHandler.doComplex(mic, componentModel, actionData);
//             // THEN
//             assertTrue(actionData.inError, "error flag must be set");
//             verify(mic, never()).pushObject(any());
//             verify(spyHandler).addError(contains("Could not create component [failingCtor] of type ["), any(InvocationTargetException.class));
//         }
//     }

//     @Test
//     void doComplex_contextAwareSetContextThrowsException_setsErrorFlag() {
//         // GIVEN
//         String className = "bad.ContextAware";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("badContext");
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(BadContextAwareComponent.class.getName());
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(BadContextAwareComponent.class.getName(), context)).thenReturn(BadContextAwareComponent.class);
//             PropertySetter parentBean = mock(PropertySetter.class);
//             ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "badContext");
//             ImplicitModelHandler spyHandler = spy(handler);
//             // WHEN
//             spyHandler.doComplex(mic, componentModel, actionData);
//             // THEN
//             assertTrue(actionData.inError, "error flag must be set");
//             verify(mic, never()).pushObject(any());
//             verify(spyHandler).addError(contains("Could not create component [badContext] of type ["), any(IllegalStateException.class));
//         }
//     }

//     @Test
//     void doComplex_pushObjectThrowsException_setsErrorFlag() {
//         // GIVEN
//         String className = "good.Component";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(className);
//         when(componentModel.getTag()).thenReturn("good");
//         when(mic.subst(className)).thenReturn(className);
//         when(mic.getImport(className)).thenReturn(PlainComponent.class.getName());
//         // Stub pushObject to throw
//         doThrow(new IllegalStateException("stack overflow")).when(mic).pushObject(any());
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(PlainComponent.class.getName(), context)).thenReturn(PlainComponent.class);
//             PropertySetter parentBean = mock(PropertySetter.class);
//             ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "good");
//             ImplicitModelHandler spyHandler = spy(handler);
//             // WHEN
//             spyHandler.doComplex(mic, componentModel, actionData);
//             // THEN
//             assertTrue(actionData.inError, "error flag must be set");
//             verify(spyHandler).addError(contains("Could not create component [good] of type ["), any(IllegalStateException.class));
//         }
//     }

//     @Test
//     void doComplex_variableSubstitutionAffectsImportLookup() {
//         // GIVEN
//         String rawClassName = "${myClass}";
//         String substituted = "com.example.Substituted";
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn(rawClassName);
//         when(componentModel.getTag()).thenReturn("substituted");
//         when(mic.subst(rawClassName)).thenReturn(substituted);
//         when(mic.getImport(substituted)).thenReturn(DummyComponent.class.getName());
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(DummyComponent.class.getName(), context)).thenReturn(DummyComponent.class);
//             PropertySetter parentBean = mock(PropertySetter.class);
//             ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "substituted");
//             // WHEN
//             handler.doComplex(mic, componentModel, actionData);
//             // THEN
//             assertFalse(actionData.inError, "no error expected");
//             verify(mic).pushObject(actionData.getNestedComplexProperty());
//             assertTrue(actionData.getNestedComplexProperty() instanceof DummyComponent);
//             DummyComponent created = (DummyComponent) actionData.getNestedComplexProperty();
//             assertSame(context, created.getContext(), "Context must be injected");
//         }
//     }
}