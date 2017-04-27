package org.nrg.dicom.mizer.service.impl;


import org.nrg.dicom.dicomedit.DEScript;

/**
 * Mizer anon context for Mizers that require scripts.
 *
 * Convenience MizerContext class so users do not have to know the name of the script context element or cast it on
 * extraction.
 *
 */
public class MizerContextWithScript extends MizerContextBase {

    public MizerContextWithScript() {
    }

    public void setScript( DEScript script) {
        setElement( "script", script);
    }
    public DEScript getScript() {
        return (DEScript) getElement("script");
    }

}
