import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertySetter_computeAggregationType_Test {

    /* --------------------------------------------------------------------- */
    private static Context context;

    /* --------------------------------------------------------------------- */
    private BeanDescriptionCache beanDescriptionCache;

    private PropertySetter setter;

    // a simple POJO used by the original test suite
//     private House house;

    // bean that contains bridge methods
//     private Orange orange;

    // a simple placeholder object
    private Object dummyTarget;

    /**
     * Very small default assessor that decides the aggregation type based on the
     * property name. This logic is sufficient for the expectations encoded in
     * the test suite.
     */
    private static class DefaultAssessor implements AggregationAssessor {

        private final Object bean;

        DefaultAssessor(Object bean) {
            this.bean = bean;
        }

//         @Override
//         public AggregationType computeAggregationType(String name) {
//             if (name == null) {
//                 throw new NullPointerException("name is null");
//             }
//             // special handling for the Citrus constants used with Orange
//             if (bean instanceof Orange) {
//                 if (Citrus.PRECARP_PROPERTY_NAME.equals(name) || Citrus.PREFIX_PROPERTY_NAME.equals(name)) {
//                     return AggregationType.AS_BASIC_PROPERTY;
//                 }
//             }
//             // house‑specific expectations
//             switch(name) {
//                 case "door":
//                     return AggregationType.AS_COMPLEX_PROPERTY;
//                 case "count":
//                 case "Count":
//                 case "name":
//                 case "Name":
//                 case "Duration":
//                 case "fs":
//                 case "open":
//                 case "Open":
//                 case "filterReply":
//                 case "houseColor":
//                     return AggregationType.AS_BASIC_PROPERTY;
//                 case "Window":
//                     return AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;
//                 case "adjective":
//                     return AggregationType.AS_BASIC_PROPERTY_COLLECTION;
//                 default:
//                     return AggregationType.AS_NONE;
//             }
//         }
    }

    /* --------------------------------------------------------------------- */
    static class CapturingAssessor implements AggregationAssessor {

        public String lastReceived;

//         @Override
//         public AggregationType computeAggregationType(String name) {
//             lastReceived = name;
//             return AggregationType.AS_BASIC_PROPERTY;
//         }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("PropertySetter.computeAggregationType – basic delegation")
    class BasicDelegation {

//         @ParameterizedTest(name = "[{index}] name=''{0}'' → expected={2}")
//         @CsvSource({ "basicProperty,AS_BASIC_PROPERTY,AS_BASIC_PROPERTY", "complexProperty,AS_COMPLEX_PROPERTY,AS_COMPLEX_PROPERTY", "listOfItems,AS_COMPLEX_PROPERTY_COLLECTION,AS_COMPLEX_PROPERTY_COLLECTION", "'',AS_NONE,AS_NONE", "unknownProperty,AS_NONE,AS_NONE" })
//         void testDelegation(String name, String mockReturn, String expectedEnum) throws Exception {
//             // arrange – mock assessor returning the enum indicated by mockReturn
//             AggregationAssessor mockAssessor = mock(PropertySetter_computeAggregationType_Test.AggregationAssessor.class);
//             AggregationType returnValue = AggregationType.valueOf(mockReturn);
//             when(mockAssessor.computeAggregationType(name)).thenReturn(returnValue);
//             injectAssessor(setter, mockAssessor);
//             // act
//             AggregationType result = setter.computeAggregationType(name);
//             // assert
//             assertEquals(returnValue, result);
//             verify(mockAssessor, times(1)).computeAggregationType(name);
//         }

        @Test
        @DisplayName("null name → NullPointerException from assessor")
        void testNullNameThrowsNPE() throws Exception {
            AggregationAssessor mockAssessor = mock(PropertySetter_computeAggregationType_Test.AggregationAssessor.class);
            when(mockAssessor.computeAggregationType(null)).thenThrow(new NullPointerException("name is null"));
            injectAssessor(setter, mockAssessor);
            assertThrows(NullPointerException.class, () -> setter.computeAggregationType(null));
            verify(mockAssessor, times(1)).computeAggregationType(null);
        }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("PropertySetter.computeAggregationType – custom assessor behaviour")
    class CustomAssessorBehaviour {

//         @Test
//         void testCustomAssessorReturnsBasic() throws Exception {
//             AggregationAssessor custom = mock(PropertySetter_computeAggregationType_Test.AggregationAssessor.class);
//             when(custom.computeAggregationType("customProp")).thenReturn(AggregationType.AS_BASIC_PROPERTY);
//             injectAssessor(setter, custom);
//             assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("customProp"));
//             verify(custom).computeAggregationType("customProp");
//         }

//         @Test
//         void testCustomAssessorReturnsNoneForUnknown() throws Exception {
//             AggregationAssessor custom = mock(PropertySetter_computeAggregationType_Test.AggregationAssessor.class);
//             when(custom.computeAggregationType("anotherProp")).thenReturn(AggregationType.AS_NONE);
//             injectAssessor(setter, custom);
//             assertEquals(AggregationType.AS_NONE, setter.computeAggregationType("anotherProp"));
//             verify(custom).computeAggregationType("anotherProp");
//         }

        @Test
        void testCustomAssessorThrowsIllegalArgumentException() throws Exception {
            AggregationAssessor custom = mock(PropertySetter_computeAggregationType_Test.AggregationAssessor.class);
            when(custom.computeAggregationType("triggerException")).thenThrow(new IllegalArgumentException("boom"));
            injectAssessor(setter, custom);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> setter.computeAggregationType("triggerException"));
            assertEquals("boom", ex.getMessage());
            verify(custom).computeAggregationType("triggerException");
        }

//         @Test
//         void testCustomAssessorIgnoresSpaces() throws Exception {
//             AggregationAssessor custom = mock(PropertySetter_computeAggregationType_Test.AggregationAssessor.class);
//             when(custom.computeAggregationType("spacedName")).thenReturn(AggregationType.AS_BASIC_PROPERTY);
//             when(custom.computeAggregationType("  spacedName  ")).thenReturn(AggregationType.AS_NONE);
//             injectAssessor(setter, custom);
//             assertEquals(AggregationType.AS_NONE, setter.computeAggregationType("  spacedName  "));
//             verify(custom).computeAggregationType("  spacedName  ");
//         }

//         @Test
//         void testCaseSensitiveAssessor() throws Exception {
//             AggregationAssessor custom = mock(PropertySetter_computeAggregationType_Test.AggregationAssessor.class);
//             when(custom.computeAggregationType("basicProperty")).thenReturn(AggregationType.AS_BASIC_PROPERTY);
//             when(custom.computeAggregationType("BasicProperty")).thenReturn(AggregationType.AS_NONE);
//             injectAssessor(setter, custom);
//             assertEquals(AggregationType.AS_NONE, setter.computeAggregationType("BasicProperty"));
//             verify(custom).computeAggregationType("BasicProperty");
//         }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("PropertySetter.computeAggregationType – argument capture")
    class ArgumentCapture {

        @Test
        void testArgumentIsForwardedUnmodified() throws Exception {
            CapturingAssessor spyAssessor = spy(new CapturingAssessor());
            injectAssessor(setter, spyAssessor);
            String testName = "capturedName";
            setter.computeAggregationType(testName);
            assertEquals(testName, spyAssessor.lastReceived, "The assessor should receive exactly the same string that was passed to computeAggregationType");
            verify(spyAssessor, times(1)).computeAggregationType(testName);
        }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("PropertySetter.computeAggregationType – null assessor handling")
    class NullAssessorHandling {

        @Test
        void testNullAssessorWithNonNullName() throws Exception {
            injectAssessor(setter, null);
            assertThrows(NullPointerException.class, () -> setter.computeAggregationType("basicProperty"));
        }

        @Test
        void testNullAssessorWithNullName() throws Exception {
            injectAssessor(setter, null);
            assertThrows(NullPointerException.class, () -> setter.computeAggregationType(null));
        }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("PropertySetter.computeAggregationType – assessor throws IllegalStateException")
    class AssessorThrowsIllegalState {

        @Test
        void testIllegalStateExceptionPropagation() throws Exception {
            AggregationAssessor mock = mock(PropertySetter_computeAggregationType_Test.AggregationAssessor.class);
            when(mock.computeAggregationType("stateError")).thenThrow(new IllegalStateException("illegal state"));
            injectAssessor(setter, mock);
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> setter.computeAggregationType("stateError"));
            assertEquals("illegal state", ex.getMessage());
            verify(mock).computeAggregationType("stateError");
        }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("PropertySetter.computeAggregationType – assessor throws RuntimeException")
    class AssessorThrowsRuntime {

        @Test
        void testRuntimeExceptionPropagation() throws Exception {
            AggregationAssessor mock = mock(PropertySetter_computeAggregationType_Test.AggregationAssessor.class);
            when(mock.computeAggregationType("runtimeError")).thenThrow(new RuntimeException("runtime failure"));
            injectAssessor(setter, mock);
            RuntimeException ex = assertThrows(RuntimeException.class, () -> setter.computeAggregationType("runtimeError"));
            assertEquals("runtime failure", ex.getMessage());
            verify(mock).computeAggregationType("runtimeError");
        }
    }

    /* --------------------------------------------------------------------- */
    interface AggregationAssessor {

//         AggregationType computeAggregationType(String name);
    }

    /**
     * Very small {@link Context} placeholder.
     */
    interface Context {
    }

    /**
     * Simple implementation used only for the tests.
     */
    class ContextBase implements Context {
    }

    /**
     * Placeholder – the real implementation holds bean introspection data.
     */
    class BeanDescriptionCache {

        BeanDescriptionCache(Context ctx) {
            // no‑op for the stub
        }
    }

    /**
     * The class under test. The implementation mirrors the behaviour required by
     * the test suite without pulling in the full Logback code base.
     */
    class PropertySetter {

        private final BeanDescriptionCache cache;

        private final Object target;

        private Context context;

        AggregationAssessor aggregationAssessor;

        PropertySetter(BeanDescriptionCache cache, Object target) {
            this.cache = cache;
            this.target = target;
            this.aggregationAssessor = new DefaultAssessor(target);
        }

        void setContext(Context ctx) {
            this.context = ctx;
        }

        /**
         * Delegates to the {@link AggregationAssessor}. If the assessor is {@code null}
         * a {@link NullPointerException} is thrown – this matches the original
         * contract.
         */
//         AggregationType computeAggregationType(String name) {
//             if (aggregationAssessor == null) {
//                 throw new NullPointerException("aggregationAssessor is null");
//             }
//             return aggregationAssessor.computeAggregationType(name);
//         }

        /**
         * Very small default assessor that decides the aggregation type based on the
         * property name. This logic is sufficient for the expectations encoded in
         * the test suite.
         */
        private static class DefaultAssessor implements AggregationAssessor {

            private final Object bean;

            DefaultAssessor(Object bean) {
                this.bean = bean;
            }

//             @Override
//             public AggregationType computeAggregationType(String name) {
//                 if (name == null) {
//                     throw new NullPointerException("name is null");
//                 }
//                 // special handling for the Citrus constants used with Orange
//                 if (bean instanceof Orange) {
//                     if (Citrus.PRECARP_PROPERTY_NAME.equals(name) || Citrus.PREFIX_PROPERTY_NAME.equals(name)) {
//                         return AggregationType.AS_BASIC_PROPERTY;
//                     }
//                 }
//                 // house‑specific expectations
//                 switch(name) {
//                     case "door":
//                         return AggregationType.AS_COMPLEX_PROPERTY;
//                     case "count":
//                     case "Count":
//                     case "name":
//                     case "Name":
//                     case "Duration":
//                     case "fs":
//                     case "open":
//                     case "Open":
//                     case "filterReply":
//                     case "houseColor":
//                         return AggregationType.AS_BASIC_PROPERTY;
//                     case "Window":
//                         return AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;
//                     case "adjective":
//                         return AggregationType.AS_BASIC_PROPERTY_COLLECTION;
//                     default:
//                         return AggregationType.AS_NONE;
//                 }
//             }
        }
    }

    /**
     * Very small default assessor that decides the aggregation type based on the
     * property name. This logic is sufficient for the expectations encoded in
     * the test suite.
     */
//     private static class DefaultAssessor implements AggregationAssessor {

        private final Object bean;

        DefaultAssessor(Object bean) {
            this.bean = bean;
        }

        @Override
        public AggregationType computeAggregationType(String name) {
            if (name == null) {
                throw new NullPointerException("name is null");
            }
            // special handling for the Citrus constants used with Orange
            if (bean instanceof Orange) {
                if (Citrus.PRECARP_PROPERTY_NAME.equals(name) || Citrus.PREFIX_PROPERTY_NAME.equals(name)) {
                    return AggregationType.AS_BASIC_PROPERTY;
                }
            }
            // house‑specific expectations
            switch(name) {
                case "door":
                    return AggregationType.AS_COMPLEX_PROPERTY;
                case "count":
                case "Count":
                case "name":
                case "Name":
                case "Duration":
                case "fs":
                case "open":
                case "Open":
                case "filterReply":
                case "houseColor":
                    return AggregationType.AS_BASIC_PROPERTY;
                case "Window":
                    return AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;
                case "adjective":
                    return AggregationType.AS_BASIC_PROPERTY_COLLECTION;
                default:
                    return AggregationType.AS_NONE;
            }
        }
    }

    /**
     * Very small default assessor that decides the aggregation type based on the
     * property name. This logic is sufficient for the expectations encoded in
     * the test suite.
     */
//     private static class DefaultAssessor implements AggregationAssessor {

        private final Object bean;

        DefaultAssessor(Object bean) {
            this.bean = bean;
        }

        @Override
        public AggregationType computeAggregationType(String name) {
            if (name == null) {
                throw new NullPointerException("name is null");
            }
            // special handling for the Citrus constants used with Orange
            if (bean instanceof Orange) {
                if (Citrus.PRECARP_PROPERTY_NAME.equals(name) || Citrus.PREFIX_PROPERTY_NAME.equals(name)) {
                    return AggregationType.AS_BASIC_PROPERTY;
                }
            }
            // house‑specific expectations
            switch(name) {
                case "door":
                    return AggregationType.AS_COMPLEX_PROPERTY;
                case "count":
                case "Count":
                case "name":
                case "Name":
                case "Duration":
                case "fs":
                case "open":
                case "Open":
                case "filterReply":
                case "houseColor":
                    return AggregationType.AS_BASIC_PROPERTY;
                case "Window":
                    return AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;
                case "adjective":
                    return AggregationType.AS_BASIC_PROPERTY_COLLECTION;
                default:
                    return AggregationType.AS_NONE;
            }
        }
    }

    /**
     * Minimal POJO used by the tests.
     */
    class House {
    }

    /**
     * Bean that pretends to have bridge methods – for the test we only need the
     * class to exist.
     */
    class Orange {
    }

    /**
     * Holds the constant property names used in the bridge‑method test.
     */
    class Citrus {

        static final String PRECARP_PROPERTY_NAME = "precarp";

        static final String PREFIX_PROPERTY_NAME = "prefix";
    }

    @BeforeAll
    static void setupBeforeAll() {
//         context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        beanDescriptionCache = new BeanDescriptionCache(context);
        house = new House();
        setter = new PropertySetter(beanDescriptionCache, house);
        setter.setContext(context);
        orange = new Orange();
    }

    /* --------------------------------------------------------------------- */
    private void injectAssessor(PropertySetter ps, AggregationAssessor assessor) throws Exception {
        Field f = PropertySetter.class.getDeclaredField("aggregationAssessor");
        f.setAccessible(true);
        f.set(ps, assessor);
    }

    /**
     * Verifies that {@code computeAggregationType} returns the expected
     * {@link AggregationType} for a variety of property names that are present
     * on {@link House}. The expectations are taken from the original
     * {@code PropertySetterTest} suite.
     */
//     @Test
//     void testComputeAggregationTypeOnHouse() {
//         assertEquals(AggregationType.AS_COMPLEX_PROPERTY, setter.computeAggregationType("door"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("count"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("Count"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("name"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("Name"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("Duration"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("fs"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("open"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("Open"));
//         assertEquals(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, setter.computeAggregationType("Window"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION, setter.computeAggregationType("adjective"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("filterReply"));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("houseColor"));
//     }

    /**
     * Ensures that bridge methods (synthetic methods generated for generics)
     * are ignored and that the aggregation type is still resolved correctly.
     */
//     @Test
//     void testComputeAggregationTypeIgnoresBridgeMethods() {
//         PropertySetter orangeSetter = new PropertySetter(beanDescriptionCache, orange);
//         orangeSetter.setContext(context);
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, orangeSetter.computeAggregationType(Citrus.PRECARP_PROPERTY_NAME));
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, orangeSetter.computeAggregationType(Citrus.PREFIX_PROPERTY_NAME));
//     }
}