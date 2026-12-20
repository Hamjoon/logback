package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElseAction_buildCurrentModel_Test {

    private ElseAction elseAction;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        elseAction = new ElseAction();
    }

    /**
     * Provides a matrix of arguments that exercise the method with different
     * combinations of {@code interpretationContext}, {@code name} and {@code attributes}.
     *
     * <p>All cases expect a non‑null {@link ElseModel} instance.</p>
     */
    private static Stream<Arguments> buildCurrentModelArguments() {
        // a very long string to mimic the huge input
        String longString = "a".repeat(2000);
        // Create reusable mock objects for the non‑null cases
        SaxEventInterpretationContext mockInterpretationContext = mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = mock(Attributes.class);
        return Stream.of(// All arguments null
        arguments(null, null, null, "All arguments null"), // All arguments non‑null, typical values
        arguments(mockInterpretationContext, "else", mockAttributes, "Typical non‑null arguments"), // Mixed null and non‑null
        arguments(mockInterpretationContext, "anyString", null, "Attributes null"), arguments(null, "else", mockAttributes, "InterpretationContext null"), // Empty string name
        arguments(mockInterpretationContext, "", mockAttributes, "Empty name string"), // Whitespace‑only name
        arguments(mockInterpretationContext, "   ", mockAttributes, "Whitespace‑only name"), // Unicode characters in name
        arguments(mockInterpretationContext, "éßΩ", mockAttributes, "Unicode characters in name"), // Very long name string
        arguments(mockInterpretationContext, longString, mockAttributes, "Very long name string"));
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("buildCurrentModelArguments")
    void buildCurrentModel_returnsElseModelInstance(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes, String description) {
        // WHEN: invoke the method under test with the supplied arguments
        Model result = elseAction.buildCurrentModel(interpretationContext, name, attributes);
        // THEN: a non‑null ElseModel instance must be returned
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof ElseModel, "The returned model should be an instance of ElseModel");
    }
}
