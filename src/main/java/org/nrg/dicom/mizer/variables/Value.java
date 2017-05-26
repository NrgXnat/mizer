/*
 * DicomEdit: Value
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.mizer.variables;

import java.util.List;

/**
 * Created by drm on 12/16/15.
 */
public class Value {
    public static Value VOID = new Value("VOID");

    final Object value;

    public Value() { this.value = new Object();}

    public Value(Object value) {
        this.value = value;
    }

    public Object asObject() { return value;}

    public Boolean asBoolean() {
        return (Boolean)value;
    }

    public Integer asInteger() {
        Integer i = null;
        if( value != null) {
            if( value instanceof Integer) {
                i = (Integer) value;
            }
            else {
                i = Integer.valueOf( value.toString());
            }
        }
        return i;
    }

    public Double asDouble() {
        return (Double)value;
    }

    public String asString() {
        return String.valueOf(value);
    }

    public List<Value> asValueList() { return (List<Value>) value; }

    public boolean isDouble() {
        return value instanceof Double;
    }

    public boolean isScalar() {
        return true;
    }

    @Override
    public int hashCode() {

        if(value == null) {
            return 0;
        }

        return this.value.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Value value1 = (Value) o;

        return value != null ? value.equals(value1.value) : value1.value == null;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
