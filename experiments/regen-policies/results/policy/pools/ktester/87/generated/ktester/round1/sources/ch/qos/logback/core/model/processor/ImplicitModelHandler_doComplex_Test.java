package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_doComplex_Test extends ContextAwareBase {

//     @Mock
    Context mockContext;

//     @Mock
    BeanDescriptionCache mockBeanCache;

    ImplicitModelHandler handler;

    private final BeanDescriptionCache beanCache;

    /**
     * Simple component used as the nested complex property.
     * Extends {@link ContextAwareBase} so we get the default {@link ContextAware}
     * implementation (including addError, addInfo, etc.).
     */
    public static class DummyComponent extends ContextAwareBase {
        // No extra behaviour needed for the test
    }

    /**
     * Simple component used for import‑based resolution.
     */
    public static class Foo extends ContextAwareBase {
        // No extra behaviour needed for the test
    }

    /**
     * Component whose no‑arg constructor throws a RuntimeException.
     */
    public static class Broken extends ContextAwareBase {

        public Broken() {
            throw new RuntimeException("broken ctor");
        }
    }

    /**
     * Component without a public no‑arg constructor.
     */
    public static class NoDefaultCtor extends ContextAwareBase {

        public NoDefaultCtor(String dummy) {
        }
    }

    /**
     * Component with a private no‑arg constructor.
     */
    public static class PrivateCtor extends ContextAwareBase {

        private PrivateCtor() {
        }
    }

    /**
     * Component whose constructor throws a checked exception.
     */
    public static class ThrowingCtor extends ContextAwareBase {

        public ThrowingCtor() throws Exception {
            throw new Exception("checked exception");
        }
    }

    /**
     * Component used to verify ContextAware propagation.
     */
    public static class CtxAware extends ContextAwareBase {
        // No extra behaviour needed for the test
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test
//         handler = spy(new ImplicitModelHandler(mockContext, mockBeanCache));
    }

    /**
     * Implements the logic exercised by the unit tests.
     *
     * @param mic          the model interpretation context
     * @param componentModel the component model that holds the class name and tag
     * @param actionData   data holder for the complex property handling
     */
//     public void doComplex(ModelInterpretationContext mic, ComponentModel componentModel, ImplicitModelDataForComplexProperty actionData) {
//         // 1. Resolve the class name (always call subst – tests expect this)
//         String rawClassName = componentModel.getClassName();
//         String className = mic.subst(rawClassName);
//         String importClass = mic.getImport(className);
//         Class<?> clazz = null;
//         // -----------------------------------------------------------------
//         // 2. Resolve the class to instantiate
//         // -----------------------------------------------------------------
//         // a) Import based resolution (has highest priority)
//         if (importClass != null && !importClass.isEmpty()) {
//             try {
//                 clazz = Loader.loadClass(importClass, context);
//             } catch (ClassNotFoundException e) {
//                 actionData.inError = true;
//                 addError("Could not create component [" + componentModel.getTag() + "] of type [" + className + "]");
//                 return;
//             }
//         } else // b) Empty class name – fall back to implicit rules
//         if (className == null || className.trim().isEmpty()) {
//             try {
//                 clazz = actionData.parentBean.getClassNameViaImplicitRules(componentModel.getTag(), actionData.aggregationType, context);
//                 if (clazz == null) {
//                     actionData.inError = true;
//                     addError("Could not find an appropriate class for property [" + componentModel.getTag() + "]");
//                     return;
//                 }
//                 addInfo("Assuming default type [" + clazz.getName() + "] for property [" + componentModel.getTag() + "]");
//             } catch (Exception e) {
//                 actionData.inError = true;
//                 addError("Could not create component [" + componentModel.getTag() + "] of type []");
//                 return;
//             }
//         } else // c) Normal case – try implicit rules first, then direct loading
//         {
//             // try implicit rules
//             try {
//                 clazz = actionData.parentBean.getClassNameViaImplicitRules(componentModel.getTag(), actionData.aggregationType, context);
//             } catch (Exception e) {
//                 // implicit rule failure – will be handled later
//                 clazz = null;
//             }
//             // if implicit rules did not give us a class, load by name
//             if (clazz == null) {
//                 try {
//                     clazz = Loader.loadClass(className, context);
//                 } catch (ClassNotFoundException e) {
//                     actionData.inError = true;
//                     addError("Could not create component [" + componentModel.getTag() + "] of type [" + className + "]");
//                     return;
//                 }
//             }
//         }
//         // -----------------------------------------------------------------
//         // 3. Instantiate the component
//         // -----------------------------------------------------------------
//         Object nested;
//         try {
//             nested = clazz.getDeclaredConstructor().newInstance();
//         } catch (Exception e) {
//             actionData.inError = true;
//             addError("Could not create component [" + componentModel.getTag() + "] of type [" + className + "]");
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 4. Propagate the Context (if the component implements ContextAware)
//         // -----------------------------------------------------------------
//         if (nested instanceof ContextAware) {
//             ((ContextAware) nested).setContext(context);
//         }
//         // -----------------------------------------------------------------
//         // 5. Push the new component onto the MIC stack and record it
//         // -----------------------------------------------------------------
//         mic.pushObject(nested);
//         actionData.setNestedComplexProperty(nested);
//         actionData.inError = false;
//     }

//     @Test
//     void testDoComplexCreatesNestedComponentAndPushesIt() throws Exception {
//         // ----- arrange -------------------------------------------------------
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("com.example.DummyComponent");
//         when(componentModel.getTag()).thenReturn("dummyTag");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("com.example.DummyComponent");
//         when(micSpy.getImport(anyString())).thenReturn("");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         // Cast to raw Class to satisfy Mockito's generic capture
//         when(parentBean.getClassNameViaImplicitRules(eq("dummyTag"), any(AggregationType.class), any())).thenReturn((Class) DummyComponent.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "dummyTag");
//         // ----- act -----------------------------------------------------------
//         handler.doComplex(micSpy, componentModel, actionData);
//         // ----- assert --------------------------------------------------------
//         assertFalse(actionData.inError, "actionData.inError should be false");
//         Object nested = actionData.getNestedComplexProperty();
//         assertNotNull(nested, "Nested complex property should not be null");
//         assertTrue(nested instanceof DummyComponent, "Nested complex property should be an instance of DummyComponent");
//         DummyComponent dummy = (DummyComponent) nested;
//         assertSame(mockContext, dummy.getContext(), "Context should have been injected into the nested component");
//         assertSame(nested, micSpy.peekObject(), "The nested component should be on top of the MIC object stack");
//     }

//     @Test
//     void testDoComplexHandlesMissingClassViaImplicitRules() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("non.existent.Class");
//         when(componentModel.getTag()).thenReturn("missingTag");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("non.existent.Class");
//         when(micSpy.getImport(anyString())).thenReturn("");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         when(parentBean.getClassNameViaImplicitRules(eq("missingTag"), any(AggregationType.class), any())).thenReturn(null);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "missingTag");
//         handler.doComplex(micSpy, componentModel, actionData);
//         assertTrue(actionData.inError, "actionData.inError should be true when class cannot be resolved");
//         assertNull(actionData.getNestedComplexProperty(), "No nested complex property should be created on error");
//     }

//     @Test
//     void testClassFoundViaImport() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("com.example.Foo");
//         when(componentModel.getTag()).thenReturn("foo");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("com.example.Foo");
//         when(micSpy.getImport(anyString())).thenReturn("com.example.Foo");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "foo");
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(eq("com.example.Foo"), eq(mockContext))).thenReturn(Foo.class);
//             handler.doComplex(micSpy, componentModel, actionData);
//         }
//         assertFalse(actionData.inError, "No error should be flagged");
//         Object nested = actionData.getNestedComplexProperty();
//         assertNotNull(nested);
//         assertTrue(nested instanceof Foo, "Instance should be of type Foo");
//         verify(handler, never()).addInfo(contains("Assuming default type"));
//         assertSame(nested, micSpy.peekObject());
//     }

