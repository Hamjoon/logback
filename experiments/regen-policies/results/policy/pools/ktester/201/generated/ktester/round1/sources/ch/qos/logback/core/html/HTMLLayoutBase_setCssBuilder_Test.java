package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_setCssBuilder_Test {

    /**
     * The layout instance under test – a concrete anonymous subclass of the abstract class.
     */
    private HTMLLayoutBase<Object> layout;

    /**
     * Mocked CssBuilder used to verify the setter/getter behaviour.
     */
    @Mock
    private CssBuilder cssBuilderMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of HTMLLayoutBase.
        layout = new HTMLLayoutBase<Object>() {

            @Override
            protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                // The method is not used by setCssBuilder, so an empty map is sufficient.
                return Collections.emptyMap();
            }

            @Override
            public String doLayout(Object event) {
                // For the purpose of these tests the actual layout is irrelevant.
                return "";
            }
        };
        // Mockito will initialise the @Mock field (cssBuilderMock) automatically.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test contamination.
        layout = null;
        cssBuilderMock = null;
    }

    /**
     * Provides a set of scenarios for {@code setCssBuilder}.
     *
     * <ul>
     *   <li>non‑null builder – ensure it is stored</li>
     *   <li>null builder – ensure the field becomes {@code null}</li>
     *   <li>second builder replaces the first</li>
     *   <li>setting the same builder twice leaves the reference unchanged</li>
     * </ul>
     */
    private static Stream<Arguments> cssBuilderScenarios() {
        // first distinct instance (mock)
        CssBuilder firstBuilder = mock(CssBuilder.class);
        // second distinct instance (mock)
        CssBuilder secondBuilder = mock(CssBuilder.class);
        return Stream.of(// 1. Set a non‑null builder once
        Arguments.of("set non‑null builder", new CssBuilder[] { firstBuilder }, firstBuilder), // 2. Set null (clears the field)
        Arguments.of("set null builder", new CssBuilder[] { null }, null), // 3. Set a builder, then replace it with another
        Arguments.of("replace with second builder", new CssBuilder[] { firstBuilder, secondBuilder }, secondBuilder), // 4. Set the same builder twice – reference should stay the same
        Arguments.of("set same builder twice", new CssBuilder[] { firstBuilder, firstBuilder }, firstBuilder));
    }

    @Test
    void setCssBuilder_assignsGivenBuilder() {
        // GIVEN – a mock CssBuilder (already prepared by @Mock)
        // WHEN
        layout.setCssBuilder(cssBuilderMock);
        // THEN
        assertSame(cssBuilderMock, layout.getCssBuilder(), "The CssBuilder set via setCssBuilder should be returned by getCssBuilder");
    }

    @Test
    void setCssBuilder_allowsNull() {
        // GIVEN – layout already instantiated
        // WHEN
        layout.setCssBuilder(null);
        // THEN
        assertNull(layout.getCssBuilder(), "Setting a null CssBuilder should result in a null value from getCssBuilder");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cssBuilderScenarios")
    void setCssBuilder_variousScenarios(String description, CssBuilder[] calls, CssBuilder expected) {
        // Apply each call in order; a {@code null} element means a null argument.
        for (CssBuilder cb : calls) {
            layout.setCssBuilder(cb);
        }
        // Verify that the final stored reference matches the expectation.
        assertSame(expected, layout.getCssBuilder(), () -> "Scenario '" + description + "' failed: expected " + (expected == null ? "null" : expected) + " but got " + layout.getCssBuilder());
    }
}
