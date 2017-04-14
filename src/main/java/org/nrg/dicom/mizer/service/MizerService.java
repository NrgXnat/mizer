package org.nrg.dicom.mizer.service;

import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;

import java.util.List;
import java.util.Properties;

/**
 * Created by davidmaffitt on 4/7/17.
 */
public interface MizerService {

    void anonymize(DicomObjectI dobj, Properties anonContext) throws AnonException;
    void anonymize(DicomObjectI dobj, Properties anonContext, String script) throws AnonException;

    List<Mizer> getMizers();
}
