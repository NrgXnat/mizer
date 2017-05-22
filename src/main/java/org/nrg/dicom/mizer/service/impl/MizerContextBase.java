package org.nrg.dicom.mizer.service.impl;

import com.google.common.collect.Maps;
import org.nrg.dicom.mizer.service.MizerContext;

import java.util.Map;
import java.util.Properties;

/**
 * Base implementation of MizerContext
 */
public class MizerContextBase implements MizerContext {
    public MizerContextBase() {
        _scriptId = 0;
    }

    public MizerContextBase(final Map<String, Object> context) {
        this();
        _context.putAll(context);
    }

    public MizerContextBase(final long scriptId, final Map<String, Object> context) {
        this(context);
        _scriptId = scriptId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setElement(String key, Object value) {
        _context.put(key, value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object getElement(String key) {
        return _context.get(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getElements() {
        return _context;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void add(Properties properties) {
        for (Object key : properties.keySet()) {
            String k = (String) key;
            _context.put((String) key, properties.getProperty(k));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getScriptId() {
        return _scriptId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setScriptId(final Long scriptId) {
        _scriptId = scriptId;
    }

    /**
     * Mizer contexts are equal if they have the same properties with the same values.
     *
     * @param object Object under test.
     *
     * @return true if equal
     */
    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        MizerContextBase that = (MizerContextBase) object;

        return _context != null ? _context.equals(that._context) : that._context == null;
    }

    @Override
    public int hashCode() {
        return _context != null ? _context.hashCode() : 0;
    }

    private Map<String, Object> _context = Maps.newHashMap();
    private long _scriptId;
}
