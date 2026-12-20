package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.util.AggregationType;

// correct package
// import ch.qos.logback.core.joran.spi.AggregationType;
@ExtendWith(MockitoExtension.class)
class PropertySetter_getClassNameViaImplicitRules_Test {

    private static Context context;

    private static BeanDescriptionCache beanDescriptionCache;

    @Mock
    private DefaultNestedComponentRegistry // will be configured per test
    mockRegistry;

    static class BeanWithAnnotatedSetter {

        @DefaultClass(SwimmingPoolImpl.class)
        public void setSwimmingPool(SwimmingPool pool) {
            // no‑op – the method exists only so that reflection can discover it
        }

        @DefaultClass(LargeSwimmingPoolImpl.class)
        public void setLargeSwimmingPool(List<LargeSwimmingPool> list) {
            // no‑op – collection variant
        }

        public void setSimpleComponent(SimpleComponent comp) {
            // no annotation – used for the concrete‑type fallback test
        }
    }

    static class SwimmingPoolImpl implements SwimmingPool {
    }

    interface LargeSwimmingPool {
    }

    static class LargeSwimmingPoolImpl implements LargeSwimmingPool {
    }

    interface SimpleComponent {
    }

    static class SimpleComponentImpl implements SimpleComponent {
    }

    /**
     * Bean that contains a variety of setter signatures used in the tests.
     */
    static class DummyBean {

        // simple setter – no annotation, used for concrete‑type fallback
        public void setSimpleComponent(SimpleComponent comp) {
        }

        // annotated setter – simple component
        @DefaultClass(SwimmingPoolImpl.class)
        public void setSwimmingPool(SwimmingPool pool) {
        }

        // annotated collection setter
        @DefaultClass(LargeSwimmingPoolImpl.class)
        public void setLargeSwimmingPool(List<LargeSwimmingPool> list) {
        }

        // setter without annotation – used for concrete‑type fallback
        public void setFilter(Filter filter) {
        }

        // setter used for aggregation type AS_ATTRIBUTE
        @DefaultClass(PatternLayout.class)
        public void setLayout(PatternLayout layout) {
        }

        // dummy setters for other names (no annotation)
        public void setAppender(Appender appender) {
        }

        public void setEncoder(Encoder encoder) {
        }
    }

    /**
     * Dummy component interfaces / implementations referenced by the bean.
     */
    interface SwimmingPool {
    }

    interface Filter {
    }

    static class ThresholdFilter implements Filter {
    }

    interface Appender {
    }

    static class ConsoleAppender implements Appender {
    }

    static class FileAppender implements Appender {
    }

    interface Encoder {
    }

    static class LayoutWrappingEncoder implements Encoder {
    }

    static class PatternLayoutEncoder implements Encoder {
    }

    static class PatternLayout {
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        beanDescriptionCache = new BeanDescriptionCache(context);
        // The duplicate initialisation in the original source is unnecessary,
        // but keeping it harmlessly.
        context = new ContextBase();
        beanDescriptionCache = new BeanDescriptionCache(context);
    }

//     @Test
//     void whenRegistryReturnsClass_thenThatClassIsReturned() {
//         Class<?> expected = String.class;
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("anyName"))).thenReturn(expected);
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, new Object());
//         setter.setContext(context);
//         Class<?> actual = setter.getClassNameViaImplicitRules("anyName", AggregationType.AS_COMPLEX_PROPERTY, mockRegistry);
//         assertEquals(expected, actual, "The class supplied by the registry must be returned");
//         verify(mockRegistry).findDefaultComponentType(Object.class, "anyName");
//         verifyNoMoreInteractions(mockRegistry);
//     }

//     @Test
//     void whenAnnotationProvidesClass_thenThatClassIsReturned() {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("SwimmingPool"))).thenReturn(null);
//         BeanWithAnnotatedSetter bean = new BeanWithAnnotatedSetter();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
//         setter.setContext(context);
//         Class<?> actual = setter.getClassNameViaImplicitRules("SwimmingPool", AggregationType.AS_COMPLEX_PROPERTY, mockRegistry);
//         assertEquals(SwimmingPoolImpl.class, actual, "The class indicated by @DefaultClass on the setter should be returned");
//         verify(mockRegistry).findDefaultComponentType(BeanWithAnnotatedSetter.class, "SwimmingPool");
//         verifyNoMoreInteractions(mockRegistry);
//     }

