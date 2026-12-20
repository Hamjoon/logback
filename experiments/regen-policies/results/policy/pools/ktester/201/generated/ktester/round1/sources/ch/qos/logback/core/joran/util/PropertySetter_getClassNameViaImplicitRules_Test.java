package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.PropertySetterException;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.util.AggregationType;

// corrected import
// import ch.qos.logback.core.joran.spi.AggregationType;
@ExtendWith(MockitoExtension.class)
class PropertySetter_getClassNameViaImplicitRules_Test {

    private static Context context;

    private BeanDescriptionCache beanDescriptionCache;

    // the object whose properties are to be set
    private Object dummyTarget;

    static class MyRegistry extends DefaultNestedComponentRegistry {
        // no extra behaviour – just a distinct concrete class
    }

    static class CustomRuntimeException extends RuntimeException {

        CustomRuntimeException(String msg) {
            super(msg);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for the whole test suite
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        beanDescriptionCache = new BeanDescriptionCache(context);
        // any non‑null object works
        dummyTarget = new Object();
    }

//     private static Stream<Arguments> delegationCorrectnessProvider() {
//         // Use real, existing classes – the actual type is not important for the test
//         return Stream.of(Arguments.of("myComponent", AggregationType.ONE, String.class), Arguments.of("anotherComponent", AggregationType.ELEMENT, Integer.class));
//     }

//     private static Stream<Arguments> emptyAndWhitespaceProvider() {
//         return Stream.of(Arguments.of("", AggregationType.ONE), Arguments.of("   ", AggregationType.ELEMENT));
//     }

    /**
     * Verify that {@code getClassNameViaImplicitRules} forwards the call to the
     * {@link AggregationAssessor} created in the {@link PropertySetter} constructor
     * and returns the value supplied by the assessor.
     */
//     @Test
//     void getClassNameViaImplicitRules_delegatesAndReturnsValue() {
//         // Arrange
//         String propertyName = "door";
//         AggregationType aggregationType = AggregationType.COMPLEX_PROPERTY;
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         Class<?> expectedClass = String.class;
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(propertyName), eq(aggregationType), eq(registry))).thenReturn((Class) expectedClass))) {
//             // Act – the PropertySetter constructor will create the mocked AggregationAssessor
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             Class<?> actual = setter.getClassNameViaImplicitRules(propertyName, aggregationType, registry);
//             // Assert
//             assertEquals(expectedClass, actual, "The class returned by the setter should be the one supplied by the mocked AggregationAssessor");
//             // Verify that the mock was indeed invoked with the expected arguments
//             AggregationAssessor createdMock = mocked.constructed().get(0);
//             verify(createdMock, times(1)).getClassNameViaImplicitRules(propertyName, aggregationType, registry);
//         }
//     }

    /**
     * Verify that a {@code null} result from the assessor is propagated unchanged.
     */
//     @Test
//     void getClassNameViaImplicitRules_propagatesNull() {
//         String propertyName = "unknown";
//         AggregationType aggregationType = AggregationType.BASIC_PROPERTY;
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(propertyName), eq(aggregationType), eq(registry))).thenReturn(null))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             Class<?> actual = setter.getClassNameViaImplicitRules(propertyName, aggregationType, registry);
//             assertNull(actual, "When the assessor returns null, the setter should also return null");
//             AggregationAssessor createdMock = mocked.constructed().get(0);
//             verify(createdMock, times(1)).getClassNameViaImplicitRules(propertyName, aggregationType, registry);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] name={0}, type={1} → {2}")
//     @MethodSource("delegationCorrectnessProvider")
//     void delegationCorrectness(String name, AggregationType type, Class<?> expected) {
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), eq(registry))).thenReturn((Class) expected))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             Class<?> actual = setter.getClassNameViaImplicitRules(name, type, registry);
//             assertEquals(expected, actual);
//         }
//     }

//     @Test
//     void nullNamePropagatesIllegalArgumentException() {
//         String name = null;
//         AggregationType type = AggregationType.ONE;
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), eq(registry))).thenThrow(new IllegalArgumentException("name is null")))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             assertThrows(IllegalArgumentException.class, () -> setter.getClassNameViaImplicitRules(name, type, registry));
//         }
//     }

//     @Test
//     void nullRegistryPropagatesNullPointerException() {
//         String name = "nullRegistryComponent";
//         AggregationType type = AggregationType.ONE;
//         DefaultNestedComponentRegistry registry = null;
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), isNull())).thenThrow(new NullPointerException("registry is null")))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             assertThrows(NullPointerException.class, () -> setter.getClassNameViaImplicitRules(name, type, registry));
//         }
//     }

//     @Test
//     void runtimeExceptionIsPropagated() {
//         String name = "runtimeError";
//         AggregationType type = AggregationType.ONE;
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), eq(registry))).thenThrow(new RuntimeException("boom")))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             assertThrows(RuntimeException.class, () -> setter.getClassNameViaImplicitRules(name, type, registry));
//         }
//     }

