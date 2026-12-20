package ch.qos.logback.core.joran.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

public class PropertySetter_getClassNameViaImplicitRules_10_SBTest {

    @Test
    public void testGetClassNameViaImplicitRules() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // mock the Context – PropertySetter only stores it, we never use it here
        Context mockContext = mock(Context.class);

        // mock the BeanDescriptionCache required by the current constructor signature
        BeanDescriptionCache mockCache = mock(BeanDescriptionCache.class);

        // create the PropertySetter instance with the mocked cache and context
        PropertySetter setter = new PropertySetter(mockCache, mockContext);

        // mock the AggregationAssessor that PropertySetter delegates to
        Class<?> aggregationAssessorClass = Class.forName("ch.qos.logback.core.joran.util.AggregationAssessor");
        Object mockAssessor = mock(aggregationAssessorClass);

        // test data
        String testName = "myComponent";
        AggregationType testAggType = null; // the concrete value is irrelevant for this test
        DefaultNestedComponentRegistry mockRegistry = mock(DefaultNestedComponentRegistry.class);

        // stub the method getClassNameViaImplicitRules to return String.class
        // using Mockito's doReturn/when syntax because the method is not part of an interface
        doReturn(String.class)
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
        verify(mockAssessor, times(1))
                .getClassNameViaImplicitRules(testName, testAggType, mockRegistry);
    }
}
