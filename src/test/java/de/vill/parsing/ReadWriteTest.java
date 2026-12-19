package de.vill.parsing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.vill.main.UVLModelFactory;
import de.vill.model.FeatureModel;
import de.vill.model.constraint.Constraint;
import de.vill.model.constraint.ExpressionConstraint;
import de.vill.model.constraint.ParenthesisConstraint;
import de.vill.model.expression.AggregateFunctionExpression;
import de.vill.model.expression.Expression;
import de.vill.model.expression.NumberExpression;
import de.vill.model.expression.ParenthesisExpression;

public class ReadWriteTest {
    
    private final static String TEMP_PATH = "temp.uvl";
    private final static String TEST_MODEL_ONE = "src/test/resources/test_resources/parsing/complex/bike.uvl";

    @Test
    void testReadWrite() throws Exception {
        UVLModelFactory uvlModelFactory = new UVLModelFactory();
        
        // Read
        String content = new String(Files.readAllBytes(Paths.get(TEST_MODEL_ONE)));
        FeatureModel featureModel = uvlModelFactory.parse(content);
        assert(featureModel != null);

        // Write
        Files.write(Paths.get(TEMP_PATH), featureModel.toString().getBytes());

        // Try reading again
        content = new String(Files.readAllBytes(Paths.get(TEMP_PATH)));
        FeatureModel reFeatureModel = uvlModelFactory.parse(content);
        assert(reFeatureModel != null);
        assert(reFeatureModel.getFeatureMap().size() == featureModel.getFeatureMap().size());
        assert(reFeatureModel.getOwnConstraints().size() == featureModel.getOwnConstraints().size());

        Files.delete(Paths.get(TEMP_PATH));
    }

    @Test
    void testConstraintsRemainUnchangedAfterWriting(@TempDir Path tempDir) throws Exception {
        UVLModelFactory factory = new UVLModelFactory();
        Path model = Paths.get("src/test/resources/test_resources/parsing/complex/constraint-roundtrip.uvl");
        FeatureModel original = factory.parse(Files.readString(model));
        Path writtenModel = tempDir.resolve("roundtrip.uvl");
        Files.writeString(writtenModel, original.toString());
        FeatureModel reread = factory.parse(Files.readString(writtenModel));
        System.out.println(reread.toString());

        List<Constraint> originalConstraints = original.getOwnConstraints();
        List<Constraint> rereadConstraints = reread.getOwnConstraints();
        assertEquals(26, originalConstraints.size());
        assertEquals(originalConstraints.size(), rereadConstraints.size());
        for (int i = 0; i < originalConstraints.size(); i++) {
            assertSameConstraint(originalConstraints.get(i), rereadConstraints.get(i));
        }
    }

    private static void assertSameConstraint(Constraint expected, Constraint actual) {
        while (expected instanceof ParenthesisConstraint parenthesis) {
            expected = parenthesis.getContent();
        }
        while (actual instanceof ParenthesisConstraint parenthesis) {
            actual = parenthesis.getContent();
        }
        assertEquals(expected.getClass(), actual.getClass());
        if (expected instanceof ExpressionConstraint expectedEquation) {
            ExpressionConstraint actualEquation = (ExpressionConstraint) actual;
            assertSameExpression(expectedEquation.getLeft(), actualEquation.getLeft());
            assertSameExpression(expectedEquation.getRight(), actualEquation.getRight());
        }
        List<Constraint> expectedParts = expected.getConstraintSubParts();
        List<Constraint> actualParts = actual.getConstraintSubParts();
        assertEquals(expectedParts.size(), actualParts.size());
        if (expectedParts.isEmpty() && !(expected instanceof ExpressionConstraint)) {
            assertEquals(expected.toString(), actual.toString());
        }
        for (int i = 0; i < expectedParts.size(); i++) {
            assertSameConstraint(expectedParts.get(i), actualParts.get(i));
        }
    }

    private static void assertSameExpression(Expression expected, Expression actual) {
        while (expected instanceof ParenthesisExpression parenthesis) {
            expected = parenthesis.getContent();
        }
        while (actual instanceof ParenthesisExpression parenthesis) {
            actual = parenthesis.getContent();
        }
        assertEquals(expected.getClass(), actual.getClass());
        List<Expression> expectedParts = expected.getExpressionSubParts();
        List<Expression> actualParts = actual.getExpressionSubParts();
        assertEquals(expectedParts.size(), actualParts.size());
        if (expected instanceof AggregateFunctionExpression expectedAggregate) {
            AggregateFunctionExpression actualAggregate = (AggregateFunctionExpression) actual;
            assertEquals(expectedAggregate.getAttribute().getIdentifier(), actualAggregate.getAttribute().getIdentifier());
            assertEquals(expectedAggregate.getRootFeature() == null ? null : expectedAggregate.getRootFeature().getIdentifier(),
                    actualAggregate.getRootFeature() == null ? null : actualAggregate.getRootFeature().getIdentifier());
        } else if (expected instanceof NumberExpression expectedNumber) {
            assertEquals(expectedNumber.getNumber(), ((NumberExpression) actual).getNumber());
        } else if (expectedParts.isEmpty()) {
            assertEquals(expected.toString(), actual.toString());
        }
        for (int i = 0; i < expectedParts.size(); i++) {
            assertSameExpression(expectedParts.get(i), actualParts.get(i));
        }
    }

}
