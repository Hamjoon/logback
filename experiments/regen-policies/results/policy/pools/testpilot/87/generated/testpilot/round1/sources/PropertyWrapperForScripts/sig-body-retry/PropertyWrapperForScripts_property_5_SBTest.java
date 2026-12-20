package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#property(String)}.
 */
public class PropertyWrapperForScripts_property_5_SBTest {

    @Test
    public void testProperty() {
        // arrange – create mock containers
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // the class under test – use the no‑arg constructor and inject the containers
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setLocalPropertyContainer(local);
        wrapper.setContextPropertyContainer(context);

        // mock the static OptionHelper.propertyLookup method
        try (MockedStatic<OptionHelper> mockedOptionHelper = Mockito.mockStatic(OptionHelper.class)) {
            // case 1: the lookup returns a non‑null value
            mockedOptionHelper.when(() -> OptionHelper.propertyLookup("existingKey", local, context))
                             .thenReturn("foundValue");

            // case 2: the lookup returns null (property not found)
            mockedOptionHelper.when(() -> OptionHelper.propertyLookup("missingKey", local, context))
                             .thenReturn(null);

            // act & assert – existing key
            String resultExisting = wrapper.property("existingKey");
            assertEquals("foundValue", resultExisting);

            // act & assert – missing key
            String resultMissing = wrapper.property("missingKey");
            assertEquals("", resultMissing);

            // verify that the static method was called with the expected arguments
            mockedOptionHelper.verify(() -> OptionHelper.propertyLookup("existingKey", local, context));
            mockedOptionHelper.verify(() -> OptionHelper.propertyLookup("missingKey", local, context));
        }
    }
}
