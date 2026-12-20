package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.LiteralNode;
import ch.qos.logback.core.pattern.parser.Compiler;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;

import java.util.Arrays;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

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
        // obtain the default rule registry (contains the "replace" entry)
        PatternLayout dummyLayout = new PatternLayout();
        Map<String, String> ruleRegistry = dummyLayout.getDefaultConverterMap();

        // root node required by the Compiler constructor (its content is irrelevant here)
        CompositeNode rootNode = new CompositeNode("ROOT");

        // create the Compiler with the required constructor arguments
        Compiler compiler = new Compiler(rootNode, ruleRegistry);
        compiler.setContext(new ContextBase());

        // build the composite node we want to test
        CompositeNode compositeNode = new CompositeNode("replace");
        compositeNode.setOptionList(Arrays.asList("foo", "bar"));

        // child node – a literal that would normally be the %msg conversion
        LiteralNode childLiteral = new LiteralNode("testMessage");
        compositeNode.addChild(childLiteral);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        CompositeConverter<?> result = compiler.createCompositeConverter(compositeNode);

        // ------------------------------------------------------------
        // Assert – verify the returned converter hierarchy
        // ------------------------------------------------------------
        assertNotNull("CompositeConverter should not be null", result);
        assertThat(result, instanceOf(CompositeConverter.class));

        // The composite converter should have a child converter (the literal)
        Converter<?> childConverter = ((CompositeConverter<?>) result).getChildConverter();
        assertNotNull("Child converter should not be null", childConverter);
        assertThat(childConverter, instanceOf(LiteralConverter.class));

        // The literal converter must contain the literal we set above
        String literal = ((LiteralConverter) childConverter).getLiteral();
        assertEquals("Literal value should match the one set on the child node",
                "testMessage", literal);
    }
}