//     @Test
//     void whenAnnotationProvidesClassForCollection_thenThatClassIsReturned() {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("LargeSwimmingPool"))).thenReturn(null);
//         BeanWithAnnotatedSetter bean = new BeanWithAnnotatedSetter();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
//         setter.setContext(context);
//         Class<?> actual = setter.getClassNameViaImplicitRules("LargeSwimmingPool", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, mockRegistry);
//         assertEquals(LargeSwimmingPoolImpl.class, actual, "The class indicated by @DefaultClass on a collection setter should be returned");
//         verify(mockRegistry).findDefaultComponentType(BeanWithAnnotatedSetter.class, "LargeSwimmingPool");
//         verifyNoMoreInteractions(mockRegistry);
//     }

//     @Test
//     void whenNoAnnotation_thenConcreteParameterTypeIsReturned() {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("SimpleComponent"))).thenReturn(null);
//         BeanWithAnnotatedSetter bean = new BeanWithAnnotatedSetter();
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, bean);
//         setter.setContext(context);
//         Class<?> actual = setter.getClassNameViaImplicitRules("SimpleComponent", AggregationType.AS_COMPLEX_PROPERTY, mockRegistry);
//         assertEquals(SimpleComponent.class, actual, "When no @DefaultClass is present, the parameter type of the setter must be returned");
//         verify(mockRegistry).findDefaultComponentType(BeanWithAnnotatedSetter.class, "SimpleComponent");
//         verifyNoMoreInteractions(mockRegistry);
//     }

//     @Test
//     void whenRegistrySuppliesClass_thenReturnedImmediately() {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("appender"))).thenReturn(ConsoleAppender.class);
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, new Object());
//         setter.setContext(context);
//         Class<?> result = setter.getClassNameViaImplicitRules("appender", AggregationType.AS_ELEMENT, mockRegistry);
//         assertEquals(ConsoleAppender.class, result);
//         verify(mockRegistry).findDefaultComponentType(Object.class, "appender");
//         verifyNoMoreInteractions(mockRegistry);
//     }

//     @Test
//     void whenNoRelevantMethodFound_thenNullReturned() {
//         PropertySetter real = new PropertySetter(beanDescriptionCache, new DummyBean());
//         PropertySetter setter = spy(real);
//         when(setter.getRelevantMethod(eq("nonExistingProperty"), any(AggregationType.class))).thenReturn(null);
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), anyString())).thenReturn(null);
//         Class<?> result = setter.getClassNameViaImplicitRules("nonExistingProperty", AggregationType.AS_ELEMENT, mockRegistry);
//         assertNull(result);
//         verify(mockRegistry).findDefaultComponentType(DummyBean.class, "nonExistingProperty");
//         verify(setter).getRelevantMethod("nonExistingProperty", AggregationType.AS_ELEMENT);
//         verifyNoMoreInteractions(mockRegistry);
//     }

//     @Test
//     void whenAnnotationProvidesClass_thenReturned() throws NoSuchMethodException {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("SwimmingPool"))).thenReturn(null);
//         DummyBean bean = new DummyBean();
//         PropertySetter real = new PropertySetter(beanDescriptionCache, bean);
//         PropertySetter setter = spy(real);
//         Method method = DummyBean.class.getMethod("setSwimmingPool", SwimmingPool.class);
//         when(setter.getRelevantMethod(eq("SwimmingPool"), any(AggregationType.class))).thenReturn(method);
//         // call the real implementation of the *correctly* named method
//         when(setter.getDefaultClassNameByAnnotation(eq("SwimmingPool"), eq(method))).thenCallRealMethod();
//         Class<?> result = setter.getClassNameViaImplicitRules("SwimmingPool", AggregationType.AS_COMPLEX_PROPERTY, mockRegistry);
//         assertEquals(SwimmingPoolImpl.class, result);
//     }

