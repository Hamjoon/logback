package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.isNull;

@ExtendWith(MockitoExtension.class)
class PropertySetter_getClassNameViaImplicitRules_Test {

    private static Context context;

    private static BeanDescriptionCache beanDescriptionCache;

    private static DefaultNestedComponentRegistry registry;

    private PropertySetter setter;

    private static DefaultNestedComponentRegistry defaultRegistry;

    @Mock
    private AggregationAssessor aggregationAssessorMock;

    /* --------------------------------------------------------------- */
    private static final class TestScenario {

        private final String name;

        private final AggregationType aggregationType;

        private final DefaultNestedComponentRegistry registry;

        private final Class<?> expectedClass;

        private final String description;

        TestScenario(String name, AggregationType aggregationType, DefaultNestedComponentRegistry registry, Class<?> expectedClass, String description) {
            this.name = name;
            this.aggregationType = aggregationType;
            this.registry = registry;
            this.expectedClass = expectedClass;
            this.description = description;
        }

        String name() {
            return name;
        }

        AggregationType aggregationType() {
            return aggregationType;
        }

        DefaultNestedComponentRegistry registry() {
            return registry;
        }

        Class<?> expectedClass() {
            return expectedClass;
        }

        String description() {
            return description;
        }
    }

    /* --------------------------------------------------------------- */
    private static class House {
        // marker class – no members required
    }

    public static class Door {
    }

    public static class Window {
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        beanDescriptionCache = new BeanDescriptionCache(context);
        registry = new DefaultNestedComponentRegistry();
        defaultRegistry = new DefaultNestedComponentRegistry();
    }

    @BeforeEach
    void setupBeforeEach() {
        setter = new PropertySetter(beanDescriptionCache, new House());
        setter.setContext(context);
        // inject the mock aggregationAssessor
        Field assessorField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        assessorField.setAccessible(true);
        assessorField.set(setter, aggregationAssessorMock);
    }

//     private static Stream<Arguments> normalBehaviorProvider() {
//         return Stream.of(new TestScenario("door", AggregationType.AS_COMPLEX_PROPERTY, defaultRegistry, Door.class, "Normal behavior – lower‑case name resolves to Door"), new TestScenario("Window", AggregationType.AS_COMPLEX_PROPERTY, defaultRegistry, Window.class, "Normal behavior – capitalized name resolves to Window"));
//     }

//     private static Stream<Arguments> edgeCasesProvider() {
//         return Stream.of(new TestScenario("", AggregationType.AS_COMPLEX_PROPERTY, defaultRegistry, null, "Edge case – empty property name yields null"), new TestScenario("   ", AggregationType.AS_COMPLEX_PROPERTY, defaultRegistry, null, "Edge case – whitespace‑only name yields null"));
//     }

//     private static Stream<Arguments> assessorThrowsRuntimeProvider() {
//         return Stream.of(new TestScenario("runtimeError", AggregationType.AS_COMPLEX_PROPERTY, defaultRegistry, null, "Assessor throws RuntimeException"));
//     }

//     private static Stream<Arguments> additionalValidProvider() {
//         return Stream.of(new TestScenario("door", AggregationType.AS_COMPLEX_PROPERTY, defaultRegistry, Door.class, "Additional valid – door again"), new TestScenario("window", AggregationType.AS_COMPLEX_PROPERTY, defaultRegistry, Window.class, "Additional valid – window (lower‑case)"));
//     }

//     private static Stream<Arguments> specialNameProvider() {
//         return Stream.of(new TestScenario("class", AggregationType.AS_COMPLEX_PROPERTY, defaultRegistry, null, "Special name – Java keyword 'class' should be handled gracefully"));
//     }

//     private static Stream<Arguments> unknownAggregationProvider() {
//         return Stream.of(new // a type that PropertySetter does not treat as implicit‑rule
//         TestScenario(// a type that PropertySetter does not treat as implicit‑rule
//         "door", AggregationType.AS_BASIC_PROPERTY, defaultRegistry, null, "Unknown aggregation type – should return null"));
//     }

//     private static Stream<Arguments> registryInfluenceProvider() {
//         DefaultNestedComponentRegistry preRegisteredRegistry = new DefaultNestedComponentRegistry();
//         return Stream.of(new TestScenario("door", AggregationType.AS_COMPLEX_PROPERTY, preRegisteredRegistry, Door.class, "Registry influence – custom registry is passed through"));
//     }

//     private static Stream<Arguments> repeatedCallsProvider() {
//         return Stream.of(new TestScenario("window", AggregationType.AS_COMPLEX_PROPERTY, defaultRegistry, Window.class, "Repeated calls – same result object should be returned"));
//     }

//     private static Stream<Arguments> assessorThrowsIAEProvider() {
//         return Stream.of(new TestScenario("illegal", AggregationType.AS_COMPLEX_PROPERTY, defaultRegistry, null, "Assessor throws IllegalArgumentException"));
//     }

//     private static Stream<Arguments> assessorThrowsNPERegistryProvider() {
//         return Stream.of(new TestScenario("nullRegistry", AggregationType.AS_COMPLEX_PROPERTY, null, null, "Assessor throws NPE because registry is null"));
//     }

