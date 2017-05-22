package org.nrg.dicom.mizer.service;


import javax.annotation.Nonnull;

/**
 * Model version string of format major.minor.fix, e.g. 6.0.1.
 *
 * Fields default to 0 if not supplied in string.
 * This class simplifies the ordering of versioned items.
 *
 */
public class VersionString implements Comparable<VersionString> {
    private int major;
    private int minor;
    private int fix;

    public VersionString( int major, int minor, int fix) {
        this.major = major;
        this.minor = minor;
        this.fix = fix;
    }

    /**
     * Construct VersionString from supplied string.
     *
     *  Strings must have format major.minor.fix, where major.minor.fix are integers.
     *  Valid strings are "4.0.10", "4.0", "4"
     *  Invalid strings are "4.", ".1"
     *
     * @param vs the version string
     * @throws IllegalArgumentException if version string is not in the allowed format.
     */
    public VersionString( String vs) {
        try {
            major = minor = fix = 0;
            String[] tokens = vs.split("\\.", 3);
            if(tokens.length > 0) major = Integer.parseInt( tokens[0]);
            if(tokens.length > 1) minor = Integer.parseInt( tokens[1]);
            if(tokens.length > 3) major = Integer.parseInt( tokens[2]);
        }
        catch( NumberFormatException e) {
            throw new IllegalArgumentException("Invalid version string: " + vs);
        }
    }

    public boolean matches( String s) {
        try {
            VersionString that = new VersionString( s);
            return this.equals(that);
        }
        catch( IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return fix == 0 ? major + "." + minor : major + "." + minor + "." + fix;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        VersionString that = (VersionString) o;

        if (major != that.major) return false;
        if (minor != that.minor) return false;
        return fix == that.fix;
    }

    @Override
    public int hashCode() {
        int result = major;
        result = 31 * result + minor;
        result = 31 * result + fix;
        return result;
    }

    @Override
    public int compareTo(@Nonnull VersionString that) {
        final int BEFORE = -1;
        final int EQUAL = 0;
        final int AFTER = 1;

        if( this == that) return EQUAL;

        if( this.major < that.major) return BEFORE;
        if( this.major > that.major) return AFTER;

        if( this.minor < that.minor) return BEFORE;
        if( this.minor > that.minor) return AFTER;

        if( this.fix < that.fix) return BEFORE;
        if( this.fix > that.fix) return AFTER;

        return EQUAL;
    }
}
