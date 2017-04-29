package org.nrg.dicom.mizer.service;

/**
 * The Exception class used by the {@link MizerService}
 */
public class MizerException extends Exception {

    public MizerException(String msg) {
        super( msg);
    }

    public MizerException(String msg, Exception e) {
        super(msg, e);
    }

    public MizerException(Throwable e) {
        super( e);
    }
}