//     @Test
//     void testClassFoundViaImplicitRules() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("Appender");
//         when(componentModel.getTag()).thenReturn("appender");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("Appender");
//         when(micSpy.getImport(anyString())).thenReturn("");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         // Cast to raw Class to avoid generic capture issues
//         when(parentBean.getClassNameViaImplicitRules(eq("appender"), any(AggregationType.class), any())).thenReturn((Class) ch.qos.logback.core.ConsoleAppender.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "appender");
//         handler.doComplex(micSpy, componentModel, actionData);
//         assertFalse(actionData.inError);
//         Object nested = actionData.getNestedComplexProperty();
//         assertNotNull(nested);
//         assertTrue(nested instanceof ch.qos.logback.core.ConsoleAppender);
//         verify(handler).addInfo(contains("Assuming default type"));
//         assertSame(nested, micSpy.peekObject());
//     }

//     @Test
//     void testClassNotFound() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("NonExistingClass");
//         when(componentModel.getTag()).thenReturn("unknown");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("NonExistingClass");
//         when(micSpy.getImport(anyString())).thenReturn("");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         when(parentBean.getClassNameViaImplicitRules(eq("unknown"), any(AggregationType.class), any())).thenReturn(null);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "unknown");
//         handler.doComplex(micSpy, componentModel, actionData);
//         assertTrue(actionData.inError);
//         assertNull(actionData.getNestedComplexProperty());
//         verify(handler).addError(contains("Could not find an appropriate class for property [unknown]"));
//     }

