package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

/**
 * Tests the {@link Compiler#createCompositeConverter(CompositeNode)} method.
 */
public class Compiler_createCompositeConverter_3_STest {

    @Test
    public void testCreateCompositeConverter() {
        // ------------------------------------------------------------
        // Arrange – build a simple CompositeNode that represents a
        //           %replace(%msg){'foo','bar'} pattern.
        // ------------------------------------------------------------
        Compiler compiler = new Compiler();
        compiler.setContext(new ContextBase());

        CompositeNode compositeNode = new CompositeNode();
        // the composite type – "replace" is a built‑in composite converter
        compositeNode.setName("replace");
        // options for the replace composite: the regex and the replacement
        compositeNode.setOptionList(Arrays.asList("foo", "bar"));

        // child node – a literal that would normally be the %msg conversion
        LiteralNode childLiteral = new LiteralNode();
        childLiteral.setLiteral("testMessage");
        compositeNode.addChild(childLiteral);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        CompositeConverter<?> result = compiler.createCompositeConverter(compositeNode);

        // ------------------------------------------------------------
        // Assert – verify the returned converter hierarchy
        // ------------------------------------------------------------
        assertNotNull("CompositeConverter should not be null", result);
        assertThat(result, Matchers.instanceOf(CompositeConverter.class));

        // The composite converter should have a child converter (the literal)
        Converter<?> childConverter = ((CompositeConverter<?>) result).getChildConverter();
        assertNotNull("Child converter should not be null", childConverter);
        assertThat(childConverter, Matchers.instanceOf(LiteralConverter.class));

        // The literal converter must contain the literal we set above
        String literal = ((LiteralConverter) childConverter).getLiteral();
        assertEquals("Literal value should match the one set on the child node",
                "testMessage", literal);
    }
}
