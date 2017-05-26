/*
 * DicomEdit: MultipleInitializationException
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.mizer.exceptions;

import org.nrg.dicom.mizer.variables.Value;
import org.nrg.dicom.mizer.variables.Variable;

/**
 * @author Kevin A. Archie karchie@npg.wustl.edu
 *
 */
public class MultipleInitializationException extends Exception {
    private static final long serialVersionUID = 1L;
    
    public MultipleInitializationException(final Variable v, final Value value) {
	super("Attempted to reinitialize variable " + v + " -> " + value);
    }
}
