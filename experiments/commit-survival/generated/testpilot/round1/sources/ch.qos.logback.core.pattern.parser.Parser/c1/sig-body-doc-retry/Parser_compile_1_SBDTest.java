package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests for {@link Parser#compile(Node, Map)}.
 */
public class Parser_compile_1_SBDTest {

    @Test
    public void testCompile() {
        // 1. Create a parser for a generic type (Object is sufficient for the test)
        //    The pattern is supplied to the constructor.
        Parser<Object> parser = new Parser<>("%msg");

        // 2. Parse a very simple pattern that contains a single converter: %msg
        //    The parser will produce a linked list of Node objects.
        Node top = parser.parse();

        // 3. Prepare a converter map that tells the compiler which concrete
        //    Converter class should be instantiated for the "msg" keyword.
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("msg", IdentityCompositeConverter.class.getName());

        // 4. Compile the node list into a converter chain.
        Converter<Object> head = parser.compile(top, converterMap);

        // 5. Verify that the head of the chain is an instance of the expected class.
        assertThat(head, instanceOf(IdentityCompositeConverter.class));

        // 6. The chain should consist of a single converter (no next element).
        assertNull("There should be no next converter in the chain", head.getNext());
    }
}