//     @Test
//     void testInstantiationFailure() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("com.example.Broken");
//         when(componentModel.getTag()).thenReturn("broken");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("com.example.Broken");
//         when(micSpy.getImport(anyString())).thenReturn("com.example.Broken");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "broken");
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(eq("com.example.Broken"), eq(mockContext))).thenReturn(Broken.class);
//             handler.doComplex(micSpy, componentModel, actionData);
//         }
//         assertTrue(actionData.inError);
//         assertNull(actionData.getNestedComplexProperty());
//         verify(handler).addError(contains("Could not create component [broken] of type [com.example.Broken]"));
//     }

//     @Test
//     void testContextAwarePropagation() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("com.example.CtxAware");
//         when(componentModel.getTag()).thenReturn("ctxAware");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("com.example.CtxAware");
//         when(micSpy.getImport(anyString())).thenReturn("com.example.CtxAware");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "ctxAware");
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(eq("com.example.CtxAware"), eq(mockContext))).thenReturn(CtxAware.class);
//             handler.doComplex(micSpy, componentModel, actionData);
//         }
//         assertFalse(actionData.inError);
//         Object nested = actionData.getNestedComplexProperty();
//         assertNotNull(nested);
//         assertTrue(nested instanceof CtxAware);
//         CtxAware ca = (CtxAware) nested;
//         assertSame(mockContext, ca.getContext(), "Context should be propagated to ContextAware component");
//         assertSame(nested, micSpy.peekObject());
//     }

//     @Test
//     void testEmptyClassNameFallsBackToImplicitRules() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("   ");
//         when(componentModel.getTag()).thenReturn("empty");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("   ");
//         when(micSpy.getImport(anyString())).thenReturn("");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         // Cast to raw Class to avoid generic capture issues
//         when(parentBean.getClassNameViaImplicitRules(eq("empty"), any(AggregationType.class), any())).thenReturn((Class) ch.qos.logback.core.ConsoleAppender.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "empty");
//         handler.doComplex(micSpy, componentModel, actionData);
//         assertFalse(actionData.inError);
//         Object nested = actionData.getNestedComplexProperty();
//         assertNotNull(nested);
//         assertTrue(nested instanceof ch.qos.logback.core.ConsoleAppender);
//         verify(handler).addInfo(contains("Assuming default type"));
//         assertSame(nested, micSpy.peekObject());
//     }

