package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getPresentationFooter_Test {

    /**
     * Instance of a concrete subclass used for testing.
     */
    private HTMLLayoutBase<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract class.
        layout = new HTMLLayoutBase<Object>() {

            @Override
            protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                // The base class does not use this map for getPresentationFooter(),
                // so an empty map is sufficient.
                return new HashMap<>();
            }

            @Override
            public String doLayout(Object event) {
                // The layout's doLayout method is not relevant for the footer tests.
                // Provide a simple implementation that returns an empty string.
                return "";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to help GC; not strictly necessary but keeps the pattern consistent.
        layout = null;
    }

    /**
     * Supplies all scenarios required by the JSON test cases.
     *
     * <ul>
     *   <li>Default state (no mutation).</li>
     *   <li>After calling {@code start()} – may initialise internal state.</li>
     *   <li>After setting a custom pattern via {@code setPattern(...)}.</li>
     *   <li>After changing the title via {@code setTitle(...)}.</li>
     *   <li>After manually modifying the {@code counter} field.</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideFooterScenarios() {
        return Stream.of(// 1. Default implementation – no extra setup.
        org.junit.jupiter.params.provider.Arguments.of("Default state: getPresentationFooter should return the closing </table> tag.", (Consumer<HTMLLayoutBase<Object>>) layout -> {
        }, "</table>"), // 2. After calling start().
        org.junit.jupiter.params.provider.Arguments.of("After start(): footer must still be the closing </table> tag.", (Consumer<HTMLLayoutBase<Object>>) HTMLLayoutBase::start, "</table>"), // 3. After setting a custom pattern.
        org.junit.jupiter.params.provider.Arguments.of("After setPattern(...): footer must remain unchanged.", (Consumer<HTMLLayoutBase<Object>>) layout -> layout.setPattern("%msg%n"), "</table>"), // 4. After changing the title.
        org.junit.jupiter.params.provider.Arguments.of("After setTitle(...): footer must still be the static </table> string.", (Consumer<HTMLLayoutBase<Object>>) layout -> layout.setTitle("Custom Log Title"), "</table>"), // 5. After manually modifying the counter field.
        org.junit.jupiter.params.provider.Arguments.of("After modifying counter field: footer must produce the same output.", (Consumer<HTMLLayoutBase<Object>>) layout -> layout.counter = 9999L, "</table>"));
    }

    @Test
    void getPresentationFooter_returnsClosingTableTag() {
        // When
        String footer = layout.getPresentationFooter();
        // Then
        assertEquals("</table>", footer, "The presentation footer should consist solely of the closing </table> tag.");
    }

    /**
     * Parameterized test that runs the same assertion (footer must be
     * {@code "</table>"} ) under a variety of internal states.
     *
     * @param description short text describing the scenario – used as the
     *                    assertion message.
     * @param setup       a {@link Consumer} that mutates {@code layout}
     *                    according to the scenario.
     * @param expected    the expected footer string.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideFooterScenarios")
    void getPresentationFooter_variousScenarios(String description, Consumer<HTMLLayoutBase<Object>> setup, String expected) {
        // Arrange – apply the scenario‑specific configuration.
        setup.accept(layout);
        // Act – obtain the footer.
        String footer = layout.getPresentationFooter();
        // Assert – the footer must be exactly the closing table tag.
        assertEquals(expected, footer, description);
    }
}
