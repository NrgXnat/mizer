package org.nrg.dicom.mizer.service;

import java.util.Map;
import java.util.Properties;

/**
 * MizerContext encapsulates the additional information Mizers need to anonymize DICOM objects.
 *
 * It maps an elements name to the object.
 *
 */
public interface MizerContext {
    void setElement(String key, Object value) ;

    Object getElement( String key) ;

    Map<String, Object> getElements() ;

    void add(Properties properties);

}
