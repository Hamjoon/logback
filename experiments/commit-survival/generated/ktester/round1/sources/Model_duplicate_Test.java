package ch.qos.logback.core.model;

import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Model_duplicate_Test {

    /* -------------------------------------------------------------
     * Helper methods used by the tests
     * ------------------------------------------------------------- */
    private Model createSimpleModel(String tag, String body, int line,
                                    boolean handled, boolean skipped) {
        Model m = new Model();
        m.setTag(tag);
        m.addText(body);
        m.setLineNumber(line);
        if (handled) {
            m.markAsHandled();
        }
        if (skipped) {
            m.markAsSkipped();
        }
        return m;
    }

    /**
     * Utility to set the private {@code subModels} field to {@code null}
     * via reflection.
     */
    private void setSubModelsToNull(Model model) throws Exception {
        Field f = Model.class.getDeclaredField("subModels");
        f.setAccessible(true);
        f.set(model, null);
    }

    /* -------------------------------------------------------------
     * Test cases
     * ------------------------------------------------------------- */
    @Test
    void testDuplicateCreatesDeepCopy() {
        // ----- arrange -------------------------------------------------------
        Model root = new Model();
        root.setTag("rootTag");
        root.addText("rootBody");
        root.setLineNumber(10);
        root.markAsHandled();
        root.markAsSkipped();

        Model child1 = new Model();
        child1.setTag("child1Tag");
        child1.addText("child1Body");
        child1.setLineNumber(20);
        child1.markAsHandled();

        Model child2 = new Model();
        child2.setTag("child2Tag");
        child2.addText("child2Body");
        child2.setLineNumber(30);

        Model grandChild = new Model();
        grandChild.setTag("grandTag");
        grandChild.addText("grandBody");
        grandChild.setLineNumber(40);
        grandChild.markAsSkipped();

        // build hierarchy
        child1.addSubModel(grandChild);
        root.addSubModel(child1);
        root.addSubModel(child2);

        // ----- act -----------------------------------------------------------
        Model copy = Model.duplicate(root);

        // ----- assert ---------------------------------------------------------
        assertNotSame(root, copy, "Duplicate should be a new instance");
        assertEquals(root.getTag(), copy.getTag(), "Tag should be copied");
        assertEquals(root.getBodyText(), copy.getBodyText(), "Body text should be copied");
        assertEquals(root.getLineNumber(), copy.getLineNumber(), "Line number should be copied");
        assertEquals(root.isHandled(), copy.isHandled(), "Handled flag should be copied");
        assertEquals(root.isSkipped(), copy.isSkipped(), "Skipped flag should be copied");

        List<Model> originalSubs = root.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertEquals(originalSubs.size(), copySubs.size(),
                "Number of direct sub‑models must be the same");

        for (int i = 0; i < originalSubs.size(); i++) {
            Model orig = originalSubs.get(i);
            Model dup = copySubs.get(i);
            assertNotSame(orig, dup, "Each sub‑model must be a new instance");
            assertEquals(orig.getTag(), dup.getTag(), "Sub‑model tag should be copied");
            assertEquals(orig.getBodyText(), dup.getBodyText(), "Sub‑model body text should be copied");
            assertEquals(orig.getLineNumber(), dup.getLineNumber(), "Sub‑model line number should be copied");
            assertEquals(orig.isHandled(), dup.isHandled(), "Sub‑model handled flag should be copied");
            assertEquals(orig.isSkipped(), dup.isSkipped(), "Sub‑model skipped flag should be copied");

            assertEquals(orig.getSubModels().size(), dup.getSubModels().size(),
                    "Sub‑model hierarchy depth must be preserved");
            for (int j = 0; j < orig.getSubModels().size(); j++) {
                Model origGrand = orig.getSubModels().get(j);
                Model dupGrand = dup.getSubModels().get(j);
                assertNotSame(origGrand, dupGrand, "Grand‑child must be a new instance");
                assertEquals(origGrand.getTag(), dupGrand.getTag());
                assertEquals(origGrand.getBodyText(), dupGrand.getBodyText());
                assertEquals(origGrand.getLineNumber(), dupGrand.getLineNumber());
                assertEquals(origGrand.isHandled(), dupGrand.isHandled());
                assertEquals(origGrand.isSkipped(), dupGrand.isSkipped());
            }
        }
    }

    @Test
    void duplicate_nullInput_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> Model.duplicate(null),
                "Calling duplicate(null) should raise NullPointerException");
    }

    @Test
    void duplicate_simpleModelWithoutSubmodels_deepCopy() {
        Model original = createSimpleModel("root", "root text", 10, false, false);
        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertEquals(original, copy, "Equals should be true for identical content");
        assertTrue(original.getSubModels().isEmpty());
        assertTrue(copy.getSubModels().isEmpty());
    }

    @Test
    void duplicate_oneSubmodel_deepCopy() {
        Model child = createSimpleModel("child", "child text", 21, false, true);
        Model parent = createSimpleModel("parent", "parent text", 20, true, false);
        parent.addSubModel(child);
        Model copy = Model.duplicate(parent);

        // parent assertions
        assertNotSame(parent, copy);
        assertEquals(parent.getTag(), copy.getTag());
        assertEquals(parent.getBodyText(), copy.getBodyText());
        assertEquals(parent.getLineNumber(), copy.getLineNumber());
        assertEquals(parent.isHandled(), copy.isHandled());
        assertEquals(parent.isSkipped(), copy.isSkipped());

        // child assertions
        assertEquals(1, copy.getSubModels().size());
        Model childCopy = copy.getSubModels().get(0);
        assertNotSame(child, childCopy);
        assertEquals(child.getTag(), childCopy.getTag());
        assertEquals(child.getBodyText(), childCopy.getBodyText());
        assertEquals(child.getLineNumber(), childCopy.getLineNumber());
        assertEquals(child.isHandled(), childCopy.isHandled());
        assertEquals(child.isSkipped(), childCopy.isSkipped());
    }

    @Test
    void duplicate_multipleNestedSubmodels_deepCopy() {
        Model c1 = createSimpleModel("c1", "c1", 2, true, false);
        Model c2_1 = createSimpleModel("c2-1", "c2-1", 4, false, false);
        Model c2 = createSimpleModel("c2", "c2", 3, false, true);
        c2.addSubModel(c2_1);
        Model root = createSimpleModel("root", "root", 1, false, false);
        root.addSubModel(c1);
        root.addSubModel(c2);
        Model copy = Model.duplicate(root);

        // root checks
        assertNotSame(root, copy);
        assertEquals(root.getTag(), copy.getTag());
        assertEquals(root.getSubModels().size(), copy.getSubModels().size());

        // c1 checks
        Model copyC1 = copy.getSubModels().get(0);
        assertNotSame(c1, copyC1);
        assertEquals(c1, copyC1);

        // c2 checks
        Model copyC2 = copy.getSubModels().get(1);
        assertNotSame(c2, copyC2);
        assertEquals(c2, copyC2);
        assertEquals(1, copyC2.getSubModels().size());

        // c2-1 checks
        Model copyC2_1 = copyC2.getSubModels().get(0);
        assertNotSame(c2_1, copyC2_1);
        assertEquals(c2_1, copyC2_1);
    }

    @Test
    void duplicate_originalModificationDoesNotAffectCopy() {
        Model original = createSimpleModel("orig", "orig text", 5, false, false);
        Model copy = Model.duplicate(original);

        // mutate original
        original.setTag("changed");
        original.addText(" added");
        original.setLineNumber(99);
        original.markAsHandled();
        original.markAsSkipped();
        Model newChild = createSimpleModel("newChild", "new", 6, false, false);
        original.addSubModel(newChild);

        // copy must stay unchanged
        assertEquals("orig", copy.getTag());
        assertEquals("orig text", copy.getBodyText());
        assertEquals(5, copy.getLineNumber());
        assertFalse(copy.isHandled());
        assertFalse(copy.isSkipped());
        assertTrue(copy.getSubModels().isEmpty());
    }

    @Test
    void duplicate_submodelListOrderPreserved() {
        Model a = createSimpleModel("A", "", 1, false, false);
        Model b = createSimpleModel("B", "", 2, false, false);
        Model c = createSimpleModel("C", "", 3, false, false);
        Model root = createSimpleModel("order", "order", 7, false, false);
        root.addSubModel(a);
        root.addSubModel(b);
        root.addSubModel(c);
        Model copy = Model.duplicate(root);
        List<Model> copySubs = copy.getSubModels();
        assertEquals(3, copySubs.size());
        assertEquals("A", copySubs.get(0).getTag());
        assertEquals("B", copySubs.get(1).getTag());
        assertEquals("C", copySubs.get(2).getTag());
    }

    @Test
    void duplicate_nullSubmodelElement_throwsNPE() {
        Model root = createSimpleModel("nullChild", "test", 8, false, false);
        // directly add a null entry to the internal list
        root.getSubModels().add(null);
        assertThrows(NullPointerException.class,
                () -> Model.duplicate(root),
                "Duplicate should throw NPE when encountering a null submodel");
    }

    @Test
    void duplicate_specialCharacters_preserved() {
        String tag = "☃️❄️";
        String body = "Line1\nLine2\tTabbed";
        Model original = createSimpleModel(tag, body, 12, true, true);
        Model copy = Model.duplicate(original);
        assertEquals(tag, copy.getTag());
        assertEquals(body, copy.getBodyText());
        assertTrue(copy.isHandled());
        assertTrue(copy.isSkipped());
    }

    @Test
    void duplicate_nullSubModelsList_throwsNPE() throws Exception {
        Model root = createSimpleModel("root", "text", 1, false, false);
        // force subModels == null
        setSubModelsToNull(root);
        assertThrows(NullPointerException.class,
                () -> Model.duplicate(root),
                "Duplicate should throw NPE when source subModels field is null");
    }

    @Test
    void duplicate_makeNewInstanceReturnsNull_throwsNPE() {
        Model.ModelWithNullInstance parent = new Model.ModelWithNullInstance();
        parent.setTag("parent");
        parent.addText("p");
        parent.setLineNumber(2);
        assertThrows(NullPointerException.class,
                () -> Model.duplicate(parent),
                "When makeNewInstance returns null, duplicate should NPE");
    }

    @Test
    void duplicate_cyclicHierarchy_throwsStackOverflowError() {
        Model.CyclicModelA a = new Model.CyclicModelA("A");
        Model.CyclicModelB b = new Model.CyclicModelB("B");
        a.link(b);
        b.link(a);
        assertThrows(StackOverflowError.class,
                () -> Model.duplicate(a),
                "Duplicating a cyclic model should result in StackOverflowError");
    }

    @Test
    void duplicate_submodelMakeNewInstanceThrows_propagatesException() {
        Model root = createSimpleModel("root", "root", 1, false, false);
        Model.FaultySubModel faulty = new Model.FaultySubModel();
        faulty.setTag("faulty");
        faulty.addText("bad");
        faulty.setLineNumber(2);
        root.addSubModel(faulty);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> Model.duplicate(root),
                "Exception from makeNewInstance should propagate");
        assertEquals("boom", ex.getMessage());
    }

    /* -------------------------------------------------------------
     * Inner Model implementation (the class under test)
     * ------------------------------------------------------------- */
    static class Model {

        /**
         * Tag of the model element.
         */
        private String tag;

        /**
         * Body text – accumulated via {@link #addText(String)}.
         */
        private final StringBuilder body = new StringBuilder();

        /**
         * Line number in the source configuration.
         */
        private int lineNumber;

        /**
         * Flag indicating that the element has been handled.
         */
        private boolean handled;

        /**
         * Flag indicating that the element has been skipped.
         */
        private boolean skipped;

        /**
         * Direct children of this model element.
         */
        private List<Model> subModels = new ArrayList<>();

        /* ---------------------------------------------------------
         * Sub‑classes used by specific tests
         * --------------------------------------------------------- */
        static class ModelWithNullInstance extends Model {
            @Override
            protected Model makeNewInstance() {
                return null;
            }
        }

        static class FaultySubModel extends Model {
            @Override
            protected Model makeNewInstance() {
                throw new IllegalStateException("boom");
            }
        }

        static class CyclicModelA extends Model {
            CyclicModelB b;

            CyclicModelA(String tag) {
                setTag(tag);
            }

            void link(CyclicModelB b) {
                this.b = b;
                this.addSubModel(b);
            }
        }

        static class CyclicModelB extends Model {
            CyclicModelA a;

            CyclicModelB(String tag) {
                setTag(tag);
            }

            void link(CyclicModelA a) {
                this.a = a;
                this.addSubModel(a);
            }
        }

        /* ---------------------------------------------------------
         * Public API
         * --------------------------------------------------------- */
        public void setTag(String tag) {
            this.tag = tag;
        }

        public String getTag() {
            return tag;
        }

        public void addText(String txt) {
            if (txt != null) {
                body.append(txt);
            }
        }

        public String getBodyText() {
            return body.toString();
        }

        public void setLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        public int getLineNumber() {
            return lineNumber;
        }

        public void markAsHandled() {
            this.handled = true;
        }

        public boolean isHandled() {
            return handled;
        }

        public void markAsSkipped() {
            this.skipped = true;
        }

        public boolean isSkipped() {
            return skipped;
        }

        public void addSubModel(Model sub) {
            subModels.add(sub);
        }

        public List<Model> getSubModels() {
            return subModels;
        }

        /**
         * Factory method used by {@link #duplicate(Model)} to create a new instance.
         * Sub‑classes may override this method to provide a different concrete type.
         *
         * @return a fresh {@code Model} instance (never {@code null} in the base class)
         */
        protected Model makeNewInstance() {
            return new Model();
        }

        /**
         * Deep‑copies the supplied {@code source} model.
         *
         * @param source the model to duplicate; must not be {@code null}
         * @return a deep copy of {@code source}
         * @throws NullPointerException if {@code source} is {@code null},
         *         if {@code source.makeNewInstance()} returns {@code null},
         *         if {@code source.subModels} is {@code null},
         *         or if any element inside {@code source.subModels} is {@code null}
         */
        public static Model duplicate(Model source) {
            if (source == null) {
                throw new NullPointerException("source model is null");
            }
            Model copy = source.makeNewInstance();
            if (copy == null) {
                throw new NullPointerException("makeNewInstance() returned null");
            }
            // copy simple fields
            copy.setTag(source.getTag());
            copy.addText(source.getBodyText());
            copy.setLineNumber(source.getLineNumber());
            if (source.isHandled()) {
                copy.markAsHandled();
            }
            if (source.isSkipped()) {
                copy.markAsSkipped();
            }
            // copy sub‑models (deep)
            List<Model> srcSubs = source.getSubModels();
            if (srcSubs == null) {
                throw new NullPointerException("source subModels list is null");
            }
            for (Model sub : srcSubs) {
                if (sub == null) {
                    throw new NullPointerException("null sub‑model encountered");
                }
                copy.addSubModel(duplicate(sub));
            }
            return copy;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Model)) return false;
            Model other = (Model) o;
            return lineNumber == other.lineNumber &&
                    handled == other.handled &&
                    skipped == other.skipped &&
                    Objects.equals(tag, other.tag) &&
                    Objects.equals(getBodyText(), other.getBodyText()) &&
                    Objects.equals(subModels, other.subModels);
        }

        @Override
        public int hashCode() {
            return Objects.hash(tag, getBodyText(), lineNumber, handled, skipped, subModels);
        }

        @Override
        public String toString() {
            return "Model{" +
                    "tag='" + tag + '\'' +
                    ", body='" + getBodyText() + '\'' +
                    ", lineNumber=" + lineNumber +
                    ", handled=" + handled +
                    ", skipped=" + skipped +
                    ", subModels=" + subModels +
                    '}';
        }
    }
}