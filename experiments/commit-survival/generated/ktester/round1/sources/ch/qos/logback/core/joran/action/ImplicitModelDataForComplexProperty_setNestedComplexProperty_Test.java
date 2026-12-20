package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.AggregationType;

@ExtendWith(MockitoExtension.class)
class ImplicitModelDataForComplexProperty_setNestedComplexProperty_Test {

    /**
     * Simple POJO used for the custom‑object test case.
     */
    private static final class CustomObject {

        private final String id;

        private final int value;

        CustomObject(String id, int value) {
            this.id = id;
            this.value = value;
        }
        // No equals / hashCode needed – we only compare references.
    }

    /**
     * Helper method to create a fresh instance of the class under test.
     */
//     private ImplicitModelDataForComplexProperty freshModelData() {
//         PropertySetter mockParentBean = mock(PropertySetter.class);
//         // Use a valid aggregation type that exists in the current Logback version.
//         AggregationType aggregationType = AggregationType.AS_ELEMENT;
//         return new ImplicitModelDataForComplexProperty(mockParentBean, aggregationType, "someProperty");
//     }

    /**
     * Supplies simple test values together with a short description.
     */
    private static Stream<Arguments> provideSimpleValues() {
        return Stream.of(Arguments.of(null, "null value"), Arguments.of(new String("simpleString"), "plain String instance"), Arguments.of(Integer.valueOf(123), "Integer instance"), Arguments.of(new Date(0L), "Date instance with epoch time 0"), Arguments.of(new CustomObject("id", 42), "user‑defined CustomObject"), Arguments.of(Boolean.TRUE, "Boolean.TRUE"), Arguments.of(Double.valueOf(3.14), "Double 3.14"), Arguments.of(new int[] { 1, 2, 3 }, "int[] primitive array"), Arguments.of(Arrays.asList("a", "b", "c"), "List created via Arrays.asList"));
    }

//     @Test
//     void setNestedComplexProperty_assignsValue() {
//         // given: a freshly constructed ImplicitModelDataForComplexProperty instance
//         PropertySetter mockParentBean = mock(PropertySetter.class);
//         AggregationType aggregationType = AggregationType.AS_ELEMENT;
//         ImplicitModelDataForComplexProperty modelData = new ImplicitModelDataForComplexProperty(mockParentBean, aggregationType, "someProperty");
//         Object expectedNested = new Object();
//         // when: the setter is invoked
//         modelData.setNestedComplexProperty(expectedNested);
//         // then: the getter returns the exact same object
//         assertSame(expectedNested, modelData.getNestedComplexProperty(), "The nested complex property should be the same instance that was set");
//     }

    /**
     * Parameterized test that covers the majority of simple value assignments.
     * Each case verifies that the getter returns exactly the same instance
     * (or null) that was supplied to the setter.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideSimpleValues")
    void setNestedComplexProperty_assignsVariousValues(Object input, String description) {
        // given
        ImplicitModelDataForComplexProperty modelData = freshModelData();
        // when
        modelData.setNestedComplexProperty(input);
        // then
        if (input == null) {
            assertNull(modelData.getNestedComplexProperty(), "Getter should return null when null is set");
        } else {
            assertSame(input, modelData.getNestedComplexProperty(), "Getter should return the same instance that was set");
        }
    }

    /**
     * Verifies that a second assignment overwrites the previous value.
     */
    @Test
    void setNestedComplexProperty_overwritesPreviousValue() {
        // given
        ImplicitModelDataForComplexProperty modelData = freshModelData();
        String firstValue = "firstValue";
        String secondValue = "secondValue";
        // when: set first value then second value
        modelData.setNestedComplexProperty(firstValue);
        modelData.setNestedComplexProperty(secondValue);
        // then: getter reflects the latest assignment
        assertSame(secondValue, modelData.getNestedComplexProperty(), "Getter should return the most recently set value");
    }

    /**
     * Ensures that mutable objects are stored by reference, not copied.
     */
    @Test
    void setNestedComplexProperty_storesMutableCollectionReference() {
        // given
        ImplicitModelDataForComplexProperty modelData = freshModelData();
        List<String> mutableList = new ArrayList<>();
        // when: set the mutable list and then modify it
        modelData.setNestedComplexProperty(mutableList);
        mutableList.add("newElement");
        // then: the getter should reflect the modification, proving the reference is stored
        @SuppressWarnings("unchecked")
        List<String> retrieved = (List<String>) modelData.getNestedComplexProperty();
        assertSame(mutableList, retrieved, "Getter should return the same mutable list instance");
        assertEquals(1, retrieved.size(), "List should contain the element added after setting");
        assertEquals("newElement", retrieved.get(0));
    }

    /**
     * Checks that the setter can store a self‑reference without any special handling.
     */
    @Test
    void setNestedComplexProperty_allowsSelfReference() {
        // given
        ImplicitModelDataForComplexProperty modelData = freshModelData();
        // when: set the property to the instance itself
        modelData.setNestedComplexProperty(modelData);
        // then: getter returns the same instance (self‑reference)
        assertSame(modelData, modelData.getNestedComplexProperty(), "Getter should return the same ImplicitModelDataForComplexProperty instance when set to itself");
    }
}