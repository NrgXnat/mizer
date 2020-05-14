/*
 * DicomEdit: TagPrivate
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.mizer.tags;

/**
 * Implements a container for private tags.
 */
public class TagPrivate extends Tag {

    private final String group;
    private final String pvtCreatorID;
    private final String element;
    private final boolean singular;

    private final static String DEFAULT_ELEMENT_BLOCK = "10";
    private final static String DEFAULT_PRIVATE_CREATOR_ELEMENT = "0010";

    public TagPrivate( String group, String pvtCreatorID, String element) {
        this.group = group;
        this.pvtCreatorID = pvtCreatorID;
        this.element = DEFAULT_ELEMENT_BLOCK + element;
        this.singular = ! (hasWildCard( group) || hasWildCard( element) );
    }

    public TagPrivate( int tag, String pvtCreatorID) {
        String s = padLeft( Integer.toHexString( tag), 8, '0');
        this.group = s.substring(0,4);
        this.element = DEFAULT_ELEMENT_BLOCK + s.substring(6,8);
        this.pvtCreatorID = pvtCreatorID;
        this.singular = false;
    }

    public String getGroup() {
        return group;
    }

    public String getPvtCreatorID() {
        return pvtCreatorID;
    }

    public int getPvtCreatorIDTag() {
        return Integer.parseInt( group + DEFAULT_PRIVATE_CREATOR_ELEMENT, 16);
    }

    public String getElement() {
        return element;
    }

    @Override
    public String asString() {
        return group + Tag.VERBATIM_MODE_CHAR + pvtCreatorID + Tag.VERBATIM_MODE_CHAR + element;
    }

//    @Override
//    public String asString() {
//        if( PRIVATE_CREATOR_ID_WILDCARD_CHAR.equals(pvtCreatorID))
//            return group + pvtCreatorID + element;
//        else
//            return group + Tag.VERBATIM_MODE_CHAR + pvtCreatorID + Tag.VERBATIM_MODE_CHAR + element;
//    }

    public String toString() {
        return asString();
    }

    @Override
    public boolean isSingular() {
        return singular;
    }

//    @Override
//    public int compareTo( Tag thatTag) {
//        return ( isSingular())? super.compareTo( thatTag):
//    }

}