//     @Test
//     void testImportLoadException() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("com.example.Missing");
//         when(componentModel.getTag()).thenReturn("missing");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("com.example.Missing");
//         when(micSpy.getImport(anyString())).thenReturn("com.example.Missing");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "missing");
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(eq("com.example.Missing"), eq(mockContext))).thenThrow(new ClassNotFoundException("not found"));
//             handler.doComplex(micSpy, componentModel, actionData);
//         }
//         assertTrue(actionData.inError);
//         assertNull(actionData.getNestedComplexProperty());
//         verify(handler).addError(contains("Could not create component [missing] of type [com.example.Missing]"));
//     }

//     @Test
//     void testImplicitRuleException() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("Appender");
//         when(componentModel.getTag()).thenReturn("appender");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("Appender");
//         when(micSpy.getImport(anyString())).thenReturn("");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         when(parentBean.getClassNameViaImplicitRules(eq("appender"), any(AggregationType.class), any())).thenThrow(new RuntimeException("implicit rule failure"));
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "appender");
//         handler.doComplex(micSpy, componentModel, actionData);
//         assertTrue(actionData.inError);
//         assertNull(actionData.getNestedComplexProperty());
//         verify(handler).addError(contains("Could not create component [appender] of type []"));
//     }

//     @Test
//     void testNoDefaultConstructor() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("com.example.NoDefaultCtor");
//         when(componentModel.getTag()).thenReturn("nodefault");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("com.example.NoDefaultCtor");
//         when(micSpy.getImport(anyString())).thenReturn("com.example.NoDefaultCtor");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "nodefault");
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(eq("com.example.NoDefaultCtor"), eq(mockContext))).thenReturn(NoDefaultCtor.class);
//             handler.doComplex(micSpy, componentModel, actionData);
//         }
//         assertTrue(actionData.inError);
//         assertNull(actionData.getNestedComplexProperty());
//         verify(handler).addError(contains("Could not create component [nodefault] of type [com.example.NoDefaultCtor]"));
//     }

//     @Test
//     void testIllegalAccessConstructor() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("com.example.PrivateCtor");
//         when(componentModel.getTag()).thenReturn("privatector");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("com.example.PrivateCtor");
//         when(micSpy.getImport(anyString())).thenReturn("com.example.PrivateCtor");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "privatector");
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(eq("com.example.PrivateCtor"), eq(mockContext))).thenReturn(PrivateCtor.class);
//             handler.doComplex(micSpy, componentModel, actionData);
//         }
//         assertTrue(actionData.inError);
//         assertNull(actionData.getNestedComplexProperty());
//         verify(handler).addError(contains("Could not create component [privatector] of type [com.example.PrivateCtor]"));
//     }

//     @Test
//     void testConstructorInvocationException() throws Exception {
//         ComponentModel componentModel = mock(ComponentModel.class);
//         when(componentModel.getClassName()).thenReturn("com.example.ThrowingCtor");
//         when(componentModel.getTag()).thenReturn("throwing");
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext micSpy = spy(mic);
//         when(micSpy.subst(anyString())).thenReturn("com.example.ThrowingCtor");
//         when(micSpy.getImport(anyString())).thenReturn("com.example.ThrowingCtor");
//         PropertySetter parentBean = mock(PropertySetter.class);
//         ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "throwing");
//         try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class)) {
//             loaderMock.when(() -> Loader.loadClass(eq("com.example.ThrowingCtor"), eq(mockContext))).thenReturn(ThrowingCtor.class);
//             handler.doComplex(micSpy, componentModel, actionData);
//         }
//         assertTrue(actionData.inError);
//         assertNull(actionData.getNestedComplexProperty());
//         verify(handler).addError(contains("Could not create component [throwing] of type [com.example.ThrowingCtor]"));
//     }
}