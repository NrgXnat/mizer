package org.nrg.dicom.mizer.service.impl;

import org.apache.commons.collections.map.HashedMap;
import org.nrg.dicom.mizer.service.MizerContext;

import java.util.Map;
import java.util.Properties;

/**
 * Base implementation of MizerContext
 *
 * */
public class MizerContextBase implements MizerContext {
    private Map<String, Object> context;

    public MizerContextBase() {
        this.context = new HashedMap();
    }

    /**
     * Mizer contexts are equal if they have the same properties with the same values.
     *
     * @param o Object under test.
     * @return true if equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        MizerContextBase that = (MizerContextBase) o;

        return context != null ? context.equals(that.context) : that.context == null;
    }

    @Override
    public int hashCode() {
        return context != null ? context.hashCode() : 0;
    }

    public void setElement(String key, Object value) {
        context.put( key, value);
    }

    public Object getElement( String key) {
        return context.get(key);
    }

    public Map<String, Object> getElements() {
        return context;
    }

    @Override
    public void add(Properties properties) {
        for( Object key: properties.keySet()) {
            String k = (String) key;
            context.put((String) key, properties.getProperty(k));
        }
    }
}