//     @Test
//     void whenAnnotationProvidesClassForCollection_thenReturned() throws NoSuchMethodException {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("LargeSwimmingPool"))).thenReturn(null);
//         DummyBean bean = new DummyBean();
//         PropertySetter real = new PropertySetter(beanDescriptionCache, bean);
//         PropertySetter setter = spy(real);
//         Method method = DummyBean.class.getMethod("setLargeSwimmingPool", List.class);
//         when(setter.getRelevantMethod(eq("LargeSwimmingPool"), any(AggregationType.class))).thenReturn(method);
//         when(setter.getDefaultClassNameByAnnotation(eq("LargeSwimmingPool"), eq(method))).thenCallRealMethod();
//         Class<?> result = setter.getClassNameViaImplicitRules("LargeSwimmingPool", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, mockRegistry);
//         assertEquals(LargeSwimmingPoolImpl.class, result);
//     }

//     @Test
//     void whenNoAnnotation_thenConcreteParameterTypeReturned() throws NoSuchMethodException {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("SimpleComponent"))).thenReturn(null);
//         DummyBean bean = new DummyBean();
//         PropertySetter real = new PropertySetter(beanDescriptionCache, bean);
//         PropertySetter setter = spy(real);
//         Method method = DummyBean.class.getMethod("setSimpleComponent", SimpleComponent.class);
//         when(setter.getRelevantMethod(eq("SimpleComponent"), any(AggregationType.class))).thenReturn(method);
//         when(setter.getDefaultClassNameByAnnotation(eq("SimpleComponent"), eq(method))).thenReturn(null);
//         when(setter.getByConcreteType(eq("SimpleComponent"), eq(method))).thenReturn(SimpleComponent.class);
//         Class<?> result = setter.getClassNameViaImplicitRules("SimpleComponent", AggregationType.AS_COMPLEX_PROPERTY, mockRegistry);
//         assertEquals(SimpleComponent.class, result);
//     }

//     @Test
//     void whenAllLookupsReturnNull_thenResultIsNull() throws NoSuchMethodException {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("unknown"))).thenReturn(null);
//         DummyBean bean = new DummyBean();
//         PropertySetter real = new PropertySetter(beanDescriptionCache, bean);
//         PropertySetter setter = spy(real);
//         Method dummyMethod = DummyBean.class.getMethod("setFilter", Filter.class);
//         when(setter.getRelevantMethod(eq("unknown"), any(AggregationType.class))).thenReturn(dummyMethod);
//         when(setter.getDefaultClassNameByAnnotation(eq("unknown"), eq(dummyMethod))).thenReturn(null);
//         when(setter.getByConcreteType(eq("unknown"), eq(dummyMethod))).thenReturn(null);
//         Class<?> result = setter.getClassNameViaImplicitRules("unknown", AggregationType.AS_ELEMENT, mockRegistry);
//         assertNull(result);
//     }

//     @Test
//     void whenRegistryPrecedenceOverOtherLookups_thenRegistryClassReturned() throws NoSuchMethodException {
//         when(mockRegistry.findDefaultComponentType(any(Class.class), eq("appender"))).thenReturn(FileAppender.class);
//         DummyBean bean = new DummyBean();
//         PropertySetter real = new PropertySetter(beanDescriptionCache, bean);
//         PropertySetter setter = spy(real);
//         Method method = DummyBean.class.getMethod("setAppender", Appender.class);
//         when(setter.getRelevantMethod(eq("appender"), any(AggregationType.class))).thenReturn(method);
//         when(setter.getDefaultClassNameByAnnotation(eq("appender"), eq(method))).thenReturn(ConsoleAppender.class);
//         when(setter.getByConcreteType(eq("appender"), eq(method))).thenReturn(ThresholdFilter.class);
//         Class<?> result = setter.getClassNameViaImplicitRules("appender", AggregationType.AS_ELEMENT, mockRegistry);
//         assertEquals(FileAppender.class, result);
//     }