//     @Test
//     void missingAggregationAssessorThrowsIllegalStateException() throws Exception {
//         // Create a normal PropertySetter (which creates a real AggregationAssessor)
//         PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//         // Use reflection to null out the private field
//         Field field = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         field.setAccessible(true);
//         field.set(setter, null);
//         // The call should now fail – we expect a NullPointerException.
//         assertThrows(NullPointerException.class, () -> setter.getClassNameViaImplicitRules("any", AggregationType.ONE, new DefaultNestedComponentRegistry()));
//     }

    @Test
    void nullAggregationTypePropagatesNullPointerException() {
        String name = "componentX";
        AggregationType type = null;
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), isNull(), eq(registry))).thenThrow(new NullPointerException("aggregationType null")))) {
            PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
            assertThrows(NullPointerException.class, () -> setter.getClassNameViaImplicitRules(name, type, registry));
        }
    }

//     @ParameterizedTest
//     @MethodSource("emptyAndWhitespaceProvider")
//     void emptyOrWhitespaceNameReturnsNull(String name, AggregationType type) {
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), eq(registry))).thenReturn(null))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             assertNull(setter.getClassNameViaImplicitRules(name, type, registry));
//         }
//     }

//     @Test
//     void customRegistryInstanceIsPassedThrough() {
//         String name = "customComponent";
//         AggregationType type = AggregationType.ONE;
//         MyRegistry registry = new MyRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), eq(registry))).thenReturn((Class) java.util.ArrayList.class))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             Class<?> actual = setter.getClassNameViaImplicitRules(name, type, registry);
//             assertEquals(java.util.ArrayList.class, actual);
//         }
//     }

//     @Test
//     void assessorReturnsNullIsPropagated() {
//         String name = "unknownComponent";
//         AggregationType type = AggregationType.ONE;
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), eq(registry))).thenReturn(null))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             assertNull(setter.getClassNameViaImplicitRules(name, type, registry));
//         }
//     }

//     @Test
//     void argumentIdentityIsPreserved() {
//         String name = "identityTest";
//         AggregationType type = AggregationType.ONE;
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         // Real assessor needed for spying – use the constructor signature that exists
//         AggregationAssessor realAssessor = new AggregationAssessor(beanDescriptionCache, dummyTarget.getClass());
//         AggregationAssessor spyAssessor = spy(realAssessor);
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(anyString(), any(), any())).thenAnswer(invocation -> spyAssessor.getClassNameViaImplicitRules(invocation.getArgument(0), invocation.getArgument(1), invocation.getArgument(2))))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             // The mock will delegate to spy, which returns null (value not important)
//             setter.getClassNameViaImplicitRules(name, type, registry);
//             // Verify that the spy received *the same* instances we passed in
//             verify(spyAssessor, times(1)).getClassNameViaImplicitRules(same(name), same(type), same(registry));
//         }
//     }

//     @Test
//     void illegalStateExceptionIsPropagated() {
//         String name = "illegalStateComponent";
//         AggregationType type = AggregationType.ONE;
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), eq(registry))).thenThrow(new IllegalStateException("bad state")))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             assertThrows(IllegalStateException.class, () -> setter.getClassNameViaImplicitRules(name, type, registry));
//         }
//     }

//     @Test
//     void assertionErrorIsPropagated() {
//         String name = "assertErrorComponent";
//         AggregationType type = AggregationType.ELEMENT;
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), eq(registry))).thenThrow(new AssertionError("assertion failed")))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             assertThrows(AssertionError.class, () -> setter.getClassNameViaImplicitRules(name, type, registry));
//         }
//     }

//     @Test
//     void propertySetterExceptionIsPropagated() {
//         String name = "propertySetterError";
//         AggregationType type = AggregationType.ONE;
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), eq(registry))).thenThrow(new PropertySetterException("setter problem")))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             assertThrows(PropertySetterException.class, () -> setter.getClassNameViaImplicitRules(name, type, registry));
//         }
//     }

//     @Test
//     void customUncheckedExceptionIsPropagated() {
//         String name = "customRuntime";
//         AggregationType type = AggregationType.ONE;
//         DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
//         try (MockedConstruction<AggregationAssessor> mocked = mockConstruction(AggregationAssessor.class, (mock, ctx) -> when(mock.getClassNameViaImplicitRules(eq(name), eq(type), eq(registry))).thenThrow(new CustomRuntimeException("custom runtime")))) {
//             PropertySetter setter = new PropertySetter(beanDescriptionCache, dummyTarget);
//             assertThrows(CustomRuntimeException.class, () -> setter.getClassNameViaImplicitRules(name, type, registry));
//         }
//     }
}