    @Test
    void shouldReturnClassWhenImplicitRuleMatches() {
        Class<?> result = setter.getClassNameViaImplicitRules("door", AggregationType.AS_COMPLEX_PROPERTY, registry);
        assertNotNull(result, "Implicit rule should have resolved a class");
        assertEquals(Door.class, result, "Expected the Door class to be returned");
    }

    @Test
    void shouldReturnClassWhenImplicitRuleMatchesCapitalizedName() {
        Class<?> result = setter.getClassNameViaImplicitRules("Window", AggregationType.AS_COMPLEX_PROPERTY, registry);
        assertNotNull(result, "Implicit rule should have resolved a class");
        assertEquals(Window.class, result, "Expected the Window class to be returned");
    }

    @Test
    void shouldReturnNullWhenNoImplicitRuleMatches() {
        Class<?> result = setter.getClassNameViaImplicitRules("nonExistentProperty", AggregationType.AS_COMPLEX_PROPERTY, registry);
        assertNull(result, "No matching class should result in null");
    }

//     @ParameterizedTest(name = "{0.description}")
//     @MethodSource("normalBehaviorProvider")
//     void normalBehavior(TestScenario scenario) {
//         when(aggregationAssessorMock.getClassNameViaImplicitRules(eq(scenario.name()), eq(scenario.aggregationType()), any(DefaultNestedComponentRegistry.class))).thenReturn(scenario.expectedClass());
//         Class<?> result = setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), scenario.registry());
//         assertEquals(scenario.expectedClass(), result, "Expected class should be returned for normal behavior");
//     }

//     @ParameterizedTest(name = "{0.description}")
//     @MethodSource("edgeCasesProvider")
//     void edgeCases(TestScenario scenario) {
//         when(aggregationAssessorMock.getClassNameViaImplicitRules(eq(scenario.name()), eq(scenario.aggregationType()), any(DefaultNestedComponentRegistry.class))).thenReturn(scenario.expectedClass());
//         Class<?> result = setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), scenario.registry());
//         assertEquals(scenario.expectedClass(), result, "Edge case should forward arguments unchanged and return what the assessor provides");
//     }

    @ParameterizedTest(name = "{0.description}")
    @MethodSource("assessorThrowsRuntimeProvider")
    void assessorThrowsRuntimeException(TestScenario scenario) {
        when(aggregationAssessorMock.getClassNameViaImplicitRules(eq(scenario.name()), eq(scenario.aggregationType()), any(DefaultNestedComponentRegistry.class))).thenThrow(new RuntimeException("Unable to resolve class"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), scenario.registry()), "RuntimeException should propagate unchanged");
        assertEquals("Unable to resolve class", ex.getMessage());
    }

//     @ParameterizedTest(name = "{0.description}")
//     @MethodSource("additionalValidProvider")
//     void additionalValidScenarios(TestScenario scenario) {
//         when(aggregationAssessorMock.getClassNameViaImplicitRules(eq(scenario.name()), eq(scenario.aggregationType()), any(DefaultNestedComponentRegistry.class))).thenReturn(scenario.expectedClass());
//         Class<?> result = setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), scenario.registry());
//         assertEquals(scenario.expectedClass(), result);
//     }

