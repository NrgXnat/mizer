package org.nrg.dicom.mizer.service;

/**
 * Created by davidmaffitt on 4/6/17.
 */
public class AnonException extends Exception {

    public AnonException(String msg) {
        super( msg);
    }

    public AnonException(String msg, Exception e) {
        super(msg, e);
    }

    public AnonException(Exception e) {
        super( e);
    }
}
