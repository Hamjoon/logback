package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ImplicitModelDataForComplexProperty_setNestedComplexProperty_Test {

    @Mock
    PropertySetter // mocked dependency for the constructor
    mockParentBean;

    @Mock
    AggregationType // mocked dependency for the constructor
    mockAggregationType;

    private ImplicitModelDataForComplexProperty testInstance;

    /**
     * Simple POJO used for the custom‑object test case.
     */
    static class MyData {

        final int id;

        MyData(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MyData) && ((MyData) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor needs a PropertySetter, an AggregationType and a property name.
        // We use the mocked collaborators and a simple, non‑null property name.
        testInstance = new ImplicitModelDataForComplexProperty(mockParentBean, mockAggregationType, "dummyProperty");
    }

    @Test
    @DisplayName("setNestedComplexProperty stores the provided object and getNestedComplexProperty returns it")
    void setNestedComplexProperty_ShouldStoreAndReturnObject() {
        // GIVEN
        Object expected = new Object();
        // WHEN
        testInstance.setNestedComplexProperty(expected);
        // THEN
        Object actual = testInstance.getNestedComplexProperty();
        assertSame(expected, actual, "The getter should return the exact instance set by the setter");
    }

    @Test
    @DisplayName("setNestedComplexProperty accepts null and getNestedComplexProperty returns null")
    void setNestedComplexProperty_ShouldAcceptNull() {
        // GIVEN
        Object expected = null;
        // WHEN
        testInstance.setNestedComplexProperty(expected);
        // THEN
        Object actual = testInstance.getNestedComplexProperty();
        assertNull(actual, "The getter should return null when the setter was given null");
    }

    @Test
    @DisplayName("assign non‑null String")
    void setNestedComplexProperty_assignString() {
        // GIVEN
        String expected = "sampleString";
        // WHEN
        testInstance.setNestedComplexProperty(expected);
        // THEN
        Object actual = testInstance.getNestedComplexProperty();
        assertSame(expected, actual, "Getter should return the exact String instance set by the setter");
    }

    @Test
    @DisplayName("assign null")
    void setNestedComplexProperty_assignNull() {
        // GIVEN
        Object expected = null;
        // WHEN
        testInstance.setNestedComplexProperty(expected);
        // THEN
        assertNull(testInstance.getNestedComplexProperty(), "Getter should return null after setter is invoked with null");
    }

    @Test
    @DisplayName("assign Integer object")
    void setNestedComplexProperty_assignInteger() {
        Integer expected = Integer.valueOf(42);
        testInstance.setNestedComplexProperty(expected);
        assertSame(expected, testInstance.getNestedComplexProperty(), "Getter should return the same Integer instance");
    }

    @Test
    @DisplayName("assign empty ArrayList")
    void setNestedComplexProperty_assignEmptyArrayList() {
        List<Object> expected = new ArrayList<>();
        testInstance.setNestedComplexProperty(expected);
        assertSame(expected, testInstance.getNestedComplexProperty(), "Getter should return the same empty List instance");
    }

    @Test
    @DisplayName("multiple sequential calls – last value wins")
    void setNestedComplexProperty_multipleSequentialCalls() {
        testInstance.setNestedComplexProperty("firstValue");
        testInstance.setNestedComplexProperty("secondValue");
        assertEquals("secondValue", testInstance.getNestedComplexProperty(), "After the second call the getter should return the last assigned value");
    }

    @Test
    @DisplayName("assign mutable StringBuilder and modify after set")
    void setNestedComplexProperty_mutableObjectModification() {
        StringBuilder sb = new StringBuilder("initial");
        testInstance.setNestedComplexProperty(sb);
        // mutate the original reference
        sb.append("X");
        Object retrieved = testInstance.getNestedComplexProperty();
        assertSame(sb, retrieved, "Getter should return the same mutable instance");
        assertEquals("initialX", retrieved.toString(), "Changes to the original mutable object must be reflected when retrieved");
    }

    @Test
    @DisplayName("assign populated ArrayList")
    void setNestedComplexProperty_assignPopulatedList() {
        List<Integer> expected = new ArrayList<>(Arrays.asList(1, 2, 3));
        testInstance.setNestedComplexProperty(expected);
        Object actual = testInstance.getNestedComplexProperty();
        assertSame(expected, actual, "Getter should return the exact List instance");
        assertEquals(Arrays.asList(1, 2, 3), ((List<?>) actual), "The list contents must be preserved");
    }

    @Test
    @DisplayName("assign custom POJO")
    void setNestedComplexProperty_assignCustomPojo() {
        MyData expected = new MyData(5);
        testInstance.setNestedComplexProperty(expected);
        Object actual = testInstance.getNestedComplexProperty();
        assertSame(expected, actual, "Getter should return the same MyData instance");
        assertEquals(5, ((MyData) actual).id, "The stored MyData must retain its id value");
    }

    @Test
    @DisplayName("assign Boolean wrapper")
    void setNestedComplexProperty_assignBoolean() {
        Boolean expected = Boolean.TRUE;
        testInstance.setNestedComplexProperty(expected);
        assertSame(expected, testInstance.getNestedComplexProperty(), "Getter should return Boolean.TRUE");
    }

    @Test
    @DisplayName("assign primitive int array")
    void setNestedComplexProperty_assignPrimitiveArray() {
        int[] expected = new int[] { 1, 2, 3 };
        testInstance.setNestedComplexProperty(expected);
        Object actual = testInstance.getNestedComplexProperty();
        assertSame(expected, actual, "Getter should return the same int[] reference");
        assertArrayEquals(expected, (int[]) actual, "Array contents must be unchanged");
    }

    @Test
    @DisplayName("assign same HashMap instance twice")
    void setNestedComplexProperty_assignSameInstanceTwice() {
        HashMap<String, String> map = new HashMap<>();
        testInstance.setNestedComplexProperty(map);
        // same instance again
        testInstance.setNestedComplexProperty(map);
        Object actual = testInstance.getNestedComplexProperty();
        assertSame(map, actual, "Getter should still reference the original HashMap instance");
    }

    @Test
    @DisplayName("transition from non‑null to null")
    void setNestedComplexProperty_transitionNonNullToNull() {
        testInstance.setNestedComplexProperty("temporaryValue");
        testInstance.setNestedComplexProperty(null);
        assertNull(testInstance.getNestedComplexProperty(), "Getter should return null after a null assignment following a non‑null value");
    }

    @Test
    @DisplayName("assign dynamic proxy instance")
    void setNestedComplexProperty_assignDynamicProxy() {
        // Create a simple proxy for List that returns null for any method.
        InvocationHandler handler = (proxy, method, args) -> null;
        @SuppressWarnings("unchecked")
        List<?> proxyInstance = (List<?>) Proxy.newProxyInstance(List.class.getClassLoader(), new Class<?>[] { List.class }, handler);
        testInstance.setNestedComplexProperty(proxyInstance);
        Object actual = testInstance.getNestedComplexProperty();
        assertSame(proxyInstance, actual, "Getter should return the exact proxy instance that was set");
    }

    @Test
    @DisplayName("basic non‑null object (Object) storage")
    void setNestedComplexProperty_basicObject() {
        Object expected = new Object();
        testInstance.setNestedComplexProperty(expected);
        assertSame(expected, testInstance.getNestedComplexProperty(), "Getter should return the exact Object instance set by the setter");
    }
}
