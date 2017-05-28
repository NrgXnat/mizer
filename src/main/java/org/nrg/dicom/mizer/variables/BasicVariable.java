/*
 * mizer: org.nrg.dicom.mizer.variables.TestVariable
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.mizer.variables;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.nrg.dicom.mizer.exceptions.MultipleInitializationException;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

public class BasicVariable implements Variable {
    /**
     * Creates the variable with the indicated name.
     *
     * @param name The name of the variable to create.
     */
    public BasicVariable(final String name) {
        this(name, null, null, null);
    }

    /**
     * Creates the variable with the indicated name and export field.
     *
     * @param name        The name of the variable to create.
     * @param exportField The export field of the variable to create.
     */
    public BasicVariable(final String name, final String exportField) {
        this(name, exportField, null, null);
    }

    /**
     * Creates the variable with the indicated name and export field.
     *
     * @param name        The name of the variable to create.
     * @param exportField The export field of the variable to create.
     * @param value       The value to set for the variable to create.
     */
    public BasicVariable(final String name, final String exportField, final String value) {
        this(name, exportField, new ConstantValue(value), null);
    }

    /**
     * Creates the variable with the indicated name and initial value.
     *
     * @param name         The name of the variable to create.
     * @param initialValue The initial value of the variable to create.
     */
    public BasicVariable(final String name, final Value initialValue) {
        this(name, name, null, initialValue);
    }

    /**
     * Creates the variable with the indicated name, export field, initial value, and value.
     *
     * @param name         The name of the variable to create.
     * @param exportField  The export field of the variable to create.
     * @param value        The value to set for the variable to create.
     * @param initialValue The initial value of the variable to create.
     */
    public BasicVariable(final String name, final String exportField, final Value value, final Value initialValue) {
        _name = name;
        setExportField(exportField);
        setValue(value);
        _initialValue = initialValue;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() {
        return _name;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return _description;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setDescription(final String description) {
        _description = description;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Value getValue() {
        return _value;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setValue(final String value) {
        _value = new ConstantValue(value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setValue(final Value value) {
        _value = value;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Value getInitialValue() {
        return _initialValue;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setInitialValue(final Value initialValue) throws MultipleInitializationException {
        if (_initialValue != null) {
            throw new MultipleInitializationException(this, _initialValue, initialValue);
        }
        _initialValue = initialValue;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getExportField() {
        return _exportField;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setExportField(final String exportField) {
        _exportField = exportField;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isHidden() {
        return _hidden;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setIsHidden(final boolean hidden) {
        _hidden = hidden;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof BasicVariable)) {
            return false;
        }

        final BasicVariable that = (BasicVariable) object;

        return new EqualsBuilder()
                .append(getName(), that.getName())
                .append(getValue(), that.getValue())
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(getName())
                .append(getInitialValue())
                .append(getValue())
                .toHashCode();
    }

    @Override
    public String toString() {
        return _name + " = " + _value + (_initialValue != null ? " (initial value = " + _initialValue.asString() + ")" : "");
    }

    private final String  _name;
    private       String  _description;
    private       String  _exportField;
    private       Value   _value;
    private       Value   _initialValue;
    private       boolean _hidden;
}
