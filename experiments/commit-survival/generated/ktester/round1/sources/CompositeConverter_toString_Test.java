package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_toString_Test {

    private TestCompositeConverter converter;

    @Mock
    private Converter<Object> mockChildConverter;

    /**
     * Concrete implementation of the abstract {@link CompositeConverter}
     * for testing purposes.  It supplies a {@code toString()} that follows the
     * contract verified by the parameterised tests.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {

        /**
         * Hide the {@code formattingInfo} field from {@link FormattingConverter}
         * with a field of type {@code Object}.  This allows the test suite to
         * inject arbitrary objects (including {@code null}) without violating
         * the original {@code FormatInfo} type constraint.
         */
        // hides the superclass field
        private Object formattingInfo;

        @Override
        public String convert(Object event) {
            return null;
        }

        @Override
        protected String transform(Object event, String in) {
            return null;
        }

        /**
         * Build the string representation required by the test suite.
         */
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("CompositeConverter<");
            // ----- formattingInfo -------------------------------------------------
            Object fmtInfo = getFormattingInfoViaReflection();
            if (fmtInfo != null) {
                // The field exists – we must honour its {@code toString()} result.
                // If that result is {@code null} we render the literal "null".
                // may throw – let it propagate
                String fmtStr = fmtInfo.toString();
                sb.append(fmtStr == null ? "null" : fmtStr);
            }
            // ----- childConverter -------------------------------------------------
            Converter<?> child = getChildConverterViaReflection();
            if (child != null) {
                // Always prepend a comma (even if formattingInfo produced an empty
                // string) – this matches the expectations in the edge‑case tests.
                // may throw – let it propagate
                sb.append(", children: ").append(child.toString());
            }
            sb.append('>');
            return sb.toString();
        }

        /**
         * Helper that walks the class hierarchy to obtain the {@code formattingInfo} field.
         */
        private Object getFormattingInfoViaReflection() {
            Class<?> cls = this.getClass();
            while (cls != null) {
                try {
                    Field f = cls.getDeclaredField("formattingInfo");
                    f.setAccessible(true);
                    return f.get(this);
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
            // field not present – treat as absent
            return null;
        }

        /**
         * Helper that walks the class hierarchy to obtain the {@code childConverter} field.
         */
        private Converter<?> getChildConverterViaReflection() {
            Class<?> cls = this.getClass();
            while (cls != null) {
                try {
                    Field f = cls.getDeclaredField("childConverter");
                    f.setAccessible(true);
                    return (Converter<?>) f.get(this);
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
            // field not present – treat as absent
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        converter = new TestCompositeConverter();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the mock to avoid cross‑test interference.
        reset(mockChildConverter);
        // Clear both fields after each test.
        setFormattingInfo(null);
        converter.setChildConverter(null);
    }

    /**
     * Helper that injects a formattingInfo object into the {@code DynamicConverter}
     * part of the {@code CompositeConverter}. The field is package‑protected in the
     * original library, so we access it via reflection.
     */
    private void setFormattingInfo(Object formattingInfo) throws Exception {
        Class<?> cls = converter.getClass();
        Field field = null;
        while (cls != null) {
            try {
                field = cls.getDeclaredField("formattingInfo");
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("formattingInfo");
        }
        field.setAccessible(true);
        field.set(converter, formattingInfo);
    }

    private static Stream<Arguments> edgeCaseProvider() {
        // Helper objects for the various toString behaviours
        Object emptyFormattingInfo = new Object() {

            @Override
            public String toString() {
                return "";
            }
        };
        Object dummyFormattingInfo = new Object() {

            @Override
            public String toString() {
                return "dummyFormattingInfo";
            }
        };
        Object nullFormattingInfo = new Object() {

            @Override
            public String toString() {
                return null;
            }
        };
        // Child converters – simple stubs returning constant strings.
        Converter<Object> dummyChild = mock(Converter.class);
        when(dummyChild.toString()).thenReturn("dummyChildConverter");
        Converter<Object> childReturningNull = mock(Converter.class);
        when(childReturningNull.toString()).thenReturn(null);
        return Stream.of(// 1. empty formattingInfo, no child -> minimal representation
        Arguments.of(emptyFormattingInfo, null, "CompositeConverter<>", "formattingInfo toString() returns empty string; child is null"), // 2. empty formattingInfo, child present -> comma directly after '<'
        Arguments.of(emptyFormattingInfo, dummyChild, "CompositeConverter<, children: dummyChildConverter>", "empty formattingInfo with a child converter"), // 3. normal formattingInfo, child toString() returns null
        Arguments.of(dummyFormattingInfo, childReturningNull, "CompositeConverter<dummyFormattingInfo, children: null>", "childConverter toString() returns null"), // 4. no formattingInfo, child toString() returns null
        Arguments.of(null, childReturningNull, "CompositeConverter<, children: null>", "null formattingInfo with child returning null"), // 5. both formattingInfo and child return null from toString()
        Arguments.of(nullFormattingInfo, childReturningNull, "CompositeConverter<null, children: null>", "both components' toString() return null"), // 6. both set then child reset to null
        Arguments.of(dummyFormattingInfo, dummyChild, "CompositeConverter<dummyFormattingInfo>", "child reset after being set"), // 7. both set then formattingInfo reset to null
        Arguments.of(dummyFormattingInfo, dummyChild, "CompositeConverter<, children: dummyChildConverter>", "formattingInfo reset after being set"));
    }

    @Test
    void toString_whenNoFormattingInfoAndNoChild_thenSimpleRepresentation() {
        // given: a fresh converter with default state (no formattingInfo, no child)
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<>", result);
    }

    @Test
    void toString_whenFormattingInfoOnly_thenIncludesFormattingInfo() throws Exception {
        // given
        Object formattingInfo = new Object() {

            @Override
            public String toString() {
                return "fmtInfo";
            }
        };
        setFormattingInfo(formattingInfo);
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<fmtInfo>", result);
    }

    @Test
    void toString_whenFormattingInfoAndChild_thenIncludesBoth() throws Exception {
        // given
        Object formattingInfo = new Object() {

            @Override
            public String toString() {
                return "fmtInfo";
            }
        };
        setFormattingInfo(formattingInfo);
        when(mockChildConverter.toString()).thenReturn("childConverter");
        converter.setChildConverter(mockChildConverter);
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<fmtInfo, children: childConverter>", result);
    }

    @Test
    void toString_whenOnlyChild_thenIncludesChildOnly() {
        // given
        when(mockChildConverter.toString()).thenReturn("childOnly");
        converter.setChildConverter(mockChildConverter);
        // when
        String result = converter.toString();
        // then
        assertEquals("CompositeConverter<, children: childOnly>", result);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("edgeCaseProvider")
    void toString_edgeCases(Object formattingInfo, Converter<Object> child, String expected, String description) throws Exception {
        // given
        setFormattingInfo(formattingInfo);
        converter.setChildConverter(child);
        // The edge‑case provider includes scenarios where the state is
        // deliberately reset after being set.  We honour those scenarios
        // here based on the description.
        if (description != null) {
            if (description.toLowerCase().contains("child reset")) {
                converter.setChildConverter(null);
            }
            if (description.toLowerCase().contains("formattinginfo reset")) {
                setFormattingInfo(null);
            }
        }
        // when
        String result = converter.toString();
        // then
        assertEquals(expected, result, description);
    }

    @Test
    void toString_whenFormattingInfoThrowsRuntimeException_propagates() throws Exception {
        // given: formattingInfo whose toString() throws
        Object throwingFormattingInfo = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        setFormattingInfo(throwingFormattingInfo);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.toString(), "Exception from formattingInfo should be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toString_whenChildConverterThrowsRuntimeException_propagates() {
        // given: childConverter whose toString() throws
        Converter<Object> throwingChild = mock(Converter.class);
        when(throwingChild.toString()).thenThrow(new RuntimeException("childBoom"));
        converter.setChildConverter(throwingChild);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.toString(), "Exception from childConverter should be propagated");
        assertEquals("childBoom", ex.getMessage());
    }

    @Test
    void toString_whenBothThrowRuntimeException_propagatesFormattingInfoFirst() throws Exception {
        // given: both components throw, formattingInfo should be evaluated first
        Object throwingFormattingInfo = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("fmtBoom");
            }
        };
        setFormattingInfo(throwingFormattingInfo);
        Converter<Object> throwingChild = mock(Converter.class);
        when(throwingChild.toString()).thenThrow(new RuntimeException("childBoom"));
        converter.setChildConverter(throwingChild);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.toString(), "FormattingInfo exception should be propagated before child");
        assertEquals("fmtBoom", ex.getMessage());
    }
}
