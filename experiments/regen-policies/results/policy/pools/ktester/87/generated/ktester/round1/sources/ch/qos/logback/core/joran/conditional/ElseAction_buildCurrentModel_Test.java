package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ElseAction_buildCurrentModel_Test {

    private ElseAction elseAction;

    @Mock
    private SaxEventInterpretationContext interpretationContext;

    @Mock
    private Attributes attributes;

    @BeforeEach
    void setupBeforeEach() {
        // ElseAction has a public no‑arg constructor (inherited from BaseModelAction).
        elseAction = new ElseAction();
    }

    @Test
    void buildCurrentModel_returnsElseModelInstance() {
        // GIVEN
        // the name is irrelevant for the current implementation
        String elementName = "else";
        // WHEN
        Model result = elseAction.buildCurrentModel(interpretationContext, elementName, attributes);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof ElseModel, "The returned model should be an instance of ElseModel");
    }

    /**
     * Verify that the method always returns a non‑null {@link ElseModel} instance,
     * regardless of the element name supplied.
     */
    @ParameterizedTest
    @ValueSource(strings = { "else", "ELSE", "ElseAction", "anyName" })
    @NullAndEmptySource
    void buildCurrentModel_returnsElseModelInstance_forVariousNames(String elementName) {
        // GIVEN
        // elementName may be null or empty – the implementation does not use it.
        // WHEN
        Model result = elseAction.buildCurrentModel(interpretationContext, elementName, attributes);
        // THEN
        assertNotNull(result, "The returned model should never be null");
        assertTrue(result instanceof ElseModel, "The returned model should be an instance of ElseModel");
    }

    /**
     * Ensure that each call produces a distinct object (no hidden caching).
     */
    @Test
    void buildCurrentModel_returnsNewInstanceOnEachCall() {
        // GIVEN
        String elementName = "else";
        // WHEN
        Model first = elseAction.buildCurrentModel(interpretationContext, elementName, attributes);
        Model second = elseAction.buildCurrentModel(interpretationContext, elementName, attributes);
        // THEN
        assertNotSame(first, second, "Two consecutive calls should return different ElseModel instances");
    }

    /**
     * The method does not depend on the {@link Attributes} argument.
     * Passing {@code null} should still yield a proper {@link ElseModel}.
     */
    @Test
    void buildCurrentModel_handlesNullAttributesGracefully() {
        // GIVEN
        String elementName = "else";
        // WHEN
        Model result = elseAction.buildCurrentModel(interpretationContext, elementName, null);
        // THEN
        assertNotNull(result, "Result should not be null even when attributes are null");
        assertTrue(result instanceof ElseModel, "Result should be an instance of ElseModel when attributes are null");
    }

    /**
     * The method does not depend on the {@link SaxEventInterpretationContext} argument.
     * Passing {@code null} should still produce a valid {@link ElseModel}.
     */
    @Test
    void buildCurrentModel_handlesNullInterpretationContextGracefully() {
        // GIVEN
        String elementName = "else";
        // WHEN
        Model result = elseAction.buildCurrentModel(null, elementName, attributes);
        // THEN
        assertNotNull(result, "Result should not be null even when interpretationContext is null");
        assertTrue(result instanceof ElseModel, "Result should be an instance of ElseModel when interpretationContext is null");
    }
}
