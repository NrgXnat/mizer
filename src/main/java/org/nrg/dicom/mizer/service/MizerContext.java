package org.nrg.dicom.mizer.service;

import java.util.Map;
import java.util.Properties;

/**
 * MizerContext encapsulates the additional information {@link Mizer Mizers} need to anonymize DICOM objects.
 *
 * Essentially a Map of named Objects.  {@link Mizer} will examine MizerContext and indicate their ability to handle
 * a particular context via {@link Mizer#understands(MizerContext)}.
 *
 * The {@link #getScriptId() script ID} when populating the <b>DeidentificationMethodCodeSequence</b> DICOM header value
 * to record the DICOM's deidentification history. The meaning of the script ID is dependent on the particular hosting
 * system. If the script ID is set to 0, the deidentification metadata is not updated.
 */
public interface MizerContext {
    void setElement(String key, Object value);

    Object getElement(String key);

    Map<String, Object> getElements();

    void add(Properties properties);

    long getScriptId();

    void setScriptId(final Long scriptId);
}
