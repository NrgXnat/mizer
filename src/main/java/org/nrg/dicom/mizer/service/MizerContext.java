package org.nrg.dicom.mizer.service;

import java.util.Map;
import java.util.Properties;

/**
 * MizerContext encapsulates the additional information {@link Mizer Mizers} need to anonymize DICOM objects.
 *
 * Essentially a Map of named Objects.  {@link Mizer} will examine MizerContext and indicate their ability to handle
 * a particular context via {@link Mizer#understands(MizerContext)}.
 *
 */
public interface MizerContext {
    void setElement(String key, Object value) ;

    Object getElement( String key) ;

    Map<String, Object> getElements() ;

    void add(Properties properties);

}
