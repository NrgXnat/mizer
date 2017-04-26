package org.nrg.dicom.mizer.service;

/**
 * Created by davidmaffitt on 4/6/17.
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
