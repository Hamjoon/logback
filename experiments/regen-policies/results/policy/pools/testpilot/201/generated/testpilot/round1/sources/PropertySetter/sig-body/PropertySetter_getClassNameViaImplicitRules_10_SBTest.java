package ch.qos.logback.core.joran.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertySetter_getClassNameViaImplicitRules_10_SBTest {

    // a simple dummy target object – its type is irrelevant for this test
    static class DummyTarget {}

    @Test
    public void testGetClassNameViaImplicitRules() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // mock the Context – PropertySetter only stores it, we never use it here
        Context mockContext = Mockito.mock(Context.class);

        // create the PropertySetter instance with a dummy target
        PropertySetter setter = new PropertySetter(new DummyTarget(), mockContext);

        // mock the AggregationAssessor that PropertySetter delegates to
        // the concrete class lives in the same package, so we can refer to it directly
        Class<?> aggregationAssessorClass = Class.forName("ch.qos.logback.core.joran.util.AggregationAssessor");
        Object mockAssessor = Mockito.mock(aggregationAssessorClass);

        // stub the method getClassNameViaImplicitRules to return String.class for our test data
        String testName = "myComponent";
        AggregationType testAggType = AggregationType.AS_ELEMENT;
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);
        Mockito.when(
                aggregationAssessorClass
                        .getMethod("getClassNameViaImplicitRules", String.class, AggregationType.class,
                                DefaultNestedComponentRegistry.class)
                        .invoke(mockAssessor, testName, testAggType, mockRegistry)
        ).thenReturn(String.class); // this line is only to keep the compiler happy; actual stubbing is below

        // Use Mockito's when/thenReturn on the mock via reflection because the method is not part of an interface
        Mockito.doReturn(String.class)
                .when(mockAssessor)
                .getClassNameViaImplicitRules(testName, testAggType, mockRegistry);

        // inject the mock into the private final field `aggregationAssessor` of PropertySetter
        Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        aggField.setAccessible(true);
        aggField.set(setter, mockAssessor);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        Class<?> result = setter.getClassNameViaImplicitRules(testName, testAggType, mockRegistry);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // the returned class must be the one we stubbed
        assertThat(result, is(String.class));

        // verify that the mock assessor was called exactly once with the same arguments
        Mockito.verify(mockAssessor, Mockito.times(1))
                .getClassNameViaImplicitRules(testName, testAggType, mockRegistry);
    }
}