//     @ParameterizedTest(name = "{0.description}")
//     @MethodSource("specialNameProvider")
//     void specialNameHandling(TestScenario scenario) {
//         when(aggregationAssessorMock.getClassNameViaImplicitRules(eq(scenario.name()), eq(scenario.aggregationType()), any(DefaultNestedComponentRegistry.class))).thenReturn(scenario.expectedClass());
//         Class<?> result = setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), scenario.registry());
//         assertEquals(scenario.expectedClass(), result);
//     }

    @ParameterizedTest(name = "{0.description}")
    @MethodSource("unknownAggregationProvider")
    void unknownAggregationType(TestScenario scenario) {
        when(aggregationAssessorMock.getClassNameViaImplicitRules(eq(scenario.name()), eq(scenario.aggregationType()), any(DefaultNestedComponentRegistry.class))).thenReturn(null);
        Class<?> result = setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), scenario.registry());
        assertNull(result, "Unsupported aggregation type should yield null");
    }

//     @ParameterizedTest(name = "{0.description}")
//     @MethodSource("registryInfluenceProvider")
//     void registryInfluence(TestScenario scenario) {
//         ArgumentCaptor<DefaultNestedComponentRegistry> registryCaptor = ArgumentCaptor.forClass(DefaultNestedComponentRegistry.class);
//         when(aggregationAssessorMock.getClassNameViaImplicitRules(eq(scenario.name()), eq(scenario.aggregationType()), registryCaptor.capture())).thenReturn(scenario.expectedClass());
//         Class<?> result = setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), scenario.registry());
//         assertEquals(scenario.expectedClass(), result);
//         assertSame(scenario.registry(), registryCaptor.getValue(), "The same registry instance must be forwarded to the assessor");
//     }

//     @ParameterizedTest(name = "{0.description}")
//     @MethodSource("repeatedCallsProvider")
//     void repeatedCallsConsistency(TestScenario scenario) {
//         when(aggregationAssessorMock.getClassNameViaImplicitRules(eq(scenario.name()), eq(scenario.aggregationType()), any(DefaultNestedComponentRegistry.class))).thenReturn(scenario.expectedClass());
//         Class<?> first = setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), scenario.registry());
//         Class<?> second = setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), scenario.registry());
//         assertSame(first, second, "Both calls should return the identical Class object");
//     }

    @Test
    @DisplayName("Exception handling – null internal aggregationAssessor")
    void nullAggregationAssessorThrowsNPE() throws Exception {
        Field f = PropertySetter.class.getDeclaredField("aggregationAssessor");
        f.setAccessible(true);
        f.set(setter, null);
        assertThrows(NullPointerException.class, () -> setter.getClassNameViaImplicitRules("myComponent", AggregationType.AS_BASIC_PROPERTY, new DefaultNestedComponentRegistry()), "Calling the method with a null aggregationAssessor should throw NPE");
    }

    @ParameterizedTest(name = "{0.description}")
    @MethodSource("assessorThrowsIAEProvider")
    void assessorThrowsIllegalArgumentException(TestScenario scenario) {
        when(aggregationAssessorMock.getClassNameViaImplicitRules(eq(scenario.name()), eq(scenario.aggregationType()), any(DefaultNestedComponentRegistry.class))).thenThrow(new IllegalArgumentException("Invalid component name"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), scenario.registry()), "IllegalArgumentException should propagate unchanged");
        assertEquals("Invalid component name", ex.getMessage());
    }

    @ParameterizedTest(name = "{0.description}")
    @MethodSource("assessorThrowsNPERegistryProvider")
    void assessorThrowsNullPointerExceptionDueToNullRegistry(TestScenario scenario) {
        when(aggregationAssessorMock.getClassNameViaImplicitRules(eq(scenario.name()), eq(scenario.aggregationType()), isNull())).thenThrow(new NullPointerException("registry is null"));
        assertThrows(NullPointerException.class, () -> setter.getClassNameViaImplicitRules(scenario.name(), scenario.aggregationType(), null), "NullPointerException from assessor should propagate");
    }
}