//     @Test
//     void whenRegistryReturnsClassAndRelevantMethodIsNull_thenRegistryClassReturned() {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("encoder"))).thenReturn(PatternLayoutEncoder.class);
//         PropertySetter real = new PropertySetter(beanDescriptionCache, new DummyBean());
//         PropertySetter setter = spy(real);
//         when(setter.getRelevantMethod(eq("encoder"), any(AggregationType.class))).thenReturn(null);
//         Class<?> result = setter.getClassNameViaImplicitRules("encoder", AggregationType.AS_ELEMENT, mockRegistry);
//         assertEquals(PatternLayoutEncoder.class, result);
//     }

//     @Test
//     void whenAggregationTypeIsNull_thenResultIsNull() {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("filter"))).thenReturn(null);
//         PropertySetter real = new PropertySetter(beanDescriptionCache, new DummyBean());
//         PropertySetter setter = spy(real);
//         when(setter.getRelevantMethod(eq("filter"), isNull())).thenReturn(null);
//         Class<?> result = setter.getClassNameViaImplicitRules("filter", null, mockRegistry);
//         assertNull(result);
//     }

//     @Test
//     void whenPropertyNameIsNull_thenResultIsNull() {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), isNull())).thenReturn(null);
//         PropertySetter real = new PropertySetter(beanDescriptionCache, new DummyBean());
//         PropertySetter setter = spy(real);
//         when(setter.getRelevantMethod(isNull(), any(AggregationType.class))).thenReturn(null);
//         Class<?> result = setter.getClassNameViaImplicitRules(null, AggregationType.AS_ELEMENT, mockRegistry);
//         assertNull(result);
//     }

//     @Test
//     void whenRegistryArgumentIsNull_thenThrowsNullPointerException() {
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, new Object());
//         setter.setContext(context);
//         assertThrows(NullPointerException.class, () -> setter.getClassNameViaImplicitRules("appender", AggregationType.AS_ELEMENT, null));
//     }

//     @Test
//     void whenTargetObjectIsNull_thenThrowsNullPointerException() {
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, null);
//         setter.setContext(context);
//         assertThrows(NullPointerException.class, () -> setter.getClassNameViaImplicitRules("appender", AggregationType.AS_ELEMENT, mockRegistry));
//     }

//     @Test
//     void whenAggregationTypeIsAttributeAndAnnotationProvidesClass_thenReturned() throws NoSuchMethodException {
//         when(mockRegistry.findDefaultComponentType(Mockito.<Class<?>>any(), eq("layout"))).thenReturn(null);
//         DummyBean bean = new DummyBean();
//         PropertySetter real = new PropertySetter(beanDescriptionCache, bean);
//         PropertySetter setter = spy(real);
//         Method method = DummyBean.class.getMethod("setLayout", PatternLayout.class);
//         when(setter.getRelevantMethod(eq("layout"), eq(AggregationType.AS_ATTRIBUTE))).thenReturn(method);
//         when(setter.getDefaultClassNameByAnnotation(eq("layout"), eq(method))).thenCallRealMethod();
//         Class<?> result = setter.getClassNameViaImplicitRules("layout", AggregationType.AS_ATTRIBUTE, mockRegistry);
//         assertEquals(PatternLayout.class, result);
//     }

//     @Test
//     void whenRegistryPrecedence_overOtherLookups_thenRegistryClassReturned() throws NoSuchMethodException {
//         when(mockRegistry.findDefaultComponentType(any(Class.class), eq("appender"))).thenReturn(FileAppender.class);
//         DummyBean bean = new DummyBean();
//         PropertySetter real = new PropertySetter(beanDescriptionCache, bean);
//         PropertySetter setter = spy(real);
//         Method method = DummyBean.class.getMethod("setAppender", Appender.class);
//         when(setter.getRelevantMethod(eq("appender"), any(AggregationType.class))).thenReturn(method);
//         when(setter.getDefaultClassNameByAnnotation(eq("appender"), eq(method))).thenReturn(ConsoleAppender.class);
//         when(setter.getByConcreteType(eq("appender"), eq(method))).thenReturn(ThresholdFilter.class);
//         Class<?> result = setter.getClassNameViaImplicitRules("appender", AggregationType.AS_ELEMENT, mockRegistry);
//         assertEquals(FileAppender.class, result);
//     }
}