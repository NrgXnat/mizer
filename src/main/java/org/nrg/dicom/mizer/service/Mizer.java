package org.nrg.dicom.mizer.service;

import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;

import java.util.Collection;
import java.util.List;
import java.util.Properties;

/**
 * Created by davidmaffitt on 4/7/17.
 */
public interface Mizer extends Comparable<Mizer> {

    DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext) throws AnonException;
    DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext, String script) throws AnonException;

    boolean understands(String script, Properties anonContext) throws AnonException;
    boolean understands( Properties anonContext) throws AnonException;

    /**
     * Versions strings are of the form max.minor.fix
     * @return
     */
    List<VersionString> getSupportedVersions();
    VersionString getMaxSupportedVersion();
}
