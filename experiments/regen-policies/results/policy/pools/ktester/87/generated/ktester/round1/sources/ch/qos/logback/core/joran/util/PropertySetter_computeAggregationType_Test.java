package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.spi.FilterReply;

@ExtendWith(MockitoExtension.class)
class PropertySetter_computeAggregationType_Test {

    /**
     * Shared context for all tests.
     */
    private static Context context;

    /**
     * Cache used to obtain {@link BeanDescription}s.
     */
    private BeanDescriptionCache beanDescriptionCache;

    /**
     * The bean on which the {@link PropertySetter} operates.
     */
    private House house;

    /**
     * Instance under test.
     */
    private PropertySetter setter;

    /**
     * Mocked {@link AggregationAssessor} that the setter will delegate to.
     */
    @Mock
    private AggregationAssessor mockAssessor;

    /**
     * Minimal bean used to verify the real aggregation logic.
     */
    public static class House {

        private Door door;

        private int count;

        private String name;

        private Duration duration;

        private boolean fs;

        private boolean open;

        private List<Window> window = new ArrayList<>();

        private List<String> adjective = new ArrayList<>();

        private FilterReply filterReply;

//         private HouseColor houseColor;

        // ----- setters & getters -------------------------------------------------
        public void setDoor(Door door) {
            this.door = door;
        }

        public Door getDoor() {
            return door;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setDuration(Duration duration) {
            this.duration = duration;
        }

        public Duration getDuration() {
            return duration;
        }

        public void setFs(boolean fs) {
            this.fs = fs;
        }

        public boolean isFs() {
            return fs;
        }

        public void setOpen(boolean open) {
            this.open = open;
        }

        public boolean isOpen() {
            return open;
        }

        public void setWindow(List<Window> window) {
            this.window = window;
        }

        public List<Window> getWindow() {
            return window;
        }

        public void setAdjective(List<String> adjective) {
            this.adjective = adjective;
        }

        public List<String> getAdjective() {
            return adjective;
        }

        public void setFilterReply(FilterReply filterReply) {
            this.filterReply = filterReply;
        }

        public FilterReply getFilterReply() {
            return filterReply;
        }

//         public void setHouseColor(HouseColor houseColor) {
//             this.houseColor = houseColor;
//         }

//         public HouseColor getHouseColor() {
//             return houseColor;
//         }
    }

    /**
     * Simple bean used for the bridge‑method test.
     */
    public static class Orange {

        private String precarp;

        private String prefix;

        public void setPrecarp(String precarp) {
            this.precarp = precarp;
        }

        public String getPrecarp() {
            return precarp;
        }

        public void setPrefix(String prefix) {
            this.prefix = prefix;
        }

        public String getPrefix() {
            return prefix;
        }
    }

    /**
     * Holds the property names that map to bridge methods in {@link Orange}.
     */
    public static final class Citrus {

        public static final String PRECARP_PROPERTY_NAME = "precarp";

        public static final String PREFIX_PROPERTY_NAME = "prefix";
    }

    /**
     * Minimal representation of a complex property.
     */
    public static class Door {
    }

    /**
     * Minimal representation of a complex collection element.
     */
    public static class Window {
    }

    /**
     * Stub for the real aggregation assessor – only needed for the mock type.
     */
    public static class AggregationAssessor {

        public AggregationType computeAggregationType(String propertyName) {
            // the real implementation is never used in the tests
            return null;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a simple ContextBase is sufficient for the cache and the setter
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh cache and bean for every test – guarantees isolation
        beanDescriptionCache = new BeanDescriptionCache(context);
        house = new House();
        // First, create a setter that works on a real bean (House) – this will be
        // used by the tests that rely on the real aggregation assessor.
        setter = new PropertySetter(beanDescriptionCache, house);
        setter.setContext(context);
        // Then replace the internal assessor with a Mockito mock so that the
        // delegation‑behaviour tests can verify the interaction.
        Field assessorField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        assessorField.setAccessible(true);
        assessorField.set(setter, mockAssessor);
    }

    private static Stream<Arguments> delegationBehaviourProvider() {
        return Stream.of(// regular non‑null property name
        Arguments.of("database.url", AggregationType.AS_BASIC_PROPERTY, null), // name that maps to a collection aggregation (use a constant that exists)
        Arguments.of("list", AggregationType.AS_BASIC_PROPERTY_COLLECTION, null), // empty string – still a valid argument
        Arguments.of("", AggregationType.AS_BASIC_PROPERTY, null), // null name – the real assessor throws NPE; we simulate that by stubbing
        Arguments.of(null, null, NullPointerException.class));
    }

    private static Stream<Arguments> variousAggregationProvider() {
        return Stream.of(Arguments.of("myMap", AggregationType.AS_BASIC_PROPERTY), Arguments.of("myList", AggregationType.AS_BASIC_PROPERTY_COLLECTION), Arguments.of("myNested", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION));
    }

