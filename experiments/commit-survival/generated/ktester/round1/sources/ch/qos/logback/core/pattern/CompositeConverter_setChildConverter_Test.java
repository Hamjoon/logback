package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_setChildConverter_Test {

    private TestCompositeConverter converterUnderTest;

    /**
     * Simple concrete subclass of {@link CompositeConverter} used for testing.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {

        @Override
        protected String transform(String event, String in) {
            // No transformation needed for the test
            return in;
        }

        @Override
        public String convert(String event) {
            // Delegate to child if present, otherwise return null
            return (childConverter != null) ? childConverter.convert(event) : null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converterUnderTest = new TestCompositeConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references to help GC (not strictly required)
        converterUnderTest = null;
    }

    @Test
    void setChildConverter_assignsProvidedConverter() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Converter<String> mockChild = mock(Converter.class);
        when(mockChild.convert(anyString())).thenReturn("mocked");
        // WHEN
        converterUnderTest.setChildConverter(mockChild);
        // THEN
        assertSame(mockChild, converterUnderTest.getChildConverter(), "The child converter should be the same instance that was set");
        // Additionally verify that the converter delegates correctly
        String result = converterUnderTest.convert("anyEvent");
        assertEquals("mocked", result, "convert should delegate to the child converter");
        verify(mockChild, times(1)).convert("anyEvent");
    }

    @Test
    void setChildConverter_allowsNull() {
        // GIVEN
        // Initially set a non‑null child to ensure the field can be cleared
        @SuppressWarnings("unchecked")
        Converter<String> initialChild = mock(Converter.class);
        converterUnderTest.setChildConverter(initialChild);
        assertNotNull(converterUnderTest.getChildConverter(), "Pre‑condition: child converter should be non‑null before setting null");
        // WHEN
        converterUnderTest.setChildConverter(null);
        // THEN
        assertNull(converterUnderTest.getChildConverter(), "Setting a null child converter should result in a null reference");
        // Ensure that convert now returns null (no delegation)
        assertNull(converterUnderTest.convert("event"), "convert should return null when no child converter is present");
    }

    /**
     * Group: “setChildConverter - default state”.
     * Verify that a freshly instantiated CompositeConverter has no child converter.
     */
    @Test
    void defaultState_childConverterIsNullInitially() {
        assertNull(converterUnderTest.getChildConverter(), "A newly created CompositeConverter must have a null childConverter");
    }

    /**
     * Group: “setChildConverter - basic functionality”.
     * Parameterized test that covers:
     * <ul>
     *   <li>non‑null child assignment</li>
     *   <li>null assignment (clearing)</li>
     *   <li>replacement of an existing child</li>
     * </ul>
     *
     * @param scenario the scenario to execute
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @EnumSource(BasicScenario.class)
//     void setChildConverter_basicFunctionality(BasicScenario scenario) {
//         switch(scenario) {
//             case NON_NULL:
//                 {
//                     // GIVEN a mock child
//                     @SuppressWarnings("unchecked")
//                     Converter<String> child = mock(Converter.class);
//                     when(child.convert(anyString())).thenReturn("childResult");
//                     // WHEN setting the child
//                     converterUnderTest.setChildConverter(child);
//                     // THEN the same instance is returned and delegation works
//                     assertSame(child, converterUnderTest.getChildConverter(), "getChildConverter should return the instance that was set");
//                     assertEquals("childResult", converterUnderTest.convert("event"), "convert should delegate to the provided child");
//                     verify(child, times(1)).convert("event");
//                     break;
//                 }
//             case NULL:
//                 {
//                     // GIVEN an initial non‑null child to ensure we can clear it
//                     @SuppressWarnings("unchecked")
//                     Converter<String> initial = mock(Converter.class);
//                     converterUnderTest.setChildConverter(initial);
//                     assertNotNull(converterUnderTest.getChildConverter(), "Pre‑condition: childConverter should be non‑null before clearing");
//                     // WHEN setting null
//                     converterUnderTest.setChildConverter(null);
//                     // THEN the reference is cleared and convert returns null
//                     assertNull(converterUnderTest.getChildConverter(), "After setting null, childConverter must be null");
//                     assertNull(converterUnderTest.convert("event"), "convert should return null when no child converter is present");
//                     break;
//                 }
//             case REPLACE:
//                 {
//                     // GIVEN two distinct mock converters
//                     @SuppressWarnings("unchecked")
//                     Converter<String> first = mock(Converter.class);
//                     @SuppressWarnings("unchecked")
//                     Converter<String> second = mock(Converter.class);
//                     when(second.convert(anyString())).thenReturn("secondResult");
//                     // WHEN setting the first, then the second
//                     converterUnderTest.setChildConverter(first);
//                     converterUnderTest.setChildConverter(second);
//                     // THEN the second one is the active child
//                     assertSame(second, converterUnderTest.getChildConverter(), "The last set childConverter should be returned by getChildConverter");
//                     assertEquals("secondResult", converterUnderTest.convert("event"), "convert should delegate to the most recently set child");
//                     verify(second, times(1)).convert("event");
//                     // Ensure the first child is no longer used
//                     verify(first, never()).convert(anyString());
//                     break;
//                 }
//             default:
//                 fail("Unhandled scenario: " + scenario);
//         }
//     }
}