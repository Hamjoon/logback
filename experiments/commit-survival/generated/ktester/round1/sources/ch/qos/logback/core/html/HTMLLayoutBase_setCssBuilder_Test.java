package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.mockito.Mockito;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.junit.jupiter.params.provider.Arguments.of;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_setCssBuilder_Test {

    private TestHTMLLayoutBase layout;

    @Mock
    private CssBuilder // Mockito will create a mock instance
    mockCssBuilder;

    /**
     * Simple concrete implementation of the abstract {@link HTMLLayoutBase}.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        @Override
        public String doLayout(Object event) {
            // For testing purposes we do not need any real layout logic.
            return "";
        }
    }

    /**
     * A trivial implementation of the {@link CssBuilder} interface used to verify polymorphic assignment.
     */
    private static class CustomCssBuilder implements CssBuilder {

        // No additional behaviour – the class exists solely for type checking.
        @Override
        public void addCss(StringBuilder sb) {
            // No‑op implementation for testing purposes.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        layout = null;
    }

    private static Stream<Arguments> basicAssignmentProvider() {
        CssBuilder first = Mockito.mock(CssBuilder.class);
        CssBuilder second = Mockito.mock(CssBuilder.class);
        return Stream.of(// non‑null assignment
        Arguments.of("non‑null assignment", new CssBuilder[] { first }, first), // null assignment
        Arguments.of("null assignment", new CssBuilder[] { null }, null), // second overwrites first
        Arguments.of("second overwrites first", new CssBuilder[] { first, second }, second));
    }

    @Test
    void setCssBuilder_assignsBuilderCorrectly() {
        layout.setCssBuilder(mockCssBuilder);
        assertSame(mockCssBuilder, layout.getCssBuilder(), "The CssBuilder set via setCssBuilder should be returned unchanged by getCssBuilder");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicAssignmentProvider")
    void setCssBuilder_basicAssignment(String description, CssBuilder[] assignments, CssBuilder expected) {
        for (CssBuilder cb : assignments) {
            layout.setCssBuilder(cb);
        }
        assertSame(expected, layout.getCssBuilder(), () -> "After " + description + " the stored CssBuilder should match the expected instance.");
    }

    @Test
    void setCssBuilder_idempotentAssignment() {
        CssBuilder builder = Mockito.mock(CssBuilder.class);
        layout.setCssBuilder(builder);
        layout.setCssBuilder(builder);
        assertSame(builder, layout.getCssBuilder(), "Calling setCssBuilder twice with the identical instance should not change the stored reference.");
    }

    @Test
    void setCssBuilder_otherConfigurationChangesDoNotAffectBuilder() {
        CssBuilder css = Mockito.mock(CssBuilder.class);
        layout.setCssBuilder(css);
        layout.setTitle("Custom Title");
        layout.setPattern("%msg");
        assertSame(css, layout.getCssBuilder(), "Other setters (setTitle, setPattern) must not modify the stored CssBuilder.");
    }

    @Test
    void setCssBuilder_acceptsSubclassInstance() {
        CustomCssBuilder custom = new CustomCssBuilder();
        layout.setCssBuilder(custom);
        assertSame(custom, layout.getCssBuilder(), "A subclass of CssBuilder should be stored and returned unchanged.");
    }

    @Test
    void setCssBuilder_nullThenNonNullTransition() {
        layout.setCssBuilder(null);
        assertNull(layout.getCssBuilder(), "Initial assignment of null should result in a null getter.");
        CssBuilder later = Mockito.mock(CssBuilder.class);
        layout.setCssBuilder(later);
        assertSame(later, layout.getCssBuilder(), "A non‑null assignment after a null should replace the stored value.");
    }

    @Test
    void setCssBuilder_multipleRapidReassignments() {
        CssBuilder b1 = Mockito.mock(CssBuilder.class);
        CssBuilder b2 = Mockito.mock(CssBuilder.class);
        CssBuilder b3 = Mockito.mock(CssBuilder.class);
        layout.setCssBuilder(b1);
        layout.setCssBuilder(b2);
        layout.setCssBuilder(b3);
        assertSame(b3, layout.getCssBuilder(), "After several rapid reassignments, the most recent CssBuilder should be retained.");
    }

    @Test
    void setCssBuilder_assignmentOfMockObject() {
        layout.setCssBuilder(mockCssBuilder);
        assertSame(mockCssBuilder, layout.getCssBuilder(), "The method must store and return the mock CssBuilder without invoking any of its behavior.");
    }
}
