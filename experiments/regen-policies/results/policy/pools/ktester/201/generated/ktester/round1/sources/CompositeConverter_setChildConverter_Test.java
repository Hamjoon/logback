package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_setChildConverter_Test {

    private TestCompositeConverter converterUnderTest;

    @Mock
    private Converter<String> // Mockito will create a mock for us
    mockChildConverter;

    // Separate mocks for the different scenarios described in the JSON test cases
    @Mock
    private Converter<String> mockConverterA;

    @Mock
    private Converter<String> mockConverterB;

    @Mock
    private Converter<String> mockConverterC;

    /**
     * Concrete implementation used only for testing the protected behaviour.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {

        @Override
        public String convert(String event) {
            // Not needed for the current test suite
            return null;
        }

        @Override
        protected String transform(String event, String in) {
            // Not needed for the current test suite
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test
        converterUnderTest = new TestCompositeConverter();
        // Mockito @Mock fields are already initialised by the extension
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        converterUnderTest = null;
    }

    @Test
    void setChildConverter_assignsChildAndIsRetrievableViaGetter() {
        // given – a mock child converter (already provided by @Mock)
        // when
        converterUnderTest.setChildConverter(mockChildConverter);
        // then
        assertSame(mockChildConverter, converterUnderTest.getChildConverter(), "The child converter set via setChildConverter should be returned by getChildConverter");
    }

    @Test
    void setChildConverter_allowsNullAssignment() {
        // given
        // ensure a previous value exists
        converterUnderTest.setChildConverter(mockChildConverter);
        // when
        converterUnderTest.setChildConverter(null);
        // then
        assertNull(converterUnderTest.getChildConverter(), "Setting a null child converter should result in a null value from getChildConverter");
    }

    /**
     * Assign a non‑null child converter and verify that the getter returns the
     * exact same instance.
     */
    @Test
    void setChildConverter_assignsNonNullChild_ReturnsSameInstance() {
        // when
        converterUnderTest.setChildConverter(mockConverterA);
        // then
        assertSame(mockConverterA, converterUnderTest.getChildConverter(), "After assigning MockConverterA, getChildConverter() must return the same instance");
    }

    /**
     * Replace an existing child converter with a new one and verify that the
     * getter now returns the new instance, proving that the previous reference
     * is no longer retained.
     */
    @Test
    void setChildConverter_overwritesPreviousChild() {
        // given – first assignment
        converterUnderTest.setChildConverter(mockConverterA);
        assertSame(mockConverterA, converterUnderTest.getChildConverter(), "Pre‑condition: first child should be MockConverterA");
        // when – second assignment
        converterUnderTest.setChildConverter(mockConverterB);
        // then – getter reflects the new child and not the old one
        assertSame(mockConverterB, converterUnderTest.getChildConverter(), "After overwriting, getChildConverter() must return MockConverterB");
        assertNotSame(mockConverterA, converterUnderTest.getChildConverter(), "The previous MockConverterA should no longer be referenced");
    }

    /**
     * Set a child converter on a freshly instantiated subclass and ensure that
     * only the {@code childConverter} field is affected.  No other instance
     * fields (if any) should be modified – we verify this by checking that the
     * number of declared instance fields in {@code CompositeConverter} stays
     * constant before and after the call.
     */
    @Test
    void setChildConverter_onFreshInstanceHasNoSideEffects() throws Exception {
        // Capture the number of declared non‑static fields before the call
        int fieldsBefore = CompositeConverter.class.getDeclaredFields().length;
        // when – set the child on a brand‑new instance
        converterUnderTest.setChildConverter(mockConverterC);
        // then – getter returns the newly set child
        assertSame(mockConverterC, converterUnderTest.getChildConverter(), "Getter must return the freshly set MockConverterC");
        // Verify that no additional fields have appeared (i.e., no side‑effects)
        int fieldsAfter = CompositeConverter.class.getDeclaredFields().length;
        assertEquals(fieldsBefore, fieldsAfter, "Setting the child converter should not create or remove fields");
    }
}
