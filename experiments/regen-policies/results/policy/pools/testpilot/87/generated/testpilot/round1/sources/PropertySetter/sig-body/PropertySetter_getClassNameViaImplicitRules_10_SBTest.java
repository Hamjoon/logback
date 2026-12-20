package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class PropertySetter_getClassNameViaImplicitRules_10_SBTest {

    @Test
    public void testGetClassNameViaImplicitRules() throws Exception {
        // Arrange ------------------------------------------------------------
        // dummy target object for PropertySetter
        Object dummyTarget = new Object();

        // mock Context (required by PropertySetter ctor)
        Context mockContext = mock(Context.class);

        // create the PropertySetter instance
        PropertySetter propertySetter = new PropertySetter(dummyTarget, mockContext);

        // mock the AggregationAssessor that PropertySetter delegates to
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);

        // inject the mock into the private field 'aggregationAssessor'
        Field assessorField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        assessorField.setAccessible(true);
        assessorField.set(propertySetter, mockAssessor);

        // mock registry argument
        DefaultNestedComponentRegistry mockRegistry = mock(DefaultNestedComponentRegistry.class);

        // define expected arguments and return value
        String name = "myComponent";
        AggregationType aggregationType = AggregationType.AS_ELEMENT;
        Class<?> expectedClass = String.class;

        when(mockAssessor.getClassNameViaImplicitRules(name, aggregationType, mockRegistry))
                .thenReturn(expectedClass);

        // Act ----------------------------------------------------------------
        Class<?> actualClass = propertySetter.getClassNameViaImplicitRules(name, aggregationType, mockRegistry);

        // Assert -------------------------------------------------------------
        assertEquals("The returned class should be the one supplied by the mock assessor",
                expectedClass, actualClass);

        // Verify that the mock assessor was called exactly once with the same arguments
        verify(mockAssessor, times(1))
                .getClassNameViaImplicitRules(name, aggregationType, mockRegistry);
        verifyNoMoreInteractions(mockAssessor);
    }
}