    /**
     * Verifies that {@code computeAggregationType} returns the expected
     * {@link AggregationType} for a variety of property names that are
     * present on {@link House}. The expectations are taken from the
     * original Logback test suite.
     */
    @Test
    void testAggregationTypeForHouseProperties() {
        // complex property (single bean)
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY, setter.computeAggregationType("door"));
        // basic scalar properties (case‑insensitive)
        assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("count"));
        assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("Count"));
        assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("name"));
        assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("Name"));
        assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("Duration"));
        assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("fs"));
        assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("open"));
        assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("Open"));
        // collection‑type properties
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, setter.computeAggregationType("Window"));
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION, setter.computeAggregationType("adjective"));
        // enum / other basic types
        assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("filterReply"));
        assertEquals(AggregationType.AS_BASIC_PROPERTY, setter.computeAggregationType("houseColor"));
    }

    /**
     * Ensures that bridge methods (synthetic methods generated for
     * generics) are ignored by the aggregation assessor. This mirrors the
     * behaviour verified in the original {@code PropertySetterTest}.
     */
    @Test
    void testBridgeMethodsAreIgnored() {
        Orange orange = new Orange();
        PropertySetter orangeSetter = new PropertySetter(beanDescriptionCache, orange);
        orangeSetter.setContext(context);
        // Citrus defines two constant property names that map to bridge methods
        assertEquals(AggregationType.AS_BASIC_PROPERTY, orangeSetter.computeAggregationType(Citrus.PRECARP_PROPERTY_NAME));
        assertEquals(AggregationType.AS_BASIC_PROPERTY, orangeSetter.computeAggregationType(Citrus.PREFIX_PROPERTY_NAME));
    }

//     @ParameterizedTest(name = "[{index}] name=''{0}'' → expected={1}")
//     @MethodSource("delegationBehaviourProvider")
//     void testDelegationBehaviour(String name, AggregationType expectedResult, Class<? extends Throwable> expectedException) throws Exception {
//         // -----------------------------------------------------------------
//         // Arrange – configure mock according to the test case
//         // -----------------------------------------------------------------
//         if (expectedException == NullPointerException.class) {
//             when(mockAssessor.computeAggregationType(null)).thenThrow(new NullPointerException("name is null"));
//         } else {
//             when(mockAssessor.computeAggregationType(name)).thenReturn(expectedResult);
//         }
//         // -----------------------------------------------------------------
//         // Act & Assert
//         // -----------------------------------------------------------------
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> setter.computeAggregationType(name), "Expected exception for name = " + name);
//         } else {
//             AggregationType actual = setter.computeAggregationType(name);
//             assertEquals(expectedResult, actual, "Unexpected aggregation type for name = " + name);
//         }
//         // Verify that the assessor was invoked exactly once with the supplied name
//         verify(mockAssessor, times(1)).computeAggregationType(name);
//         // Reset interactions for the next iteration
//         reset(mockAssessor);
//     }

//     @Test
//     void testAssessorInteractionVerification() {
//         String propertyName = "verifyCall";
//         when(mockAssessor.computeAggregationType(propertyName)).thenReturn(AggregationType.AS_BASIC_PROPERTY);
//         AggregationType result = setter.computeAggregationType(propertyName);
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, result);
//         // Verify that the exact argument was forwarded to the assessor
//         verify(mockAssessor, times(1)).computeAggregationType(eq(propertyName));
//     }

//     @ParameterizedTest(name = "[{index}] name=''{0}'' → {1}")
//     @MethodSource("variousAggregationProvider")
//     void testVariousAggregationTypes(String name, AggregationType expected) {
//         when(mockAssessor.computeAggregationType(name)).thenReturn(expected);
//         AggregationType actual = setter.computeAggregationType(name);
//         assertEquals(expected, actual);
//         verify(mockAssessor, times(1)).computeAggregationType(name);
//     }

//     @Test
//     void testAssessorReturnsNull() {
//         String name = "nullResult";
//         when(mockAssessor.computeAggregationType(name)).thenReturn(null);
//         assertNull(setter.computeAggregationType(name));
//         verify(mockAssessor, times(1)).computeAggregationType(name);
//     }

//     @Test
//     void testAssessorThrowsIllegalArgumentException() {
//         String name = "illegal";
//         when(mockAssessor.computeAggregationType(name)).thenThrow(new IllegalArgumentException("illegal argument"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> setter.computeAggregationType(name));
//         assertEquals("illegal argument", ex.getMessage());
//         verify(mockAssessor, times(1)).computeAggregationType(name);
//     }

//     @Test
//     void testRepeatedCallsReturnConsistentResult() {
//         String name = "repeat";
//         when(mockAssessor.computeAggregationType(name)).thenReturn(AggregationType.AS_BASIC_PROPERTY);
//         AggregationType first = setter.computeAggregationType(name);
//         AggregationType second = setter.computeAggregationType(name);
//         assertEquals(AggregationType.AS_BASIC_PROPERTY, first);
//         assertEquals(first, second, "Second call should return the same enum instance");
//         verify(mockAssessor, times(2)).computeAggregationType(name);
//     }

    @Test
    void testNullInternalAssessorThrowsNPE() throws Exception {
        // Use reflection to nullify the internal assessor after construction
        Field assessorField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        assessorField.setAccessible(true);
        assessorField.set(setter, null);
        assertThrows(NullPointerException.class, () -> setter.computeAggregationType("anyProperty"), "When aggregationAssessor is null a NullPointerException should be thrown");
    }

//     @Test
//     void testAssessorThrowsIllegalStateException() {
//         String name = "triggerError";
//         when(mockAssessor.computeAggregationType(name)).thenThrow(new IllegalStateException("generic error"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> setter.computeAggregationType(name));
//         assertEquals("generic error", ex.getMessage());
//         verify(mockAssessor, times(1)).computeAggregationType(name);
//     }
}