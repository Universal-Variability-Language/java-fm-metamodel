package de.vill.model.expression;

import de.vill.model.Attribute;
import de.vill.model.Feature;
import de.vill.model.building.VariableReference;
import de.vill.util.Constants;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class FloorAggregateFunctionExpression extends Expression {

    private VariableReference reference;

    public FloorAggregateFunctionExpression(final VariableReference reference) {
        this.reference = reference;
    }

    public VariableReference getReference() {
        return reference;
    }

    public void setReference(VariableReference reference) {
        this.reference = reference;
    }

    @Override
    public String toString(final boolean withSubmodels, final String currentAlias) {
        return String.format("floor(%s)", reference.getIdentifier());
    }

    @Override
    public List<Expression> getExpressionSubParts() {
        return Collections.emptyList();
    }

    @Override
    public void replaceExpressionSubPart(Expression oldSubExpression, Expression newSubExpression) {
    }

    @Override
    public String getReturnType() {
        return Constants.NUMBER;
    }

    @Override
    public double evaluate(final Set<Feature> selectedFeatures) {
        if (reference instanceof Attribute<?>) {
            Attribute<?> attribute = (Attribute<?>) reference;
            if (selectedFeatures.contains(attribute.getFeature()) && attribute.getValue() instanceof Number) {
                return Math.floor(((Number) attribute.getValue()).doubleValue());
            }
        }
        return 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(reference);
    }

    @Override
    public int hashCode(int level) {
        return 31 * level + (reference == null ? 0 : reference.getIdentifier().hashCode());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        FloorAggregateFunctionExpression other = (FloorAggregateFunctionExpression) obj;
        return Objects.equals(reference, other.reference);
    }

    @Override
    public List<VariableReference> getReferences() {
        return List.of(reference);
    }

    @Override
    public Expression clone() {
        return new FloorAggregateFunctionExpression(getReference());
    }
}
